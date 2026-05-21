<template>
  <el-container style="height:100vh; background-color: #f5f7fa;">
    <!-- 侧边栏 -->
    <el-aside width="200px" style="background-color: #fff; border-right: 1px solid #e6e6e6; box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);">
      <div style="height:60px;line-height:60px;text-align:center;font-weight:bold; color: #409eff; font-size: 18px;">
        居无忧聋哑人智能生活助理
      </div>
      <el-menu 
        :default-active="active" 
        background-color="#fff" 
        text-color="#606266"
        active-text-color="#409eff"
        router
      >
        <el-menu-item index="/device"><el-icon><Search /></el-icon><span>设备查询</span></el-menu-item>
        <el-menu-item index="/user"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="/track"><el-icon><MapLocation /></el-icon><span>轨迹查询</span></el-menu-item>
        <el-menu-item index="/map"><el-icon><MapLocation /></el-icon><span>百度地图</span></el-menu-item>
        <el-menu-item index="/visualization"><el-icon><DataLine /></el-icon><span>数据可视化</span></el-menu-item>
        <el-menu-item index="/library"><el-icon><Document /></el-icon><span>本地知识库</span></el-menu-item>
        <el-menu-item @click="logout" style="color: #f56c6c;"><el-icon><Close /></el-icon><span>退出</span></el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部 -->
      <el-header style="text-align:right;line-height:60px; background-color: #fff; border-bottom: 1px solid #e6e6e6; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);">
      </el-header>

      <!-- 主体 -->
      <el-main style="padding: 20px;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Search, User, MapLocation, DataLine, Close } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const active = ref(route.path)

// 监听路由变化，更新active值
watch(() => route.path, (newPath) => {
  active.value = newPath
})

const logout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 清理本地存储的token
    localStorage.removeItem('token')
    
    // 清理本地知识库相关资源
    // 这里可以添加与本地知识库相关的清理逻辑
    // 例如：清除临时缓存、停止相关定时任务等
    
    ElMessage.success('已退出登录')
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
}
</script>

<style scoped>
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
</style>