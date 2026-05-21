<template>
  <view class="scenes-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="message">请先登录后查看场景</view>
      <button class="login-btn" @click="navigateToLogin">去登录</button>
    </view>
    
    <view v-else class="logged-in">
      <view class="header">
        <text class="title">智能场景</text>
        <view class="header-actions">
          <button class="add-scene-btn" @click="showAddSceneModal">创建场景</button>
          <button class="history-btn" @click="showHistoryModal">执行历史</button>
        </view>
      </view>

      <!-- 场景列表 -->
      <view class="scenes-section">
        <view class="section-title">我的场景</view>
        
        <view class="scene-list" v-if="scenes.length > 0">
          <view 
            v-for="scene in scenes" 
            :key="scene.id"
            class="scene-item"
            @click="executeScene(scene.id)"
          >
            <view class="scene-info">
              <view class="scene-icon">{{ scene.icon }}</view>
              <view class="scene-details">
                <view class="scene-name">{{ scene.name }}</view>
                <view class="scene-description">{{ scene.description }}</view>
                <view class="scene-status" :class="scene.status">
                  {{ scene.status === 'enabled' ? '已启用' : '已禁用' }}
                </view>
              </view>
            </view>
            <view class="scene-actions">
              <button class="edit-btn" @click.stop="editScene(scene)">编辑</button>
              <button class="run-btn" @click.stop="executeScene(scene.id)">运行</button>
              <button class="schedule-btn" @click.stop="openScheduleModal(scene)">调度</button>
              <button class="delete-btn" @click.stop="deleteScene(scene.id)">删除</button>
            </view>
          </view>
        </view>
        
        <view v-else class="empty-scenes">
          <view class="empty-icon">🎬</view>
          <view class="empty-text">暂无场景</view>
          <button class="add-first-scene-btn" @click="showAddSceneModal">创建第一个场景</button>
        </view>
      </view>



      <!-- 场景执行历史弹窗 -->
      <view v-if="showHistory" class="history-modal">
        <view class="modal-content">
          <view class="modal-header">
            <text class="modal-title">场景执行历史</text>
            <view class="close-btn" @click="showHistory = false">×</view>
          </view>
          <view class="modal-body">
            <view v-if="sceneHistory.length > 0" class="history-list">
              <view v-for="record in sceneHistory" :key="record.id" class="history-item">
                <view class="history-time">{{ record.time }}</view>
                <view class="history-scene">{{ record.sceneName }}</view>
                <view class="history-status" :class="record.status">
                  {{ record.status === 'success' ? '成功' : '失败' }}
                </view>
              </view>
            </view>
            <view v-else class="empty-history">
              <view class="empty-text">暂无执行历史</view>
            </view>
          </view>
        </view>
      </view>

      <!-- 场景调度弹窗 -->
      <view v-if="showScheduleModal" class="history-modal">
        <view class="modal-content">
          <view class="modal-header">
            <text class="modal-title">场景调度 - {{ currentScene ? currentScene.name : '' }}</text>
            <view class="close-btn" @click="showScheduleModal = false">×</view>
          </view>
          <view class="modal-body">
            <!-- 现有调度列表 -->
            <view v-if="currentScene && schedules[currentScene.id] && schedules[currentScene.id].length > 0" class="schedule-list">
              <view v-for="schedule in schedules[currentScene.id]" :key="schedule.id" class="schedule-item">
                <view class="schedule-info">
                  <view class="schedule-type">{{ schedule.scheduleType === 'daily' ? '每天' : '每周' }}</view>
                  <view class="schedule-time">{{ schedule.time }}</view>
                  <view v-if="schedule.scheduleType === 'weekly'" class="schedule-days">
                    星期: {{ formatDaysOfWeek(schedule.daysOfWeek) }}
                  </view>
                </view>
                <view class="schedule-actions">
                  <button class="toggle-btn" :class="schedule.status ? 'enabled' : 'disabled'" @click.stop="toggleSchedule(schedule.id, currentScene.id)">
                    {{ schedule.status ? '启用' : '禁用' }}
                  </button>
                  <button class="delete-btn small" @click.stop="deleteSceneSchedule(currentScene.id, schedule.id)">删除</button>
                </view>
              </view>
            </view>
            <view v-else class="empty-schedules">
              <view class="empty-text">暂无调度</view>
            </view>

            <!-- 创建新调度 -->
            <view class="create-schedule">
              <view class="section-title">创建新调度</view>
              <view class="form-item">
                <text class="form-label">调度类型:</text>
                <view class="radio-group">
                  <label @click="newSchedule.scheduleType = 'daily'">
                    <radio :checked="newSchedule.scheduleType === 'daily'" /> 每天
                  </label>
                  <label @click="newSchedule.scheduleType = 'weekly'">
                    <radio :checked="newSchedule.scheduleType === 'weekly'" /> 每周
                  </label>
                </view>
              </view>
              <view class="form-item">
                <text class="form-label">执行时间:</text>
                <picker mode="time" :value="newSchedule.time" @change="e => newSchedule.time = e.detail.value">
                  <view class="picker">{{ newSchedule.time }}</view>
                </picker>
              </view>
              <view v-if="newSchedule.scheduleType === 'weekly'" class="form-item">
                <text class="form-label">星期:</text>
                <view class="checkbox-group">
                  <label v-for="day in ['1', '2', '3', '4', '5', '6', '7']" :key="day" @click="toggleDayOfWeek(day)">
                    <checkbox :checked="newSchedule.daysOfWeek.includes(day)" />
                    {{ formatDay(day) }}
                  </label>
                </view>
              </view>
              <button class="create-btn" @click="createNewSchedule">创建调度</button>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { mapGetters } from 'vuex'
