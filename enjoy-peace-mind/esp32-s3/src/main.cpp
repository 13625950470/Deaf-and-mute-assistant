#include <Arduino.h>
#include <WiFi.h>
#include <PubSubClient.h>
#include <ArduinoJson.h>
#include <DHT.h>
#include <Wire.h>
#include <BH1750.h>

// ============ 自定义模块头文件 ============
#include "rgb_led.h"
#include "led.h"
#include "servo.h"

// ============ 网络配置 ============
#define WIFI_SSID       "20032516"
#define WIFI_PASSWORD   "P@ssW0rd"
#define MQTT_SERVER     "82.157.30.217"
#define MQTT_PORT       1883
#define MQTT_USER       "admin"
#define MQTT_PASSWORD   "public"

// ============ 引脚定义 ============
#define DHT_PIN         13
#define GPS_RX_PIN      16
#define GPS_TX_PIN      17

// 光照传感器引脚
#define LIGHT_SDA_PIN   21
#define LIGHT_SCL_PIN   22

// LED 交通灯引脚（需与 led.h 一致）
#define LED_RED_PIN     25
#define LED_YELLOW_PIN  26
#define LED_GREEN_PIN   27

// ============ 全局对象 ============
DHT dht(DHT_PIN, DHT11);
BH1750 bh1750;
HardwareSerial gpsSerial(1);
WiFiClient wifiClient;
PubSubClient mqttClient(wifiClient);

String macAddressStr;
String controlTopic;

// GPS 数据结构
struct GpsData {
    double lat = 0.0, lon = 0.0, spd = 0.0;
    String n, e, cog, utcdate;
    bool valid = false;
} gpsData;

char gpsBuffer[256];

// ============ 函数原型 ============
String getMacAddress();
void connectToWiFi();
void parseGnrmc(const char* sentence);
void sendAllData();
void speech(const String& text);

// ============ MAC 地址获取 ============
String getMacAddress() {
    uint8_t mac[6];
    esp_read_mac(mac, ESP_MAC_WIFI_STA);
    char macStr[18];
    snprintf(macStr, sizeof(macStr), "%02X:%02X:%02X:%02X:%02X:%02X",
             mac[0], mac[1], mac[2], mac[3], mac[4], mac[5]);
    return String(macStr);
}



