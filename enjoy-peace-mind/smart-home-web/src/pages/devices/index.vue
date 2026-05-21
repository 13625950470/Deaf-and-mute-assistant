<template>
  <view class="devices-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="message">请先登录后查看设备</view>
      <button class="login-btn" @click="navigateToLogin">去登录</button>
    </view>
    
    <view v-else class="logged-in">
      <view class="header">
        <text class="title">设备控制中心</text>
      </view>

      <!-- 设备类型选择器 -->
      <view class="device-tabs">
        <view 
          v-for="tab in deviceTabs" 
          :key="tab.value"
          class="tab-item"
          :class="{ active: currentDevice === tab.value }"
          @click="switchDevice(tab.value)"
        >
          <text class="tab-text">{{ tab.label }}</text>
        </view>
      </view>

      <!-- 设备控制组件 -->
      <view class="control-section">
        <!-- 常规设备控制 -->
        <DeviceControl v-if="currentDevice !== 'tts'" :device-type="currentDevice" />
        
        <!-- TTS语音控制 -->
        <view v-else class="device-section">
          <view class="section-title">TTS语音控制</view>
          
          <view class="tts-container">
            <view class="tts-input-group">
              <textarea 
                class="tts-input" 
                v-model="ttsText" 
                placeholder="请输入要发送的文本" 
                maxlength="100"
              ></textarea>
              <text class="char-count">{{ ttsText.length }}/100</text>
            </view>
            
            <button class="action-btn tts-btn" @click="sendTtsMessage">
              发送语音消息
            </button>
          </view>
        </view>
      </view>

      <!-- 场景模式快捷操作 -->
      <view class="scenes-section">
        <view class="section-header">
          <text class="section-title">快捷场景</text>
        </view>
        <view class="scene-grid">
          <view class="scene-item" @click="executeScene('nightMode')">
            <view class="scene-icon night"></view>
            <text class="scene-label">夜间模式</text>
          </view>
          <view class="scene-item" @click="executeScene('morningMode')">
            <view class="scene-icon morning"></view>
            <text class="scene-label">早晨模式</text>
          </view>
          <view class="scene-item" @click="executeScene('movieMode')">
            <view class="scene-icon movie"></view>
            <text class="scene-label">观影模式</text>
          </view>
          <view class="scene-item" @click="executeScene('allOff')">
            <view class="scene-icon off"></view>
            <text class="scene-label">全部关闭</text>
          </view>
        </view>
      </view>
      
      <!-- MQTT连接状态 -->
      <!-- <view class="connection-status" :class="mqttConnected ? 'connected' : 'disconnected'">
        <view class="status-dot"></view>
        <view class="status-text">
          {{ mqttConnected ? '已连接到智能家居系统' : '未连接到智能家居系统' }}
        </view>
      </view> -->
    </view>
  </view>
</template>

<script>
import { mapGetters } from 'vuex'
import DeviceControl from '@/components/DeviceControl.vue'
import { 
  activateNightMode, 
  turnOffRgbLights, 
  turnOffAllTrafficLights, 
  closeCurtain,
  sendTtsMessage
} from '@/api/mqtt.js'

export default {
  components: {
    DeviceControl
  },
  data() {
    return {
      currentDevice: 'rgbLight',
      deviceTabs: [
        { label: 'RGB灯', value: 'rgbLight' },
        { label: '交通灯', value: 'trafficLight' },
        { label: '舵机', value: 'steering' },
        { label: 'TTS语音', value: 'tts' }
      ],
      mqttConnected: false,
      ttsText: '你好'
    }
  },
  computed: {
    ...mapGetters('auth', ['isLoggedIn'])
  },
  onLoad() {
    // 页面加载时模拟连接成功
    if (this.isLoggedIn) {
      setTimeout(() => {
        this.mqttConnected = true
        uni.showToast({
          title: '连接到智能家居系统成功',
          icon: 'success',
          duration: 2000
        })
      }, 1000)
    }
  },
  onShow() {
    // 页面显示时检查登录状态
    if (!this.isLoggedIn) {
      this.mqttConnected = false
    }
  },
  methods: {
    navigateToLogin() {
      uni.navigateTo({
        url: '/pages/auth/login'
      })
    },
    switchDevice(deviceType) {
      this.currentDevice = deviceType
    },
    
    // TTS语音控制方法
    async sendTtsMessage() {
      if (!this.ttsText.trim()) {
        uni.showToast({
          title: '请输入要发送的文本',
          icon: 'none'
        })
        return
      }
      
      try {
        const success = await sendTtsMessage(this.ttsText.trim())
        if (success) {
          uni.showToast({
            title: '语音消息发送成功',
            icon: 'success'
          })
        }
      } catch (error) {
        console.error('发送语音消息失败:', error)
        uni.showToast({
          title: '发送失败，请重试',
          icon: 'none'
        })
      }
    },
    
    async executeScene(sceneType) {
      try {
        let response
        switch (sceneType) {
          case 'nightMode':
            response = await activateNightMode()
            break
          case 'morningMode':
            response = await turnOffRgbLights()
            break
          case 'movieMode':
            response = await closeCurtain()
            break
          case 'allOff':
            response = await turnOffAllTrafficLights()
            break
        }
        uni.showToast({
          title: '场景执行成功',
          icon: 'success'
        })
      } catch (error) {
        uni.showToast({
          title: '场景执行失败',
          icon: 'none'
        })
        console.error('Scene execution error:', error)
      }
    }
  }
}
</script>

