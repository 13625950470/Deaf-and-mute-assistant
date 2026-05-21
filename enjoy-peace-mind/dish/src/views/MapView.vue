<template>
  <div class="map-container">
    <div class="search-box">
      <!-- MAC 输入 -->
      <el-input 
        v-model="macAddress" 
        placeholder="请输入设备MAC地址" 
        prefix-icon="Search"
        style="width: 220px;"
      />
      
      <!-- 时间范围选择 -->
      <el-date-picker
        v-model="timeRange"
        type="datetimerange"
        range-separator="至"
        start-placeholder="开始时间"
        end-placeholder="结束时间"
        format="YYYY-MM-DD HH:mm:ss"
        value-format="YYYY-MM-DD HH:mm:ss"
        style="width: 360px; margin-left: 10px;"
        clearable
      />
      
      <!-- 查询按钮 -->
      <el-button type="primary" @click="searchByMac" style="margin-left: 10px;">查询轨迹</el-button>
    </div>
    <div id="map" ref="mapEl"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDataPage } from '../api/data.js'

/* ---------------- 默认时间配置 ---------------- */
const DEFAULT_START = '2025-11-27 12:00:00'
const DEFAULT_END   = '2025-11-27 13:00:00'

/* ---------------- 响应式数据 ---------------- */
const mapEl = ref(null)
let map = null
const macAddress = ref('') // 可选默认 MAC
const timeRange = ref([])
let movingMarker = null // 移动标记引用

/* ---------------- 生命周期 ---------------- */
onMounted(() => {
  // 设置默认时间范围
  timeRange.value = [DEFAULT_START, DEFAULT_END]

  if (window.BMap) {
    initMap()
  } else {
    window.initMap = initMap
    const script = document.createElement('script')
    script.type = 'text/javascript'
    script.src =
      'https://api.map.baidu.com/api?v=3.0&ak=IhM0WaXECay4JfxJ6jCMZ9gr7YRCEL0s&callback=initMap'
    document.head.appendChild(script)
  }
})

onUnmounted(() => {
  if (map) {
    map.clearOverlays()
    map = null
  }
  if (movingMarker) {
    map?.removeOverlay(movingMarker)
    movingMarker = null
  }
  delete window.initMap
})

/* ================= 坐标转换函数（WGS84/GCJ02 → BD09）================= */
function transformToBd09(lng, lat) {
  const gcj = wgs84ToGcj02(lng, lat)
  return gcj02ToBd09(gcj.lng, gcj.lat)
}

function wgs84ToGcj02(lng, lat) {
  const pi = Math.PI
  const a = 6378245.0
  const ee = 0.006693421622965943

  if (outOfChina(lng, lat)) {
    return { lng, lat }
  }

  let dlat = transformLat(lng - 105.0, lat - 35.0)
  let dlng = transformLng(lng - 105.0, lat - 35.0)
  const radLat = (lat / 180.0) * pi
  let magic = Math.sin(radLat)
  magic = 1 - ee * magic * magic
  const sqrtMagic = Math.sqrt(magic)
  dlat = (dlat * 180.0) / ((a * (1 - ee)) / (magic * sqrtMagic) * pi)
  dlng = (dlng * 180.0) / (a / sqrtMagic * Math.cos(radLat) * pi)
  const mgLat = lat + dlat
  const mgLng = lng + dlng
  return { lng: mgLng, lat: mgLat }
}

function gcj02ToBd09(lng, lat) {
  const x_pi = (3.14159265358979324 * 3000.0) / 180.0
  const z = Math.sqrt(lng * lng + lat * lat) + 0.00002 * Math.sin(lat * x_pi)
  const theta = Math.atan2(lat, lng) + 0.000003 * Math.cos(lng * x_pi)
  const bdLng = z * Math.cos(theta) + 0.0065
  const bdLat = z * Math.sin(theta) + 0.006
  return { lng: bdLng, lat: bdLat }
}

function outOfChina(lng, lat) {
  return lng < 72.004 || lng > 137.8347 || lat < 0.8293 || lat > 55.8271
}

function transformLat(x, y) {
  let ret = -100.0 + 2.0 * x + 3.0 * y + 0.2 * y * y + 0.1 * x * y + 0.2 * Math.sqrt(Math.abs(x))
  ret += (20.0 * Math.sin(6.0 * x * Math.PI) + 20.0 * Math.sin(2.0 * x * Math.PI)) * 2.0 / 3.0
  ret += (20.0 * Math.sin(y * Math.PI) + 40.0 * Math.sin(y / 3.0 * Math.PI)) * 2.0 / 3.0
  ret += (160.0 * Math.sin(y / 12.0 * Math.PI) + 320 * Math.sin(y * Math.PI / 30.0)) * 2.0 / 3.0
  return ret
}

function transformLng(x, y) {
  let ret = 300.0 + x + 2.0 * y + 0.1 * x * x + 0.1 * x * y + 0.1 * Math.sqrt(Math.abs(x))
  ret += (20.0 * Math.sin(6.0 * x * Math.PI) + 20.0 * Math.sin(2.0 * x * Math.PI)) * 2.0 / 3.0
  ret += (20.0 * Math.sin(x * Math.PI) + 40.0 * Math.sin(x / 3.0 * Math.PI)) * 2.0 / 3.0
  ret += (150.0 * Math.sin(x / 12.0 * Math.PI) + 300.0 * Math.sin(x / 30.0 * Math.PI)) * 2.0 / 3.0
  return ret
}