// ============ Setup ============
void setup() {
    Serial.begin(115200);
    delay(1000);
    Serial.println("\n=== ESP32-S3 Full Control System ===");
    Serial.println("Initializing system...");

    // 1. 初始化基础硬件
    Serial.println("\n1. Initializing basic hardware...");
    pinMode(DHT_PIN, INPUT_PULLUP);
    pinMode(LED_RED_PIN, OUTPUT);
    pinMode(LED_YELLOW_PIN, OUTPUT);
    pinMode(LED_GREEN_PIN, OUTPUT);
    
    // 2. 初始化传感器
    Serial.println("\n2. Initializing sensors...");
    dht.begin();
    Serial.println("DHT11 sensor initialized");
    
    // 初始化I2C总线
    Wire.begin(LIGHT_SDA_PIN, LIGHT_SCL_PIN);
    delay(500);
    
    // 初始化光照传感器
    if (bh1750.begin()) {
        Serial.println("BH1750 light sensor initialized");
    } else {
        Serial.println("Failed to initialize BH1750 light sensor");
    }
    delay(1000);
    yield();

    // 3. 初始化功能模块
    Serial.println("\n3. Initializing modules...");
    rgb_init();
    yield();
    
    servo_init();
    yield();
    
    led_init();
    yield();

    // 4. 初始化串口外设
    Serial.println("\n4. Initializing serial peripherals...");
    gpsSerial.begin(9600, SERIAL_8N1, GPS_RX_PIN, GPS_TX_PIN);
    Serial.println("GPS serial initialized (RX: " + String(GPS_RX_PIN) + ", TX: " + String(GPS_TX_PIN) + ")");
    yield();

    // 5. 获取 MAC 地址
    Serial.println("\n5. Getting system info...");
    macAddressStr = getMacAddress();
    controlTopic = "esp32/reception/data/" + macAddressStr;
    Serial.println("MAC: " + macAddressStr);
    Serial.println("Control topic: " + controlTopic);
    yield();

    // 6. 网络连接（可选）
    Serial.println("\n6. Connecting to network...");
    connectToWiFi();
    
    if (WiFi.status() == WL_CONNECTED) {
        // 7. MQTT 配置
        Serial.println("\n7. Configuring MQTT...");
        mqttClient.setServer(MQTT_SERVER, MQTT_PORT);
        
        // MQTT 回调函数
        mqttClient.setCallback([](char* topic, byte* payload, unsigned int length) {
            String msg;
            for (int i = 0; i < length; ++i) {
                msg += (char)payload[i];
            }
            Serial.println("[MQTT] Received: " + msg);
            
            // 命令处理
            JsonDocument doc;
            DeserializationError error = deserializeJson(doc, msg);
            if (error) {
                Serial.println("[ERROR] JSON parse failed");
                return;
            }

            if (doc.containsKey("tts")) {
                Serial.println("[TTS] " + doc["tts"].as<String>());
            }

            if (doc.containsKey("steering")) {
                int deg = doc["steering"].as<int>();
                deg = constrain(deg, 0, 180);
                servo_write(deg);
                Serial.printf("Servo set to %d°\n", deg);
            }

            if (doc.containsKey("trafficlight")) {
                String v = doc["trafficlight"].as<String>();
                int p1 = v.indexOf(","), p2 = v.indexOf(",", p1 + 1);
                if (p1 > 0 && p2 > 0) {
                    int r = v.substring(0, p1).toInt();
                    int y = v.substring(p1 + 1, p2).toInt();
                    int g = v.substring(p2 + 1).toInt();
                    digitalWrite(LED_RED_PIN, r ? HIGH : LOW);
                    digitalWrite(LED_YELLOW_PIN, y ? HIGH : LOW);
                    digitalWrite(LED_GREEN_PIN, g ? HIGH : LOW);
                    Serial.printf("TrafficLight R%d Y%d G%d\n", r, y, g);
                }
            }

            if (doc.containsKey("rgb")) {
                String v = doc["rgb"].as<String>();
                int p1 = v.indexOf(","), p2 = v.indexOf(",", p1 + 1);
                if (p1 > 0 && p2 > 0) {
                    uint8_t r = v.substring(0, p1).toInt();
                    uint8_t g = v.substring(p1 + 1, p2).toInt();
                    uint8_t b = v.substring(p2 + 1).toInt();
                    rgb_set_color(r, g, b);
                    rgb_show();
                    Serial.printf("RGB set to %d,%d,%d\n", r, g, b);
                }
            }
        });

        // 连接 MQTT
        Serial.print("Connecting to MQTT");
        String cid = "ESP32_FULL_" + macAddressStr;
        cid.replace(":", "");
        
        unsigned long startTime = millis();
        unsigned long timeout = 15000; // 15秒超时
        
        while (!mqttClient.connected()) {
            if (millis() - startTime > timeout) {
                Serial.println("\nMQTT connection timeout!");
                break;
            }
            
            if (mqttClient.connect(cid.c_str(), MQTT_USER, MQTT_PASSWORD)) {
                Serial.println(" OK");
                mqttClient.subscribe(controlTopic.c_str());
                Serial.println("MQTT subscribed to: " + controlTopic);
            } else {
                Serial.print(".");
                delay(1000);
                yield();
            }
        }
    }

    Serial.println("\n=== System initialization completed ===");
    Serial.println("System ready.\n");
}

// ============ Loop ============
void loop() {
    // 保持 MQTT 连接
    if (!mqttClient.connected()) {
        Serial.print("Reconnecting MQTT");
        String cid = "ESP32_FULL_" + macAddressStr;
        cid.replace(":", "");
        
        unsigned long startTime = millis();
        unsigned long timeout = 10000; // 10秒超时
        
        while (!mqttClient.connected()) {
            if (millis() - startTime > timeout) {
                Serial.println("\nMQTT reconnect timeout!");
                break;
            }
            
            if (mqttClient.connect(cid.c_str(), MQTT_USER, MQTT_PASSWORD)) {
                Serial.println(" OK");
                mqttClient.subscribe(controlTopic.c_str());
            } else {
                Serial.print(".");
                delay(1000);
                yield();
            }
        }
    }
    
    mqttClient.loop();
    yield(); // 防止 WDT

    // 读取 GPS（非阻塞）
    while (gpsSerial.available()) {
        static int idx = 0;
        char c = gpsSerial.read();
        Serial.print(c); // 可选：调试时打印原始 GPS
        if (c == '\n') {
            if (idx > 0 && gpsBuffer[idx - 1] == '\r') {
                gpsBuffer[idx - 1] = '\0';
            } else {
                gpsBuffer[idx] = '\0';
            }
            if (strncmp(gpsBuffer, "$GNRMC", 6) == 0) {
                parseGnrmc(gpsBuffer);
            }
            idx = 0;
        } else if (idx < 255) {
            gpsBuffer[idx++] = c;
        }
    }

    // 每 3 秒上报一次数据（使用 millis 非阻塞）
    static uint32_t lastReport = 0;
    if (millis() - lastReport > 3000) {
        sendAllData();
        lastReport = millis();
        yield(); // 防止 WDT
    }

    // 👇 防止看门狗复位：定期喂狗（ESP32 通常自动处理，但保险起见）
    yield();
}

