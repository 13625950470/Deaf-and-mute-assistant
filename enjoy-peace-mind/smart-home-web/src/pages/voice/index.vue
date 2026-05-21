<template>
  <view class="voice-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="message">请先登录后使用语音控制</view>
      <button class="login-btn" @click="navigateToLogin">去登录</button>
    </view>
    
    <view v-else class="logged-in">
      <view class="header">
        <text class="title">语音控制</text>
        <view class="header-actions">
          <button class="settings-btn" @click="showSettingsModal">语音设置</button>
        </view>
      </view>

      <!-- 语音控制界面 -->
      <view class="voice-control-section">
        <view class="voice-interface">
          <view class="voice-status" :class="{ 'listening': isListening, 'idle': !isListening }">
            <view class="voice-icon">{{ voiceIcon }}</view>
            <text class="voice-text">{{ voiceStatusText }}</text>
          </view>
          
          <button 
            class="voice-btn" 
            :class="{ 'recording': isListening }"
            @click="toggleVoiceControl"
          >
            {{ isListening ? '停止' : '开始语音控制' }}
          </button>
          
          <view v-if="currentRecognition" class="current-recognition">
            <text class="current-recognition-label">识别中:</text>
            <text class="current-recognition-text">{{ currentRecognition }}</text>
          </view>
          <view v-if="lastCommand" class="last-command">
            <text class="last-command-label">最近命令:</text>
            <text class="last-command-text">{{ lastCommand }}</text>
          </view>
        </view>
      </view>

      <!-- 语音命令列表 -->
      <view class="commands-section">
        <view class="section-title">常用语音命令</view>
        <view class="commands-list">
          <view v-for="command in voiceCommands" :key="command.id" class="command-item">
            <view class="command-icon">{{ command.icon }}</view>
            <view class="command-details">
              <view class="command-name">{{ command.name }}</view>
              <view class="command-examples">{{ command.examples.join(' | ') }}</view>
            </view>
          </view>
        </view>
      </view>

      <!-- 语音训练 -->
      <view class="training-section">
        <view class="section-title">语音训练</view>
        <view class="training-content">
          <text class="training-description">通过训练提高语音识别准确率</text>
          <button class="training-btn" @click="startTraining">开始训练</button>
        </view>
      </view>

      <!-- 语音设置弹窗 -->
      <view v-if="showSettings" class="settings-modal">
        <view class="modal-content">
          <view class="modal-header">
            <text class="modal-title">语音设置</text>
            <view class="close-btn" @click="showSettings = false">×</view>
          </view>
          <view class="modal-body">
            <view class="setting-item">
              <text class="setting-label">语音识别引擎</text>
              <view class="setting-value">百度AI</view>
            </view>
            <view class="setting-item">
              <text class="setting-label">唤醒词</text>
              <view class="setting-value">你好，智能家居</view>
            </view>
            <view class="setting-item">
              <text class="setting-label">语音反馈</text>
              <switch :checked="voiceFeedback" @change="toggleVoiceFeedback"></switch>
            </view>
            <view class="setting-item">
              <text class="setting-label">语音速度</text>
              <slider min="0.5" max="2" step="0.1" :value="voiceSpeed" @change="updateVoiceSpeed"></slider>
              <text class="speed-value">{{ voiceSpeed }}x</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { mapGetters } from 'vuex'
import { getVoiceCommands, recognizeVoice, getVoiceSettings, updateVoiceSettings, startTraining, getTrainingStatus, voiceWebSocketManager } from '../../api/voice.js'

// 音频处理工具
class AudioProcessor {
  constructor() {
    this.audioContext = null
    this.mediaStream = null
    this.mediaRecorder = null
    this.audioChunks = []
    this.onDataAvailable = null
  }

  // 初始化音频上下文
  async init() {
    if (!this.audioContext) {
      this.audioContext = new (window.AudioContext || window.webkitAudioContext)()
    }
  }

  // 开始录音
  async startRecording(onDataAvailable) {
    this.onDataAvailable = onDataAvailable
    this.audioChunks = []

    try {
      // 确保音频上下文处于活动状态
      if (this.audioContext.state === 'suspended') {
        await this.audioContext.resume()
      }

      // 获取麦克风权限
      this.mediaStream = await navigator.mediaDevices.getUserMedia({ 
        audio: {
          echoCancellation: true,
          noiseSuppression: true,
          autoGainControl: true
        } 
      })

      // 检查是否支持MediaRecorder
      if (!window.MediaRecorder) {
        throw new Error('浏览器不支持MediaRecorder API')
      }

      // 创建MediaRecorder实例
      this.mediaRecorder = new MediaRecorder(this.mediaStream, {
        mimeType: 'audio/webm;codecs=opus'
      })

      // 每100ms获取一次音频数据
      this.mediaRecorder.ondataavailable = (event) => {
        if (event.data.size > 0) {
          if (this.onDataAvailable) {
            this.onDataAvailable(event.data)
          }
        }
      }

      // 开始录音，每100ms获取一次数据
      this.mediaRecorder.start(100)
    } catch (error) {
      if (error.name === 'NotAllowedError') {
        throw new Error('麦克风权限被拒绝，请在浏览器设置中允许麦克风访问')
      } else if (error.name === 'NotFoundError') {
        throw new Error('未找到麦克风设备')
      } else if (error.name === 'NotReadableError') {
        throw new Error('麦克风设备被占用')
      } else {
        throw error
      }
    }
  }