/* ---------------- 工具函数 ---------------- */
function clearMapOverlays() {
  if (map) map.clearOverlays()
  if (movingMarker) {
    map.removeOverlay(movingMarker)
    movingMarker = null
  }
}

// 🚗 动画：小车沿轨迹移动
function animateMarkerAlongPath(points, durationPerSegment = 2000) {
  if (!points || points.length < 2 || !map) return

  const carIcon = new BMap.Icon(
    'https://cdn.jsdelivr.net/npm/@vant/assets/icon-car.png',
    new BMap.Size(32, 32),
    { anchor: new BMap.Size(16, 16) }
  )

  if (movingMarker) map.removeOverlay(movingMarker)

  movingMarker = new BMap.Marker(points[0], { icon: carIcon })
  map.addOverlay(movingMarker)

  let i = 0

  const move = () => {
    if (i >= points.length - 1) return

    const start = points[i]
    const end = points[i + 1]
    const startTime = Date.now()
    const duration = durationPerSegment

    const step = () => {
      const t = Math.min((Date.now() - startTime) / duration, 1)
      const lng = start.lng + (end.lng - start.lng) * t
      const lat = start.lat + (end.lat - start.lat) * t
      movingMarker.setPosition(new BMap.Point(lng, lat))

      if (t < 1) {
        setTimeout(step, 50)
      } else {
        i++
        setTimeout(move, 300)
      }
    }

    step()
  }

  move()
}

/* ---------------- 查询轨迹 ---------------- */
async function searchByMac() {
  const mac = macAddress.value.trim()
  if (!mac) {
    ElMessage.warning('请输入MAC地址')
    return
  }

  // 兜底：如果用户清空了时间选择器，则恢复默认
  if (!timeRange.value || timeRange.value.length !== 2 || !timeRange.value[0]) {
    timeRange.value = [DEFAULT_START, DEFAULT_END]
  }

  let [startTime, endTime] = timeRange.value

  // 检查时间跨度是否超过 2 小时
  const start = new Date(startTime)
  const end = new Date(endTime)
  const diffHours = (end - start) / (1000 * 60 * 60)

  if (diffHours > 2) {
    ElMessage.warning(`时间范围超过2小时，自动缩小至默认轨迹时段`)
    startTime = DEFAULT_START
    endTime = DEFAULT_END
    timeRange.value = [startTime, endTime] // 同步回 UI
  }

  console.log('=== 最终查询时间 ===', { startTime, endTime })

  try {
    const res = await getDataPage({
      pageNum: 1,
      pageSize: 1000,
      macaddress: mac,
      startTime,
      endTime
    })

    if (res.code === 200) {
      const records = res.data?.records || []
      if (!records || records.length === 0) {
        ElMessage.warning('未查询到轨迹数据')
        clearMapOverlays()
        return
      }

      // 按时间升序排列（假设后端按 DESC 返回）
      records.sort((a, b) => new Date(a.createTime) - new Date(b.createTime))

      // 转换坐标并过滤无效点
      const points = records
        .filter(item => item.lon != null && item.lat != null)
        .map(item => {
          const { lng, lat } = transformToBd09(item.lon, item.lat)
          return new BMap.Point(lng, lat)
        })

      if (points.length === 0) {
        ElMessage.warning('数据中无有效地理坐标')
        clearMapOverlays()
        return
      }

      clearMapOverlays()

      // 绘制轨迹线
      const polyline = new BMap.Polyline(points, {
        strokeColor: '#1989FA',
        strokeWeight: 5,
        strokeOpacity: 0.8
      })
      map.addOverlay(polyline)

      // 起终点标记
      const startMarker = new BMap.Marker(points[0], {
        icon: new BMap.Icon(
          'http://api.map.baidu.com/lbsapi/createmap/images/marker_green.png',
          new BMap.Size(20, 25)
        )
      })
      const endMarker = new BMap.Marker(points[points.length - 1], {
        icon: new BMap.Icon(
          'http://api.map.baidu.com/lbsapi/createmap/images/marker_red.png',
          new BMap.Size(20, 25)
        )
      })
      map.addOverlay(startMarker)
      map.addOverlay(endMarker)

      // 自适应视野
      const bounds = new BMap.Bounds()
      points.forEach(p => bounds.extend(p))
      map.setViewport(bounds)

      // 开始动画
      animateMarkerAlongPath(points, 1500)

    } else {
      ElMessage.error(res.message || '查询失败')
    }
  } catch (error) {
    console.error('查询轨迹出错:', error)
    ElMessage.error('网络请求失败，请检查控制台')
  }
}

/* ---------------- 初始化地图 ---------------- */
function initMap() {
  if (!mapEl.value) return
  const dom = mapEl.value.$el || mapEl.value
  map = new BMap.Map(dom)
  map.centerAndZoom(new BMap.Point(116.404, 39.915), 12)
  map.addControl(new BMap.NavigationControl())
  map.addControl(new BMap.ScaleControl())
  map.addControl(new BMap.OverviewMapControl())
  map.enableScrollWheelZoom(true)
  map.enableDragging(true)
}
</script>

<style scoped>
.map-container {
  width: 100%;
  height: 100vh;
  overflow: hidden;
  position: relative;
}

.search-box {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 100;
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.95);
  padding: 12px;
  border-radius: 6px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  gap: 10px;
}

#map {
  width: 100%;
  height: 100%;
}
</style>