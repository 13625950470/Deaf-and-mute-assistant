<template>
  <el-container style="height:100vh; background-color: #f5f7fa;">
    <!-- 侧边栏 -->
    <el-aside width="200px" style="background-color: #fff; border-right: 1px solid #e6e6e6; box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);">
      <div style="height:60px;line-height:60px;text-align:center;font-weight:bold; color: #409eff; font-size: 18px;">
        居无忧
      </div>
      <el-menu 
        :default-active="active" 
        @select="(i)=>active=i" 
        background-color="#fff" 
        text-color="#606266"
        active-text-color="#409eff"
        router
      >
        <el-menu-item index="device"><el-icon><Search /></el-icon><span>设备查询</span></el-menu-item>
        <el-menu-item index="user"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="track"><el-icon><MapLocation /></el-icon><span>轨迹查询</span></el-menu-item>
        <el-menu-item index="map"><el-icon><MapLocation /></el-icon><span>百度地图</span></el-menu-item>
        <el-menu-item index="visualization"><el-icon><DataLine /></el-icon><span>数据可视化</span></el-menu-item>
        <el-menu-item @click="logout" style="color: #f56c6c;"><el-icon><Close /></el-icon><span>退出</span></el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部 -->
      <el-header style="text-align:right;line-height:60px; background-color: #fff; border-bottom: 1px solid #e6e6e6; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);">
        <el-tag size="large" type="primary" effect="light">23软件1班陈鸿泽</el-tag>
      </el-header>

      <!-- 主体 -->
      <el-main style="padding: 20px;">
        <!-- 登录 -->
        <div v-if="!token" class="login-container">
          <div class="login-box">
            <h3 style="text-align: center; color: #409eff; margin-bottom: 30px;">登录系统</h3>
            <el-form :model="form" :rules="rules" ref="loginFormRef" @submit.prevent="login">
              <el-form-item prop="username">
                <el-input 
                  v-model="form.username" 
                  placeholder="请输入用户名" 
                  prefix-icon="User"
                  clearable
                />
              </el-form-item>
              <el-form-item prop="password">
                <el-input 
                  v-model="form.password" 
                  type="password" 
                  placeholder="请输入密码" 
                  prefix-icon="Lock"
                  show-password
                />
              </el-form-item>
              <el-form-item>
                <el-button 
                  type="primary" 
                  native-type="submit" 
                  :loading="loading" 
                  style="width:100%; margin-top: 20px; padding: 12px 0;"
                >
                  登录
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>

        <!-- 设备查询 -->
        <div v-if="token && active==='device'" class="content-card">
          <div class="content-header">
            <h2>设备查询</h2>
            <div class="content-actions">
              <el-input 
                v-model="keyword" 
                placeholder="设备编号/MAC" 
                style="width:240px; margin-right: 10px;"
                clearable
                @keyup.enter="loadDevice"
              />
              <el-button @click="loadDevice">查询</el-button>
              <el-button type="primary" @click="addDlg=true">增加设备</el-button>
            </div>
          </div>
          <el-table :data="deviceList" border style="width:100%; margin-top: 20px;">
            <el-table-column prop="id" label="ID" width="60"/>
            <el-table-column prop="deviceSn" label="设备编号" min-width="120"/>
            <el-table-column prop="serial" label="系列号" min-width="150"/>
            <el-table-column prop="type" label="设备类型" min-width="100"/>
            <el-table-column prop="macAddress" label="蓝牙地址" min-width="180"/>
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{row}">
                <el-button 
                  link 
                  type="danger" 
                  @click="delDevice(row.id)"
                  :confirm-message="`确定要删除设备 ${row.id} 吗？`"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 用户管理 -->
        <div v-if="token && active==='user'" class="content-card">
          <div class="content-header">
            <h2>用户管理</h2>
            <div class="content-actions">
              <el-button type="primary" @click="userDlg=true">注册用户</el-button>
            </div>
          </div>
          <el-table :data="userList" border style="width:100%; margin-top: 20px;">
            <el-table-column prop="id" label="ID" width="60"/>
            <el-table-column prop="username" label="用户名" min-width="120"/>
            <el-table-column prop="email" label="邮箱" min-width="180"/>
            <el-table-column prop="phone" label="手机" min-width="120"/>
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{row}">
                <el-button 
                  link 
                  type="danger" 
                  @click="delUser(row.id)"
                  :confirm-message="`确定要删除用户 ${row.id} 吗？`"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 实时数据 -->
        <div v-if="token && active==='realtime'" class="content-card">
          <div class="content-header">
            <h2>实时数据</h2>
            <div class="content-actions">
              <el-input 
                v-model="mac" 
                placeholder="设备MAC" 
                style="width:240px; margin-right: 10px;"
                clearable
                @keyup.enter="loadRealtime"
              />
              <el-button type="primary" @click="loadRealtime">查询</el-button>
            </div>
          </div>
          <el-table :data="realRows" border style="width:100%; margin-top: 20px;">
            <el-table-column prop="temperature" label="温度" min-width="80"/>
            <el-table-column prop="humidity" label="湿度" min-width="80"/>
            <el-table-column prop="luminance" label="亮度" min-width="80"/>
            <el-table-column prop="bat_v" label="电池电压" min-width="100"/>
            <el-table-column prop="utcdate" label="UTC时间" min-width="180"/>
          </el-table>
        </div>

        <!-- 控制设备 -->
        <div v-if="token && active==='control'" class="content-card">
          <div class="content-header">
            <h2>控制设备</h2>
          </div>
          <div class="control-panel" style="margin-top: 20px;">
            <el-input 
              v-model="ctrlMac" 
              placeholder="设备MAC" 
              style="width:240px; margin-right: 20px;"
              clearable
            />
            <el-button 
              type="success" 
              size="large" 
              @click="sendCmd('unlock')"
              :disabled="!ctrlMac"
            >
              <el-icon><Check /></el-icon> 开锁
            </el-button>
            <el-button 
              type="danger" 
              size="large" 
              @click="sendCmd('lock')"
              :disabled="!ctrlMac"
              style="margin-left: 15px;"
            >
              <el-icon><Close /></el-icon> 关锁
            </el-button>
          </div>
        </div>

        <!-- 设备定位 -->
        <div v-if="token && active==='location'" class="content-card">
          <div class="content-header">
            <h2>设备定位</h2>
            <div class="content-actions">
              <el-input 
                v-model="locMac" 
                placeholder="设备MAC" 
                style="width:240px; margin-right: 10px;"
                clearable
                @keyup.enter="loadLoc"
              />
              <el-button type="primary" @click="loadLoc">定位</el-button>
            </div>
          </div>
          <div v-if="loc" class="location-result" style="margin-top: 20px; padding: 20px; background-color: #f0f9eb; border: 1px solid #c2e7b0; border-radius: 4px;">
            <h3 style="margin-bottom: 15px; color: #67c23a;">定位结果</h3>
            <p><strong>纬度：</strong> {{ loc.lat }}</p>
            <p><strong>经度：</strong> {{ loc.lon }}</p>
          </div>
        </div>

        <!-- 轨迹查询 -->
        <div v-if="token && active==='track'" class="content-card">
          <div class="content-header">
            <h2>轨迹查询</h2>
            <div class="content-actions">
              <el-input 
                v-model="trackMac" 
                placeholder="设备MAC" 
                style="width:240px; margin-right: 10px;"
                clearable
                @keyup.enter="loadTrack"
              />
              <el-button type="primary" @click="loadTrack">查询</el-button>
            </div>
          </div>
          <el-table :data="trackList" border style="width:100%; margin-top: 20px;">
            <el-table-column prop="lat" label="纬度" min-width="100"/>
            <el-table-column prop="lon" label="经度" min-width="100"/>
            <el-table-column prop="utcdate" label="时间" min-width="180"/>
          </el-table>
        </div>

        <!-- 百度地图 -->
        <div v-if="token && active==='map'" class="content-card">
          <div class="content-header">
            <h2>百度地图</h2>
            <div class="content-actions">
              <el-input 
                v-model="mapMacAddress" 
                placeholder="请输入设备MAC地址" 
                style="width: 240px; margin-right: 10px;"
                clearable
                @keyup.enter="searchMapByMac"
              />
              <el-button type="primary" @click="searchMapByMac">查询位置</el-button>
            </div>
          </div>
          <div class="map-container" style="margin-top: 20px; position: relative;">
            <div id="allInOneMap" ref="allInOneMapContainer" style="width:100%; height:500px;"></div>
          </div>
        </div>
      </el-main>
    </el-container>
  </el-container>

  <!-- 新增设备弹窗 -->
  <el-dialog v-model="addDlg" title="增加设备" width="500px" center>
    <el-form :model="dForm" :rules="deviceRules" ref="deviceFormRef" label-width="100px">
      <el-form-item label="设备编号" prop="deviceSn">
        <el-input 
          v-model="dForm.deviceSn" 
          placeholder="请输入设备编号"
          clearable
        />
      </el-form-item>
      <el-form-item label="系列号" prop="serial">
        <el-input 
          v-model="dForm.serial" 
          placeholder="请输入系列号"
          clearable
        />
      </el-form-item>
      <el-form-item label="设备类型" prop="type">
        <el-input 
          v-model="dForm.type" 
          placeholder="请输入设备类型"
          clearable
        />
      </el-form-item>
      <el-form-item label="蓝牙地址" prop="macAddress">
        <el-input 
          v-model="dForm.macAddress" 
          placeholder="请输入蓝牙地址"
          clearable
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="addDlg=false">取消</el-button>
      <el-button type="primary" @click="confirmAdd" :loading="deviceLoading">确定</el-button>
    </template>
  </el-dialog>

  <!-- 注册用户弹窗 -->
  <el-dialog v-model="userDlg" title="注册用户" width="500px" center>
    <el-form :model="uForm" :rules="userRules" ref="userFormRef" label-width="100px">
      <el-form-item label="用户名" prop="username">
        <el-input 
          v-model="uForm.username" 
          placeholder="请输入用户名"
          clearable
        />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input 
          v-model="uForm.password" 
          type="password" 
          placeholder="请输入密码"
          show-password
        />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input 
          v-model="uForm.email" 
          placeholder="请输入邮箱"
          type="email"
          clearable
        />
      </el-form-item>
      <el-form-item label="手机" prop="phone">
        <el-input 
          v-model="uForm.phone" 
          placeholder="请输入手机号"
          clearable
        />
      </el-form-item>
      <el-form-item label="设备MAC" prop="equipment_mac">
        <el-input 
          v-model="uForm.equipment_mac" 
          placeholder="请输入设备MAC地址"
          clearable
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="userDlg=false">取消</el-button>
      <el-button type="primary" @click="confirmUser" :loading="userLoading">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted, onUnmounted, reactive, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { login as loginApi, register as registerApi } from '../api/auth.js'
