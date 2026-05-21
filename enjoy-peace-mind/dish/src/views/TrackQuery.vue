<template>
  <div class="content-card">
    <div class="content-header">
      <h2>轨迹查询</h2>
      <div class="content-actions">
        <el-input 
          v-model="trackForm.equipment_mac" 
          placeholder="设备MAC地址" 
          style="width:240px; margin-right: 10px;"
          clearable
        />
        <el-date-picker
          v-model="trackForm.start_time"
          type="datetime"
          placeholder="开始时间"
          style="width:200px; margin-right: 10px;"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
        <el-date-picker
          v-model="trackForm.end_time"
          type="datetime"
          placeholder="结束时间"
          style="width:200px; margin-right: 10px;"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
        <el-button type="primary" @click="queryTrack" :loading="trackLoading">查询</el-button>
      </div>
    </div>
    <el-table :data="trackList" border style="width:100%; margin-top: 20px;" v-loading="trackLoading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="mac" label="MAC地址" min-width="180"/>
      <el-table-column prop="lat" label="纬度" min-width="100"/>
      <el-table-column prop="n" label="N/S" width="40"/>
      <el-table-column prop="lon" label="经度" min-width="100"/>
      <el-table-column prop="e" label="E/W" width="40"/>
      <el-table-column prop="spd" label="速度" min-width="80"/>
      <el-table-column prop="cog" label="航向" min-width="80"/>
      <el-table-column prop="temperature" label="温度" min-width="80"/>
      <el-table-column prop="humidity" label="湿度" min-width="80"/>
      <el-table-column prop="batV" label="电池电压" min-width="100"/>
      <el-table-column prop="utcdate" label="时间" min-width="150">
        <template #default="scope">
          {{ scope.row.utcdate ? new Date(scope.row.utcdate).toLocaleString() : '-' }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getDataPage } from '../api/data.js'

// 轨迹查询相关
const trackList = ref([])
const trackLoading = ref(false)
const trackForm = reactive({ equipment_mac: '', start_time: '', end_time: '' })

// 格式化UTC时间数组为日期对象
const formatUtcdate = (utcdateValue) => {
  // 详细日志记录输入值
  console.log('formatUtcdate输入值:', utcdateValue, '类型:', typeof utcdateValue);
  
  // 处理null或undefined值
  if (!utcdateValue) {
    console.log('utcdateValue为null或undefined');
    return new Date();
  }
  
  // 处理数组类型
  if (Array.isArray(utcdateValue)) {
    console.log('utcdateValue是数组:', utcdateValue);
    if (utcdateValue.length < 6) {
      console.log('数组长度不足6，使用当前时间');
      return new Date();
    }
    // 假设utcdateArray格式为 [年, 月, 日, 时, 分, 秒]
    return new Date(
      utcdateValue[0], // 年
      utcdateValue[1] - 1, // 月（JavaScript月份从0开始）
      utcdateValue[2], // 日
      utcdateValue[3], // 时
      utcdateValue[4], // 分
      utcdateValue[5]  // 秒
    );
  }
  
  // 处理字符串类型
  if (typeof utcdateValue === 'string') {
    console.log('utcdateValue是字符串:', utcdateValue);
    return new Date(utcdateValue);
  }
  
  // 处理数字类型（时间戳）
  if (typeof utcdateValue === 'number') {
    console.log('utcdateValue是数字(时间戳):', utcdateValue);
    return new Date(utcdateValue);
  }
  
  // 默认返回当前时间
  console.log('无法识别的utcdateValue类型，使用当前时间');
  return new Date();
}

// 轨迹查询
const queryTrack = async () => {
  try {
    if (!trackForm.equipment_mac) {
      ElMessage.warning('请输入设备MAC地址')
      return
    }
    
    trackLoading.value = true
    
    const params = {
      pageNum: 1,
      pageSize: 100, // 获取足够多的数据点
      deviceMac: trackForm.equipment_mac,
      macaddress: trackForm.equipment_mac
    }
    
    // 如果设置了时间范围，添加到查询参数中
    if (trackForm.start_time) {
      params.startTime = trackForm.start_time
    }
    if (trackForm.end_time) {
      params.endTime = trackForm.end_time
    }
    
    console.log('发送轨迹查询请求，参数:', params);
    const res = await getDataPage(params)
    
    console.log('轨迹查询响应:', res);
    
    if (res && res.data) {
      console.log('响应数据:', res.data);
      console.log('响应records:', res.data.records);
      
      if (res.data.records && Array.isArray(res.data.records)) {
        // 记录原始记录数量
        console.log('原始记录数量:', res.data.records.length);
        
        // 映射和处理数据
        const processedRecords = res.data.records.map(item => {
          console.log('处理单条记录:', item);
          return {
            id: item.id,
            mac: item.deviceMac || item.macaddress || '未知',
            lat: item.lat || 0,
            n: item.n || '',
            lon: item.lon || 0,
            e: item.e || '',
            spd: item.spd || 0,
            cog: item.cog || 0,
            utcdate: formatUtcdate(item.utcdate),
            temperature: item.temperature || 0,
            humidity: item.humidity || 0,
            batV: item.batV || 0
          }
        });
        
        // 排序前记录时间戳用于调试
        console.log('排序前的数据时间戳:', processedRecords.map(item => ({
          id: item.id,
          timestamp: item.utcdate.getTime(),
          formatted: item.utcdate.toLocaleString()
        })));
        
        // 直接使用Date对象进行降序排序
        processedRecords.sort((a, b) => {
          const timeA = a.utcdate.getTime();
          const timeB = b.utcdate.getTime();
          console.log(`比较ID ${a.id} (${timeA}) 和 ID ${b.id} (${timeB})`);
          return timeB - timeA; // 降序排序，时间戳大的排前面
        });
        
        // 排序后记录时间戳用于验证
        console.log('排序后的数据时间戳:', processedRecords.map(item => ({
          id: item.id,
          timestamp: item.utcdate.getTime(),
          formatted: item.utcdate.toLocaleString()
        })));
        
        trackList.value = processedRecords; // 最新的在最上面
        
        console.log('处理后的轨迹数据数量:', trackList.value.length);
        
        if (trackList.value.length === 0) {
          ElMessage.info('未找到有效的轨迹数据')
        } else {
          ElMessage.success(`找到 ${trackList.value.length} 条轨迹记录`)
        }
      } else {
        trackList.value = []
        ElMessage.info('未找到轨迹数据(records为空或非数组)')
      }
    } else {
      trackList.value = []
      ElMessage.info('未找到轨迹数据(响应格式不正确)')
    }
  } catch (error) {
    console.error('查询轨迹失败', error);
    console.error('错误详情:', error.message, error.response);
    ElMessage.error(`查询轨迹失败: ${error.message || '未知错误'}`)
    trackList.value = []
  } finally {
    trackLoading.value = false
  }
}
</script>

<style scoped>
/* 轨迹查询组件样式已在 MainLayout.vue 中定义 */
</style>