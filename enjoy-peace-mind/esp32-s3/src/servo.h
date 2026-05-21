#pragma once
#include <Arduino.h>
#include <ESP32Servo.h>

#define SERVO_PIN   18
#define SERVO_MIN   500   // 0° 对应脉宽
#define SERVO_MAX   2500  // 180° 对应脉宽

extern Servo my_servo;
extern uint8_t current_servo_angle;

void servo_init();
void servo_write(uint8_t angle);
uint8_t servo_read();