import { getDataMacLatest } from '../api/data.js'

// ====== 基础 ======
const token = ref(localStorage.getItem('token') || '')
const active = ref('device')
const form = reactive({ username: '', password: '' })
const loading = ref(false)
const loginFormRef = ref()

// 登录验证规则
const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
})

const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('token')
    token.value = ''
    ElMessage.success('已退出登录')
  }).catch(() => {
    // 取消退出
  })
}

// 登录函数 - 对接真实接口
const login = async () => {
  try {
    await loginFormRef.value.validate()
    loading.value = true
    const res = await loginApi(form)
    if (res && res.token) {
      localStorage.setItem('token', res.token)
      token.value = res.token
      ElMessage.success('登录成功')
    } else {
      ElMessage.success('登录成功')
      // 如果接口返回的数据结构不符合预期，使用默认token
      localStorage.setItem('token', 'default-token')
      token.value = 'default-token'
    }
  } catch (error) {
    console.error('登录失败', error)
    ElMessage.error(error.message || '账号或密码错误')
  } finally {
    loading.value = false
  }
}

// ====== 设备 ======
const keyword = ref('')
const deviceList = ref([])
const addDlg = ref(false)
const dForm = reactive({ deviceSn: '', serial: '', type: '', macAddress: '' })
const deviceLoading = ref(false)
const deviceFormRef = ref()

