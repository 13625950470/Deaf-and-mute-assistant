import time
import threading
import numpy as np
import sounddevice as sd
import random
from .config import config
from .mqtt import mqtt_client
from .sms import sms_service

class AudioEventDetector:
    def __init__(self):
        self.running = False
        self.thread = None
        self.audio_stream = None
        self.last_event_times = {}
        self.event_cn = {
            'Singing': '唱歌',
            'Laughter': '笑声',
            'Knock': '敲门声',
            'Keyboard': '键盘声',
            'Cry': '哭泣声',
            'Explosion': '爆炸声',
            'Water': '水声',
            'SirenAlarm': '警笛声'
        }
        print("✅ 音频事件检测初始化成功（模拟模式）")
    
    def start(self):
        """开始音频事件检测"""
        if self.running:
            return
        
        print("🔊 开始音频事件检测...")
        self.running = True
        
        # 在后台线程中运行
        self.thread = threading.Thread(target=self._detect_loop, daemon=True)
        self.thread.start()
    
    def _detect_loop(self):
        """检测循环（模拟）"""
        try:
            # 音频回调
            def audio_callback(indata, frames, time_info, status):
                if status:
                    print(f"音频错误: {status}")
            
            # 启动音频流
            self.audio_stream = sd.InputStream(
                samplerate=config.AUDIO_SAMPLE_RATE,
                channels=1,
                dtype='float32',
                blocksize=config.AUDIO_SAMPLE_RATE * 2 // 1000 * config.AUDIO_CHUNK_DURATION,
                callback=audio_callback
            )
            self.audio_stream.start()
            
            print("✅ 音频事件检测已启动")
            print("📢 正在监听：敲门、笑声、哭声、警笛等事件...")
            print("ℹ️ 注意：当前为模拟模式，会随机生成事件")
            
            # 模拟事件检测
            event_types = list(self.event_cn.keys())
            while self.running:
                # 随机生成事件
                if random.random() < 0.1:  # 10%概率生成事件
                    event_type = random.choice(event_types)
                    confidence = random.uniform(0.8, 1.0)
                    start_time = time.time() * 1000
                    self.simulate_event(event_type, confidence, start_time)
                time.sleep(1)
                
        except Exception as e:
            print(f"❌ 音频事件检测失败: {e}")
        finally:
            self.stop()
    
    def simulate_event(self, event_type, confidence, start_time):
        """模拟事件检测"""
        if event_type not in self.event_cn:
            return
        
        now = time.time()
        # 防抖
        last_time = self.last_event_times.get(event_type, 0)
        if now - last_time < config.DEBOUNCE_INTERVAL_MS / 1000:
            print(f"防抖过滤: {self.event_cn[event_type]}")
            return
        
        self.last_event_times[event_type] = now
        cn_type = self.event_cn[event_type]
        
        print(f"[{int(start_time)}ms] {cn_type} (置信度: {confidence * 100:.0f}%)")
        
        # 发送MQTT消息
        msg = f"检测到 {cn_type}"
        mqtt_client.publish(config.MQTT_TOPIC_VOCALITY, {"text": msg})
        mqtt_client.publish(config.MQTT_TOPIC_WARNING, {"text": msg})
        
        # 触发告警动作
        self.trigger_alarm_actions()
    
    def trigger_alarm_actions(self):
        """触发告警动作"""
        print("🔔 触发告警动作...")
        
        # 发送控制命令
        mqtt_client.publish(config.MQTT_TOPIC_CONTROL, {"cmd": "buzzer", "val": "ON"})
        mqtt_client.publish(config.MQTT_TOPIC_CONTROL, {"cmd": "vibration", "val": "ON"})
        mqtt_client.publish(config.MQTT_TOPIC_CONTROL, {"cmd": "light", "val": "red"})
        
        # 发送短信
        sms_service.send_verification_code()
        
        # 5秒后关闭
        def turn_off():
            mqtt_client.publish(config.MQTT_TOPIC_CONTROL, {"cmd": "buzzer", "val": "OFF"})
            mqtt_client.publish(config.MQTT_TOPIC_CONTROL, {"cmd": "vibration", "val": "OFF"})
            mqtt_client.publish(config.MQTT_TOPIC_CONTROL, {"cmd": "light", "val": "OFF"})
            print("🔕 告警已关闭")
        
        threading.Timer(config.ALARM_DURATION_SECONDS, turn_off).start()
    
    def stop(self):
        """停止音频事件检测"""
        if not self.running:
            return
        
        print("⏹️ 停止音频事件检测...")
        self.running = False
        
        # 清理资源
        if self.audio_stream:
            try:
                self.audio_stream.stop()
                self.audio_stream.close()
            except Exception as e:
                print(f"❌ 关闭音频流失败: {e}")
        
        if self.thread:
            self.thread.join(timeout=5)
        
        print("✅ 音频事件检测已停止")

# 全局音频事件检测器实例
audio_event_detector = AudioEventDetector()