// ============ WiFi 连接 ============
void connectToWiFi() {
    WiFi.mode(WIFI_STA);
    WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
    Serial.print("Connecting to WiFi");
    
    unsigned long startTime = millis();
    unsigned long timeout = 30000; // 30秒超时
    
    while (WiFi.status() != WL_CONNECTED) {
        if (millis() - startTime > timeout) {
            Serial.println("\nWiFi connection timeout!");
            Serial.println("Error code: " + String(WiFi.status()));
            return;
        }
        
        delay(500);
        Serial.print(".");
        yield(); // 防止 WDT
    }
    
    Serial.println("\nWiFi connected!");
    Serial.println("WiFi IP: " + WiFi.localIP().toString());
    Serial.println("WiFi RSSI: " + String(WiFi.RSSI()) + " dBm");
}

// ============ GPS 解析 ($GNRMC) ============
void parseGnrmc(const char* s) {
    char cpy[256];
    strncpy(cpy, s, 255);
    cpy[255] = '\0';

    char* f[14];
    char* t = strtok(cpy, ",");
    int i = 0;
    while (t && i < 14) {
        f[i++] = t;
        t = strtok(nullptr, ",");
    }

    if (i < 10 || strcmp(f[2], "A") != 0) {
        gpsData.valid = false;
        return;
    }

    auto dm2deg = [](char* src, bool neg) -> double {
        double raw = atof(src);
        int d = (int)(raw / 100);
        double m = raw - d * 100;
        double res = d + m / 60.0;
        return neg ? -res : res;
    };

    gpsData.lat = dm2deg(f[3], f[4][0] == 'S');
    gpsData.lon = dm2deg(f[5], f[6][0] == 'W');
    gpsData.n = String(f[4]);
    gpsData.e = String(f[6]);
    gpsData.spd = f[7][0] ? atof(f[7]) : 0.0;
    gpsData.cog = String(f[8]);

    if (f[1][0] && f[9][0]) {
        char iso[20];
        snprintf(iso, sizeof(iso), "20%.2s-%.2s-%.2sT%.2s:%.2s:%.2s",
                 f[9] + 4, f[9] + 2, f[9], f[1], f[1] + 2, f[1] + 4);
        gpsData.utcdate = String(iso);
    }
    gpsData.valid = true;
}

// ============ 数据上报 ============
void sendAllData() {
    // 读取DHT11传感器数据
    float t = dht.readTemperature();
    float h = dht.readHumidity();
    
    // 读取BH1750传感器数据
    float lightLevel = bh1750.readLightLevel();

    // 调试输出
    Serial.println("\n[Sensor Debug]");
    Serial.printf("Temperature: %.2f (isnan: %d, isinf: %d)\n", t, isnan(t), isinf(t));
    Serial.printf("Humidity: %.2f (isnan: %d, isinf: %d)\n", h, isnan(h), isinf(h));
    Serial.printf("Light Level: %.2f (isnan: %d, isinf: %d)\n", lightLevel, isnan(lightLevel), isinf(lightLevel));
    
    // 检查DHT传感器状态
    int dhtStatus = dht.read();
    Serial.printf("DHT Status: %d ", dhtStatus);
    switch(dhtStatus) {
        case DHTLIB_OK: Serial.println("(OK)"); break;
        case DHTLIB_ERROR_CHECKSUM: Serial.println("(Checksum error)"); break;
        case DHTLIB_ERROR_TIMEOUT: Serial.println("(Timeout error)"); break;
        case DHTLIB_ERROR_CONNECT: Serial.println("(Connect error)"); break;
        case DHTLIB_ERROR_ACK_L: Serial.println("(Ack low error)"); break;
        case DHTLIB_ERROR_ACK_H: Serial.println("(Ack high error)"); break;
        default: Serial.println("(Unknown error)"); break;
    }

    JsonDocument doc;
    doc["macaddress"] = macAddressStr;

    if (!isnan(t)) {
        doc["temperature"] = t;
        Serial.println("✓ Temperature data added");
    } else {
        doc["temperature"] = 0;
        Serial.println("✗ Temperature data invalid, set to 0");
    }
    if (!isnan(h)) {
        doc["humidity"] = h;
        Serial.println("✓ Humidity data added");
    } else {
        doc["humidity"] = 0;
        Serial.println("✗ Humidity data invalid, set to 0");
    }
    if (!isnan(lightLevel)) {
        doc["luminance"] = lightLevel;
        Serial.println("✓ Light data added");
    } else {
        doc["luminance"] = 0;
        Serial.println("✗ Light data invalid, set to 0");
    }

    if (gpsData.valid) {
        doc["lat"] = gpsData.lat;
        doc["lon"] = gpsData.lon;
        doc["n"] = gpsData.n;
        doc["e"] = gpsData.e;
        doc["spd"] = gpsData.spd;
        doc["cog"] = gpsData.cog;
        doc["utcdate"] = gpsData.utcdate;
        Serial.println("✓ GPS data added");
    } else {
        Serial.println("✗ GPS data invalid");
    }

    String json;
    serializeJson(doc, json);
    Serial.println("[MQTT] " + json);
    mqttClient.publish(("esp32/reception/response/" + macAddressStr).c_str(), json.c_str());
}