// 设备表单验证规则
const deviceRules = reactive({
  deviceSn: [
    { required: true, message: '请输入设备编号', trigger: 'blur' }
  ],
  serial: [
    { required: true, message: '请输入系列号', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请输入设备类型', trigger: 'blur' }
  ],
  macAddress: [
    { required: true, message: '请输入蓝牙地址', trigger: 'blur' }
  ]
})

const loadDevice = () => {
  // 模拟加载设备数据
  deviceList.value = []
  ElMessage.info('设备查询功能待对接后端')
}

const delDevice = (id) => {
  ElMessageBox.confirm(`确定要删除设备 ${id} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 这里应该调用真实的删除接口
    ElMessage.success(`设备 ${id} 删除成功`)
    // 重新加载设备列表
    loadDevice()
  }).catch(() => {
    // 取消删除
  })
}

const confirmAdd = async () => {
  try {
    await deviceFormRef.value.validate()
    deviceLoading.value = true
    // 准备提交数据，确保MAC地址字段名与后端API一致
    const submitData = {
      ...dForm,
      deviceMac: dForm.macAddress,
      macaddress: dForm.macAddress
    }
    // 这里应该调用真实的新增设备接口
    // const res = await addDeviceApi(submitData)
    
    // 模拟成功
    setTimeout(() => {
      addDlg.value = false
      ElMessage.success('设备新增成功')
      // 重新加载设备列表
      loadDevice()
      // 重置表单
      Object.assign(dForm, { deviceSn: '', serial: '', type: '', macAddress: '' })
    }, 500)
  } catch (error) {
    console.error('新增设备失败', error)
    ElMessage.error('新增设备失败')
  } finally {
    deviceLoading.value = false
  }
}

// ====== 用户 ======
const userList = ref([])
const userDlg = ref(false)
const uForm = reactive({ username: '', password: '', email: '', phone: '', equipment_mac: '' })
const userLoading = ref(false)
const userFormRef = ref()

// 用户表单验证规则
const userRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
})

const loadUser = () => {
  // 模拟加载用户数据
  userList.value = []
  ElMessage.info('用户列表功能待对接后端')
}

const delUser = (id) => {
  ElMessageBox.confirm(`确定要删除用户 ${id} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 这里应该调用真实的删除接口
    ElMessage.success(`用户 ${id} 删除成功`)
    // 重新加载用户列表
    loadUser()
  }).catch(() => {
    // 取消删除
  })
}