import { getScenes, createScene, updateScene, deleteScene, toggleSceneStatus, executeScene, getSceneHistory, getSceneSchedules, createSchedule, deleteSchedule, toggleScheduleStatus } from '../../api/scene.js'

export default {
  data() {
    return {
      scenes: [],
      sceneHistory: [],
      showHistory: false,
      loading: false,
      scheduleLoading: false,
      showScheduleModal: false,
      currentScene: null,
      newSchedule: {
        sceneId: null,
        scheduleType: 'daily',
        time: '08:00',
        daysOfWeek: ['1', '2', '3', '4', '5']
      },
      schedules: {}
    }
  },
  onLoad() {
    if (this.isLoggedIn) {
      this.loadScenes()
    }
  },
  computed: {
    ...mapGetters('auth', ['isLoggedIn'])
  },
  methods: {
    async loadScenes() {
      this.loading = true
      try {
        const response = await getScenes()
        if (response.success) {
          this.scenes = response.data
        }
      } catch (error) {
        uni.showToast({
          title: '获取场景失败',
          icon: 'error'
        })
      } finally {
        this.loading = false
      }
    },
    

    
    async loadSceneHistory() {
      try {
        const response = await getSceneHistory()
        if (response.success) {
          this.sceneHistory = response.data
        }
      } catch (error) {
        console.error('获取场景历史失败:', error)
      }
    },
    
    navigateToLogin() {
      uni.navigateTo({
        url: '/pages/auth/login'
      })
    },
    
    // 场景操作
    async executeScene(sceneId) {
      const scene = this.scenes.find(s => s.id === sceneId)
      if (scene) {
        try {
          const response = await executeScene(sceneId)
          if (response.success) {
            uni.showToast({
              title: `执行${scene.name}成功`,
              icon: 'success'
            })
            // 重新加载历史记录
            this.loadSceneHistory()
          }
        } catch (error) {
          uni.showToast({
            title: '执行场景失败',
            icon: 'error'
          })
        }
      }
    },
    
    showAddSceneModal() {
      uni.showModal({
        title: '创建场景',
        content: '请输入场景信息',
        cancelText: '取消',
        confirmText: '确定',
        success: async (res) => {
          if (res.confirm) {
            // 这里应该使用更复杂的表单，现在简化处理
            const sceneData = {
              name: '新场景',
              description: '场景描述',
              icon: '🎬'
            }
            try {
              const response = await createScene(sceneData)
              if (response.success) {
                this.scenes.push(response.data)
                uni.showToast({
                  title: '场景创建成功',
                  icon: 'success'
                })
              }
            } catch (error) {
              uni.showToast({
                title: '创建场景失败',
                icon: 'error'
              })
            }
          }
        }
      })
    },
    
    editScene(scene) {
      uni.navigateTo({
        url: `/pages/scenes/edit?sceneId=${scene.id}`
      })
    },
    
    async deleteScene(sceneId) {
      const scene = this.scenes.find(s => s.id === sceneId)
      if (scene) {
        uni.showModal({
          title: '删除场景',
          content: `确定要删除${scene.name}吗？`,
          success: async (res) => {
            if (res.confirm) {
              try {
                const response = await deleteScene(sceneId)
                if (response.success) {
                  const index = this.scenes.findIndex(s => s.id === sceneId)
                  if (index > -1) {
                    this.scenes.splice(index, 1)
                  }
                  uni.showToast({
                    title: '删除成功',
                    icon: 'success'
                  })
                }
              } catch (error) {
                uni.showToast({
                  title: '删除失败',
                  icon: 'error'
                })
              }
            }
          }
        })
      }
    },

    // 调度相关
    openScheduleModal(scene) {
      this.currentScene = scene
      this.newSchedule = {
        sceneId: scene.id,
        scheduleType: 'daily',
        time: '08:00',
        daysOfWeek: ['1', '2', '3', '4', '5']
      }
      this.loadSceneSchedules(scene.id)
      this.showScheduleModal = true
    },

    async loadSceneSchedules(sceneId) {
      this.scheduleLoading = true
      try {
        const response = await getSceneSchedules(sceneId)
        if (response.success) {
          this.schedules[sceneId] = response.data
        }
      } catch (error) {
        console.error('加载场景调度失败:', error)
        uni.showToast({
          title: '加载调度信息失败',
          icon: 'error'
        })
      } finally {
        this.scheduleLoading = false
      }
    },

    async createNewSchedule() {
      this.scheduleLoading = true
      try {
        const scheduleData = {
          sceneId: this.newSchedule.sceneId,
          scheduleType: this.newSchedule.scheduleType,
          time: this.newSchedule.time + ':00',
          daysOfWeek: this.newSchedule.scheduleType === 'weekly' ? this.newSchedule.daysOfWeek.join(',') : null
        }
        
        const response = await createSchedule(scheduleData)
        if (response.success) {
          await this.loadSceneSchedules(this.newSchedule.sceneId)
          uni.showToast({
            title: '调度创建成功',
            icon: 'success'
          })
          this.showScheduleModal = false
        }
      } catch (error) {
        console.error('创建调度失败:', error)
        uni.showToast({
          title: error.message || '调度创建失败',
          icon: 'error'
        })
      } finally {
        this.scheduleLoading = false
      }
    },

    async deleteSceneSchedule(sceneId, scheduleId) {
      this.scheduleLoading = true
      try {
        const response = await deleteSchedule(scheduleId)
        if (response.success) {
          await this.loadSceneSchedules(sceneId)
          uni.showToast({
            title: '调度删除成功',
            icon: 'success'
          })
        }
      } catch (error) {
        console.error('删除调度失败:', error)
        uni.showToast({
          title: error.message || '调度删除失败',
          icon: 'error'
        })
      } finally {
        this.scheduleLoading = false
      }
    },

    async toggleSchedule(scheduleId, sceneId) {
      this.scheduleLoading = true
      try {
        const response = await toggleScheduleStatus(scheduleId)
        if (response.success) {
          await this.loadSceneSchedules(sceneId)
          uni.showToast({
            title: '调度状态更新成功',
            icon: 'success'
          })
        }
      } catch (error) {
        console.error('切换调度状态失败:', error)
        uni.showToast({
          title: error.message || '调度状态更新失败',
          icon: 'error'
        })
      } finally {
        this.scheduleLoading = false
      }
    },

    toggleDayOfWeek(day) {
      const index = this.newSchedule.daysOfWeek.indexOf(day)
      if (index > -1) {
        this.newSchedule.daysOfWeek.splice(index, 1)
      } else {
        this.newSchedule.daysOfWeek.push(day)
      }
    },

    formatDaysOfWeek(daysOfWeek) {
      if (!daysOfWeek) return ''
      const dayMap = { '1': '一', '2': '二', '3': '三', '4': '四', '5': '五', '6': '六', '7': '日' }
      return daysOfWeek.split(',').map(day => dayMap[day] || day).join('、')
    },

    formatDay(day) {
      const dayMap = { '1': '一', '2': '二', '3': '三', '4': '四', '5': '五', '6': '六', '7': '日' }
      return dayMap[day] || day
    },

    // 历史记录
    showHistoryModal() {
      this.loadSceneHistory()
      this.showHistory = true
    }
  },
  computed: {
    ...mapGetters('auth', ['isLoggedIn'])
  }
}
</script>

