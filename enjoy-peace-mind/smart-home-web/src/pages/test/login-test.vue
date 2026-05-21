<template>
  <view class="test-container">
    <view class="test-title">登录测试</view>
    <view class="input-group">
      <text class="label">用户名</text>
      <input v-model="form.username" type="text" class="input" placeholder="请输入用户名" />
    </view>
    <view class="input-group">
      <text class="label">密码</text>
      <input v-model="form.password" type="password" class="input" placeholder="请输入密码" />
    </view>
    <button class="login-btn" @click="handleTestLogin">测试登录</button>
    <button class="check-btn" @click="checkLoginStatus">检查登录状态</button>
    <view class="status-info">
      <text>登录状态: {{ isLoggedIn ? '已登录' : '未登录' }}</text>
    </view>
    <view class="token-info" v-if="token">
      <text>Token: {{ token }}</text>
    </view>
    <view class="user-info" v-if="userInfo">
      <text>用户信息: {{ JSON.stringify(userInfo) }}</text>
    </view>
  </view>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  data() {
    return {
      form: {
        username: 'test',
        password: '123456'
      }
    }
  },
  computed: {
    ...mapGetters('auth', ['isLoggedIn', 'userInfo', 'token'])
  },
  methods: {
    async handleTestLogin() {
      try {
        const result = await this.$store.dispatch('auth/login', this.form)
        console.log('登录结果:', result)
        uni.showToast({
          title: '登录成功',
          icon: 'success'
        })
      } catch (error) {
        console.error('登录失败:', error)
        uni.showToast({
          title: error.message || '登录失败',
          icon: 'none'
        })
      }
    },
    checkLoginStatus() {
      console.log('登录状态:', this.isLoggedIn)
      console.log('Token:', this.token)
      console.log('用户信息:', this.userInfo)
    }
  }
}
</script>

<style scoped>
.test-container {
  padding: 40rpx;
  min-height: 100vh;
}

.test-title {
  font-size: 36rpx;
  font-weight: bold;
  margin-bottom: 40rpx;
  text-align: center;
}

.input-group {
  margin-bottom: 30rpx;
}

.label {
  display: block;
  font-size: 28rpx;
  color: #666;
  margin-bottom: 10rpx;
}

.input {
  width: 100%;
  height: 90rpx;
  background-color: #fff;
  border-radius: 10rpx;
  padding: 0 30rpx;
  font-size: 30rpx;
  color: #333;
  border: 1rpx solid #e0e0e0;
}

.login-btn, .check-btn {
  width: 100%;
  height: 90rpx;
  margin-bottom: 20rpx;
  font-size: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-btn {
  background-color: #007AFF;
  color: #fff;
}

.check-btn {
  background-color: #fff;
  color: #007AFF;
  border: 1rpx solid #007AFF;
}

.status-info, .token-info, .user-info {
  margin-top: 20rpx;
  padding: 20rpx;
  background-color: #f8f8f8;
  border-radius: 10rpx;
  font-size: 28rpx;
}

.user-info {
  word-break: break-all;
  white-space: pre-wrap;
}
</style>