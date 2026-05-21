// #include <Arduino.h>

// HardwareSerial gpsSerial(1);
// HardwareSerial synSerial(2);

// // ============ 引脚定义 ============
// #define GPS_RX_PIN      16
// #define GPS_TX_PIN      17
// #define SYN6288_TX_PIN  5
// #define SYN6288_RX_PIN  4

// void setup() {
//     Serial.begin(115200);
//     delay(1000);
//     Serial.println("\n=== ESP32 Serial Test ===");
//     Serial.println("Testing serial peripherals...");
    
//     // 测试GPS串口
//     Serial.println("\n1. Testing GPS serial...");
//     gpsSerial.begin(9600, SERIAL_8N1, GPS_RX_PIN, GPS_TX_PIN);
//     Serial.println("   GPS serial initialized");
    
//     // 测试SYN6288串口
//     Serial.println("\n2. Testing SYN6288 serial...");
//     synSerial.begin(9600, SERIAL_8N1, SYN6288_RX_PIN, SYN6288_TX_PIN);
//     Serial.println("   SYN6288 serial initialized");
    
//     Serial.println("\nAll serial ports initialized successfully!");
    
//     // 测试串口通信
//     Serial.println("\nTesting serial communication...");
//     for (int i = 0; i < 5; i++) {
//         Serial.println("System running... " + String(i));
//         delay(1000);
//         yield();
//     }
// }

// void loop() {
//     static unsigned long lastMsg = 0;
//     if (millis() - lastMsg > 1000) {
//         lastMsg = millis();
//         Serial.println("Loop running...");
//         yield();
//     }
// }