<template>
  <view class="device-control">

    
    <!-- 交通灯控制 -->
    <view class="device-section" v-if="deviceType === 'trafficLight'">
      <view class="section-title">交通灯控制</view>
      
      <view class="traffic-light-container">
        <view 
          class="traffic-light-item red" 
          :class="{ active: trafficLightStatus.color === 'red' }"
          @click="changeTrafficLight('red')"
        >
          <view class="light-circle"></view>
          <text class="light-label">红灯</text>
        </view>
        
        <view 
          class="traffic-light-item yellow" 
          :class="{ active: trafficLightStatus.color === 'yellow' }"
          @click="changeTrafficLight('yellow')"
        >
          <view class="light-circle"></view>
          <text class="light-label">黄灯</text>
        </view>
        
        <view 
          class="traffic-light-item green" 
          :class="{ active: trafficLightStatus.color === 'green' }"
          @click="changeTrafficLight('green')"
        >
          <view class="light-circle"></view>
          <text class="light-label">绿灯</text>
        </view>
      </view>
      
      <view class="control-panel">
        <view class="control-item">
          <text class="control-label">自动模式</text>
          <switch 
            :checked="trafficLightStatus.autoMode" 
            @change="toggleAutoMode"
          />
        </view>
      </view>
    </view>
    
    <!-- RGB灯控制 -->
    <view class="device-section" v-if="deviceType === 'rgbLight'">
      <view class="section-title">RGB灯控制</view>
      
      <view class="rgb-light-container">
        <view class="light-preview" :style="{ backgroundColor: currentColor }">
          <text class="preview-text" v-if="!rgbLightStatus.power">已关闭</text>
          <text class="preview-text" v-else>{{ currentColorText }}</text>
        </view>
        
        <view class="power-control">
          <switch 
            :checked="rgbLightStatus.power" 
            @change="toggleRgbPower"
          />
          <text class="power-label">
            {{ rgbLightStatus.power ? '关闭' : '开启' }}
          </text>
        </view>
      </view>
      
      <view class="control-panel">
        <view class="color-picker">
          <text class="control-label">颜色选择</text>
          <view class="color-options">
            <view 
              v-for="color in presetColors" 
              :key="color.value"
              class="color-option"
              :class="{ active: currentColor === color.value }"
              :style="{ backgroundColor: color.value }"
              @click="selectColor(color.value)"
            >
              <text v-if="currentColor === color.value" class="selected-mark">✓</text>
            </view>
          </view>
        </view>
        
        <view class="control-item">
          <text class="control-label">亮度</text>
          <view class="input-container">
            <input 
              type="number" 
              :value="rgbLightStatus.brightness" 
              min="1" 
              max="100" 
              class="brightness-input"
              @input="updateBrightness"
              @blur="validateBrightness"
            />
            <text class="input-unit">%</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 舵机控制 -->
    <view class="device-section" v-if="deviceType === 'steering'">
      <view class="section-title">舵机控制</view>
      
      <view class="steering-container">
        <view class="angle-display">
          <text class="angle-value">{{ steeringStatus.angle }}°</text>
          <text class="angle-label">当前角度</text>
        </view>
        
        <view class="control-buttons">
          <button 
            class="angle-btn minus" 
            @click="decreaseAngle"
            :disabled="steeringStatus.angle <= 0"
          >
            -10°
          </button>
          <button 
            class="angle-btn reset" 
            @click="resetAngle"
          >
            重置
          </button>
          <button 
            class="angle-btn plus" 
            @click="increaseAngle"
            :disabled="steeringStatus.angle >= 180"
          >
            +10°
          </button>
        </view>
      </view>
      
      <view class="control-panel">
        <view class="control-item">
          <text class="control-label">角度调整</text>
          <slider 
            :value="steeringStatus.angle" 
            min="0" 
            max="180" 
            @change="updateAngle"
            show-value
          />
        </view>
        
        <view class="control-item">
          <text class="control-label">预设角度</text>
          <view class="preset-buttons">
            <button 
              v-for="preset in presetAngles" 
              :key="preset.value"
              class="preset-btn"
              @click="setPresetAngle(preset.value)"
            >
              {{ preset.label }}
            </button>
          </view>
        </view>
      </view>
    </view>
    

  </view>
</template>

<script>
import { 
  controlTrafficLight, 
  setRgbColor, 
  setSteeringAngle,
  turnOffAllTrafficLights
} from '@/api/mqtt.js'

