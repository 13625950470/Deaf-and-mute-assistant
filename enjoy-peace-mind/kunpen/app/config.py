# 配置文件
import os
from dotenv import load_dotenv

# 加载 .env 文件
load_dotenv()

class Config:
    # MQTT配置
    MQTT_BROKER = os.getenv('MQTT_BROKER', 'localhost')
    MQTT_PORT = int(os.getenv('MQTT_PORT', 1883))
    MQTT_USER = os.getenv('MQTT_USER', '')
    MQTT_PASS = os.getenv('MQTT_PASS', '')
    MQTT_TOPIC_VOCALITY = os.getenv('MQTT_TOPIC_VOCALITY', 'device/vocality')
    MQTT_TOPIC_SCREEN = os.getenv('MQTT_TOPIC_SCREEN', 'device/screen')
    MQTT_TOPIC_CONTROL = os.getenv('MQTT_TOPIC_CONTROL', 'device/control')
    MQTT_TOPIC_WARNING = os.getenv('MQTT_TOPIC_WARNING', 'warning')
    
    # 阿里云语音服务
    NLS_URL = os.getenv('NLS_URL', 'wss://nls-gateway-cn-shanghai.aliyuncs.com/ws/v1')
    NLS_TOKEN = os.getenv('NLS_TOKEN', '')
    NLS_APPKEY = os.getenv('NLS_APPKEY', '')
    
    # 阿里云短信服务
    ALIBABA_CLOUD_ACCESS_KEY_ID = os.getenv('ALIBABA_CLOUD_ACCESS_KEY_ID', '')
    ALIBABA_CLOUD_ACCESS_KEY_SECRET = os.getenv('ALIBABA_CLOUD_ACCESS_KEY_SECRET', '')
    SMS_SIGN_NAME = os.getenv('SMS_SIGN_NAME', '')
    SMS_TEMPLATE_CODE = os.getenv('SMS_TEMPLATE_CODE', '')
    SMS_PHONE_NUMBER = os.getenv('SMS_PHONE_NUMBER', '')
    
    # 百度AI手势识别
    BAIDU_APP_ID = os.getenv('BAIDU_APP_ID', '')
    BAIDU_API_KEY = os.getenv('BAIDU_API_KEY', '')
    BAIDU_SECRET_KEY = os.getenv('BAIDU_SECRET_KEY', '')
    
    # 音频配置
    AUDIO_SAMPLE_RATE = 16000
    AUDIO_CHUNK_DURATION = 200
    
    # 告警配置
    DEBOUNCE_INTERVAL_MS = 5000
    ALARM_DURATION_SECONDS = 5
    
    # HTTP服务
    HTTP_PORT = int(os.getenv('HTTP_PORT', 5000))
    
    # GPIO配置
    GPIO_GROUP = 7
    GPIO_PIN = 5
    GPIO_DEBOUNCE_MS = 50
    
    # 字体配置
    FONT_PATH = os.getenv('FONT_PATH', '/root/pytest/gesture/font/NotoSansCJK-Regular.otf')

config = Config()