  // 停止录音
  stopRecording() {
    if (this.mediaRecorder && this.mediaRecorder.state === 'recording') {
      this.mediaRecorder.stop()
    }

    if (this.mediaStream) {
      this.mediaStream.getTracks().forEach(track => track.stop())
    }
  }

  // 暂停录音
  pauseRecording() {
    if (this.mediaRecorder && this.mediaRecorder.state === 'recording') {
      this.mediaRecorder.pause()
    }
  }

  // 恢复录音
  resumeRecording() {
    if (this.mediaRecorder && this.mediaRecorder.state === 'paused') {
      this.mediaRecorder.resume()
    }
  }
}


export default {
  data() {
    return {
      isListening: false,
      voiceStatusText: '就绪',
      voiceIcon: '🎤',
      lastCommand: '',
      currentRecognition: '',
      showSettings: false,
      voiceFeedback: true,
      voiceSpeed: 1.0,
      voiceCommands: [],
      loading: false,
      audioProcessor: new AudioProcessor(),
      isStreaming: false
    }
  },
  onLoad() {
    this.loadVoiceCommands()
    this.loadVoiceSettings()
  },
  methods: {
    async loadVoiceCommands() {
      this.loading = true
      try {
        const response = await getVoiceCommands()
        if (response.success) {
          this.voiceCommands = response.data
        }
      } catch (error) {
        uni.showToast({
          title: '获取语音命令失败',
          icon: 'error'
        })
      } finally {
        this.loading = false
      }
    },
    
    async loadVoiceSettings() {
      try {
        const response = await getVoiceSettings()
        if (response.success) {
          this.voiceFeedback = response.data.voiceFeedback
          this.voiceSpeed = response.data.voiceSpeed
        }
      } catch (error) {
        console.error('获取语音设置失败:', error)
      }
    },
    
    navigateToLogin() {
      uni.navigateTo({
        url: '/pages/auth/login'
      })
    },
    
    toggleVoiceControl() {
      if (this.isListening) {
        this.stopListening()
      } else {
        this.startListening()
      }
    },
    
    async startListening() {
      if (this.isListening) {
        this.stopListening()
        return
      }

      this.isListening = true
      this.voiceStatusText = '正在连接...'
      this.voiceIcon = '🔄'
      this.currentRecognition = ''
      
      try {
        // 初始化音频处理器
        await this.audioProcessor.init()
        
        // 连接WebSocket
        this.connectWebSocket()
        
        // 开始录音
        await this.audioProcessor.startRecording((audioChunk) => {
          this.handleAudioData(audioChunk)
        })
        
        this.voiceStatusText = '正在聆听...'
        this.voiceIcon = '🔊'
        this.isStreaming = true
      } catch (error) {
        console.error('开始录音失败:', error)
        this.voiceStatusText = error.message || '录音失败，请检查麦克风权限'
        setTimeout(() => {
          this.stopListening()
        }, 2000)
      }
    },
    
    // 连接WebSocket
    connectWebSocket() {
      voiceWebSocketManager.connect(
        (event) => {
          this.handleWebSocketMessage(event)
        },
        (error) => {
          console.error('WebSocket错误:', error)
          this.voiceStatusText = '连接失败，请重试'
          this.stopListening()
        },
        () => {
          console.log('WebSocket连接已关闭')
          if (this.isListening) {
            this.stopListening()
          }
        }
      )
    },
    
    // 处理音频数据
    handleAudioData(audioChunk) {
      if (voiceWebSocketManager.isConnected()) {
        // 发送音频数据到WebSocket服务器
        voiceWebSocketManager.sendAudio(audioChunk)
      }
    },
    
    // 处理WebSocket消息
    handleWebSocketMessage(event) {
      // 解析识别结果
      try {
        const result = JSON.parse(event.data)
        if (result.text) {
          this.currentRecognition = result.text
          this.voiceStatusText = `识别中: ${result.text}`
        }
        
        if (result.isFinal) {
          this.lastCommand = result.text
          this.voiceStatusText = `识别完成: ${result.text}`
          
          // 模拟执行命令
          setTimeout(() => {
            this.voiceStatusText = '执行成功'
            setTimeout(() => {
              this.stopListening()
            }, 1000)
          }, 1000)
        }
      } catch (error) {
        console.error('解析WebSocket消息失败:', error)
      }
    },
    
    stopListening() {
      // 停止录音
      this.audioProcessor.stopRecording()
      
      // 关闭WebSocket连接
      voiceWebSocketManager.close()
      
      this.isListening = false
      this.isStreaming = false
      this.voiceStatusText = '就绪'
      this.voiceIcon = '🎤'
    },
    
    showSettingsModal() {
      this.showSettings = true
    },
    
    async toggleVoiceFeedback() {
      this.voiceFeedback = !this.voiceFeedback
      await this.saveVoiceSettings()
    },
    
    async updateVoiceSpeed(e) {
      this.voiceSpeed = e.detail.value
      await this.saveVoiceSettings()
    },
    
    async saveVoiceSettings() {
      try {
        await updateVoiceSettings({
          voiceFeedback: this.voiceFeedback,
          voiceSpeed: this.voiceSpeed
        })
      } catch (error) {
        console.error('保存语音设置失败:', error)
      }
    },
    
    async startTraining() {
      try {
        const response = await startTraining()
        if (response.success) {
          uni.showToast({
            title: response.data.message,
            icon: 'success'
          })
        }
      } catch (error) {
        uni.showToast({
          title: '训练失败',
          icon: 'error'
        })
      }
    }
  },
  computed: {
    ...mapGetters('auth', ['isLoggedIn'])
  }
}
</script>