<style scoped>
.scenes-container {
  padding: 20rpx;
  min-height: 100vh;
  background-color: #f5f5f5;
}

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

.header {
  margin-bottom: 30rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 44rpx;
  font-weight: bold;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 15rpx;
}

.add-scene-btn, .history-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 28rpx;
  padding: 15rpx 25rpx;
  border-radius: 20rpx;
}

.history-btn {
  background-color: #FF9500;
}

.scenes-section, .recommended-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 25rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 25rpx;
  padding-bottom: 15rpx;
  border-bottom: 1rpx solid #e0e0e0;
}

.scene-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.scene-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 25rpx;
  border-radius: 15rpx;
  background-color: #f8f8f8;
  transition: all 0.3s;
}

.scene-item:active {
  background-color: #f0f0f0;
}

.scene-info {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  flex: 1;
}

.scene-icon {
  font-size: 60rpx;
}

.scene-details {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
  flex: 1;
}

.scene-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.scene-description {
  font-size: 24rpx;
  color: #666;
}

.scene-status {
  font-size: 20rpx;
  padding: 5rpx 15rpx;
  border-radius: 10rpx;
  align-self: flex-start;
}

.scene-status.enabled {
  background-color: #E8F5E9;
  color: #4CAF50;
}

.scene-status.disabled {
  background-color: #FFEBEE;
  color: #F44336;
}