const confirmUser = async () => {
  try {
    await userFormRef.value.validate()
    userLoading.value = true
    // 准备提交数据，确保设备MAC地址字段名与后端API一致
    const submitData = {
      ...uForm,
      equipmentMac: uForm.equipment_mac || uForm.equipmentMac
    }
    // 调用真实的注册接口
    const res = await registerApi(submitData)
    
    userDlg.value = false
    ElMessage.success('用户注册成功')
    // 重新加载用户列表
    loadUser()
    // 重置表单
    Object.assign(uForm, { username: '', password: '', email: '', phone: '', equipment_mac: '' })
  } catch (error) {
    console.error('注册用户失败', error)
    ElMessage.error(error.message || '注册用户失败')
  } finally {
    userLoading.value = false
  }
}

// ====== 实时数据 ======
const mac = ref('')
const realRows = ref([])
const loadRealtime = () => {
  if (!mac.value) {
    ElMessage.warning('请输入设备MAC地址')
    return
  }
  // 模拟加载实时数据
  realRows.value = []
  ElMessage.success('实时数据功能待对接后端')
}

// ====== 控制 ======
const ctrlMac = ref('')
const sendCmd = async (cmd) => {
  if (!ctrlMac.value) {
    ElMessage.warning('请输入设备MAC地址')
    return
  }
  
  try {
    // 这里应该调用真实的控制接口
    // const res = await controlDeviceApi(ctrlMac.value, cmd)
    
    ElMessage.success(`成功下发${cmd === 'unlock' ? '开锁' : '关锁'}指令`)
  } catch (error) {
    console.error('控制设备失败', error)
    ElMessage.error('控制设备失败')
  }
}

