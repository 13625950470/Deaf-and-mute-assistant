<template>
  <div class="content-card">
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
        <el-button type="primary" @click="addDevice">增加设备</el-button>
      </div>
    </div>
    <el-table :data="deviceList" border style="width:100%; margin-top: 20px;" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="deviceSn" label="设备编号" min-width="120"/>
      <el-table-column prop="serial" label="系列号" min-width="150"/>
      <el-table-column prop="type" label="设备类型" min-width="100"/>
      <el-table-column prop="macAddress" label="蓝牙地址" min-width="180"/>
      <el-table-column prop="temperature" label="温度" min-width="80"/>
      <el-table-column prop="humidity" label="湿度" min-width="80"/>
      <el-table-column prop="luminance" label="亮度" min-width="80"/>
      <el-table-column prop="batV" label="电池电压" min-width="100"/>
      <el-table-column prop="utcdate" label="更新时间" min-width="150">
        <template #default="scope">
          {{ scope.row.utcdate ? new Date(scope.row.utcdate).toLocaleString() : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="{row}">
          <el-button 
            link 
            @click="editDevice(row)"
            type="primary"
          >
            修改
          </el-button>
          <el-button 
            link 
            type="danger" 
            @click="delDevice(row.id)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/修改设备弹窗 -->
    <el-dialog v-model="addDlg" :title="dialogTitle" width="500px" center>
      <template #header>
        <div class="dialog-header">
          <span>{{ dialogTitle }}</span>
        </div>
      </template>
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
        <!-- 数据字段编辑 -->
        <el-form-item label="温度">
          <el-input 
            v-model="dForm.temperature" 
            placeholder="请输入温度" 
            type="number"
            step="0.1"
            clearable
          />
        </el-form-item>
        <el-form-item label="湿度">
          <el-input 
            v-model="dForm.humidity" 
            placeholder="请输入湿度" 
            type="number"
            step="0.1"
            clearable
          />
        </el-form-item>
        <el-form-item label="亮度">
          <el-input 
            v-model="dForm.luminance" 
            placeholder="请输入亮度" 
            type="number"
            clearable
          />
        </el-form-item>
        <el-form-item label="电池电压">
          <el-input 
            v-model="dForm.batV" 
            placeholder="请输入电池电压" 
            type="number"
            step="0.01"
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDlg=false">取消</el-button>
        <el-button type="primary" @click="confirmAdd" :loading="deviceLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDataPage, deleteData, addData, updateData } from '../api/data.js'

// 设备管理相关
const keyword = ref('')
const deviceList = ref([])
const addDlg = ref(false)
const loading = ref(false)
const isAdd = ref(true)
const dialogTitle = ref('增加设备')
const currentDataId = ref(null)
const dForm = reactive({ 
  deviceSn: '', 
  serial: '', 
  type: '', 
  macAddress: '',
  temperature: null,
  humidity: null,
  luminance: null,
  batV: null
})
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

const loadDevice = async () => {
  try {
    loading.value = true
    const params = {
      pageNum: 1,
      pageSize: 100, // 暂时不做分页，获取所有数据
    }
    
    // 如果有搜索关键词，添加到查询参数中
    if (keyword.value) {
      params.deviceMac = keyword.value
      params.macaddress = keyword.value
    }
    
    const res = await getDataPage(params)
    console.log('设备列表数据', res)
    if (res.data && res.data.records) {
      deviceList.value = res.data.records.map(item => ({
        id: item.id,
        deviceSn: item.id.toString(), // 使用ID作为设备编号
        serial: item.id.toString(), // 使用ID作为系列号
        type: '传感器设备', // 默认设备类型
        macAddress: item.deviceMac || item.macaddress,
        temperature: item.temperature,
        humidity: item.humidity,
        luminance: item.luminance,
        lat: item.lat,
        lon: item.lon,
        spd: item.spd,
        batV: item.batV,
        utcdate: item.utcdate
      }))
      ElMessage.success('设备列表加载成功')
    } else {
      deviceList.value = []
      ElMessage.info('暂无设备数据')
    }
  } catch (error) {
    console.error('加载设备列表失败', error)
    ElMessage.error(error.message || '加载设备列表失败')
    deviceList.value = []
  } finally {
    loading.value = false
  }
}

const delDevice = async (id) => {
  try {
    await ElMessageBox.confirm(`确定要删除设备数据 ${id} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteData(id)
    ElMessage.success(`设备数据 ${id} 删除成功`)
    // 重新加载设备列表
    await loadDevice()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除设备数据失败', error)
      ElMessage.error(error.message || '删除设备数据失败')
    }
  }
}

// 添加设备
const addDevice = () => {
  isAdd.value = true
  dialogTitle.value = '增加设备'
  currentDataId.value = null
  // 重置表单
  Object.assign(dForm, {
    deviceSn: '', 
    serial: '', 
    type: '', 
    macAddress: '',
    temperature: null,
    humidity: null,
    luminance: null,
    batV: null
  })
  addDlg.value = true
}

// 编辑设备
const editDevice = (device) => {
  isAdd.value = false
  dialogTitle.value = '修改设备'
  currentDataId.value = device.id
  // 填充表单数据
  Object.assign(dForm, {
    deviceSn: device.deviceSn,
    serial: device.serial,
    type: device.type,
    macAddress: device.macAddress,
    temperature: device.temperature,
    humidity: device.humidity,
    luminance: device.luminance,
    batV: device.batV
  })
  addDlg.value = true
}

const confirmAdd = async () => {
  try {
    await deviceFormRef.value.validate()
    deviceLoading.value = true
    
    const data = {
      deviceSn: dForm.deviceSn,
      serial: dForm.serial,
      type: dForm.type,
      deviceMac: dForm.macAddress,
      macaddress: dForm.macAddress,
      temperature: dForm.temperature,
      humidity: dForm.humidity,
      luminance: dForm.luminance,
      batV: dForm.batV
    }
    
    if (isAdd.value) {
      // 新增设备数据
      await addData(data)
      ElMessage.success('设备数据新增成功')
    } else {
      // 修改设备数据
      data.id = currentDataId.value
      await updateData(data)
      ElMessage.success('设备数据修改成功')
    }
    
    addDlg.value = false
    // 重新加载设备列表
    await loadDevice()
    // 重置表单
    Object.assign(dForm, {
      deviceSn: '', 
      serial: '', 
      type: '', 
      macAddress: '',
      temperature: null,
      humidity: null,
      luminance: null,
      batV: null
    })
  } catch (error) {
    console.error(isAdd.value ? '新增设备失败' : '修改设备失败', error)
    ElMessage.error(error.message || (isAdd.value ? '新增设备失败' : '修改设备失败'))
  } finally {
    deviceLoading.value = false
  }
}

// 初始加载
onMounted(() => {
  loadDevice()
})
</script>

<style scoped>
/* 设备管理组件样式已在 MainLayout.vue 中定义 */
</style>