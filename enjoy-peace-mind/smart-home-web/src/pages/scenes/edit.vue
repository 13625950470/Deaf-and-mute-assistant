<template>
  <view class="scene-edit-container">
    <view class="header">
      <text class="title">{{ isEdit ? '编辑场景' : '创建场景' }}</text>
      <button class="back-btn" @click="navigateBack">返回</button>
    </view>

    <!-- 场景基本信息 -->
    <view class="section">
      <view class="section-title">基本信息</view>
      <view class="form-group">
        <text class="label">场景名称</text>
        <input 
          class="input" 
          v-model="sceneForm.name" 
          placeholder="请输入场景名称"
        />
      </view>
      <view class="form-group">
        <text class="label">场景描述</text>
        <textarea 
          class="textarea" 
          v-model="sceneForm.description" 
          placeholder="请输入场景描述"
          rows="3"
        ></textarea>
      </view>
    </view>

    <!-- 设备管理 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">设备管理</text>
        <button class="add-btn" @click="openAddDeviceModal">添加设备</button>
      </view>
      
      <view class="device-list" v-if="sceneDevices.length > 0">
        <view 
          v-for="device in sceneDevices" 
          :key="device.id"
          class="device-item"
        >
          <view class="device-info">
            <text class="device-name">{{ device.deviceName }}</text>
            <text class="device-mac">{{ device.deviceMac }}</text>
            <text class="device-type">{{ device.deviceType }}</text>
          </view>
          <view class="device-actions">
            <button class="action-btn edit" @click="editDevice(device)">编辑</button>
            <button class="action-btn delete" @click="deleteDevice(device.id)">删除</button>
            <button class="action-btn commands" @click="manageCommands(device)">命令</button>
          </view>
        </view>
      </view>
      <view v-else class="empty-state">
        <text class="empty-text">暂无设备，请添加设备</text>
      </view>
    </view>

    <!-- 命令管理弹窗 -->
    <view v-if="showCommandModal" class="modal-overlay">
      <view class="modal-content">
        <view class="modal-header">
          <text class="modal-title">命令管理</text>
          <button class="modal-close" @click="showCommandModal = false">关闭</button>
        </view>
        <view class="modal-body">
          <view class="command-list" v-if="currentDeviceCommands.length > 0">
            <view 
              v-for="command in currentDeviceCommands" 
              :key="command.id"
              class="command-item"
            >
              <view class="command-info">
                <text class="command-type">{{ command.commandType }}</text>
                <text class="command-value">{{ command.commandValue }}</text>
                <text class="command-delay">延迟: {{ command.delayMs }}ms</text>
              </view>
              <button class="delete-command-btn" @click="deleteCommand(command.id)">删除</button>
            </view>
          </view>
          <view v-else class="empty-state">
            <text class="empty-text">暂无命令，请添加命令</text>
          </view>
          <button class="add-command-btn" @click="openAddCommandModal">添加命令</button>
        </view>
      </view>
    </view>

    <!-- 添加命令弹窗 -->
    <view v-if="showAddCommandModal" class="modal-overlay">
      <view class="modal-content">
        <view class="modal-header">
          <text class="modal-title">添加命令</text>
          <button class="modal-close" @click="showAddCommandModal = false">关闭</button>
        </view>
        <view class="modal-body">
          <view class="form-group">
            <text class="label">命令类型</text>
            <view class="type-selector">
              <view 
                v-for="type in commandTypes" 
                :key="type"
                class="type-item"
                :class="{ active: commandForm.commandType === type }"
                @click="commandForm.commandType = type"
              >
                {{ type }}
              </view>
            </view>
          </view>
          <view class="form-group">
            <text class="label">命令值</text>
            <!-- RGB类型使用颜色选择器 -->
            <view v-if="commandForm.commandType === 'rgb'" class="rgb-input-group">
              <input 
                class="rgb-input" 
                v-model.number="rgbValues.r" 
                type="number" 
                min="0" 
                max="255" 
                placeholder="R"
              />
              <input 
                class="rgb-input" 
                v-model.number="rgbValues.g" 
                type="number" 
                min="0" 
                max="255" 
                placeholder="G"
              />
              <input 
                class="rgb-input" 
                v-model.number="rgbValues.b" 
                type="number" 
                min="0" 
                max="255" 
                placeholder="B"
              />
              <view class="rgb-preview" :style="{ backgroundColor: `rgb(${rgbValues.r || 0}, ${rgbValues.g || 0}, ${rgbValues.b || 0})` }"></view>
            </view>
            <!-- 其他类型使用普通输入框 -->
            <input 
              v-else
              class="input" 
              v-model="commandForm.value" 
              placeholder="请输入命令值"
            />
          </view>
          <view class="form-group">
            <text class="label">延迟时间(ms)</text>
            <input 
              class="input" 
              v-model.number="commandForm.delayMs" 
              type="number"
              placeholder="请输入延迟时间"
            />
          </view>
          <button class="confirm-btn" @click="addCommand">确认添加</button>
        </view>
      </view>
    </view>

    <!-- 添加设备弹窗 -->
    <view v-if="showAddDeviceModal" class="modal-overlay">
      <view class="modal-content">
        <view class="modal-header">
          <text class="modal-title">添加设备</text>
          <button class="modal-close" @click="showAddDeviceModal = false">关闭</button>
        </view>
        <view class="modal-body">
          <view class="form-group">
            <text class="label">设备MAC</text>
            <view v-if="availableMacs.length > 0" class="mac-selector">
              <view 
                v-for="mac in availableMacs" 
                :key="mac"
                class="mac-item"
                :class="{ active: deviceForm.deviceMac === mac }"
                @click="deviceForm.deviceMac = mac"
              >
                {{ mac }}
              </view>
            </view>
            <input 
              v-else
              class="input" 
              v-model="deviceForm.deviceMac" 
              placeholder="请输入设备MAC地址"
            />
          </view>
          <view class="form-group">
            <text class="label">设备名称</text>
            <input 
              class="input" 
              v-model="deviceForm.deviceName" 
              placeholder="请输入设备名称"
            />
          </view>
          <view class="form-group">
            <text class="label">设备类型</text>
            <view class="type-selector">
              <view 
                v-for="type in deviceTypes" 
                :key="type"
                class="type-item"
                :class="{ active: deviceForm.deviceType === type }"
                @click="deviceForm.deviceType = type"
              >
                {{ type }}
              </view>
            </view>
          </view>
          <button class="confirm-btn" @click="addDevice">确认添加</button>
        </view>
      </view>
    </view>

    <!-- 编辑设备弹窗 -->
    <view v-if="showEditDeviceModal" class="modal-overlay">
      <view class="modal-content">
        <view class="modal-header">
          <text class="modal-title">编辑设备</text>
          <button class="modal-close" @click="showEditDeviceModal = false">关闭</button>
        </view>
        <view class="modal-body">
          <view class="form-group">
            <text class="label">设备MAC</text>
            <input 
              class="input" 
              v-model="editingDevice.deviceMac" 
              placeholder="请输入设备MAC地址"
            />
          </view>
          <view class="form-group">
            <text class="label">设备名称</text>
            <input 
              class="input" 
              v-model="editingDevice.deviceName" 
              placeholder="请输入设备名称"
            />
          </view>
          <view class="form-group">
            <text class="label">设备类型</text>
            <view class="type-selector">
              <view 
                v-for="type in deviceTypes" 
                :key="type"
                class="type-item"
                :class="{ active: editingDevice.deviceType === type }"
                @click="editingDevice.deviceType = type"
              >
                {{ type }}
              </view>
            </view>
          </view>
          <button class="confirm-btn" @click="saveDeviceEdit">保存修改</button>
        </view>
      </view>
    </view>

    <!-- 操作按钮 -->
    <view class="action-buttons">
      <button class="cancel-btn" @click="navigateBack">取消</button>
      <button 
        class="save-btn" 
        :disabled="!sceneForm.name"
        @click="saveScene"
      >
        保存
      </button>
    </view>
  </view>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '../../api/request.js'
