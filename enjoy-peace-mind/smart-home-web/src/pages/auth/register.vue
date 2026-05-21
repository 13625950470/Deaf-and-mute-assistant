<template>
  <view class="register-container">
    <view class="form-section">
      <view class="input-group">
        <text class="label">用户名</text>
        <input 
          v-model="form.username" 
          type="text" 
          class="input" 
          placeholder="请设置用户名"
          placeholder-class="placeholder"
        />
      </view>
      
      <view class="input-group">
        <text class="label">手机号</text>
        <input 
          v-model="form.phone" 
          type="number" 
          class="input" 
          placeholder="请输入手机号"
          placeholder-class="placeholder"
          maxlength="11"
        />
      </view>
      
      <view class="input-group">
        <text class="label">密码</text>
        <input 
          v-model="form.password" 
          type="password" 
          class="input" 
          placeholder="请设置密码（6-20位）"
          placeholder-class="placeholder"
          password-eye
        />
      </view>
      
      <view class="input-group">
        <text class="label">确认密码</text>
        <input 
          v-model="form.confirmPassword" 
          type="password" 
          class="input" 
          placeholder="请再次输入密码"
          placeholder-class="placeholder"
          password-eye
        />
      </view>
      
      <view class="input-group">
        <text class="label">设备MAC地址（可选）</text>
        <input 
          v-model="form.equipment_mac" 
          type="text" 
          class="input" 
          placeholder="请输入ESP32设备MAC地址"
          placeholder-class="placeholder"
        />
      </view>
      
      <button 
        class="register-btn" 
        :loading="loading" 
        :disabled="loading || !isFormValid"
        @click="handleRegister"
      >
        注册
      </button>
      
      <view class="login-link">
        已有账号？<text class="link" @click="navigateToLogin">立即登录</text>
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
        phone: '',
        password: '',
        confirmPassword: '',
        equipment_mac: ''
      },
      loading: false
    }
  },
  computed: {
    isFormValid() {
      return this.form.username && 
             this.form.phone && 
             this.form.password && 
             this.form.password === this.form.confirmPassword &&
             this.form.password.length >= 6 &&
             this.form.password.length <= 20
    }
  },
  methods: {
    ...mapActions('auth', ['register']),
    validatePhone(phone) {
      const phoneRegex = /^1[3-9]\d{9}$/
      return phoneRegex.test(phone)
    },
    async handleRegister() {
      // 表单验证
      if (!this.form.username) {
        uni.showToast({ title: '请输入用户名', icon: 'none' })
        return
      }
      
      if (!this.validatePhone(this.form.phone)) {
        uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
        return
      }
      
      if (this.form.password.length < 6 || this.form.password.length > 20) {
        uni.showToast({ title: '密码长度应在6-20位之间', icon: 'none' })
        return
      }
      
      if (this.form.password !== this.form.confirmPassword) {
        uni.showToast({ title: '两次输入的密码不一致', icon: 'none' })
        return
      }
      
      try {
        this.loading = true
        await this.register(this.form)
        
        uni.showToast({
          title: '注册成功',
          icon: 'success'
        })
        
        // 注册成功后跳转到登录页面
        setTimeout(() => {
          uni.navigateTo({
            url: '/pages/auth/login'
          })
        }, 1500)
      } catch (error) {
        uni.showToast({
          title: error.message || '注册失败，请重试',
          icon: 'none'
        })
      } finally {
        this.loading = false
      }
    },
    navigateToLogin() {
      uni.navigateTo({
        url: '/pages/auth/login'
      })
    }
  }
}
</script>

<style scoped>
.register-container {
  padding: 40rpx;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.form-section {
  width: 100%;
  max-width: 600rpx;
  margin: 0 auto;
  background-color: #fff;
  padding: 50rpx;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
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
  background-color: #f9f9f9;
  border-radius: 10rpx;
  padding: 0 30rpx;
  font-size: 30rpx;
  color: #333;
  border: 1rpx solid #e0e0e0;
}

.placeholder {
  color: #999;
}

.register-btn {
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

.register-btn:active {
  opacity: 0.8;
}

.login-link {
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