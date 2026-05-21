#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import time
import signal
import sys
from app.mqtt import mqtt_client
from app.voice import voice_service
from app.audio_event import audio_event_detector
from app.gesture import sign_language_recognizer
from app.http_server import http_server

class SmartHomeService:
    def __init__(self):
        self.services = []
        self.running = False
    
    def start(self):
        """启动所有服务"""
        print("🚀 启动居无忧智能生活助理...")
        print("=" * 60)
        
        self.running = True
        
        # 注册信号处理
        signal.signal(signal.SIGINT, self.stop)
        signal.signal(signal.SIGTERM, self.stop)
        
        # 1. 启动MQTT客户端
        print("\n📡 启动MQTT客户端...")
        if mqtt_client.connect():
            self.services.append('mqtt')
        else:
            print("⚠️ MQTT客户端启动失败，将在无MQTT模式下运行")
        
        # 2. 启动HTTP服务
        print("\n🌐 启动HTTP服务...")
        if http_server.start():
            self.services.append('http')
        else:
            print("⚠️ HTTP服务启动失败")
        
        # 3. 启动语音服务
        print("\n🎙️ 启动语音服务...")
        self.services.append('voice')
        
        # 4. 启动音频事件检测
        print("\n🔊 启动音频事件检测...")
        audio_event_detector.start()
        self.services.append('audio_event')
        
        # 5. 启动手语识别
        print("\n🖐️ 启动手语识别...")
        sign_language_recognizer.start()
        self.services.append('gesture')
        
        print("\n" + "=" * 60)
        print("🎉 居无忧智能生活助理启动完成！")
        print(f"📋 已启动服务: {', '.join(self.services)}")
        print("💡 提示: 按 Ctrl+C 停止服务")
        print("=" * 60)
        
        # 保持运行
        while self.running:
            time.sleep(1)
    
    def stop(self, signum=None, frame=None):
        """停止所有服务"""
        if not self.running:
            return
        
        print("\n" + "=" * 60)
        print("🛑 正在停止居无忧智能生活助理...")
        
        self.running = False
        
        # 停止手语识别
        if 'gesture' in self.services:
            print("\n⏹️ 停止手语识别...")
            sign_language_recognizer.stop()
        
        # 停止音频事件检测
        if 'audio_event' in self.services:
            print("\n⏹️ 停止音频事件检测...")
            audio_event_detector.stop()
        
        # 停止HTTP服务
        if 'http' in self.services:
            print("\n⏹️ 停止HTTP服务...")
            http_server.stop()
        
        # 停止MQTT客户端
        if 'mqtt' in self.services:
            print("\n⏹️ 停止MQTT客户端...")
            mqtt_client.disconnect()
        
        print("\n" + "=" * 60)
        print("👋 居无忧智能生活助理已停止")
        print("=" * 60)
        
        sys.exit(0)

if __name__ == "__main__":
    service = SmartHomeService()
    service.start()