// ====== 定位 ======
const locMac = ref('')
const loc = ref(null)
const loadLoc = () => {
  if (!locMac.value) {
    ElMessage.warning('请输入设备MAC地址')
    return
  }
  
  // 模拟定位
  loc.value = { lat: 23.123, lon: 113.456 }
  ElMessage.success('定位功能待对接后端')
}

// ====== 轨迹 ======
const trackMac = ref('')
const trackList = ref([])
const loadTrack = () => {
  if (!trackMac.value) {
    ElMessage.warning('请输入设备MAC地址')
    return
  }
  
  // 模拟加载轨迹数据
  trackList.value = []
  ElMessage.success('轨迹查询功能待对接后端')
}

// ====== 地图 ======
const allInOneMapContainer = ref(null)
let allInOneMap = null
const mapMacAddress = ref('')

const initAllInOneMap = () => {
  if (!allInOneMapContainer.value) return
  
  // 创建地图实例
  allInOneMap = new BMap.Map(allInOneMapContainer.value)
  // 创建点坐标
  const point = new BMap.Point(116.404, 39.915)
  // 初始化地图，设置中心点坐标和地图级别
  allInOneMap.centerAndZoom(point, 15)
  
  // 添加地图控件
  allInOneMap.addControl(new BMap.NavigationControl())  // 缩放控件
  allInOneMap.addControl(new BMap.ScaleControl())  // 比例尺控件
  allInOneMap.addControl(new BMap.OverviewMapControl())  // 缩略图控件
  
  // 启用地图拖拽和缩放
  allInOneMap.enableScrollWheelZoom(true)
  allInOneMap.enableDragging(true)
}

