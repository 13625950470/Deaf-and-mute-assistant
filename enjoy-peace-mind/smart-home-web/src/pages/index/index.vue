<template>
  <view class="home-container">
    <!-- 未登录状态 -->
    <view v-if="!isLoggedIn" class="not-logged-in">
      <image class="logo" src="/static/logo.png" mode="aspectFit"></image>
      <view class="welcome-text">欢迎使用智能家居控制中心</view>
      <view class="sub-text">登录后即可控制您的智能设备</view>
      <button class="login-btn" @click="navigateToLogin">立即登录</button>
      <button class="register-btn" @click="navigateToRegister">免费注册</button>
    </view>
    
    <!-- 已登录状态 -->
    <view v-else class="logged-in">
      <!-- 用户信息卡片 -->
      <view class="user-card">
        <view class="user-info">
          <view class="avatar">{{ userInfo && userInfo.username ? userInfo.username.charAt(0) : 'U' }}</view>
          <view class="user-details">
            <view class="username">{{ userInfo && userInfo.username ? userInfo.username : '用户' }}</view>
            <view class="user-meta">
              设备: 
              <text :class="isDeviceBound ? 'bound' : 'unbound'">
                {{ userInfo && userInfo.equipmentMac ? userInfo.equipmentMac : '未绑定' }}
              </text>
            </view>
          </view>
        </view>
        <button class="logout-btn" @click="handleLogout">退出</button>
      </view>
      
      <!-- 快速控制入口 -->
      <view class="quick-access">
        <view class="access-title">快速访问</view>
        <view class="access-grid">
          <view class="access-item" @click="navigateToDevices">
            <view class="icon device-icon">💡</view>
            <view class="text">设备控制</view>
          </view>
          <view class="access-item" @click="navigateToEnvironment">
            <view class="icon env-icon">🌡️</view>
            <view class="text">环境监测</view>
          </view>
        </view>
      </view>
      
      <!-- 环境数据概览 -->
      <view class="environment-overview" v-if="environmentData">
        <view class="section-title">环境数据</view>
        <view class="data-grid">
          <view class="data-item">
            <view class="data-value">{{ environmentData.temperature || '--' }}°C</view>
            <view class="data-label">温度</view>
          </view>
          <view class="data-item">
            <view class="data-value">{{ environmentData.humidity || '--' }}%</view>
            <view class="data-label">湿度</view>
          </view>
          <view class="data-item">
            <view class="data-value">{{ environmentData.luminance || '--' }} lux</view>
            <view class="data-label">光照</view>
          </view>
        </view>
      </view>
      
      <!-- 智能建议 -->
      <view class="smart-tips">
        <view class="section-title">智能建议</view>
        <view class="tips-list">
          <view v-for="(tip, index) in smartTips" :key="index" class="tip-item">
            <view class="tip-icon">💡</view>
            <view class="tip-content">{{ tip }}</view>
          </view>
        </view>
      </view>
      
      <!-- AI助手入口 -->
      <view class="ai-assistant-entry" @click="showChat = true">
        <view class="assistant-icon">🤖</view>
        <view class="assistant-title">智能助手</view>
        <view class="assistant-desc">点击咨询智能家居相关问题</view>
      </view>
      
      <!-- AI聊天界面 -->
      <view v-if="showChat" class="chat-container">
        <view class="chat-header">
          <view class="header-title">智能助手</view>
          <view class="close-btn" @click="showChat = false">×</view>
        </view>
        
        <view class="chat-messages">
          <!-- 系统欢迎消息 -->
          <view v-if="chatMessages.length === 0" class="system-message">
            您好！我是您的智能家居助手，请问有什么可以帮您的？
          </view>
          
          <!-- 聊天消息列表 -->
          <view v-for="(message, index) in chatMessages" :key="index" 
                :class="['message-item', message.type]">
            <view v-if="message.type === 'user'" class="user-message">
              <view class="message-content">{{ message.content }}</view>
            </view>
            <view v-else class="assistant-message">
              <view class="message-icon">🤖</view>
              <view class="message-content">{{ message.content }}</view>
            </view>
          </view>
          
          <!-- 正在生成提示 -->
          <view v-if="isGenerating" class="generating-message">
            <view class="message-icon">🤖</view>
            <view class="message-content">
              <text class="typing">正在思考...</text>
            </view>
          </view>
        </view>
        
        <view class="chat-input">
          <input type="text" v-model="userInput" placeholder="请输入问题" 
                 class="input-field" @keyup.enter="sendMessage" />
          <button class="send-btn" :disabled="!userInput.trim() || isGenerating" 
                  @click="sendMessage">发送</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'
