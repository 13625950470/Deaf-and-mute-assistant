<template>
  <view class="login-container">
    <view class="logo-section">
      <image class="logo" src="/static/logo.png" mode="aspectFit"></image>
      <view class="title">智能家居控制中心</view>
    </view>

    <view class="form-section">
      <view class="input-group">
        <text class="label">用户名</text>
        <input v-model="form.username" type="text" class="input" placeholder="请输入用户名" placeholder-class="placeholder" />
      </view>

      <view class="input-group">
        <text class="label">密码</text>
        <input v-model="form.password" type="password" class="input" placeholder="请输入密码" placeholder-class="placeholder"
          password-eye />
      </view>

      <button class="login-btn" :loading="loading" :disabled="loading || !form.username || !form.password"
        @click="handleLogin">
        登录
      </button>

      <view class="register-link">
        还没有账号？<text class="link" @click="navigateToRegister">立即注册</text>
      </view>
    </view>
  </view>
</template>

<script>
import { mapActions } from 'vuex'

export default {
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      loading: false
    }
  },
  methods: {
    ...mapActions('auth', ['login']),
    async handleLogin() {
      // 表单验证
      if (!this.form.username || !this.form.password) {
        uni.showToast({
          title: '请输入用户名和密码',
          icon: 'none'
        })
        return
      }

      try {
        this.loading = true
        const data=await this.login(this.form)
        console.log(data) 
        uni.showToast({
          title: '登录成功',
          icon: 'success'
        })

        // 登录成功后跳转到首页
        setTimeout(() => {
          uni.switchTab({
            url: '/pages/index/index'
          })
        }, 1500)
      } catch (error) {
        uni.showToast({
          title: error.message || '登录失败，请重试',
          icon: 'none'
        })
      } finally {
        this.loading = false
      }
    },
    navigateToRegister() {
      uni.navigateTo({
        url: '/pages/auth/register'
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  padding: 60rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 80rpx;
  margin-top: 100rpx;
}

.logo {
  width: 200rpx;
  height: 200rpx;
  margin-bottom: 30rpx;
}

.title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.form-section {
  width: 100%;
  max-width: 600rpx;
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

.placeholder {
  color: #999;
}

.login-btn {
  width: 100%;
  height: 90rpx;
  background-color: #007AFF;
  color: #fff;
  font-size: 32rpx;
  font-weight: bold;
  border-radius: 45rpx;
  margin-top: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-btn:active {
  opacity: 0.8;
}

.register-link {
  text-align: center;
  margin-top: 40rpx;
  font-size: 28rpx;
  color: #666;
}

.link {
  color: #007AFF;
  margin-left: 10rpx;
}
</style>