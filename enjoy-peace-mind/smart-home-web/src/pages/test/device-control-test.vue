<template>
  <view class="control-container">
    <view class="page-title">设备控制测试</view>
    
    <!-- 交通灯控制 -->
    <view class="control-section">
      <view class="section-title">交通灯控制</view>
      <view class="button-group">
        <button class="control-btn" @click="handleTurnOnRedLight">开启红灯</button>
        <button class="control-btn" @click="handleTurnOffAllTrafficLights">关闭所有交通灯</button>
        <button class="control-btn" @click="handleControlTrafficLight(true, false, false)">只开红灯</button>
        <button class="control-btn" @click="handleControlTrafficLight(false, true, false)">只开黄灯</button>
        <button class="control-btn" @click="handleControlTrafficLight(false, false, true)">只开绿灯</button>
      </view>
    </view>
    
    <!-- RGB灯带控制 -->
    <view class="control-section">
      <view class="section-title">RGB灯带控制</view>
      <view class="button-group">
        <button class="control-btn" @click="handleSetRgbToBlue">设置为蓝色</button>
        <button class="control-btn" @click="handleSetRgbToWhite">设置为白色</button>
        <button class="control-btn" @click="handleTurnOffRgbLights">关闭RGB灯带</button>
      </view>
      
      <view class="custom-rgb">
        <view class="rgb-slider">
          <text>红色: {{ rgbValues.r }}</text>
          <slider min="0" max="255" :value="rgbValues.r" @change="updateRgb('r', $event.detail.value)"></slider>
        </view>
        <view class="rgb-slider">
          <text>绿色: {{ rgbValues.g }}</text>
          <slider min="0" max="255" :value="rgbValues.g" @change="updateRgb('g', $event.detail.value)"></slider>
        </view>
        <view class="rgb-slider">
          <text>蓝色: {{ rgbValues.b }}</text>
          <slider min="0" max="255" :value="rgbValues.b" @change="updateRgb('b', $event.detail.value)"></slider>
        </view>
        <button class="control-btn apply-btn" @click="applyCustomRgb">应用自定义颜色</button>
      </view>
    </view>
    
    <!-- 窗帘控制 -->
    <view class="control-section">
      <view class="section-title">窗帘控制</view>
      <view class="button-group">
        <button class="control-btn" @click="handleOpenCurtain">打开窗帘</button>
        <button class="control-btn" @click="handleCloseCurtain">关闭窗帘</button>
      </view>
      
      <view class="curtain-slider">
        <text>窗帘角度: {{ curtainAngle }}°</text>
        <slider min="0" max="180" :value="curtainAngle" @change="updateCurtainAngle($event.detail.value)"></slider>
        <button class="control-btn apply-btn" @click="applyCurtainAngle">应用角度</button>
      </view>
    </view>
    
    <!-- 场景模式 -->
    <view class="control-section">
      <view class="section-title">场景模式</view>
      <view class="button-group">
        <button class="mode-btn" @click="handleActivateNightMode">夜间模式</button>
      </view>
    </view>
    
    <!-- 状态反馈 -->
    <view class="status-section" v-if="lastResponse">
      <view class="section-title">操作反馈</view>
      <view class="response-message">{{ lastResponse }}</view>
    </view>
  </view>
</template>

<script>
import {
  turnOnRedLight,
  turnOffAllTrafficLights,
  setRgbToBlue,
  setRgbToWhite,
  turnOffRgbLights,
  openCurtain,
  closeCurtain,
  activateNightMode,
  setRgbColor,
  controlTrafficLight,
  setSteeringAngle,
  getAiResponseTemplate
} from '../../api/mqtt.js'
import request from '../../api/request.js'