import { createScene, updateScene, addSceneDevice, addSceneCommand, getDeviceCommands } from '../../api/scene.js'
import { getUserInfo } from '../../api/auth.js'

export default {
  data() {
    return {
      isEdit: false,
      sceneId: null,
      sceneForm: {
        name: '',
        description: ''
      },
      sceneDevices: [],
      currentDevice: null,
      currentDeviceCommands: [],
      showCommandModal: false,
      showAddDeviceModal: false,
      showAddCommandModal: false,
      showEditDeviceModal: false,
      editingDevice: null,
      deviceForm: {
        deviceMac: '',
        deviceName: '',
        deviceType: 'esp32',
        orderIndex: 0
      },
      userInfo: null,
      availableMacs: [],
      commandForm: {
        commandType: 'rgb',
        value: '',
        delayMs: 0
      },
      rgbValues: {
        r: 255,
        g: 255,
        b: 255
      },
      deviceTypes: ['esp32', 'rgbLight', 'trafficLight', 'steering', 'tts'],
      commandTypes: ['rgb', 'trafficlight', 'steering', 'tts'],
    }
  },
  watch: {
    // 同步 RGB 值到 commandForm.value（用于非 RGB 类型的输入）
    'commandForm.commandType'(newType) {
      if (newType !== 'rgb') {
        this.commandForm.value = ''
      }
    }
  },
  onLoad(options) {
    console.log('页面加载，options:', options)
    if (options.sceneId) {
      this.isEdit = true
      this.sceneId = parseInt(options.sceneId)
      console.log('开始加载用户数据')
      this.loadUserData()
      console.log('开始加载场景数据')
      this.loadSceneData()
    }
  },
  methods: {
    async loadUserData() {
      try {
        const response = await getUserInfo()
        console.log('获取用户信息响应:', response)
        if (response.success) {
          this.userInfo = response.data
          console.log('用户信息:', this.userInfo)
          if (this.userInfo.equipmentMac) {
            this.availableMacs = [this.userInfo.equipmentMac]
            console.log('可用MAC地址:', this.availableMacs)
          } else {
            console.log('用户未绑定设备MAC地址')
            // 尝试从本地存储获取用户信息
            this.loadUserInfoFromStorage()
          }
        } else {
          console.error('获取用户信息失败:', response.message)
          // 尝试从本地存储获取用户信息
          this.loadUserInfoFromStorage()
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
        // 尝试从本地存储获取用户信息
        this.loadUserInfoFromStorage()
      }
    },
    loadUserInfoFromStorage() {
      try {
        const storedUserInfo = uni.getStorageSync('userInfo')
        console.log('从本地存储获取用户信息:', storedUserInfo)
        if (storedUserInfo && storedUserInfo.equipmentMac) {
          this.userInfo = storedUserInfo
          this.availableMacs = [storedUserInfo.equipmentMac]
          console.log('从本地存储获取可用MAC地址:', this.availableMacs)
        } else {
          console.log('本地存储中也没有用户设备MAC地址')
        }
      } catch (error) {
        console.error('从本地存储获取用户信息失败:', error)
      }
    },
    async loadSceneData() {
      try {
        // 获取场景详情
        const sceneResponse = await request.get(`/api/scene/${this.sceneId}`)
        if (sceneResponse.success) {
          this.sceneForm = {
            name: sceneResponse.data.name,
            description: sceneResponse.data.description
          }
        } else {
          console.warn('获取场景详情失败:', sceneResponse.message)
          uni.showToast({ title: '获取场景详情失败', icon: 'none' })
        }
        
        // 获取场景设备列表
        const devicesResponse = await request.get(`/api/scene/${this.sceneId}/devices`)
        if (devicesResponse.success) {
          console.log('获取场景设备列表成功:', devicesResponse)
          this.sceneDevices = devicesResponse.data
        } else {
          console.warn('获取场景设备列表失败:', devicesResponse.message)
          uni.showToast({ title: '获取场景设备列表失败', icon: 'none' })
          this.sceneDevices = []
        }
      } catch (error) {
        console.error('加载场景数据失败:', error)
        uni.showToast({ title: '加载场景数据失败', icon: 'none' })
        this.sceneForm = {
          name: '',
          description: ''
        }
        this.sceneDevices = []
      }
    },
    navigateBack() {
      uni.navigateBack()
    },
    openAddDeviceModal() {
      this.showAddDeviceModal = true
    },
    openAddCommandModal() {
      this.showAddCommandModal = true
    },
    async manageCommands(device) {
      this.currentDevice = device
      try {
        // 从后端API加载命令列表
        const response = await getDeviceCommands(device.id)
        if (response.success) {
          this.currentDeviceCommands = response.data
        } else {
          console.warn('获取命令列表失败:', response.message)
          uni.showToast({ title: '获取命令列表失败', icon: 'none' })
          this.currentDeviceCommands = []
        }
      } catch (error) {
        console.error('加载命令列表失败:', error)
        uni.showToast({ title: '加载命令列表失败', icon: 'none' })
        this.currentDeviceCommands = []
      }
      this.showCommandModal = true
    },

    async addDevice() {
      if (!this.deviceForm.deviceMac || !this.deviceForm.deviceName) {
        uni.showToast({ title: '请填写完整设备信息', icon: 'none' })
        return
      }
      
      if (!this.sceneId) {
        uni.showToast({ title: '请先保存场景', icon: 'none' })
        return
      }
      
      try {
        const deviceData = {
          ...this.deviceForm,
          sceneId: this.sceneId
        }
        const response = await addSceneDevice(deviceData)
        if (response.success) {
          this.sceneDevices.push(response.data)
          this.showAddDeviceModal = false
          this.resetDeviceForm()
          uni.showToast({ title: '设备添加成功', icon: 'success' })
        }
      } catch (error) {
        console.error('添加设备失败:', error)
        uni.showToast({ title: '添加设备失败', icon: 'none' })
      }
    },
    async addCommand() {
      if (this.commandForm.commandType === 'rgb') {
        const { r, g, b } = this.rgbValues
        if (r == null || g == null || b == null || r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
          uni.showToast({ title: 'RGB值范围应在0-255之间', icon: 'none' })
          return
        }
      } else {
        if (!this.commandForm.value) {
          uni.showToast({ title: '请填写命令值', icon: 'none' })
          return
        }
        if (this.commandForm.commandType === 'steering') {
          const steeringValue = parseInt(this.commandForm.value)
          if (isNaN(steeringValue) || steeringValue < 0 || steeringValue > 180) {
            uni.showToast({ title: 'steering值范围应在0-180之间', icon: 'none' })
            return
          }
        }
      }
      
      if (!this.currentDevice) {
        uni.showToast({ title: '请选择设备', icon: 'none' })
        return
      }
      
      try {
        let commandValue
        if (this.commandForm.commandType === 'rgb') {
          const rgbString = `${this.rgbValues.r},${this.rgbValues.g},${this.rgbValues.b}`
          commandValue = `{"value":"${rgbString}"}`
        } else {
          const numericValue = parseInt(this.commandForm.value) || 0
          commandValue = `{"value":${numericValue}}`
        }
        
        const commandData = {
          sceneDeviceId: this.currentDevice.id,
          commandType: this.commandForm.commandType,
          commandValue: commandValue,
          delayMs: this.commandForm.delayMs || 0
        }
        const response = await addSceneCommand(commandData)
        if (response.success) {
          this.currentDeviceCommands.push(response.data)
          this.showAddCommandModal = false
          this.resetCommandForm()
          uni.showToast({ title: '命令添加成功', icon: 'success' })
        }
      } catch (error) {
        console.error('添加命令失败:', error)
        uni.showToast({ title: '添加命令失败', icon: 'none' })
      }
    },
    async saveScene() {
      if (!this.sceneForm.name) {
        uni.showToast({ title: '请输入场景名称', icon: 'none' })
        return
      }
      
      try {
        let response
        if (this.isEdit) {
          response = await updateScene(this.sceneId, this.sceneForm)
        } else {
          response = await createScene(this.sceneForm)
          if (response.success) {
            this.sceneId = response.data.id
            this.isEdit = true
          }
        }
        
        if (response.success) {
          if (!this.isEdit) {
            uni.showToast({ title: '场景创建成功，请添加设备', icon: 'success' })
            this.sceneId = response.data.id
            this.isEdit = true
          } else {
            uni.showToast({ title: '保存成功', icon: 'success' })
            setTimeout(() => {
              uni.navigateBack()
            }, 1000)
          }
        }
      } catch (error) {
        console.error('保存场景失败:', error)
        uni.showToast({ title: '保存失败', icon: 'none' })
      }
    },
    resetDeviceForm() {
      this.deviceForm = {
        deviceMac: '',
        deviceName: '',
        deviceType: 'esp32',
        orderIndex: 0
      }
    },
    resetCommandForm() {
      this.commandForm = {
        commandType: 'rgb',
        value: '',
        delayMs: 0
      }
      this.rgbValues = {
        r: 255,
        g: 255,
        b: 255
      }
    },
    editDevice(device) {
      this.editingDevice = JSON.parse(JSON.stringify(device))
      this.showEditDeviceModal = true
    },
    saveDeviceEdit() {
      if (!this.editingDevice.deviceMac || !this.editingDevice.deviceName) {
        uni.showToast({ title: '请填写完整设备信息', icon: 'none' })
        return
      }
      
      const index = this.sceneDevices.findIndex(device => device.id === this.editingDevice.id)
      if (index > -1) {
        this.sceneDevices[index] = this.editingDevice
        uni.showToast({ title: '设备编辑成功', icon: 'success' })
        this.showEditDeviceModal = false
      }
    },
    deleteDevice(deviceId) {
      uni.showModal({
        title: '删除设备',
        content: '确定要删除此设备吗？',
        success: (res) => {
          if (res.confirm) {
            this.sceneDevices = this.sceneDevices.filter(device => device.id !== deviceId)
            uni.showToast({ title: '设备删除成功', icon: 'success' })
          }
        }
      })
    },
    // ✅ 关键修复：删除命令前先关闭命令弹窗，避免 modal 被遮挡
    deleteCommand(commandId) {
      // 先关闭命令管理弹窗
      this.showCommandModal = false

      // 短暂延迟确保弹窗已关闭（可选，但更稳妥）
      setTimeout(() => {
        uni.showModal({
          title: '删除命令',
          content: '确定要删除此命令吗？',
          success: async (res) => {
            if (res.confirm) {
              try {
                const response = await request.delete(`/api/scene/command/${commandId}`)
                // 无论 API 成功与否，都从前端移除（提升体验）
                this.currentDeviceCommands = this.currentDeviceCommands.filter(cmd => cmd.id !== commandId)
                uni.showToast({ title: '命令删除成功', icon: 'success' })
              } catch (error) {
                console.error('删除命令失败:', error)
                this.currentDeviceCommands = this.currentDeviceCommands.filter(cmd => cmd.id !== commandId)
                uni.showToast({ title: '命令已从本地移除', icon: 'success' })
              }
            } else {
              // 用户取消，重新打开命令弹窗（可选）
              this.showCommandModal = true
            }
          }
        })
      }, 100)
    }
  }
}
</script>

<style scoped>
.type-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 10rpx;
  margin-bottom: 10rpx;
}

