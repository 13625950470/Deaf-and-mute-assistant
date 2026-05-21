import subprocess
import threading
import time
import json
import sounddevice as sd
import numpy as np
from .config import config
from .mqtt import mqtt_client

class VoiceService:
    def __init__(self):
        self.recording = False
        self.audio_stream = None
        self.gpio_monitor = None
        self.init_gpio_monitor()
        print("✅ 语音服务初始化成功（模拟模式）")
    
    def init_gpio_monitor(self):
        """初始化GPIO监控"""
        try:
            from .gpio import GPIOMonitor
            self.gpio_monitor = GPIOMonitor(
                group=config.GPIO_GROUP,
                pin=config.GPIO_PIN,
                debounce_ms=config.GPIO_DEBOUNCE_MS
            )
            
            # 绑定按键事件
            self.gpio_monitor.on_pressed(self.start_recording)
            self.gpio_monitor.on_released(self.stop_recording)
            
            self.gpio_monitor.start()
            print("✅ GPIO监控初始化成功")
        except Exception as e:
            print(f"⚠️ GPIO监控初始化失败: {e}")
            print("ℹ️ 将在无GPIO模式下运行")
            self.gpio_monitor = None
    
    def start_recording(self):
        """开始录音（模拟）"""
        if self.recording:
            return
        
        print("🎙️ 开始录音... 请说话")
        self.recording = True
        
        try:
            def audio_callback(indata, frames, time_info, status):
                if status:
                    print(f"音频错误: {status}")
            
            self.audio_stream = sd.InputStream(
                samplerate=16000,
                channels=1,
                dtype='float32',
                blocksize=640,
                callback=audio_callback
            )
            self.audio_stream.start()
        except Exception as e:
            print(f"❌ 开始录音失败: {e}")
            self.recording = False
    
    def stop_recording(self):
        """停止录音（模拟）"""
        if not self.recording:
            return
        
        print("⏹️ 停止录音，正在识别...")
        self.recording = False
        
        try:
            if self.audio_stream:
                self.audio_stream.stop()
                self.audio_stream.close()
                self.audio_stream = None
            
            # 模拟识别结果
            mock_results = [
                "你好，我是居无忧智能助理",
                "今天天气怎么样",
                "打开灯光",
                "关闭空调",
                "帮我打电话"
            ]
            import random
            result = random.choice(mock_results)
            
            print(f"你说：{result}")
            
            # 本地语音回放（模拟）
            self.speak(result)
            
            # 发布到MQTT
            payload = {
                "text": result,
                "device": "voice_button_pi",
                "timestamp": int(time.time())
            }
            mqtt_client.publish(config.MQTT_TOPIC_SCREEN, payload)
            
        except Exception as e:
            print(f"❌ 停止录音失败: {e}")
    
    def speak(self, text):
        """语音播报（模拟）"""
        try:
            print(f"🔊 正在播报: {text}")
            # 模拟语音播报
            time.sleep(1)
        except Exception as e:
            print(f"❌ 语音播报失败: {e}")
    
    def stop(self):
        """停止服务"""
        if self.recording:
            self.stop_recording()
        
        if self.gpio_monitor:
            self.gpio_monitor.stop()

# 全局语音服务实例
voice_service = VoiceService()
