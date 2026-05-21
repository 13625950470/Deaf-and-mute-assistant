<template>
  <view class="environment-container">
    <view class="page-title">环境数据查询</view>
    
    <view class="query-section">
      <button class="query-btn" @click="handleQueryEnvironment">查询当前环境数据</button>
    </view>
    
    <view class="data-section" v-if="environmentData">
      <view class="section-title">环境数据</view>
      
      <view class="data-card">
        <view class="data-item">
          <view class="data-label">温度</view>
          <view class="data-value" :class="{ 'error': environmentData.temperature === -1 }">
            {{ formatValue(environmentData.temperature, '℃') }}
          </view>
        </view>
        
        <view class="data-item">
          <view class="data-label">湿度</view>
          <view class="data-value" :class="{ 'error': environmentData.humidity === -1 }">
            {{ formatValue(environmentData.humidity, '%') }}
          </view>
        </view>
        
        <view class="data-item">
          <view class="data-label">光照强度</view>
          <view class="data-value" :class="{ 'error': environmentData.luminance === -1 }">
            {{ formatValue(environmentData.luminance, ' lux') }}
          </view>
        </view>
      </view>
      
      <!-- 传感器异常提示 -->
      <view class="error-tips" v-if="errorTips.length > 0">
        <view class="tips-title">⚠️ 传感器异常提示</view>
        <view class="tips-content" v-for="tip in errorTips" :key="tip">{{ tip }}</view>
      </view>
    </view>
    
    <!-- 格式化响应示例 -->
    <view class="response-section" v-if="formattedResponse">
      <view class="section-title">AI回复示例</view>
      <view class="response-content">{{ formattedResponse }}</view>
    </view>
    
    <!-- 实时监控模式 -->
    <view class="monitor-section">
      <view class="monitor-header">
        <text>实时监控模式</text>
        <switch :checked="isMonitoring" @change="toggleMonitoring" />
      </view>
      <view class="monitor-info" v-if="isMonitoring">
        <text>每5秒自动更新一次数据</text>
      </view>
    </view>
  </view>
</template>

<script>
import { formatEnvironmentResponse, getSensorErrorTips } from '../../api/mqtt.js'
import request from '../../api/request.js'

export default {
  data() {
    return {
      environmentData: null,
      formattedResponse: '',
      errorTips: [],
      isMonitoring: false,
      monitorInterval: null
    }
  },
  onUnload() {
    // 清理定时器
    if (this.monitorInterval) {
      clearInterval(this.monitorInterval)
    }
  },
  methods: {
    // 查询环境数据
    async handleQueryEnvironment() {
      try {
        this.showLoading()
        
        // 调用获取环境数据的接口
        // 注意：这里需要根据实际API调整
        // 由于场景库中提到数据来源是MQTT订阅，这里模拟一个GET请求
        const response = await request.get('/mqtt/environment')
        
        // 模拟数据，用于测试
        // const mockData = {
        //   temperature: 24.0,
        //   humidity: 58,
        //   luminance: 320
        // }
        
        // 使用真实响应或模拟数据
        this.environmentData = response.data || {} // 使用真实响应数据
        
        // 生成格式化的响应文本
        this.formattedResponse = formatEnvironmentResponse(this.environmentData)
        
        // 检查传感器错误
        this.checkSensorErrors()
        
        uni.showToast({
          title: '查询成功',
          icon: 'success'
        })
        
      } catch (error) {
        console.error('查询环境数据失败:', error)
        
        // 使用模拟数据进行展示，以便测试页面功能
        this.useMockData()
        
        uni.showToast({
          title: '查询失败，显示模拟数据',
          icon: 'none'
        })
      } finally {
        uni.hideLoading()
      }
    },
    
    // 使用模拟数据
    useMockData() {
      // 随机生成一些模拟数据，有时包含错误值以测试错误提示
      const hasError = Math.random() > 0.7 // 30%的概率出现错误
      
      this.environmentData = {
        temperature: hasError ? -1 : (20 + Math.random() * 10).toFixed(1),
        humidity: Math.floor(40 + Math.random() * 30),
        luminance: hasError ? -1 : Math.floor(200 + Math.random() * 500)
      }
      
      // 生成格式化的响应文本
      this.formattedResponse = formatEnvironmentResponse(this.environmentData)
      
      // 检查传感器错误
      this.checkSensorErrors()
    },
    
    // 检查传感器错误
    checkSensorErrors() {
      this.errorTips = []
      
      // 检查各传感器数据是否异常
      if (this.environmentData.temperature === -1 || this.environmentData.humidity === -1) {
        this.errorTips.push(getSensorErrorTips('temperature'))
      }
      
      if (this.environmentData.luminance === -1) {
        this.errorTips.push(getSensorErrorTips('luminance'))
      }
    },
    
    // 格式化显示值
    formatValue(value, unit) {
      if (value === -1) {
        return '暂无法获取'
      }
      return `${value}${unit}`
    },
    
    // 切换实时监控模式
    toggleMonitoring(e) {
      this.isMonitoring = e.detail.value
      
      if (this.isMonitoring) {
        // 开始监控，立即查询一次
        this.handleQueryEnvironment()
        
        // 设置定时器，每5秒查询一次
        this.monitorInterval = setInterval(() => {
          this.handleQueryEnvironment()
        }, 5000)
        
        uni.showToast({
          title: '实时监控已开启',
          icon: 'success'
        })
      } else {
        // 停止监控
        if (this.monitorInterval) {
          clearInterval(this.monitorInterval)
          this.monitorInterval = null
        }
        
        uni.showToast({
          title: '实时监控已关闭',
          icon: 'success'
        })
      }
    },
    
    showLoading() {
      uni.showLoading({
        title: '查询中...',
        mask: true
      })
    }
  }
}
</script>

<style scoped>
.environment-container {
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

.query-section {
  text-align: center;
  margin-bottom: 30rpx;
}

.query-btn {
  width: 80%;
  height: 90rpx;
  font-size: 32rpx;
  background-color: #007AFF;
  color: #fff;
  border-radius: 15rpx;
}

.data-section,
.response-section {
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

.data-card {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.data-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  background-color: #f8f8f8;
  border-radius: 10rpx;
}

.data-label {
  font-size: 28rpx;
  color: #666;
}

.data-value {
  font-size: 36rpx;
  font-weight: bold;
  color: #007AFF;
}

.data-value.error {
  color: #ff4d4f;
}

.error-tips {
  margin-top: 20rpx;
  padding: 20rpx;
  background-color: #fff2f0;
  border: 1rpx solid #ffccc7;
  border-radius: 10rpx;
}

.tips-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #ff4d4f;
  margin-bottom: 10rpx;
}

.tips-content {
  font-size: 26rpx;
  color: #ff7875;
  line-height: 1.5;
}

.response-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  padding: 20rpx;
  background-color: #f0f9ff;
  border-radius: 10rpx;
  border: 1rpx solid #91d5ff;
}

.monitor-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.monitor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10rpx;
}

.monitor-header text {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.monitor-info {
  margin-top: 10rpx;
  padding-top: 10rpx;
  border-top: 1rpx solid #eee;
}

.monitor-info text {
  font-size: 24rpx;
  color: #999;
}
</style>