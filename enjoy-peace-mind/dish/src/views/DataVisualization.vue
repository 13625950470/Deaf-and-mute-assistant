<template>
  <div class="data-visualization-container">
    <h2 class="page-title">数据可视化</h2>

    <el-card class="search-card">
      <div class="search-container">
        <el-radio-group v-model="dataSource" size="large" style="margin-right: 20px;">
          <el-radio-button label="api">后端API</el-radio-button>
          <el-radio-button label="local">本地知识库</el-radio-button>
        </el-radio-group>
        <el-input 
          v-model="macAddress" 
          placeholder="请输入设备MAC地址（可选）" 
          prefix-icon="Search"
          clearable
          style="width: 280px; margin-right: 16px;"
        />
        <el-select 
          v-model="dataLimit" 
          placeholder="数据量" 
          style="width: 110px; margin-right: 16px;"
        >
          <el-option :value="20" label="20条" />
          <el-option :value="50" label="50条" />
          <el-option :value="100" label="100条" />
        </el-select>
        <el-button type="primary" @click="loadData" :loading="loading">加载数据</el-button>
      </div>
    </el-card>

    <div v-if="data.length > 0" class="charts-container">
      <!-- 统计卡片 -->
      <el-row :gutter="16" class="stats-row">
        <el-col :xs="12" :sm="6" :md="6" :lg="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-label">数据总量</div>
              <div class="stat-value">{{ data.length }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6" :md="6" :lg="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-label">平均温度</div>
              <div class="stat-value">{{ avgTemperature.toFixed(1) }}°C</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6" :md="6" :lg="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-label">平均湿度</div>
              <div class="stat-value">{{ avgHumidity.toFixed(1) }}%</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6" :md="6" :lg="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-label">平均亮度</div>
              <div class="stat-value">{{ avgLuminance.toFixed(0) }} lux</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 温湿度曲线图 -->
      <el-card class="chart-card mt-16">
        <template #header>
          <span class="chart-title">温湿度变化趋势</span>
        </template>
        <div ref="tempHumidityChartRef" class="chart-container"></div>
      </el-card>

      <!-- 亮度柱状图 -->
      <el-card class="chart-card mt-16">
        <template #header>
          <span class="chart-title">亮度分布</span>
        </template>
        <div ref="luminanceChartRef" class="chart-container"></div>
      </el-card>

      <!-- 数据表格 -->
      <el-card class="table-card mt-16">
        <template #header>
          <span class="chart-title">原始数据</span>
        </template>
        <el-table :data="data" border max-height="400" style="width: 100%">
          <el-table-column prop="temperature" label="温度" width="100" align="center">
            <template #default="{ row }">{{ row.temperature }} °C</template>
          </el-table-column>
          <el-table-column prop="humidity" label="湿度" width="100" align="center">
            <template #default="{ row }">{{ row.humidity }} %</template>
          </el-table-column>
          <el-table-column prop="luminance" label="亮度" width="120" align="center">
            <template #default="{ row }">{{ row.luminance }} lux</template>
          </el-table-column>
          <el-table-column prop="utcdate" label="采集时间" min-width="170" align="center">
            <template #default="{ row }">{{ formatDateTime(row.utcdate) }}</template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <div v-else class="empty-state">
      <el-empty description="暂无数据" v-if="!loading" />
      <el-skeleton :rows="8" animated v-else />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getLastNData } from '../api/data.js'
import * as libraryApi from '../api/library.js'

// 响应式数据
const dataSource = ref('api') // 'api' 或 'local'
const macAddress = ref('')
const dataLimit = ref(20)
const data = ref([])
const loading = ref(false)

// 图表引用
const tempHumidityChartRef = ref(null)
const luminanceChartRef = ref(null)

// 图表实例
let tempHumidityChart = null
let luminanceChart = null

// 计算属性
const avgTemperature = computed(() => {
  if (!data.value.length) return 0
  return data.value.reduce((sum, item) => sum + (Number(item.temperature) || 0), 0) / data.value.length
})

const avgHumidity = computed(() => {
  if (!data.value.length) return 0
  return data.value.reduce((sum, item) => sum + (Number(item.humidity) || 0), 0) / data.value.length
})

const avgLuminance = computed(() => {
  if (!data.value.length) return 0
  return data.value.reduce((sum, item) => sum + (Number(item.luminance) || 0), 0) / data.value.length
})

// 时间格式化（兼容数组 [年,月,日,时,分,秒]）
const formatDateTime = (dateTime) => {
  if (!dateTime) return '—'
  if (Array.isArray(dateTime) && dateTime.length >= 6) {
    const [y, m, d, h, min, s] = dateTime
    const date = new Date(y, m - 1, d, h, min, s)
    return isNaN(date.getTime()) ? '无效时间' : date.toLocaleString('zh-CN')
  }
  const d = new Date(dateTime)
  return isNaN(d.getTime()) ? String(dateTime) : d.toLocaleString('zh-CN')
}