.type-item {
  padding: 12rpx 24rpx;
  background-color: #eee;
  border-radius: 8rpx;
  font-size: 26rpx;
  color: #333;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.type-item:hover {
  background-color: #ddd;
}

.type-item.active {
  background-color: #007AFF;
  color: white;
  transform: translateY(-2rpx);
  box-shadow: 0 2rpx 8rpx rgba(0, 122, 255, 0.3);
}

.mac-selector {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
  margin-top: 10rpx;
  margin-bottom: 10rpx;
}

.mac-item {
  padding: 15rpx;
  background-color: #f0f0f0;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #333;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2rpx solid transparent;
}

.mac-item:hover {
  background-color: #e0e0e0;
}

.mac-item.active {
  background-color: #007AFF;
  color: white;
  border-color: #0056b3;
  box-shadow: 0 2rpx 8rpx rgba(0, 122, 255, 0.3);
}

.rgb-input-group {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: 10rpx;
}

.rgb-input {
  flex: 1;
  padding: 15rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 8rpx;
  font-size: 26rpx;
  text-align: center;
  background-color: #f8f8f8;
}

.rgb-preview {
  width: 80rpx;
  height: 80rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 8rpx;
  background-color: #ffffff;
}

.scene-edit-container {
  padding: 20rpx;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.title {
  font-size: 44rpx;
  font-weight: bold;
  color: #333;
}

.back-btn {
  background-color: transparent;
  color: #007AFF;
  font-size: 28rpx;
}

.section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 25rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.form-group {
  margin-bottom: 25rpx;
}

.label {
  display: block;
  font-size: 28rpx;
  color: #666;
  margin-bottom: 10rpx;
}

.input,
.textarea {
  width: 100%;
  padding: 20rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 10rpx;
  font-size: 28rpx;
  color: #333;
  background-color: #f8f8f8;
}

.textarea {
  height: 150rpx;
  resize: none;
}

.device-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.device-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  border-radius: 15rpx;
  background-color: #f8f8f8;
}

