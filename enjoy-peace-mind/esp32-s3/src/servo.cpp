#include "servo.h"

Servo my_servo;
uint8_t current_servo_angle = 90;  // 建议初始设为中间位置（90°）

void servo_init() {
  Serial.println("[SERVO] 正在初始化...");

  // 分配定时器（必须在 attach 前）
  ESP32PWM::allocateTimer(0);

  // 先写入一个安全角度，再 attach（避免抖动）
  my_servo.setPeriodHertz(50);  // 50Hz
  my_servo.write(90);           // 先设为中间位置

  // attach 到引脚
  int channel = my_servo.attach(SERVO_PIN, SERVO_MIN, SERVO_MAX);
  if (channel < 0) {
    Serial.println("[SERVO] ERROR: attach 失败！通道无效");
    return;
  }

  // 再次明确写入初始角度
  servo_write(90);
  Serial.printf("[SERVO] 初始化成功，通道 %d，初始角度 90°\n", channel);
}

void servo_write(uint8_t angle) {
  if (angle > 180) angle = 180;
  if (angle < 0) angle = 0;
  my_servo.write(angle);
  current_servo_angle = angle;
  delay(10); // 给舵机一点响应时间（可选）
}

uint8_t servo_read() {
  return current_servo_angle;
}