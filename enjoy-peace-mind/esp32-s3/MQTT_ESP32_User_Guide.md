# ESP32 MQTT项目使用指南

## 项目概述
本项目是一个基于ESP32的MQTT客户端，用于连接到指定的MQTT服务器并实现RGB LED控制和消息响应功能。项目使用Arduino框架开发，支持通过MQTT协议远程控制RGB LED颜色。

## 硬件需求
- ESP32开发板（如ESP32-S3）
- RGB LED模块
- 连接线
- 电源适配器

## 软件需求
- Arduino IDE或PlatformIO
- ESP32开发板支持包
- PubSubClient库
- ArduinoJson库

## 配置说明
### WiFi配置
在`src/wifiesp.h`文件中配置WiFi网络信息：
```cpp
#define WIFI_SSID "your_wifi_ssid"
#define WIFI_PASSWORD "your_wifi_password"
```

### MQTT配置
在`src/main.cpp`文件中配置MQTT服务器信息：
```cpp
// MQTT 客户端
WiFiClient wifiClient;
PubSubClient mqttClient(wifiClient);

// MQTT 主题
#define MQTT_TOPIC_COMMAND "esp32/reception/data"
#define MQTT_TOPIC_PUBLISH "esp32/reception/response"

// 初始化 MQTT 客户端
mqttClient.setServer("82.157.30.217", 1883);  // 使用公共MQTT代理
mqttClient.setCallback(mqtt_callback);
```

## 使用步骤
### 1. 准备硬件
1. 将ESP32开发板连接到电脑
2. 连接RGB LED模块到ESP32的GPIO引脚
3. 确保所有连接正确无误

### 2. 安装软件
1. 安装Arduino IDE或PlatformIO
2. 添加ESP32开发板支持
3. 安装必要的库：
   - PubSubClient
   - ArduinoJson

### 3. 配置项目
1. 修改`src/wifiesp.h`文件中的WiFi配置
2. 修改`src/main.cpp`文件中的MQTT服务器配置
3. 根据需要修改其他配置参数

### 4. 编译和上传
1. 在Arduino IDE或PlatformIO中打开项目
2. 选择正确的开发板和端口
3. 编译代码
4. 上传代码到ESP32

### 5. 测试功能
1. 打开串口监视器查看输出信息
2. 使用MQTT客户端连接到服务器
3. 发送JSON格式的消息控制RGB LED：
```json
{
  "rgb": "255,0,0"
}
```
4. 发送测试消息验证响应：
```json
{
  "test": "true"
}
```

## 功能说明
### RGB LED控制
- 通过发送包含"rgb"字段的JSON消息控制LED颜色
- 格式：{"rgb": "R,G,B"}，其中R、G、B为0-255的数值
- 示例：{"rgb": "255,0,0"} 设置红色

### 消息响应
- 收到包含"test"字段的消息时，会返回包含状态、主题和时间戳的响应
- 响应格式：
```json
{
  "status": "received",
  "topic": "esp32/reception/data",
  "timestamp": 1234567890
}
```

## 常见问题和解决方案
### 1. 无法连接WiFi
- 检查WiFi名称和密码是否正确
- 确保WiFi信号强度足够
- 检查ESP32与路由器的距离

### 2. 无法连接MQTT服务器
- 检查服务器地址和端口是否正确
- 确保网络连接正常
- 检查防火墙设置

### 3. RGB LED不亮
- 检查硬件连接是否正确
- 检查GPIO引脚配置
- 检查代码中RGB LED初始化部分

### 4. 上传失败
- 检查端口是否被占用
- 尝试使用不同的USB端口
- 重启电脑和ESP32设备

## 技术细节
### MQTT通信流程
1. ESP32启动后连接到WiFi网络
2. 连接到MQTT服务器
3. 订阅指定主题
4. 接收消息并处理
5. 发布响应消息

### 代码结构
- `src/main.cpp`: 主程序文件，包含MQTT客户端逻辑
- `src/wifiesp.h`: WiFi配置和函数声明
- `src/wifiesp.cpp`: WiFi相关函数实现
- `src/rgb_led.h`: RGB LED控制函数声明
- `src/rgb_led.cpp`: RGB LED控制函数实现

## 注意事项
- 确保MQTT服务器地址和端口正确
- 注意用户名和密码的大小写敏感性
- 保持ESP32固件更新
- 避免长时间运行导致过热

## 联系方式
如有任何问题，请联系技术支持。