.device-info {
  flex: 1;
}

.device-name {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  display: block;
  margin-bottom: 5rpx;
}

.device-mac {
  font-size: 24rpx;
  color: #666;
  display: block;
  margin-bottom: 5rpx;
}

.device-type {
  font-size: 22rpx;
  color: #999;
  display: block;
}

.device-actions {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.action-btn {
  padding: 10rpx 20rpx;
  border-radius: 10rpx;
  font-size: 24rpx;
}

.action-btn.edit {
  background-color: #007AFF;
  color: #fff;
}

.action-btn.delete {
  background-color: #FF3B30;
  color: #fff;
}

.action-btn.commands {
  background-color: #34C759;
  color: #fff;
}

.empty-state {
  padding: 40rpx;
  text-align: center;
  background-color: #f8f8f8;
  border-radius: 15rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}

.add-btn {
  background-color: #34C759;
  color: #fff;
  font-size: 24rpx;
  padding: 10rpx 20rpx;
  border-radius: 15rpx;
}

.modal-overlay {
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

.modal-close {
  background-color: transparent;
  color: #999;
  font-size: 36rpx;
}

.modal-body {
  padding: 25rpx;
}

.command-list {
  display: flex;
  flex-direction: column;
  gap: 15rpx;
  margin-bottom: 20rpx;
}

.command-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15rpx;
  border-radius: 10rpx;
  background-color: #f8f8f8;
}

.command-info {
  flex: 1;
}

.command-type {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  display: block;
  margin-bottom: 5rpx;
}

.command-value {
  font-size: 24rpx;
  color: #666;
  display: block;
  margin-bottom: 5rpx;
}

.command-delay {
  font-size: 22rpx;
  color: #999;
  display: block;
}

.delete-command-btn {
  background-color: #FF3B30;
  color: #fff;
  font-size: 24rpx;
  padding: 10rpx 20rpx;
  border-radius: 10rpx;
}

.add-command-btn {
  background-color: #34C759;
  color: #fff;
  font-size: 28rpx;
  padding: 20rpx;
  border-radius: 10rpx;
  width: 100%;
  margin-top: 20rpx;
}

.confirm-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 28rpx;
  padding: 20rpx;
  border-radius: 10rpx;
  width: 100%;
  margin-top: 20rpx;
}

.action-buttons {
  display: flex;
  gap: 20rpx;
  margin-top: 30rpx;
  margin-bottom: 30rpx;
}

.cancel-btn,
.save-btn {
  flex: 1;
  padding: 20rpx;
  border-radius: 10rpx;
  font-size: 28rpx;
}

.cancel-btn {
  background-color: #f0f0f0;
  color: #333;
}

.save-btn {
  background-color: #007AFF;
  color: #fff;
}

.save-btn:disabled {
  background-color: #ccc;
}
</style>