export default {
  props: {
    deviceType: {
      type: String,
      required: true,
      validator: (value) => ['trafficLight', 'rgbLight', 'steering'].includes(value)
    }
  },
  computed: {
    currentColor() {
      const rgb = this.rgbLightStatus.color
      return `rgb(${rgb.r}, ${rgb.g}, ${rgb.b})`
    },
    currentColorText() {
      const rgb = this.rgbLightStatus.color
      return `RGB(${rgb.r}, ${rgb.g}, ${rgb.b})`
    }
  },
  data() {
    return {
      // 本地设备状态管理
      trafficLightStatus: {
        color: 'red',
        autoMode: false,
        durations: { red: 30, yellow: 5, green: 40 }
      },
      rgbLightStatus: {
        power: false,
        color: { r: 255, g: 0, b: 0 },
        brightness: 50
      },
      steeringStatus: {
        angle: 90
      },
      // 预设选项
      presetColors: [
        { label: '红色', value: 'rgb(255, 0, 0)' },
        { label: '绿色', value: 'rgb(0, 255, 0)' },
        { label: '蓝色', value: 'rgb(0, 0, 255)' },
        { label: '黄色', value: 'rgb(255, 255, 0)' },
        { label: '紫色', value: 'rgb(128, 0, 128)' },
        { label: '青色', value: 'rgb(0, 255, 255)' },
        { label: '橙色', value: 'rgb(255, 165, 0)' },
        { label: '白色', value: 'rgb(255, 255, 255)' }
      ],
      presetAngles: [
        { label: '0°', value: 0 },
        { label: '90°', value: 90 },
        { label: '180°', value: 180 }
      ]
    }
  },
  methods: {
    async executeCommand(fn, ...args) {
      try {
        await fn(...args)
        uni.showToast({
          title: '命令发送成功',
          icon: 'success'
        })
        return true
      } catch (error) {
        uni.showToast({
          title: '命令发送失败',
          icon: 'none'
        })
        console.error('Command execution error:', error)
        return false
      }
    },
    // 交通灯控制方法
    async changeTrafficLight(color) {
      let redOn = false, yellowOn = false, greenOn = false
      
      if (color === 'red') redOn = true
      else if (color === 'yellow') yellowOn = true
      else if (color === 'green') greenOn = true
      
      const success = await this.executeCommand(controlTrafficLight, redOn, yellowOn, greenOn)
      if (success) {
        this.trafficLightStatus.color = color
      }
    },
    async toggleAutoMode(e) {
      const autoMode = e.detail.value
      // 在实际实现中这里应该有对应的API调用
      this.trafficLightStatus.autoMode = autoMode
      uni.showToast({
        title: autoMode ? '已开启自动模式' : '已关闭自动模式',
        icon: 'success'
      })
    },
    // RGB灯控制方法
    async toggleRgbPower(e) {
      const power = e.detail.value
      this.rgbLightStatus.power = power
      if (power) {
        // 开启时发送当前颜色
        await this.selectColor(this.currentColor)
      } else {
        // 关闭时发送全黑颜色
        await this.executeCommand(setRgbColor, 0, 0, 0)
      }
    },
    async selectColor(color) {
      // 解析rgb字符串为对象
      const rgbMatch = color.match(/rgb\((\d+),\s*(\d+),\s*(\d+)\)/)
      if (rgbMatch) {
        let r = parseInt(rgbMatch[1])
        let g = parseInt(rgbMatch[2])
        let b = parseInt(rgbMatch[3])
        
        // 应用亮度
        const brightnessFactor = this.rgbLightStatus.brightness / 100
        r = Math.floor(r * brightnessFactor)
        g = Math.floor(g * brightnessFactor)
        b = Math.floor(b * brightnessFactor)
        
        const success = await this.executeCommand(setRgbColor, r, g, b)
        if (success) {
          this.rgbLightStatus.color = { r: parseInt(rgbMatch[1]), g: parseInt(rgbMatch[2]), b: parseInt(rgbMatch[3]) }
        }
      }
    },
    async updateBrightness(e) {
      let brightness = parseInt(e.detail.value)
      // 确保亮度值是有效的数字
      if (!isNaN(brightness)) {
        // 限制亮度值在1-100之间
        brightness = Math.max(1, Math.min(100, brightness))
        this.rgbLightStatus.brightness = brightness
        
        // 如果灯是开启状态，应用新亮度
        if (this.rgbLightStatus.power) {
          await this.selectColor(this.currentColor)
        }
      }
    },
    validateBrightness() {
      // 确保亮度值在1-100之间
      if (this.rgbLightStatus.brightness < 1) {
        this.rgbLightStatus.brightness = 1
      } else if (this.rgbLightStatus.brightness > 100) {
        this.rgbLightStatus.brightness = 100
      }
    },
    // 舵机控制方法
    async updateAngle(e) {
      const angle = e.detail.value
      const success = await this.executeCommand(setSteeringAngle, angle)
      if (success) {
        this.steeringStatus.angle = angle
      }
    },
    async decreaseAngle() {
      const newAngle = Math.max(0, this.steeringStatus.angle - 10)
      const success = await this.executeCommand(setSteeringAngle, newAngle)
      if (success) {
        this.steeringStatus.angle = newAngle
      }
    },
    async increaseAngle() {
      const newAngle = Math.min(180, this.steeringStatus.angle + 10)
      const success = await this.executeCommand(setSteeringAngle, newAngle)
      if (success) {
        this.steeringStatus.angle = newAngle
      }
    },
    async resetAngle() {
      const success = await this.executeCommand(setSteeringAngle, 0)
      if (success) {
        this.steeringStatus.angle = 0
      }
    },
    async setPresetAngle(angle) {
      const success = await this.executeCommand(setSteeringAngle, angle)
      if (success) {
        this.steeringStatus.angle = angle
      }
    },
    // 通用方法

    getDeviceTypeName() {
      const typeMap = {
        trafficLight: '交通灯',
        rgbLight: 'RGB灯',
        steering: '舵机'
      }
      return typeMap[this.deviceType] || this.deviceType
    }
  }
}
</script>

