<template>
  <view class="environment-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="message">请先登录后查看环境数据</view>
      <button class="login-btn" @click="navigateToLogin">去登录</button>
    </view>

    <view v-else class="logged-in">
      <!-- 实时环境数据 -->
      <view class="real-time-data">
        <view class="section-title">实时环境数据</view>

        <view class="data-cards">
          <view class="data-card temperature">
            <view class="card-header">
              <view class="icon">🌡️</view>
              <view class="title">温度</view>
            </view>
            <view class="card-body">
              <view class="value">{{ currentData.temperature || '--' }}°C</view>
              <view class="status" :class="temperatureStatus">
                {{ getTemperatureStatusText() }}
              </view>
            </view>
          </view>

          <view class="data-card humidity">
            <view class="card-header">
              <view class="icon">💧</view>
              <view class="title">湿度</view>
            </view>
            <view class="card-body">
              <view class="value">{{ currentData.humidity || '--' }}%</view>
              <view class="status" :class="humidityStatus">
                {{ getHumidityStatusText() }}
              </view>
            </view>
          </view>

          <view class="data-card luminance">
            <view class="card-header">
              <view class="icon">💡</view>
              <view class="title">光照</view>
            </view>
            <view class="card-body">
              <view class="value">{{ currentData.luminance || '--' }} lux</view>
              <view class="status" :class="luminanceStatus">
                {{ getLuminanceStatusText() }}
              </view>
            </view>
          </view>
        </view>

        <view class="update-time">
          最后更新: {{ formatUpdateTime() }}
        </view>
      </view>

      <!-- 数据刷新按钮 -->
      <button 
        class="refresh-btn" 
        :loading="refreshing" 
        @click="refreshData"
      >
        刷新数据
      </button>

      <!-- 历史数据图表 -->
      <view class="history-data">
        <view class="section-title">历史数据</view>

        <view class="time-range-selector">
          <view 
            v-for="range in timeRanges" 
            :key="range.value"
            :class="['range-item', selectedRange === range.value ? 'active' : '']"
            @click="handleRangeChange(range.value)"
          >
            {{ range.label }}
          </view>
        </view>

        <!-- 数据条数选择器 -->
        <view class="limit-selector">
          <view class="selector-label">显示条数：</view>
          <view 
            v-for="limit in dataLimits" 
            :key="limit.value"
            :class="['limit-item', selectedLimit === limit.value ? 'active' : '']"
            @click="handleLimitChange(limit.value)"
          >
            {{ limit.label }}
          </view>
        </view>

        <!-- 图表容器 -->
        <view class="chart-container">
          <canvas
            canvas-id="environment-chart-canvas"
            id="environment-chart-canvas"
            class="chart-canvas"
            style="width: 300px;height: 150px;"
          ></canvas>
        </view>

        <!-- 历史数据列表 -->
        <view class="history-list" v-if="historyData.length > 0">
          <view class="list-header">
            <view class="header-time">时间</view>
            <view class="header-temp">温度</view>
            <view class="header-humidity">湿度</view>
            <view class="header-illum">光照</view>
          </view>
          <scroll-view scroll-y class="list-content">
            <view 
              v-for="(item, index) in historyData" 
              :key="index"
              class="list-item"
            >
              <view class="item-time">{{ formatTime(item.utcdate) }}</view>
              <view class="item-temp">{{ item.temperature }}°C</view>
              <view class="item-humidity">{{ item.humidity }}%</view>
              <view class="item-illum">{{ item.luminance }} lux</view>
            </view>
          </scroll-view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'

const echarts = require('@/static/js/echarts.min.js');

