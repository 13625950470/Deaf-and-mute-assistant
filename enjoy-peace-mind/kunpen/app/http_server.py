from flask import Flask, request, jsonify, send_from_directory
import threading
from .config import config
from .sms import sms_service

class HttpServer:
    def __init__(self):
        self.app = Flask(__name__, static_folder='../static')
        self.server = None
        self.setup_routes()
    
    def setup_routes(self):
        """设置路由"""
        
        @self.app.route('/')
        def index():
            return send_from_directory('../static', 'index.html')
        
        @self.app.route('/send-sms', methods=['GET'])
        def send_sms():
            """发送短信API"""
            try:
                phone = request.args.get('phone')
                code = request.args.get('code', '111111')
                
                success = sms_service.send_verification_code(phone_number=phone, code=code)
                
                if success:
                    return jsonify({
                        "status": "success",
                        "message": "短信已发送"
                    })
                else:
                    return jsonify({
                        "status": "error",
                        "message": "短信发送失败"
                    }), 500
            except Exception as e:
                return jsonify({
                    "status": "error",
                    "message": f"内部异常: {str(e)}"
                }), 500
        
        @self.app.route('/health')
        def health():
            """健康检查API"""
            return jsonify({
                "status": "ok",
                "service": "kunpen-smart-home"
            })
    
    def start(self):
        """启动HTTP服务"""
        try:
            print(f"📡 HTTP服务启动中，端口: {config.HTTP_PORT}")
            print(f"🌐 访问地址: http://localhost:{config.HTTP_PORT}")
            
            # 在后台线程中启动
            def run():
                self.app.run(
                    host='0.0.0.0',
                    port=config.HTTP_PORT,
                    debug=False,
                    use_reloader=False
                )
            
            self.server = threading.Thread(target=run, daemon=True)
            self.server.start()
            return True
        except Exception as e:
            print(f"❌ HTTP服务启动失败: {e}")
            return False
    
    def stop(self):
        """停止HTTP服务"""
        # Flask的开发服务器不支持优雅停止
        # 在生产环境中应该使用Gunicorn等服务器
        print("🔌 HTTP服务已停止")

# 全局HTTP服务实例
http_server = HttpServer()