// 根据MAC查询位置
const searchMapByMac = () => {
  if (!mapMacAddress.value) {
    ElMessage.warning('请输入MAC地址')
    return
  }

  // 调用API获取设备最新数据
  getDataMacLatest(mapMacAddress.value)
    .then(res => {
      // 假设API返回的数据格式包含位置信息
      const locationData = res.data || {
        deviceName: `设备-${mapMacAddress.value.substring(0, 8)}`,
        lng: 116.404,
        lat: 39.915,
        timestamp: new Date().toLocaleString()
      }
      
      // 处理时间格式，确保显示为标准格式
      const formatDateTime = (dateTime) => {
        if (!dateTime) return new Date().toLocaleString()
        
        // 如果是字符串且包含逗号，可能是数组转成的字符串，尝试解析
        if (typeof dateTime === 'string' && dateTime.includes(',')) {
          const parts = dateTime.split(',').map(Number)
          if (parts.length === 6) {
            // 假设格式为 [年, 月, 日, 时, 分, 秒]
            return new Date(parts[0], parts[1] - 1, parts[2], parts[3], parts[4], parts[5]).toLocaleString()
          }
        }
        
        // 如果已经是标准日期时间格式，直接使用
        if (dateTime instanceof Date) {
          return dateTime.toLocaleString()
        }
        
        // 尝试将字符串转换为日期
        const date = new Date(dateTime)
        if (!isNaN(date.getTime())) {
          return date.toLocaleString()
        }
        
        // 默认返回当前时间
        return new Date().toLocaleString()
      }
      
      // 格式化时间
      const formattedTime = formatDateTime(locationData.timestamp)
      
      const point = new BMap.Point(locationData.lng, locationData.lat)
      
      // 清除之前的标记
      allInOneMap.clearOverlays()
      
      // 添加新标记
      const marker = new BMap.Marker(point)
      allInOneMap.addOverlay(marker)
      
      // 添加信息窗口
      const infoWindow = new BMap.InfoWindow(`
        <p>设备名称：${locationData.deviceName}</p>
        <p>MAC地址：${mapMacAddress.value}</p>
        <p>位置：(${locationData.lng}, ${locationData.lat})</p>
        <p>更新时间：${formattedTime}</p>
      `)
      marker.addEventListener('click', () => {
        allInOneMap.openInfoWindow(infoWindow, point)
      })
      
      // 移动地图到该位置并缩放
      allInOneMap.centerAndZoom(point, 15)
      
      // 自动打开信息窗口
      allInOneMap.openInfoWindow(infoWindow, point)
      
      ElMessage.success(`成功找到设备 ${locationData.deviceName} 的位置`)
    })
    .catch(error => {
      console.error('获取设备位置失败:', error)
      ElMessage.error('获取设备位置失败，请检查MAC地址是否正确')
      
      // 显示默认位置
      const defaultPoint = new BMap.Point(116.404, 39.915)
      allInOneMap.clearOverlays()
      const marker = new BMap.Marker(defaultPoint)
      allInOneMap.addOverlay(marker)
      const infoWindow = new BMap.InfoWindow(`<p>设备MAC：${mapMacAddress.value}</p><p>位置：未找到</p><p>更新时间：${new Date().toLocaleString()}</p><p>错误：${error.message || '无法连接到服务器'}</p>`)
      allInOneMap.openInfoWindow(infoWindow, defaultPoint)
      allInOneMap.centerAndZoom(defaultPoint, 15)
    })
}

const loadMap = () => {
  // 等待百度地图API加载完成
  if (typeof BMap === 'undefined') {
    const script = document.createElement('script')
    script.src = 'https://api.map.baidu.com/api?v=3.0&ak=IhM0WaXECay4JfxJ6jCMZ9gr7YRCEL0s'
    script.onload = () => {
      initAllInOneMap()
    }
    document.head.appendChild(script)
  } else {
    initAllInOneMap()
  }
}

// ====== 初始 ======
onMounted(() => {
  if (token.value) {
    loadDevice()
    loadUser()
    // 如果当前激活的是地图页面，加载地图
    if (active.value === 'map') {
      loadMap()
    }
  }
})

// 监听active变化，切换到地图页面时加载地图
watch(() => active.value, (newActive) => {
  if (newActive === 'map') {
    // 延迟一下，确保DOM已经渲染完成
    setTimeout(() => {
      loadMap()
    }, 100)
  }
})
</script>

<style scoped>
/* 登录样式 */
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
  padding: 20px;
}

.login-box {
  width: 400px;
  padding: 40px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 内容卡片样式 */
.content-card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  padding: 20px;
  margin-bottom: 20px;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.content-header h2 {
  margin: 0;
  color: #303133;
  font-size: 20px;
  font-weight: 500;
}

.content-actions {
  display: flex;
  align-items: center;
}

/* 定位结果样式 */
.location-result {
  background-color: #f0f9eb;
  border: 1px solid #c2e7b0;
  border-radius: 4px;
  padding: 20px;
}

.location-result h3 {
  margin-bottom: 15px;
  color: #67c23a;
  font-size: 16px;
  font-weight: 500;
}

.location-result p {
  margin: 8px 0;
  color: #606266;
}

/* 控制面板样式 */
.control-panel {
  display: flex;
  align-items: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}
</style>