import { getUserInfo } from '../../api/auth.js'

export default {
  data() {
    return {
      environmentData: null,
      smartTips: [
        '根据当前湿度，建议开启加湿器',
        '记得定期检查设备状态',
        '节能模式可以帮助减少能耗'
      ],
      showChat: false,
      chatMessages: [],
      userInput: '',
      isGenerating: false,
      environmentUpdateTimer: null
    }
  },
  computed: {
    ...mapGetters('auth', ['isLoggedIn', 'userInfo']),
    isDeviceBound() {
      return this.userInfo && this.userInfo.equipmentMac
    }
  },
  onLoad() {
    if (this.isLoggedIn) {
      this.fetchUserInfo()
      this.fetchEnvironmentData()
    }
  },
  onShow() {
    if (this.isLoggedIn) {
      this.fetchUserInfo()
      this.fetchEnvironmentData()
      
      // 每3秒更新一次环境数据
      if (!this.environmentUpdateTimer) {
        this.environmentUpdateTimer = setInterval(() => {
          this.fetchEnvironmentData()
        }, 2000)
      }
    }
  },
  onHide() {
    // 清除定时器
    if (this.environmentUpdateTimer) {
      clearInterval(this.environmentUpdateTimer)
      this.environmentUpdateTimer = null
    }
  },
  methods: {
    ...mapActions('auth', ['logout']),
    ...mapActions('environment', ['fetchCurrentData']),
    
    async fetchUserInfo() {
      try {
        const res = await getUserInfo()
        console.log('获取用户信息成功:', res.data)
        this.$store.commit('auth/SET_USER_INFO', res.data)
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    },
    
async sendMessage() {
  if (!this.userInput.trim() || this.isGenerating) return;

  // 1. 把用户消息立即显示到界面
  const userMessage = {
    type: 'user',
    content: this.userInput.trim()
  };
  this.chatMessages.push(userMessage);
  this.isGenerating = true;
  this.userInput = '';

  // 2. 准备 assistant 占位
  const assistantMessage = { type: 'assistant', content: '' };
  const msgIdx = this.chatMessages.push(assistantMessage) - 1;

  try {
    const userId = this.userInfo?.id || 1;

    /* --- 关键改动：走你后台的新接口 --- */
    const baseUrl = 'http://mysvip.fun:8081' || ''; // 你的网关 / 前缀
    // 对中文再 encode 一次，防止 Tomcat 拒 {}
    const safeMsg = encodeURIComponent(userMessage.content);
    const url = `${baseUrl}/chat/assistant?userId=${userId}&message=${safeMsg}`;
    const token = uni.getStorageSync('token');

    // 检查是否为tts请求
    const ttsMatch = userMessage.content.match(/^tts:([\s\S]+)$/);
    if (ttsMatch) {
      const ttsText = ttsMatch[1].trim();
      if (ttsText) {
        // 构建tts请求
        const ttsUrl = `${baseUrl}/mqtt/publish`;
        const ttsResp = await fetch(ttsUrl, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': token
          },
          body: JSON.stringify({
            topic: 'smart-home/device/tts',
            message: JSON.stringify({ tts: ttsText })
          })
        });
        
        if (ttsResp.ok) {
          this.$set(this.chatMessages[msgIdx], 'content', '语音消息已发送');
        } else {
          this.$set(this.chatMessages[msgIdx], 'content', '语音消息发送失败');
        }
        return; // 结束函数，不继续执行原有逻辑
      }
    }

    const resp = await fetch(url, {
      method: 'GET',
      headers: {
        'Accept': 'text/plain;charset=UTF-8',
        'Authorization': token
      }
    });

    if (!resp.ok) throw new Error(`HTTP ${resp.status}`);

    const reply = await resp.text(); // 后端返回纯文本
    this.$set(this.chatMessages[msgIdx], 'content', reply);

  } catch (e) {
    console.error('AI 助手请求失败:', e);
    this.$set(this.chatMessages[msgIdx], 'content', '抱歉，我暂时无法为您提供帮助，请稍后再试。');
  } finally {
    this.isGenerating = false;
    this.$nextTick(() => this.scrollToBottom());
  }
},
    
    scrollToBottom() {
      uni.createSelectorQuery().select('.chat-messages').boundingClientRect((rect) => {
        if (rect) {
          uni.createSelectorQuery().select('.chat-messages').scrollOffset((scroll) => {
            uni.pageScrollTo({
              scrollTop: rect.height + scroll.scrollTop,
              duration: 0
            })
          }).exec()
        }
      }).exec()
    },
    
    navigateToLogin() {
      uni.navigateTo({ url: '/pages/auth/login' })
    },
    navigateToRegister() {
      uni.navigateTo({ url: '/pages/auth/register' })
    },
    navigateToDevices() {
      uni.switchTab({ url: '/pages/devices/index' })
    },
    navigateToEnvironment() {
      uni.switchTab({ url: '/pages/environment/index' })
    },
    async fetchEnvironmentData() {
      try {
        await this.fetchCurrentData()
        this.environmentData = this.$store.getters['environment/currentData']
      } catch (error) {
        console.error('获取环境数据失败:', error)
      }
    },
    async handleLogout() {
      uni.showModal({
        title: '确认退出',
        content: '确定要退出登录吗？',
        success: async (res) => {
          if (res.confirm) {
            await this.logout()
            this.environmentData = null
            uni.showToast({ title: '已退出登录', icon: 'success' })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
/* 样式完全保留，无需修改 */
.home-container {
  padding: 30rpx;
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

.logo {
  width: 240rpx;
  height: 240rpx;
  margin-bottom: 40rpx;
}

.welcome-text {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
  text-align: center;
}

.sub-text {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 60rpx;
  text-align: center;
}

.login-btn, .register-btn {
  width: 100%;
  max-width: 500rpx;
  height: 90rpx;
  border-radius: 45rpx;
  font-size: 32rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-btn {
  background-color: #007AFF;
  color: #fff;
}

.register-btn {
  background-color: #fff;
  color: #007AFF;
  border: 1rpx solid #007AFF;
}

.logged-in {
  width: 100%;
}

.user-card {
  background: linear-gradient(135deg, #007AFF, #0056D6);
  border-radius: 20rpx;
  padding: 40rpx;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 100rpx;
  height: 100rpx;
  background-color: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  font-weight: bold;
  margin-right: 20rpx;
}

.user-details .username {
  font-size: 36rpx;
  font-weight: bold;
  margin-bottom: 8rpx;
}

.user-meta {
  font-size: 24rpx;
  opacity: 0.9;
}

.user-meta .bound {
  color: #52c41a;
}

.user-meta .unbound {
  color: #faad14;
}

.logout-btn {
  background-color: rgba(255, 255, 255, 0.2);
  color: #fff;
  font-size: 28rpx;
  padding: 15rpx 30rpx;
  border-radius: 20rpx;
}

.quick-access {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.access-title, .section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
}

.access-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}

.access-item {
  background-color: #f8f8f8;
  border-radius: 15rpx;
  padding: 30rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: all 0.3s;
}

.access-item:active {
  background-color: #e8e8e8;
  transform: scale(0.98);
}

.icon {
  font-size: 60rpx;
  margin-bottom: 15rpx;
}

.access-item .text {
  font-size: 28rpx;
  color: #666;
}

.environment-overview, .smart-tips {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.data-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 20rpx;
}

.data-item {
  background-color: #f8f8f8;
  border-radius: 15rpx;
  padding: 25rpx 0;
  text-align: center;
}

.data-value {
  font-size: 36rpx;
  font-weight: bold;
  color: #007AFF;
  margin-bottom: 8rpx;
}

.data-label {
  font-size: 24rpx;
  color: #666;
}

.tips-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  padding: 20rpx;
  background-color: #f8f8f8;
  border-radius: 15rpx;
}

.tip-icon {
  font-size: 36rpx;
  margin-right: 15rpx;
  margin-top: 4rpx;
}

.tip-content {
  font-size: 28rpx;
  color: #666;
  flex: 1;
  line-height: 1.5;
}

.ai-assistant-entry {
  background: linear-gradient(135deg, #4CAF50, #2E7D32);
  border-radius: 20rpx;
  padding: 40rpx;
  color: #fff;
  text-align: center;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(76, 175, 80, 0.3);
  transition: all 0.3s;
}

.ai-assistant-entry:active {
  transform: scale(0.98);
  box-shadow: 0 2rpx 10rpx rgba(76, 175, 80, 0.2);
}

.assistant-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.assistant-title {
  font-size: 36rpx;
  font-weight: bold;
  margin-bottom: 10rpx;
}

.assistant-desc {
  font-size: 26rpx;
  opacity: 0.9;
}

.chat-container {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #f5f5f5;
  z-index: 9999;
  display: flex;
  flex-direction: column;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #4CAF50;
  color: #fff;
  padding: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
}

.close-btn {
  font-size: 48rpx;
  font-weight: 200;
  padding: 0 10rpx;
}

.chat-messages {
  flex: 1;
  padding: 30rpx;
  overflow-y: auto;
  background-color: #f5f5f5;
}

.system-message {
  text-align: center;
  color: #666;
  font-size: 28rpx;
  margin-bottom: 30rpx;
  padding: 20rpx;
  background-color: rgba(0, 0, 0, 0.05);
  border-radius: 15rpx;
}

.message-item {
  display: flex;
  margin-bottom: 30rpx;
  max-width: 80%;
}

.message-item.user {
  justify-content: flex-end;
}

.message-item.assistant {
  justify-content: flex-start;
}

.user-message {
  display: flex;
  justify-content: flex-end;
}

.assistant-message,
.generating-message {
  display: flex;
  align-items: flex-start;
}

.message-icon {
  font-size: 40rpx;
  margin-right: 15rpx;
  margin-top: 4rpx;
}

.message-content {
  padding: 20rpx 25rpx;
  border-radius: 15rpx;
  font-size: 28rpx;
  line-height: 1.5;
  word-wrap: break-word;
}

.user-message .message-content {
  background-color: #4CAF50;
  color: #fff;
  border-bottom-right-radius: 5rpx;
}

.assistant-message .message-content {
  background-color: #fff;
  color: #333;
  border-bottom-left-radius: 5rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.generating-message .message-content {
  background-color: #fff;
  color: #999;
  border-bottom-left-radius: 5rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.typing {
  font-size: 24rpx;
}

.chat-input {
  display: flex;
  padding: 20rpx;
  background-color: #fff;
  border-top: 1rpx solid #eee;
}

.input-field {
  flex: 1;
  height: 80rpx;
  padding: 0 30rpx;
  border: 1rpx solid #ddd;
  border-radius: 40rpx;
  font-size: 28rpx;
  background-color: #f8f8f8;
  margin-right: 20rpx;
}

.send-btn {
  width: 120rpx;
  height: 80rpx;
  border-radius: 40rpx;
  background-color: #4CAF50;
  color: #fff;
  font-size: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.send-btn:disabled {
  background-color: #ccc;
  color: #fff;
}
</style>