<style scoped>
.devices-container {
  padding: 20rpx;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* TTS控制样式 */
.device-section {
  background-color: #fff;
  border-radius: 15rpx;
  padding: 25rpx;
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

.tts-container {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.tts-input-group {
  position: relative;
}

.tts-input {
  width: 100%;
  height: 160rpx;
  padding: 20rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 10rpx;
  font-size: 32rpx;
  color: #333;
  resize: none;
  box-sizing: border-box;
}

.char-count {
  position: absolute;
  right: 20rpx;
  bottom: 20rpx;
  font-size: 24rpx;
  color: #999;
}

.action-btn.tts-btn {
  background-color: #34C759;
  color: #fff;
  margin-top: 20rpx;
}

/* 未登录状态样式 */
.not-logged-in {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  padding: 40rpx;
}

.message {
  font-size: 36rpx;
  color: #666;
  margin-bottom: 40rpx;
  text-align: center;
}

.login-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 32rpx;
  padding: 0 60rpx;
  height: 80rpx;
  border-radius: 40rpx;
}

/* 已登录状态样式 */
.logged-in {
  width: 100%;
}

.header {
  margin-bottom: 30rpx;
}

.title {
  font-size: 44rpx;
  font-weight: bold;
  color: #333;
}

/* 设备标签页样式 */
.device-tabs {
  display: flex;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 10rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  border-radius: 15rpx;
  transition: all 0.3s;
}

.tab-item.active {
  background-color: #007AFF;
}

.tab-text {
  font-size: 32rpx;
  color: #666;
}

.tab-item.active .tab-text {
  color: #fff;
  font-weight: bold;
}

/* 控制区域样式 */
.control-section {
  background-color: #fff;
  border-radius: 20rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* 场景区域样式 */
.scenes-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 25rpx;
  margin-bottom: 100rpx; /* 为底部状态条留出空间 */
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.section-header {
  margin-bottom: 25rpx;
}

.section-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.scene-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
}

.scene-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30rpx;
  border-radius: 15rpx;
  background-color: #f8f8f8;
  transition: all 0.3s;
}

.scene-item:active {
  transform: scale(0.95);
  background-color: #f0f0f0;
}

.scene-icon {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  margin-bottom: 15rpx;
}

.scene-icon.night {
  background-color: #6A1B9A;
}

.scene-icon.morning {
  background-color: #FF9800;
}

.scene-icon.movie {
  background-color: #424242;
}

.scene-icon.off {
  background-color: #BDBDBD;
}

.scene-label {
  font-size: 28rpx;
  color: #666;
}

/* 连接状态样式 */
.connection-status {
  position: fixed;
  bottom: 30rpx;
  left: 20rpx;
  right: 20rpx;
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  border-radius: 45rpx;
  font-size: 28rpx;
  z-index: 999;
}

.connection-status.connected {
  background-color: rgba(52, 199, 89, 0.9);
  color: #fff;
}

.connection-status.disconnected {
  background-color: rgba(255, 69, 58, 0.9);
  color: #fff;
}

.status-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background-color: #fff;
  margin-right: 15rpx;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.7;
    transform: scale(1.1);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

.status-text {
  flex: 1;
}
</style>