export default {
  data() {
    return {
      refreshing: false,
      selectedRange: '24h',
      selectedLimit: 10,
      timeRanges: [
        { label: '24小时', value: '24h' },
        { label: '7天', value: '7d' },
        { label: '30天', value: '30d' }
      ],
      dataLimits: [
        { label: '10条', value: 10 },
        { label: '20条', value: 20 }
      ],
      refreshTimer: null,
      refreshInterval: 2000, // 每 2 秒刷新一次

      chart: null
    }
  },
  computed: {
    ...mapGetters('auth', ['isLoggedIn']),
    ...mapGetters('environment', ['currentData', 'historyData']),
    temperatureStatus() {
      const temp = this.currentData.temperature
      if (temp == null) return ''
      if (temp < 18) return 'low'
      if (temp > 28) return 'high'
      return 'normal'
    },
    humidityStatus() {
      const humidity = this.currentData.humidity
      if (humidity == null) return ''
      if (humidity < 30) return 'low'
      if (humidity > 60) return 'high'
      return 'normal'
    },
    luminanceStatus() {
      const illum = this.currentData.luminance
      if (illum == null) return ''
      if (illum < 500) return 'low'
      if (illum > 2000) return 'high'
      return 'normal'
    }
  },
  onLoad() {
    if (this.isLoggedIn) {
      this.fetchData()
    }
  },
  onShow() {
    if (this.isLoggedIn) {
      if (!this.currentData.utcdate) {
        this.fetchData()
      }
      this.startAutoRefresh()
      setTimeout(() => {
        this.initChart()
      }, 300)
    }
  },
  onHide() {
    this.clearAutoRefresh()
    this.destroyChart()
  },
  onUnload() {
    this.clearAutoRefresh()
    this.destroyChart()
  },
  methods: {
    ...mapActions('environment', ['fetchCurrentData', 'fetchHistoryData']),
    navigateToLogin() {
      uni.navigateTo({ url: '/pages/auth/login' })
    },
    async fetchData() {
      await this.fetchCurrentData()
      this.fetchHistoryData({ range: this.selectedRange, limit: this.selectedLimit })
    },
    handleRangeChange(value) {
      this.selectedRange = value
      this.fetchHistoryData({ range: value, limit: this.selectedLimit })
    },
    handleLimitChange(value) {
      this.selectedLimit = value
      this.fetchHistoryData({ range: this.selectedRange, limit: value })
    },
    startAutoRefresh() {
      this.clearAutoRefresh()
      this.refreshTimer = setInterval(async () => {
        if (this.isLoggedIn && !this.refreshing) {
          try {
            this.refreshing = true
            await this.fetchCurrentData()
          } catch (error) {
            console.error('自动刷新失败:', error)
          } finally {
            this.refreshing = false
          }
        }
      }, this.refreshInterval)
    },
    clearAutoRefresh() {
      if (this.refreshTimer) {
        clearInterval(this.refreshTimer)
        this.refreshTimer = null
      }
    },
    async refreshData() {
      try {
        this.refreshing = true
        await this.fetchCurrentData()
        uni.showToast({ title: '数据已刷新', icon: 'success' })
      } catch (error) {
        uni.showToast({ title: '刷新失败', icon: 'none' })
      } finally {
        this.refreshing = false
      }
    },
    getTemperatureStatusText() {
      switch (this.temperatureStatus) {
        case 'low': return '偏低'
        case 'high': return '偏高'
        case 'normal': return '适宜'
        default: return ''
      }
    },
    getHumidityStatusText() {
      switch (this.humidityStatus) {
        case 'low': return '干燥'
        case 'high': return '潮湿'
        case 'normal': return '适宜'
        default: return ''
      }
    },
    getLuminanceStatusText() {
      switch (this.luminanceStatus) {
        case 'low': return '较暗'
        case 'high': return '明亮'
        case 'normal': return '适宜'
        default: return ''
      }
    },
    formatUpdateTime() {
      return this.currentData.utcdate ? this.formatTime(this.currentData.utcdate) : '暂无数据'
    },
    formatTime(utcdate) {
      if (!utcdate) return ''
      if (Array.isArray(utcdate) && utcdate.length >= 6) {
        const [, , , h, m, s] = utcdate
        return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
      }
      const d = new Date(utcdate)
      return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
    },
    formatTimeForChart(utcdate) {
      if (!utcdate) return '--'
      if (Array.isArray(utcdate)) {
        const [, , , h, m] = utcdate
        return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`
      }
      const d = new Date(utcdate)
      return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
    },

    // ========== 图表方法 ==========
    initChart() {
      const query = uni.createSelectorQuery().in(this);
      query.select('#environment-chart-canvas')
        .boundingClientRect() // 获取布局尺寸（单位：px）
        .exec((rectRes) => {
          if (!rectRes[0]) return;
          const { width, height } = rectRes[0];

          const nodeQuery = uni.createSelectorQuery().in(this);
          nodeQuery.select('#environment-chart-canvas')
            .fields({ node: true })
            .exec((nodeRes) => {
              if (!nodeRes[0]) return;

              const canvas = nodeRes[0].node;
              const ctx = canvas.getContext('2d');
              const dpr = uni.getSystemInfoSync().pixelRatio;

              // 设置物理像素
              canvas.width = width * dpr;
              canvas.height = height * dpr;
              ctx.scale(dpr, dpr);

              // 初始化 ECharts
              this.chart = echarts.init(canvas, null, {
                width,
                height,
                devicePixelRatio: dpr
              });

              this.setEChartsOption(this.chart);

              // 隐藏 tooltip
              canvas.addEventListener('touchstart', () => {
                this.chart?.dispatchAction({ type: 'hideTip' });
              });
            });
        });
    },

setEChartsOption(chart) {
  const times = this.historyData.map(item => this.formatTimeForChart(item.utcdate));
  const temps = this.historyData.map(item => parseFloat(item.temperature) || 0);
  const hums = this.historyData.map(item => parseFloat(item.humidity) || 0);
  const illums = this.historyData.map(item => parseFloat(item.luminance) || 0);

  const option = {
    title: {
      text: '环境数据趋势',
      left: 'center',
      textStyle: { fontSize: 12 }
    },
    tooltip: { 
      trigger: 'axis',
      axisPointer: { type: 'cross' },
      textStyle: { fontSize: 10 }
    },
    legend: { 
      data: ['温度 (°C)', '湿度 (%)', '光照 (lux)'],
      bottom: '2%',
      textStyle: { fontSize: 9 }
    },
    grid: {
      left: '8%',
      right: '12%',
      bottom: '20%',
      top: '15%',
      containLabel: true
    },
    xAxis: { 
      type: 'category', 
      data: times,
      boundaryGap: false,
      axisLabel: { fontSize: 9 }
    },
    yAxis: [
      {
        type: 'value',
        name: '温/湿',
        nameTextStyle: { fontSize: 10 },
        axisLabel: { fontSize: 9 },
        min: 0,
        max: 100, // 👈 固定温湿度范围为 0~100
        position: 'left'
      },
      {
        type: 'value',
        name: '光照(lux)',
        nameTextStyle: { fontSize: 10 },
        axisLabel: { fontSize: 9 },
        min: 0,
        max: 5000, // 👈 可根据实际数据调整
        position: 'right'
      }
    ],
    series: [
      { 
        name: '温度 (°C)', 
        type: 'line', 
        yAxisIndex: 0, // 使用左轴
        data: temps, 
        smooth: true,
        symbolSize: 3,
        lineStyle: { color: '#FF9500' } // 颜色区分
      },
      { 
        name: '湿度 (%)', 
        type: 'line', 
        yAxisIndex: 0, // 使用左轴
        data: hums, 
        smooth: true,
        symbolSize: 3,
        lineStyle: { color: '#007AFF' }
      },
      { 
        name: '光照 (lux)', 
        type: 'line', 
        yAxisIndex: 1, // 使用右轴
        data: illums, 
        smooth: true,
        symbolSize: 3,
        lineStyle: { color: '#FFCC00' }
      }
    ]
  };
  chart.setOption(option);
}
},

    updateChart() {
      if (!this.chart || !this.historyData || this.historyData.length === 0) return;
      this.chart.setOption({
        xAxis: {
          data: this.historyData.map(item => this.formatTimeForChart(item.utcdate))
        },
        series: [
          { data: this.historyData.map(item => parseFloat(item.temperature) || 0) },
          { data: this.historyData.map(item => parseFloat(item.humidity) || 0) },
          { data: this.historyData.map(item => parseFloat(item.luminance) || 0) }
        ]
      });
    },

    destroyChart() {
      if (this.chart) {
        this.chart.dispose();
        this.chart = null;
      }
  },
  watch: {
    historyData: {
      handler() {
        if (this.chart && this.historyData.length > 0) {
          this.$nextTick(() => {
            this.updateChart();
          });
        }
      },
      deep: true
    }
  }
}
</script>

<style scoped>
.environment-container {
  padding: 10rpx;
  min-height: 10px;
  background-color: #f5f5f5;
}
/* style */
.environment-wrapper {
  transform: scale(0.92);
  transform-origin: top left;
  width: 100vw;
  min-height: 100vh;
  overflow: hidden;
}
/* .environment-container 保持原样，去掉可能的 fixed 宽高限制 */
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

.section-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
}

.real-time-data {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.data-cards {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-bottom: 20rpx;
}

.data-card {
  border-radius: 15rpx;
  padding: 25rpx;
  background-color: #f8f8f8;
}

.data-card.temperature { border-left: 8rpx solid #FF9500; }
.data-card.humidity { border-left: 8rpx solid #007AFF; }
.data-card.luminance { border-left: 8rpx solid #FFCC00; }

.card-header {
  display: flex;
  align-items: center;
  margin-bottom: 15rpx;
}

.card-header .icon {
  font-size: 40rpx;
  margin-right: 15rpx;
}

.card-header .title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.card-body {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-body .value {
  font-size: 48rpx;
  font-weight: bold;
  color: #333;
}

.status {
  padding: 8rpx 20rpx;
  border-radius: 15rpx;
  font-size: 24rpx;
}

.status.normal { background-color: #E8F5E9; color: #4CAF50; }
.status.low { background-color: #E3F2FD; color: #2196F3; }
.status.high { background-color: #FFEBEE; color: #F44336; }

.update-time {
  font-size: 24rpx;
  color: #999;
  text-align: right;
}

.refresh-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 32rpx;
  height: 80rpx;
  border-radius: 40rpx;
  margin-bottom: 30rpx;
}

.history-data {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
}

.time-range-selector {
  display: flex;
  background-color: #f8f8f8;
  border-radius: 10rpx;
  padding: 10rpx;
  margin-bottom: 20rpx;
}

.limit-selector {
  display: flex;
  align-items: center;
  margin-bottom: 30rpx;
}

.selector-label {
  font-size: 28rpx;
  color: #666;
  margin-right: 20rpx;
}

.limit-item {
  padding: 10rpx 25rpx;
  margin-right: 15rpx;
  font-size: 28rpx;
  color: #666;
  border-radius: 15rpx;
  border: 1rpx solid #e0e0e0;
  transition: all 0.3s;
}

.limit-item.active {
  background-color: #007AFF;
  color: #fff;
  border-color: #007AFF;
}

.range-item {
  flex: 1;
  text-align: center;
  padding: 15rpx 0;
  font-size: 28rpx;
  color: #666;
  border-radius: 8rpx;
  transition: all 0.3s;
}

.range-item.active {
  background-color: #007AFF;
  color: #fff;
}

/* 关键：图表容器使用 px */
.chart-container {
  width: 100%;
  height: 180px; /* 减小图表高度 */
  margin: 20rpx 0;
  background-color: #fff;
  border-radius: 12rpx;
  overflow: hidden;
}

.chart-canvas {
  width: 100%;
  height: 100%; /* 占满容器 */
  display: block;
}

.history-list {
  border-radius: 15rpx;
  overflow: hidden;
  border: 1rpx solid #e0e0e0;
  margin-top: 20rpx;
}

.list-header {
  display: flex;
  background-color: #f8f8f8;
  padding: 20rpx;
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  border-bottom: 1rpx solid #e0e0e0;
}

.list-content {
  max-height: 400rpx;
}

.list-item {
  display: flex;
  padding: 20rpx;
  font-size: 28rpx;
  color: #666;
  border-bottom: 1rpx solid #f0f0f0;
}

.list-item:last-child {
  border-bottom: none;
}

.header-time, .item-time { flex: 2; }
.header-temp, .item-temp,
.header-humidity, .item-humidity,
.header-illum, .item-illum {
  flex: 1;
  text-align: center;
}
</style>