import subprocess
import threading
import time

class GPIOMonitor:
    def __init__(self, group: int, pin: int, debounce_ms: int = 50):
        self.group = group
        self.pin = pin
        self.debounce_ms = debounce_ms / 1000.0
        self.last_state = None
        self.last_change_time = 0
        self.running = False
        self.thread = None
        self.on_press = lambda: None
        self.on_release = lambda: None
        
        if not self._set_direction_input():
            raise RuntimeError("无法设置 GPIO 方向，请检查权限或工具")
    
    def _run_command(self, cmd: str) -> str:
        """执行命令并返回输出"""
        try:
            result = subprocess.run(
                cmd, shell=True,
                stdout=subprocess.PIPE,
                stderr=subprocess.PIPE,
                text=True,
                timeout=1
            )
            return result.stdout
        except Exception as e:
            print(f"命令执行错误: {e}")
            return ""
    
    def _set_direction_input(self) -> bool:
        """设置GPIO为输入模式"""
        cmd = f"gpio_operate set_direction {self.group} {self.pin} 0"
        output = self._run_command(cmd)
        if "successed" in output or "successful" in output:
            print(f"✅ GPIO{self.group}_{self.pin} 已设置为输入模式")
            return True
        else:
            print(f"❌ 设置 GPIO 方向失败: {output}")
            return False
    
    def _read_value(self) -> int:
        """读取GPIO值"""
        cmd = f"gpio_operate get_value {self.group} {self.pin}"
        output = self._run_command(cmd)
        try:
            line = [l for l in output.split('\n') if 'value is' in l][0]
            value = int(line.split('value is')[-1].strip().strip('.'))
            return 0 if value == 0 else 1  # 0=低(按下), 1=高(释放)
        except:
            return -1
    
    def on_pressed(self, callback: callable):
        """注册按下回调"""
        self.on_press = callback
    
    def on_released(self, callback: callable):
        """注册释放回调"""
        self.on_release = callback
    
    def _monitor_loop(self):
        """监控循环"""
        print("🎮 按下物理按键开始说话，松开按键结束识别")
        while self.running:
            value = self._read_value()
            if value == -1:
                time.sleep(0.1)
                continue
            
            current_time = time.time()
            if value != self.last_state:
                if current_time - self.last_change_time >= self.debounce_ms:
                    if value == 0:  # 按键按下
                        self.on_press()
                    elif value == 1:  # 按键释放
                        self.on_release()
                    self.last_state = value
                self.last_change_time = current_time
            time.sleep(0.01)
    
    def start(self):
        """开始监控"""
        if self.running:
            return
        self.running = True
        self.thread = threading.Thread(target=self._monitor_loop, daemon=True)
        self.thread.start()
    
    def stop(self):
        """停止监控"""
        self.running = False
        if self.thread:
            self.thread.join()
