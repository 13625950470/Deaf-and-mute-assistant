# MQTT ESP32 实现文档

## 项目概述
本项目实现了基于ESP32的MQTT通信系统，支持通过MQTT协议控制RGB LED和舵机。系统分为两个主要接口：
1. 接收接口：订阅MQTT主题接收控制指令
2. 发送接口：可以扩展用于发布传感器数据

## 硬件配置
- 主控：ESP32-S3
- 网络：WiFi连接
- 外设：
  - WS2812 RGB LED（数据引脚2）
  - 舵机（信号引脚18）

## MQTT配置
```cpp
// MQTT 配置 (mqtt_client.h)
#define MQTT_SERVER "82.157.30.217"  // MQTT 服务器地址
#define MQTT_PORT   1883             // MQTT 端口
#define MQTT_CLIENT_ID "esp32_mqtt_client" // 客户端ID
#define MQTT_TOPIC_COMMAND "esp32/reception/data" // 接收主题
#define MQTT_TOPIC_PUBLISH  "esp32/send/data"     // 发送主题
```

## 通信协议
支持接收以下JSON格式的MQTT消息：

### 1. RGB控制
```json
{
  "rgb": "255,254,156"
}
```
- `rgb`字段包含三个用逗号分隔的数值，分别代表红、绿、蓝颜色值（0-255）

### 2. 舵机控制
```json
{
  "servo": true
}
```
- `servo`字段为布尔值，true表示打开舵机（转到90度），false表示关闭（转到0度）

## 代码结构

### 主要组件
1. **WiFi连接** (`wifiesp.h/cpp`)
   - 自动连接预配置的WiFi网络
   - 提供连接状态检测

2. **MQTT客户端** (`mqtt_client.h/cpp`)
   - 封装MQTT连接、订阅和发布功能
   - 自动重连机制
   - 消息回调处理

3. **RGB LED控制** (`rgb_led.h/cpp`)
   - 初始化WS2812 LED
   - 设置单个或全部LED颜色
   - 预定义颜色快捷函数

4. **舵机控制** (`servo.h/cpp`)
   - 初始化舵机
   - 设置舵机角度（0-180度）

### 主程序流程 (`main.cpp`)
1. 初始化串口通信
2. 初始化WiFi和MQTT
3. 初始化外设（RGB LED和舵机）
4. 在循环中保持WiFi和MQTT连接
5. 处理接收到的MQTT消息

## 使用说明

### 1. 连接设备
- 确保ESP32开发板连接到USB
- 确保已安装ESP32开发环境

### 2. 配置WiFi
- 修改`wifiesp.h`中的WIFI_SSID和WIFI_PASS为您的WiFi网络信息

### 3. 编译上传
- 使用PlatformIO编译并上传代码到ESP32

### 4. 测试MQTT控制
可以使用MQTT客户端（如MQTTX）发送以下类型的消息：

#### 控制RGB灯
```json
{
  "rgb": "255,0,0"
}
```
发送到主题：`esp32/reception/data`

#### 控制舵机
```json
{
  "servo": true
}
```
发送到主题：`esp32/reception/data`

## 扩展建议
1. 添加传感器数据发布功能
2. 实现OTA固件更新
3. 增加更多外设控制
4. 添加MQTT连接状态指示
5. 实现更复杂的动画效果

## 故障排除
1. **无法连接WiFi**：检查SSID和密码是否正确
2. **MQTT连接失败**：确认服务器地址和端口是否正确，检查网络连接
3. **RGB灯不亮**：检查LED引脚连接，确认电源充足
4. **舵机不转**：检查舵机引脚连接，确认舵机供电正常

## 依赖库
- ArduinoJson
- PubSubClient
- FastLED (用于RGB LED)
- ESP32Servo (用于舵机控制)

## 引脚分配
- RGB LED：GPIO 2
- 舵机：GPIO 18
- WiFi：使用内置ESP32 WiFi模块