export default {
  data() {
    return {
      rgbValues: {
        r: 0,
        g: 0,
        b: 0
      },
      curtainAngle: 0,
      lastResponse: ''
    }
  },
  methods: {
    // 交通灯控制方法
    async handleTurnOnRedLight() {
      await this.executeCommand(turnOnRedLight(), 'turnOnRedLight')
    },
    
    async handleTurnOffAllTrafficLights() {
      await this.executeCommand(turnOffAllTrafficLights(), 'turnOffAllTrafficLights')
    },
    
    async handleControlTrafficLight(red, yellow, green) {
      await this.executeCommand(controlTrafficLight(red, yellow, green), 'controlTrafficLight')
    },
    
    // RGB灯带控制方法
    async handleSetRgbToBlue() {
      await this.executeCommand(setRgbToBlue(), 'setRgbToBlue')
    },
    
    async handleSetRgbToWhite() {
      await this.executeCommand(setRgbToWhite(), 'setRgbToWhite')
    },
    
    async handleTurnOffRgbLights() {
      await this.executeCommand(turnOffRgbLights(), 'turnOffRgbLights')
    },
    
    updateRgb(color, value) {
      this.rgbValues[color] = value
    },
    
    async applyCustomRgb() {
      const { r, g, b } = this.rgbValues
      await this.executeCommand(setRgbColor(r, g, b), 'customRgb')
    },
    
    // 窗帘控制方法
    async handleOpenCurtain() {
      this.curtainAngle = 180
      await this.executeCommand(openCurtain(), 'openCurtain')
    },
    
    async handleCloseCurtain() {
      this.curtainAngle = 0
      await this.executeCommand(closeCurtain(), 'closeCurtain')
    },
    
    updateCurtainAngle(value) {
      this.curtainAngle = value
    },
    
    async applyCurtainAngle() {
      await this.executeCommand(setSteeringAngle(this.curtainAngle), 'setCurtainAngle')
    },
    
    // 场景模式方法
    async handleActivateNightMode() {
      await this.executeCommand(activateNightMode(), 'activateNightMode')
    },
    
    // 通用命令执行方法
    async executeCommand(promise, actionName = '') {
      try {
        this.showLoading()
        const result = await promise
        console.log('命令执行结果:', result)
        
        // 显示AI回复模板或默认成功消息
        const responseMessage = actionName ? getAiResponseTemplate(actionName) : '命令执行成功'
        this.lastResponse = responseMessage
        
        uni.showToast({
          title: responseMessage,
          icon: 'success'
        })
        
        return result
      } catch (error) {
        console.error('命令执行失败:', error)
        this.lastResponse = `命令执行失败: ${error.message || '未知错误'}`
        
        uni.showToast({
          title: '命令执行失败',
          icon: 'none'
        })
        
        throw error
      } finally {
        uni.hideLoading()
      }
    },
    
    showLoading() {
      uni.showLoading({
        title: '执行中...',
        mask: true
      })
    }
  }
}
</script>

<style scoped>
.control-container {
  padding: 30rpx;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.page-title {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 40rpx;
}

.control-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
  border-bottom: 1rpx solid #eee;
  padding-bottom: 15rpx;
}

.button-group {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
  margin-bottom: 20rpx;
}

.control-btn {
  flex: 1;
  min-width: 200rpx;
  height: 80rpx;
  font-size: 28rpx;
  line-height: 80rpx;
  margin: 0;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #007AFF;
  color: #fff;
  border-radius: 10rpx;
}

.mode-btn {
  width: 100%;
  height: 90rpx;
  font-size: 32rpx;
  font-weight: bold;
  background-color: #52c41a;
  color: #fff;
  border-radius: 15rpx;
}

.custom-rgb, .curtain-slider {
  margin-top: 20rpx;
}

.rgb-slider, .curtain-slider {
  margin-bottom: 20rpx;
}

.rgb-slider text, .curtain-slider text {
  display: block;
  font-size: 28rpx;
  color: #666;
  margin-bottom: 10rpx;
}

.apply-btn {
  margin-top: 10rpx;
  background-color: #1890ff;
  color: #fff;
}

.status-section {
  background-color: #f0f9ff;
  border-radius: 20rpx;
  padding: 25rpx;
  border: 1rpx solid #91d5ff;
}

.response-message {
  font-size: 28rpx;
  color: #1890ff;
  word-break: break-all;
  white-space: pre-wrap;
}
</style>