.scene-actions {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.edit-btn, .run-btn, .delete-btn {
  font-size: 24rpx;
  padding: 10rpx 20rpx;
  border-radius: 15rpx;
}

.edit-btn {
  background-color: #007AFF;
  color: #fff;
}

.run-btn {
  background-color: #4CAF50;
  color: #fff;
}

.delete-btn {
  background-color: #FF3B30;
  color: #fff;
}

.schedule-btn {
  background-color: #34C759;
  color: #fff;
  font-size: 24rpx;
  padding: 10rpx 20rpx;
  border-radius: 15rpx;
}

/* 调度列表样式 */
.schedule-list {
  margin-bottom: 30rpx;
}

.schedule-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  border-radius: 10rpx;
  background-color: #f8f8f8;
  margin-bottom: 15rpx;
}

.schedule-info {
  flex: 1;
}

.schedule-type {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 5rpx;
}

.schedule-time {
  font-size: 24rpx;
  color: #666;
  margin-bottom: 5rpx;
}

.schedule-days {
  font-size: 22rpx;
  color: #999;
}

.schedule-actions {
  display: flex;
  gap: 10rpx;
}

.toggle-btn {
  font-size: 20rpx;
  padding: 8rpx 15rpx;
  border-radius: 10rpx;
}

.toggle-btn.enabled {
  background-color: #34C759;
  color: #fff;
}

.toggle-btn.disabled {
  background-color: #8E8E93;
  color: #fff;
}

.delete-btn.small {
  font-size: 20rpx;
  padding: 8rpx 15rpx;
}

.empty-schedules {
  text-align: center;
  padding: 40rpx;
  margin-bottom: 30rpx;
}

/* 创建调度表单样式 */
.create-schedule {
  border-top: 1rpx solid #e0e0e0;
  padding-top: 25rpx;
}

.form-item {
  margin-bottom: 25rpx;
}

.form-label {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 15rpx;
  display: block;
}

.radio-group {
  display: flex;
  gap: 30rpx;
}

.radio-group label {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 24rpx;
  color: #666;
}

.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.checkbox-group label {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 24rpx;
  color: #666;
  background-color: #f8f8f8;
  padding: 10rpx 20rpx;
  border-radius: 20rpx;
}

.picker {
  background-color: #f8f8f8;
  padding: 20rpx;
  border-radius: 10rpx;
  font-size: 24rpx;
  color: #333;
}

.create-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 28rpx;
  padding: 20rpx;
  border-radius: 10rpx;
  width: 100%;
  margin-top: 20rpx;
}

.empty-scenes {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60rpx 20rpx;
  text-align: center;
}

.empty-icon {
  font-size: 120rpx;
  margin-bottom: 30rpx;
}

.empty-text {
  font-size: 32rpx;
  color: #666;
  margin-bottom: 40rpx;
}

.add-first-scene-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 32rpx;
  padding: 0 60rpx;
  height: 80rpx;
  border-radius: 40rpx;
}



/* 历史记录弹窗 */
.history-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.modal-content {
  background-color: #fff;
  border-radius: 20rpx;
  width: 90%;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 25rpx;
  border-bottom: 1rpx solid #e0e0e0;
}

.modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.close-btn {
  font-size: 40rpx;
  color: #999;
  padding: 0 10rpx;
}

.modal-body {
  padding: 25rpx;
  overflow-y: auto;
  max-height: 60vh;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 15rpx;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  border-radius: 10rpx;
  background-color: #f8f8f8;
}

.history-time {
  font-size: 24rpx;
  color: #999;
}

.history-scene {
  font-size: 28rpx;
  color: #333;
  flex: 1;
  margin: 0 20rpx;
}

.history-status {
  font-size: 24rpx;
  padding: 5rpx 15rpx;
  border-radius: 10rpx;
}

.history-status.success {
  background-color: #E8F5E9;
  color: #4CAF50;
}

.history-status.failed {
  background-color: #FFEBEE;
  color: #F44336;
}

.empty-history {
  text-align: center;
  padding: 40rpx;
}

.empty-history .empty-text {
  font-size: 28rpx;
  color: #666;
}
</style>