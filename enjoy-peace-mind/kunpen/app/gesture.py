import cv2
import time
import threading
import numpy as np
from collections import deque
from PIL import Image, ImageDraw, ImageFont
from aip import AipBodyAnalysis
import mediapipe as mp
from .config import config
from .mqtt import mqtt_client

class SignLanguageRecognizer:
    def __init__(self):
        self.running = False
        self.thread = None
        self.cap = None
        self.gesture_client = None
        self.mp_hands = None
        self.sentence = deque(maxlen=10)
        self.last_gesture = None
        self.last_gesture_time = 0
        self.last_active_time = time.time()
        self.debounce_ms = 800
        self.sentence_timeout = 2.0
        self.sign_language_vocab = {
            'ILY': '我爱你',
            'Prayer': '谢谢',
            'Thumb_up': '好',
            'Eight': '你们',
            'Fist': '今天',
            'Heart_single': '喜欢',
            'Three': '三',
            'Honour': '再见',
            'Seven': '星期'
        }
        self.init_clients()
    
    def init_clients(self):
        """初始化客户端"""
        try:
            # 初始化百度AI手势识别
            self.gesture_client = AipBodyAnalysis(
                config.BAIDU_APP_ID,
                config.BAIDU_API_KEY,
                config.BAIDU_SECRET_KEY
            )
            print("✅ 百度AI手势识别客户端初始化成功")
            
            # 初始化MediaPipe手部检测
            self.mp_hands = mp.solutions.hands.Hands(
                static_image_mode=False,
                max_num_hands=1,
                min_detection_confidence=0.5
            )
            print("✅ MediaPipe手部检测初始化成功")
        except Exception as e:
            print(f"❌ 客户端初始化失败: {e}")
    
    def start(self):
        """开始手语识别"""
        if self.running:
            return
        
        print("🖐️ 开始手语识别...")
        self.running = True
        
        # 在后台线程中运行
        self.thread = threading.Thread(target=self._recognize_loop, daemon=True)
        self.thread.start()
    
    def _recognize_loop(self):
        """识别循环"""
        try:
            # 打开摄像头
            self.cap = cv2.VideoCapture(0)
            if not self.cap.isOpened():
                print("❌ 无法打开摄像头")
                return
            
            self.cap.set(cv2.CAP_PROP_FRAME_WIDTH, 640)
            self.cap.set(cv2.CAP_PROP_FRAME_HEIGHT, 480)
            
            print("✅ 摄像头已打开")
            print("ℹ️ 请在摄像头前做出手势...")
            
            while self.running:
                ret, frame = self.cap.read()
                if not ret:
                    continue
                
                # 翻转帧
                frame = cv2.flip(frame, 1)
                
                # 识别手势
                self.recognize_frame(frame)
                
                # 显示当前句子
                h, w = frame.shape[:2]
                cv2.rectangle(frame, (0, h - 60), (w, h), (0, 0, 0), -1)
                sentence_text = self.get_sentence()
                frame = self.cv2_add_chinese_text(frame, sentence_text, (10, h - 45), size=28)
                
                # 显示窗口
                cv2.imshow('Sign Language Recognizer [Press Q to Exit]', frame)
                
                # 检查退出
                if cv2.waitKey(1) == ord('q'):
                    break
                
                # 检查句子是否完成
                if self.is_sentence_complete():
                    final_sentence = self.get_sentence()
                    if final_sentence.strip():
                        print(f"\n🎉 完整句子识别: {final_sentence}")
                        mqtt_client.publish(config.MQTT_TOPIC_VOCALITY, {"text": final_sentence})
                    self.clear_sentence()
                    
        except Exception as e:
            print(f"❌ 手语识别失败: {e}")
        finally:
            self.stop()
    
    def recognize_frame(self, frame):
        """识别单帧手势"""
        if not self.gesture_client:
            return
        
        try:
            # 编码图像
            _, img_encoded = cv2.imencode('.jpg', frame)
            image_data = img_encoded.tobytes()
            
            # 调用百度AI手势识别
            result = self.gesture_client.gesture(image_data)
            
            if 'result' not in result or not result['result']:
                return
            
            gesture_name = result['result'][0]['classname']
            if gesture_name not in self.sign_language_vocab:
                return
            
            word = self.sign_language_vocab[gesture_name]
            
            # 处理"你们"手势，根据手部方向调整
            if word == '你们':
                direction = self.get_palm_direction(frame)
                if direction == 'left':
                    word = '给我们'
                elif direction == 'right':
                    word = '给你们'
            
            # 防抖
            current_ms = int(time.time() * 1000)
            if (word != self.last_gesture and
                    (current_ms - self.last_gesture_time) > self.debounce_ms):
                self.sentence.append(word)
                print(f"🖐️ 手势识别: {word} → 当前句子: {''.join(self.sentence)}")
                
                self.last_gesture = word
                self.last_gesture_time = current_ms
                self.last_active_time = time.time()
                
        except Exception as e:
            print(f"⚠️ 手势识别错误: {e}")
    
    def get_palm_direction(self, frame):
        """获取手掌方向"""
        if not self.mp_hands:
            return None
        
        try:
            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            results = self.mp_hands.process(rgb)
            
            if results.multi_hand_landmarks:
                lm = results.multi_hand_landmarks[0].landmark
                dx = lm[12].x - lm[0].x
                if dx > 0.05:
                    return "right"
                elif dx < -0.05:
                    return "left"
            return None
        except Exception as e:
            print(f"⚠️ 手部方向检测错误: {e}")
            return None
    
    def cv2_add_chinese_text(self, img, text, pos, color=(0, 255, 0), size=28):
        """在图像上添加中文字符"""
        try:
            img_pil = Image.fromarray(cv2.cvtColor(img, cv2.COLOR_BGR2RGB))
            draw = ImageDraw.Draw(img_pil)
            
            try:
                font = ImageFont.truetype(config.FONT_PATH, size, encoding="utf-8")
            except Exception:
                font = ImageFont.load_default()
            
            draw.text(pos, text, fill=color, font=font)
            return cv2.cvtColor(np.asarray(img_pil), cv2.COLOR_RGB2BGR)
        except Exception as e:
            print(f"⚠️ 添加文字错误: {e}")
            return img
    
    def get_sentence(self):
        """获取当前句子"""
        return ''.join(list(self.sentence))
    
    def is_sentence_complete(self):
        """检查句子是否完成"""
        if len(self.sentence) == 0:
            return False
        return (time.time() - self.last_active_time) > self.sentence_timeout
    
    def clear_sentence(self):
        """清空句子"""
        self.sentence.clear()
        self.last_gesture = None
    
    def stop(self):
        """停止手语识别"""
        if not self.running:
            return
        
        print("⏹️ 停止手语识别...")
        self.running = False
        
        # 清理资源
        if self.cap:
            self.cap.release()
        
        cv2.destroyAllWindows()
        
        if self.thread:
            self.thread.join(timeout=5)
        
        print("✅ 手语识别已停止")



# 全局手语识别器实例
sign_language_recognizer = SignLanguageRecognizer()