<style scoped>
.device-control {
  padding: 20rpx;
}

.device-section {
  background-color: #fff;
  border-radius: 15rpx;
  padding: 25rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 25rpx;
  padding-bottom: 15rpx;
  border-bottom: 1rpx solid #e0e0e0;
}

/* 交通灯样式 */
.traffic-light-container {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30rpx;
}

.traffic-light-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  padding: 20rpx;
  border-radius: 15rpx;
  transition: all 0.3s;
}

.traffic-light-item.active {
  background-color: #f0f0f0;
}

.light-circle {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  margin-bottom: 15rpx;
  opacity: 0.3;
  transition: all 0.3s;
}

.traffic-light-item.red .light-circle {
  background-color: #FF3B30;
}

.traffic-light-item.yellow .light-circle {
  background-color: #FFCC00;
}

.traffic-light-item.green .light-circle {
  background-color: #34C759;
}

.traffic-light-item.active .light-circle {
  opacity: 1;
  box-shadow: 0 0 30rpx currentColor;
}

.light-label {
  font-size: 28rpx;
  color: #666;
}

/* RGB灯样式 */
.rgb-light-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30rpx;
}

.light-preview {
  width: 200rpx;
  height: 200rpx;
  border-radius: 50%;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx solid #e0e0e0;
  transition: all 0.3s;
}

.preview-text {
  font-size: 28rpx;
  color: #fff;
  text-shadow: 0 0 10rpx rgba(0, 0, 0, 0.5);
}

.power-control {
  display: flex;
  align-items: center;
}

.power-label {
  font-size: 32rpx;
  color: #333;
  margin-left: 20rpx;
}

.color-picker {
  margin-bottom: 25rpx;
}

.color-options {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
  margin-top: 15rpx;
}

.color-option {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  position: relative;
  cursor: pointer;
  transition: all 0.3s;
  border: 3rpx solid transparent;
}

.color-option.active {
  border-color: #007AFF;
  transform: scale(1.1);
}

.selected-mark {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #fff;
  font-size: 36rpx;
  text-shadow: 0 0 10rpx rgba(0, 0, 0, 0.5);
}

/* 舵机样式 */
.steering-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30rpx;
}

.angle-display {
  text-align: center;
  margin-bottom: 20rpx;
}

.angle-value {
  font-size: 72rpx;
  font-weight: bold;
  color: #007AFF;
}

.angle-label {
  font-size: 32rpx;
  color: #666;
}

.control-buttons {
  display: flex;
  justify-content: center;
  gap: 20rpx;
  width: 100%;
}

.angle-btn {
  flex: 1;
  height: 80rpx;
  font-size: 28rpx;
}

.angle-btn.minus {
  background-color: #E9F0FF;
  color: #007AFF;
}

.angle-btn.reset {
  background-color: #F0F0F0;
  color: #666;
}

.angle-btn.plus {
  background-color: #E9F0FF;
  color: #007AFF;
}

.angle-btn[disabled] {
  background-color: #F5F5F5;
  color: #CCC;
}

.preset-buttons {
  display: flex;
  gap: 15rpx;
  margin-top: 15rpx;
}

.preset-btn {
  flex: 1;
  height: 70rpx;
  font-size: 28rpx;
  background-color: #F0F0F0;
  color: #666;
}

/* 通用控制项样式 */
.control-panel {
  display: flex;
  flex-direction: column;
  gap: 25rpx;
}

.control-item {
  margin-bottom: 10rpx;
}

.control-label {
  font-size: 32rpx;
  color: #333;
  margin-bottom: 15rpx;
  display: block;
}

.input-container {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.brightness-input {
  flex: 1;
  height: 80rpx;
  border: 1rpx solid #e0e0e0;
  border-radius: 10rpx;
  padding: 0 20rpx;
  font-size: 32rpx;
  text-align: center;
}

.brightness-input:focus {
  border-color: #007AFF;
}

.input-unit {
  font-size: 32rpx;
  color: #666;
  min-width: 40rpx;
}

.picker-text {
  height: 80rpx;
  line-height: 80rpx;
  padding: 0 20rpx;
  background-color: #F8F8F8;
  border-radius: 10rpx;
  font-size: 32rpx;
  color: #333;
}

/* 通用操作按钮 */
.common-actions {
  display: flex;
  gap: 20rpx;
  margin-top: 20rpx;
}

.action-btn {
  flex: 1;
  height: 88rpx;
  font-size: 32rpx;
}

.action-btn.sync {
  background-color: #007AFF;
  color: #fff;
}

.action-btn.test {
  background-color: #FF9500;
  color: #fff;
}


</style>