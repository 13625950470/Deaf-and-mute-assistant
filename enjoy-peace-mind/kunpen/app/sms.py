import json
import time
from .config import config

class SmsService:
    def __init__(self):
        print("✅ 短信服务初始化成功（模拟模式）")
    
    def send_verification_code(self, phone_number=None, code='111111'):
        """发送验证码短信（模拟）"""
        try:
            phone = phone_number or config.SMS_PHONE_NUMBER
            print(f"✅ [模拟] 短信验证码 {code} 已发送到 {phone}！")
            print(f"📱 签名: {config.SMS_SIGN_NAME}")
            print(f"📄 模板: {config.SMS_TEMPLATE_CODE}")
            return True
        except Exception as e:
            print(f"❌ 发送短信异常: {e}")
            return False

# 全局短信服务实例
sms_service = SmsService()
