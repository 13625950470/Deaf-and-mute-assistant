# 整合为Python服务

## 目录结构
```
kunpen/
├── app/
│   ├── __init__.py
│   ├── config.py           # 配置文件
│   ├── mqtt.py             # MQTT客户端
│   ├── voice.py            # 语音识别和播报
│   ├── audio_event.py      # 音频事件检测
│   ├── gesture.py          # 手语识别
│   ├── sms.py              # 短信发送
│   └── http_server.py      # HTTP服务
├── static/
│   └── index.html          # 前端页面
├── main.py                 # 主入口
├── requirements.txt        # 依赖包
└── README.md               # 说明文档
```

## 功能整合

### 1. 配置管理
- 集中管理所有配置项（MQTT、阿里云API等）
- 支持环境变量覆盖

### 2. MQTT客户端
- 统一的MQTT连接管理
- 支持发布和订阅消息

### 3. 语音功能
- 按键触发语音识别
- 语音播报

### 4. 音频事件检测
- 实时音频事件监测
- 触发告警动作

### 5. 手语识别
- 摄像头手势识别
- 转换为文本

### 6. 短信服务
- 阿里云短信发送
- HTTP API接口

### 7. HTTP服务
- 提供Web界面
- 短信发送API

### 8. 前端页面
- 实时显示识别结果
- 响应式设计

## 实现步骤

1. 创建目录结构
2. 编写配置文件
3. 实现MQTT客户端
4. 实现语音功能
5. 实现音频事件检测
6. 实现手语识别
7. 实现短信服务
8. 实现HTTP服务
9. 编写主入口
10. 创建依赖文件
11. 编写说明文档

## 技术栈
- Python 3.8+
- paho-mqtt
- sounddevice
- numpy
- opencv-python
- mediapipe
- alibabacloud-nls-python-sdk
- flask

## 优势
- 统一的服务架构
- 模块化设计
- 便于维护和扩展
- 规范化的目录结构
- 完整的功能整合