// 从本地知识库加载数据
const loadDataFromLocal = async () => {
  try {
    const res = await libraryApi.getLibraryList()
    if (res?.data && Array.isArray(res.data)) {
      // 从知识库文档中提取和转换数据
      // 这里需要根据实际的知识库文档格式进行调整
      const convertedData = res.data.map(doc => {
        // 假设文档中包含温度、湿度、亮度等数据
        // 实际实现需要根据文档结构进行调整
        return {
          temperature: doc.temperature || Math.random() * 10 + 20, // 模拟数据
          humidity: doc.humidity || Math.random() * 30 + 40, // 模拟数据
          luminance: doc.luminance || Math.random() * 500 + 100, // 模拟数据
          utcdate: doc.createTime || new Date(),
          macaddress: doc.macaddress || 'local'
        }
      }).slice(0, dataLimit.value)
      
      data.value = macAddress.value.trim()
        ? convertedData.filter(item => item.macaddress?.toString().trim() === macAddress.value.trim())
        : convertedData
      
      return true
    }
    return false
  } catch (error) {
    console.error('从本地知识库获取数据失败:', error)
    return false
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    let success = false
    
    if (dataSource.value === 'local') {
      // 从本地知识库加载数据
      success = await loadDataFromLocal()
      if (!success) {
        ElMessage.warning('从本地知识库未获取到有效数据，尝试从后端API加载')
        //  fallback到后端API
        const res = await getLastNData(dataLimit.value)
        if (res?.data && Array.isArray(res.data)) {
          data.value = macAddress.value.trim()
            ? res.data.filter(item => item.macaddress?.toString().trim() === macAddress.value.trim())
            : res.data
          success = true
        }
      }
    } else {
      // 从后端API加载数据
      const res = await getLastNData(dataLimit.value)
      if (res?.data && Array.isArray(res.data)) {
        data.value = macAddress.value.trim()
          ? res.data.filter(item => item.macaddress?.toString().trim() === macAddress.value.trim())
          : res.data
        success = true
      }
    }
    
    if (success) {
      updateCharts()
    } else {
      data.value = []
      ElMessage.warning('未获取到有效数据')
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('获取数据失败，请稍后重试')
    data.value = []
  } finally {
    loading.value = false
  }
}

// 初始化图表
const initCharts = () => {
  const tryInit = (retry = 0) => {
    if (tempHumidityChartRef.value && !tempHumidityChart) {
      tempHumidityChart = echarts.init(tempHumidityChartRef.value)
      setTempHumidityOption()
    }
    if (luminanceChartRef.value && !luminanceChart) {
      luminanceChart = echarts.init(luminanceChartRef.value)
      setLuminanceOption()
    }

    if (!tempHumidityChart || !luminanceChart) {
      if (retry < 3) setTimeout(() => tryInit(retry + 1), 100)
      else console.warn('图表初始化失败')
    }
  }
  tryInit()
}

const setTempHumidityOption = () => {
  tempHumidityChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['温度', '湿度'], top: 10 },
    grid: { left: 40, right: 40, bottom: 40, top: 60, containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: [] },
    yAxis: [
      { type: 'value', name: '温度 (°C)', axisLabel: { formatter: '{value}°C' } },
      { type: 'value', name: '湿度 (%)', axisLabel: { formatter: '{value}%' }, position: 'right' }
    ],
    series: [
      { name: '温度', type: 'line', smooth: true, lineStyle: { width: 2, color: '#fa541c' }, areaStyle: { opacity: 0.1 } },
      { name: '湿度', type: 'line', smooth: true, yAxisIndex: 1, lineStyle: { width: 2, color: '#13c2c2' }, areaStyle: { opacity: 0.1 } }
    ]
  })
}

const setLuminanceOption = () => {
  luminanceChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 40, right: 20, bottom: 40, top: 40, containLabel: true },
    xAxis: { type: 'category', data: [], axisLabel: { rotate: 30 } },
    yAxis: { type: 'value', name: '亮度 (lux)' },
    series: [{
      name: '亮度',
      type: 'bar',
      barWidth: '60%',
      itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: '#52c41a' },
        { offset: 1, color: '#b7eb8f' }
      ]) }
    }]
  })
}

// 更新图表
const updateCharts = () => {
  if (!data.value.length) return

  // 若图表未初始化，先初始化
  if (!tempHumidityChart || !luminanceChart) {
    initCharts()
    setTimeout(() => updateCharts(), 100)
    return
  }

  const times = data.value.map(item => formatDateTime(item.utcdate))
  const temps = data.value.map(item => Number(item.temperature) || 0)
  const hums = data.value.map(item => Number(item.humidity) || 0)
  const lumis = data.value.map(item => Number(item.luminance) || 0)

  // 温湿度图
  tempHumidityChart.setOption({
    xAxis: { data: times },
    series: [{ data: temps }, { data: hums }]
  })

  // 亮度图（最多显示最近30条）
  const n = Math.min(times.length, 30)
  luminanceChart.setOption({
    xAxis: { data: times.slice(-n) },
    series: [{ data: lumis.slice(-n) }]
  })
}

const handleResize = () => {
  tempHumidityChart?.resize()
  luminanceChart?.resize()
}

onMounted(async () => {
  await nextTick()
  initCharts()
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  tempHumidityChart?.dispose()
  luminanceChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.data-visualization-container {
  padding: 20px;
}
.page-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #1f2329;
}
.search-card {
  margin-bottom: 20px;
}
.search-container {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.stats-row {
  margin-bottom: 20px;
}
.stat-card {
  height: 100%;
}
.stat-content {
  text-align: center;
  padding: 16px 0;
}
.stat-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 6px;
}
.stat-value {
  font-size: 22px;
  font-weight: 600;
  color: #1d39c4;
}
.chart-card {
  border-radius: 8px;
}
.chart-title {
  font-weight: 600;
  color: #1f2329;
}
.chart-container {
  height: 360px;
  width: 100%;
}
.table-card {
  border-radius: 8px;
}
.mt-16 {
  margin-top: 16px;
}
.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  background-color: #fafafa;
  border-radius: 8px;
}
</style>