<style scoped>
.voice-container {
  padding: 20rpx;
  min-height: 100vh;
  background-color: #f5f5f5;
}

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

.logged-in {
  width: 100%;
}

.header {
  margin-bottom: 30rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 44rpx;
  font-weight: bold;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 15rpx;
}

.settings-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 28rpx;
  padding: 15rpx 25rpx;
  border-radius: 20rpx;
}

.voice-control-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.voice-interface {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 30rpx;
}

.voice-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20rpx;
  padding: 40rpx;
  border-radius: 20rpx;
  background-color: #f8f8f8;
  width: 100%;
  transition: all 0.3s;
}

.voice-status.idle {
  background-color: #f8f8f8;
}

.voice-status.listening {
  background-color: #E3F2FD;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0% { opacity: 1; }
  50% { opacity: 0.7; }
  100% { opacity: 1; }
}

.voice-icon {
  font-size: 80rpx;
}

.voice-text {
  font-size: 32rpx;
  color: #333;
  text-align: center;
}

.voice-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 32rpx;
  padding: 25rpx 60rpx;
  border-radius: 40rpx;
  width: 80%;
  transition: all 0.3s;
}

.voice-btn.recording {
  background-color: #FF3B30;
  animation: pulse 1s infinite;
}

.current-recognition {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
  padding: 20rpx;
  border-radius: 15rpx;
  background-color: #E3F2FD;
  width: 100%;
  animation: pulse 1.5s infinite;
}

.current-recognition-label {
  font-size: 24rpx;
  color: #1976D2;
}

.current-recognition-text {
  font-size: 28rpx;
  color: #1565C0;
  font-weight: bold;
}

.last-command {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
  padding: 20rpx;
  border-radius: 15rpx;
  background-color: #f0f0f0;
  width: 100%;
}

.last-command-label {
  font-size: 24rpx;
  color: #666;
}

.last-command-text {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
}

.commands-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 25rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 25rpx;
  padding-bottom: 15rpx;
  border-bottom: 1rpx solid #e0e0e0;
}

.commands-list {
  display: flex;
  flex-direction: column;
  gap: 15rpx;
}

.command-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 20rpx;
  border-radius: 15rpx;
  background-color: #f8f8f8;
  transition: all 0.3s;
}

.command-item:active {
  background-color: #f0f0f0;
}

.command-icon {
  font-size: 48rpx;
  width: 80rpx;
  text-align: center;
}

.command-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 5rpx;
}

.command-name {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
}

.command-examples {
  font-size: 22rpx;
  color: #666;
  line-height: 1.4;
}

.training-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 25rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.training-content {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  align-items: center;
}

.training-description {
  font-size: 24rpx;
  color: #666;
  text-align: center;
}

.training-btn {
  background-color: #5856D6;
  color: #fff;
  font-size: 28rpx;
  padding: 15rpx 40rpx;
  border-radius: 25rpx;
}

/* 设置弹窗 */
.settings-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.modal-content {
  background-color: #fff;
  border-radius: 20rpx;
  width: 90%;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 25rpx;
  border-bottom: 1rpx solid #e0e0e0;
}

.modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.close-btn {
  font-size: 40rpx;
  color: #999;
  padding: 0 10rpx;
}

.modal-body {
  padding: 25rpx;
  overflow-y: auto;
  max-height: 60vh;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.setting-label {
  font-size: 28rpx;
  color: #333;
}

.setting-value {
  font-size: 26rpx;
  color: #666;
}

.speed-value {
  font-size: 24rpx;
  color: #666;
  margin-left: 20rpx;
}
</style>
