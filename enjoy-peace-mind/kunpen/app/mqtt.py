import paho.mqtt.client as mqtt
import json
import time
from .config import config

class MqttClient:
    def __init__(self):
        self.client = None
        self.connected = False
        self.callbacks = {}
    
    def connect(self):
        """连接到MQTT服务器"""
        try:
            self.client = mqtt.Client(protocol=mqtt.MQTTv311)
            self.client.username_pw_set(config.MQTT_USER, config.MQTT_PASS)
            
            def on_connect(client, userdata, flags, rc):
                if rc == 0:
                    print("✅ MQTT 连接成功")
                    self.connected = True
                    # 订阅主题
                    self.client.subscribe(config.MQTT_TOPIC_VOCALITY)
                    self.client.subscribe(config.MQTT_TOPIC_SCREEN)
                    self.client.subscribe(config.MQTT_TOPIC_CONTROL)
                else:
                    print(f"❌ MQTT 连接失败，返回码 {rc}")
                    self.connected = False
            
            def on_message(client, userdata, msg):
                """处理收到的消息"""
                try:
                    payload_str = msg.payload.decode('utf-8')
                    print(f"📩 收到消息 [{msg.topic}]: {payload_str}")
                    
                    # 调用注册的回调
                    if msg.topic in self.callbacks:
                        for callback in self.callbacks[msg.topic]:
                            try:
                                callback(msg.topic, payload_str)
                            except Exception as e:
                                print(f"❌ 回调执行失败: {e}")
                except Exception as e:
                    print(f"❌ 处理MQTT消息失败: {e}")
            
            self.client.on_connect = on_connect
            self.client.on_message = on_message
            
            self.client.connect(config.MQTT_BROKER, config.MQTT_PORT, 60)
            self.client.loop_start()
            
            # 等待连接
            for _ in range(5):
                if self.connected:
                    break
                time.sleep(1)
            
            if not self.connected:
                print("⚠️ MQTT连接超时")
                return False
            
            return True
        except Exception as e:
            print(f"❌ MQTT连接异常: {e}")
            return False
    
    def disconnect(self):
        """断开MQTT连接"""
        if self.client:
            try:
                self.client.loop_stop()
                self.client.disconnect()
                print("🔌 MQTT已断开")
                self.connected = False
            except Exception as e:
                print(f"❌ MQTT断开异常: {e}")
    
    def publish(self, topic, payload):
        """发布消息"""
        if not self.connected or not self.client:
            print("⚠️ MQTT未连接，无法发布消息")
            return False
        
        try:
            if isinstance(payload, dict):
                payload_str = json.dumps(payload, ensure_ascii=False)
            else:
                payload_str = str(payload)
            
            result = self.client.publish(topic, payload_str, qos=1)
            status = result[0]
            if status == 0:
                print(f"📤 已发布到MQTT: {topic} -> {payload_str}")
                return True
            else:
                print(f"❌ MQTT发布失败: {status}")
                return False
        except Exception as e:
            print(f"❌ MQTT发布异常: {e}")
            return False
    
    def subscribe(self, topic, callback):
        """订阅主题并注册回调"""
        if topic not in self.callbacks:
            self.callbacks[topic] = []
        self.callbacks[topic].append(callback)
        
        if self.connected and self.client:
            try:
                self.client.subscribe(topic)
                print(f"👂 已订阅主题: {topic}")
            except Exception as e:
                print(f"❌ 订阅主题失败: {e}")

# 全局MQTT客户端实例
mqtt_client = MqttClient()
