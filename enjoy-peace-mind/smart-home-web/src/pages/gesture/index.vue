<template>
  <view class="gesture-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="message">请先登录后使用手势控制</view>
      <button class="login-btn" @click="navigateToLogin">去登录</button>
    </view>

    <view v-else class="logged-in">
      <!-- 手势控制标题 -->
      <view class="header">
        <text class="title">手势控制系统</text>
      </view>

      <!-- 实时预览区域 -->
      <view class="preview-section">
        <view class="section-title">实时预览</view>
        <view class="preview-container">
          <view v-if="!showPreview" class="preview-placeholder">
            <view class="placeholder-icon">🤚</view>
            <view class="placeholder-text">请开启摄像头进行手势识别</view>
            <button class="start-btn" @click="startRecognition">开始识别</button>
          </view>

          <view v-else class="preview-content">
            <!-- 使用 uni-app 的 camera 组件 -->
            <view class="video-container">
              <!-- 统一使用video元素，避免camera组件注册问题 -->
              <video
                v-if="showCamera"
                class="camera-stream"
                autoplay
                playsinline
                ref="videoElement"
              ></video>
              <!-- 目标框覆盖层 -->
              <view v-if="showCamera && recognitionResults.length > 0" class="detection-overlay">
                <view 
                  v-for="(result, index) in recognitionResults" 
                  :key="index" 
                  class="detection-box"
                  :style="{
                    top: result.top + 'px',
                    left: result.left + 'px',
                    width: result.width + 'px',
                    height: result.height + 'px',
                    borderColor: getBoxColor(result.classname),
                    opacity: 0.7
                  }"
                >
                  <view class="detection-label" :style="{ backgroundColor: getBoxColor(result.classname) }">
                    {{ getGestureMeaning(result.classname) }} ({{ (result.probability * 100).toFixed(1) }}%)
                  </view>
                </view>
              </view>
              <view v-else-if="!showCamera" class="loading-overlay">
                <text>正在准备摄像头...</text>
              </view>
            </view>

            <view class="recognition-result">
              <view class="result-title">识别结果</view>
              <view class="current-sentence">{{ currentSentence }}</view>
              <view class="gesture-history">
                <view v-for="(gesture, index) in gestureHistory" :key="index" class="gesture-item">
                  <view class="gesture-icon">{{ getGestureIcon(gesture) }}</view>
                  <view class="gesture-text">{{ gesture }}</view>
                </view>
              </view>
              <view v-if="recognitionResults.length > 0" class="detection-details">
                <view class="details-title">检测详情</view>
                <view v-for="(result, index) in recognitionResults" :key="index" class="detail-item">
                  <view class="detail-class">{{ getGestureMeaning(result.classname) }}</view>
                  <view class="detail-probability">{{ (result.probability * 100).toFixed(1) }}%</view>
                  <view class="detail-position">位置: ({{ result.left }}, {{ result.top }}) - {{ result.width }}x{{ result.height }}</view>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 手势词汇表 -->
      <view class="vocabulary-section">
        <view class="section-title">手势词汇表</view>
        <view class="vocabulary-grid">
          <view v-for="(item, index) in gestureVocabulary" :key="index" class="vocabulary-item">
            <view class="vocabulary-icon">{{ getGestureIcon(item.meaning) }}</view>
            <view class="vocabulary-text">{{ item.meaning }}</view>
            <view class="vocabulary-original">{{ item.original }}</view>
          </view>
        </view>
      </view>

      <!-- 手势指令配置 -->
      <view class="command-section">
        <view class="section-title">手势指令配置</view>
        <view class="command-list">
          <view v-for="(command, index) in gestureCommands" :key="index" class="command-item">
            <view class="command-gesture">{{ command.gesture }}</view>
            <view class="command-action">{{ command.action }}</view>
            <button class="edit-btn" @click="editCommand(index)">编辑</button>
          </view>
        </view>
        <button class="add-command-btn" @click="addCommand">添加指令</button>
      </view>
    </view>
  </view>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '@/api/request'

export default {
  data() {
    return {
      showPreview: false,
      showCamera: false,
      currentSentence: '',
      gestureHistory: [],
      gestureVocabulary: [],
      gestureCommands: [],
      isLoading: false,
      recognitionInterval: null,
      recognitionResults: [],
      canvasElement: null,
      mediaStream: null
    }
  },
  computed: {
    ...mapGetters('auth', ['isLoggedIn']),
    isH5Platform() {
      try {
        // 优先检查uni对象的平台信息
        if (typeof uni !== 'undefined' && uni.getSystemInfoSync) {
          const platform = uni.getSystemInfoSync().platform
          return platform === 'h5'
        }
        // 如果uni.getSystemInfoSync不存在，默认为H5平台
        return true
      } catch (e) {
        // 如果获取失败，默认为H5平台
        return true
      }
    }
  },
  onLoad() {
    if (this.isLoggedIn) {
      this.loadGestureData()
    }
  },
  onUnload() {
    this.stopRecognition()
  },
  methods: {
    navigateToLogin() {
      uni.navigateTo({ url: '/pages/auth/login' })
    },
    async loadGestureData() {
      this.isLoading = true
      try {
        const vocabularyRes = await request.get('/gesture/vocabulary')
        if (vocabularyRes) {
          this.gestureVocabulary = vocabularyRes
        }

        const commandsRes = await request.get('/gesture/commands')
        if (commandsRes) {
          this.gestureCommands = commandsRes
        }
      } catch (error) {
        console.error('加载手势数据失败:', error)
        uni.showToast({ title: '加载数据失败', icon: 'none' })
      } finally {
        this.isLoading = false
      }
    },

    async startRecognition() {
      this.showPreview = true
      
      try {
        console.log('启动摄像头...')
        
        // 统一使用H5摄像头初始化方法，所有平台都使用video元素
        await this.initH5Camera()

        // 启动定时识别
        this.startRecognitionInterval()
      } catch (error) {
        console.error('启动摄像头失败:', error)
        uni.showToast({ title: '启动摄像头失败', icon: 'none' })
        this.showCamera = false
      }
    },
    
    async initH5Camera() {
      try {
        console.log('H5平台摄像头初始化开始')
        
        // 检查浏览器兼容性
        let getUserMedia = null
        if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
          getUserMedia = navigator.mediaDevices.getUserMedia.bind(navigator.mediaDevices)
          console.log('使用标准getUserMedia API')
        } else if (navigator.getUserMedia) {
          getUserMedia = navigator.getUserMedia.bind(navigator)
          console.log('使用旧版getUserMedia API')
        } else if (navigator.webkitGetUserMedia) {
          getUserMedia = navigator.webkitGetUserMedia.bind(navigator)
          console.log('使用webkitGetUserMedia API')
        } else if (navigator.mozGetUserMedia) {
          getUserMedia = navigator.mozGetUserMedia.bind(navigator)
          console.log('使用mozGetUserMedia API')
        }
        
        if (!getUserMedia) {
          throw new Error('浏览器不支持摄像头API')
        }
        
        // 请求摄像头权限
        let stream
        try {
          stream = await getUserMedia({ video: true })
          this.mediaStream = stream
          console.log('H5平台获取摄像头流成功')
        } catch (mediaError) {
          console.error('获取摄像头流失败:', mediaError)
          // 处理用户拒绝权限的情况
          if (mediaError.name === 'NotAllowedError' || mediaError.name === 'PermissionDeniedError') {
            uni.showToast({ title: '摄像头权限被拒绝', icon: 'none' })
          } else if (mediaError.name === 'NotFoundError') {
            uni.showToast({ title: '未找到摄像头设备', icon: 'none' })
          } else {
            uni.showToast({ title: '摄像头初始化失败', icon: 'none' })
          }
          throw mediaError
        }
        
        // 标记摄像头已启用
        this.showCamera = true
        console.log('摄像头状态已设置为启用')
        
        // 尝试绑定到video元素（如果存在）
        await this.$nextTick()
        
        // 尝试多种方式查找video元素
        let videoElement = null
        try {
          videoElement = document.querySelector('.video-container video')
          if (!videoElement && this.$refs.videoElement) {
            videoElement = this.$refs.videoElement
          }
        } catch (e) {
          console.error('查找video元素失败:', e)
        }
        
        if (videoElement) {
          try {
            // 尝试绑定媒体流
            if ('srcObject' in videoElement) {
              videoElement.srcObject = stream
              console.log('使用srcObject绑定媒体流')
            } else {
              // 旧浏览器兼容
              const blobUrl = URL.createObjectURL(stream)
              videoElement.src = blobUrl
              console.log('使用createObjectURL绑定媒体流')
            }
            
            // 尝试播放视频
            try {
              await videoElement.play()
              console.log('H5平台视频播放成功')
            } catch (playError) {
              console.error('视频播放失败:', playError)
              // 播放失败不影响主要功能
            }
          } catch (bindError) {
            console.error('绑定媒体流失败:', bindError)
            // 绑定失败不影响主要功能
          }
        } else {
          console.log('未找到video元素，媒体流已获取但未绑定')
        }
        
        // 返回成功
        return true
      } catch (error) {
        console.error('H5平台摄像头初始化失败:', error)
        throw error
      }
    },
    
    startRecognitionInterval() {
      // 清除之前的定时器
      if (this.recognitionInterval) {
        clearInterval(this.recognitionInterval)
      }
      
      // 每 2 秒执行一次识别
      this.recognitionInterval = setInterval(() => {
        this.captureAndRecognize()
      }, 2000)
      
      console.log('启动定时识别')
    },
    
    async captureAndRecognize() {
      try {
        // 获取video元素
        let videoElement = null
        try {
          videoElement = document.querySelector('.video-container video')
          if (!videoElement && this.$refs.videoElement) {
            videoElement = this.$refs.videoElement
          }
        } catch (e) {
          console.error('查找video元素失败:', e)
          return
        }
        
        if (!videoElement) {
          console.log('未找到video元素，跳过识别')
          return
        }
        
        // 创建canvas元素用于捕获图像
        if (!this.canvasElement) {
          this.canvasElement = document.createElement('canvas')
        }
        
        // 设置canvas尺寸与video相同
        this.canvasElement.width = videoElement.videoWidth || 640
        this.canvasElement.height = videoElement.videoHeight || 480
        
        // 绘制视频帧到canvas
        const ctx = this.canvasElement.getContext('2d')
        ctx.drawImage(videoElement, 0, 0, this.canvasElement.width, this.canvasElement.height)
        
        // 将canvas转换为Base64
        const base64Image = this.canvasElement.toDataURL('image/jpeg', 0.8)
        // 移除Base64前缀
        const imageData = base64Image.split(',')[1]
        
        // 调用后端识别接口
        await this.recognizeGesture(imageData)
      } catch (error) {
        console.error('捕获和识别失败:', error)
      }
    },
    
    async recognizeGesture(imageData) {
      try {
        const result = await request.post('/gesture/detect', {
          image: imageData
        })
        
        if (result.success) {
          // 更新识别结果
          this.recognitionResults = result.result || []
          
          // 更新当前识别结果文本
          if (result.result && result.result.length > 0) {
            const mainGesture = result.result.find(item => item.classname !== 'face' && item.classname !== 'other') || result.result[0]
            this.currentSentence = this.getGestureMeaning(mainGesture.classname)
            // 添加到历史记录
            if (mainGesture.classname !== 'face' && mainGesture.classname !== 'other') {
              this.gestureHistory.push(this.getGestureMeaning(mainGesture.classname))
              // 限制历史记录长度
              if (this.gestureHistory.length > 10) {
                this.gestureHistory.shift()
              }
            }
          } else {
            this.currentSentence = '未检测到手势'
          }
        } else {
          console.error('识别失败:', result.message)
          this.currentSentence = '识别失败'
        }
      } catch (error) {
        console.error('API调用失败:', error)
        this.currentSentence = '网络错误'
      }
    },

    getGestureIcon(gesture) {
      const iconMap = {
        '数字1': '1️⃣',
        '数字5': '5️⃣',
        '拳头': '✊',
        'OK': '👌',
        '祈祷': '🙏',
        '作揖': '🤝',
        '作别': '👋',
        '单手比心': '❤️',
        '点赞': '👍',
        'Diss': '👎',
        '我爱你': '💖',
        '掌心向上': '🤲',
        '双手比心1': '💞',
        '双手比心2': '💕',
        '双手比心3': '💓',
        '数字2': '2️⃣',
        '数字3': '3️⃣',
        '数字4': '4️⃣',
        '数字6': '6️⃣',
        '数字7': '7️⃣',
        '数字8': '8️⃣',
        '数字9': '9️⃣',
        'Rock': '🤘',
        '竖中指': '🖕',
        'other': '🤚',
        'face': '👤'
      }
      return iconMap[gesture] || '🤚'
    },

    getGestureMeaning(classname) {
      const meaningMap = {
        'One': '数字1',
        'Five': '数字5',
        'Fist': '拳头',
        'OK': 'OK',
        'Prayer': '祈祷',
        'Congratulation': '作揖',
        'Honour': '作别',
        'Heart_single': '单手比心',
        'Thumb_up': '点赞',
        'Thumb_down': 'Diss',
        'ILY': '我爱你',
        'Palm_up': '掌心向上',
        'Heart_1': '双手比心1',
        'Heart_2': '双手比心2',
        'Heart_3': '双手比心3',
        'Two': '数字2',
        'Three': '数字3',
        'Four': '数字4',
        'Six': '数字6',
        'Seven': '数字7',
        'Eight': '数字8',
        'Nine': '数字9',
        'Rock': 'Rock',
        'Insult': '竖中指',
        'other': '其他',
        'face': '人脸'
      }
      return meaningMap[classname] || classname
    },

    getBoxColor(classname) {
      if (classname === 'face') {
        return '#4CAF50'
      } else if (classname === 'other') {
        return '#9E9E9E'
      } else {
        return '#2196F3'
      }
    },

    editCommand(index) {
      const command = this.gestureCommands[index]
      uni.showModal({
        title: '编辑手势指令',
        content: `当前手势: ${command.gesture}`,
        editable: true,
        placeholderText: '请输入新操作',
        success: async (res) => {
          if (res.confirm && res.content.trim()) {
            try {
              const result = await request.post('/gesture/command/configure', {
                gesture: command.gesture,
                action: res.content.trim()
              })
              if (result.success) {
                this.gestureCommands[index].action = res.content.trim()
                uni.showToast({ title: '指令编辑成功', icon: 'success' })
              } else {
                uni.showToast({ title: result.message || '编辑失败', icon: 'none' })
              }
            } catch (error) {
              console.error('编辑指令失败:', error)
              uni.showToast({ title: '网络错误', icon: 'none' })
            }
          }
        }
      })
    },

    addCommand() {
      uni.showActionSheet({
        itemList: this.gestureVocabulary.map(v => v.meaning),
        success: (res) => {
          const selectedGesture = this.gestureVocabulary[res.tapIndex]?.meaning
          if (selectedGesture) {
            uni.showModal({
              title: '设置操作',
              placeholderText: '例如：打开灯、发送消息',
              editable: true,
              success: async (modalRes) => {
                if (modalRes.confirm && modalRes.content.trim()) {
                  try {
                    const result = await request.post('/gesture/command/configure', {
                      gesture: selectedGesture,
                      action: modalRes.content.trim()
                    })
                    if (result.success) {
                      this.gestureCommands.push({
                        gesture: selectedGesture,
                        action: modalRes.content.trim()
                      })
                      uni.showToast({ title: '指令添加成功', icon: 'success' })
                    } else {
                      uni.showToast({ title: result.message || '添加失败', icon: 'none' })
                    }
                  } catch (error) {
                    console.error('添加指令失败:', error)
                    uni.showToast({ title: '网络错误', icon: 'none' })
                  }
                }
              }
            })
          }
        }
      })
    },

    stopRecognition() {
      // 清除定时器
      if (this.recognitionInterval) {
        clearInterval(this.recognitionInterval)
        this.recognitionInterval = null
      }
      
      // 停止视频流
      if (this.mediaStream) {
        this.mediaStream.getTracks().forEach(track => track.stop())
        this.mediaStream = null
      }
      
      this.showCamera = false
      this.showPreview = false
      this.recognitionResults = []
    },

    onUnload() {
      this.stopRecognition()
    }
  }
}
</script>

<style scoped>
/* 所有原有样式保持不变 */
.gesture-container {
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
}

.title {
  font-size: 44rpx;
  font-weight: bold;
  color: #333;
}

.section-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
}

.preview-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.preview-container {
  background-color: #f8f8f8;
  border-radius: 15rpx;
  padding: 40rpx;
  min-height: 400rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-placeholder {
  text-align: center;
}

.placeholder-icon {
  font-size: 120rpx;
  margin-bottom: 30rpx;
}

.placeholder-text {
  font-size: 32rpx;
  color: #666;
  margin-bottom: 40rpx;
}

.start-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 32rpx;
  padding: 0 80rpx;
  height: 90rpx;
  border-radius: 45rpx;
}

.preview-content {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 30rpx;
}

.video-container {
  background-color: #000;
  border-radius: 10rpx;
  height: 300rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(0, 0, 0, 0.7);
  color: #fff;
  font-size: 28rpx;
}

.loading-overlay text {
  color: #fff;
}

/* 关键：camera 组件样式 */
.camera-stream {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 目标框覆盖层 */
.detection-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.detection-box {
  position: absolute;
  border: 2px solid;
  border-radius: 4px;
  display: flex;
  align-items: flex-start;
  justify-content: center;
}

.detection-label {
  color: white;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 2px;
  margin-top: -20px;
  font-weight: bold;
}

.recognition-result {
  background-color: #fff;
  border-radius: 10rpx;
  padding: 20rpx;
}

.result-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.current-sentence {
  font-size: 36rpx;
  color: #007AFF;
  margin-bottom: 30rpx;
  min-height: 50rpx;
}

.gesture-history {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
  margin-bottom: 20rpx;
}

.gesture-item {
  display: flex;
  align-items: center;
  gap: 10rpx;
  background-color: #f0f0f0;
  padding: 15rpx 20rpx;
  border-radius: 20rpx;
}

.gesture-icon {
  font-size: 32rpx;
}

.gesture-text {
  font-size: 28rpx;
  color: #333;
}

/* 检测详情 */
.detection-details {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1px solid #f0f0f0;
}

.details-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 15rpx;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
  padding: 10rpx;
  background-color: #f8f8f8;
  border-radius: 10rpx;
  margin-bottom: 10rpx;
}

.detail-class {
  font-size: 24rpx;
  font-weight: bold;
  color: #333;
}

.detail-probability {
  font-size: 22rpx;
  color: #007AFF;
}

.detail-position {
  font-size: 20rpx;
  color: #666;
}

.vocabulary-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.vocabulary-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20rpx;
}

.vocabulary-item {
  background-color: #f8f8f8;
  border-radius: 15rpx;
  padding: 25rpx;
  text-align: center;
}

.vocabulary-icon {
  font-size: 60rpx;
  margin-bottom: 15rpx;
}

.vocabulary-text {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 10rpx;
}

.vocabulary-original {
  font-size: 24rpx;
  color: #999;
}

.command-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.command-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-bottom: 30rpx;
}

.command-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #f8f8f8;
  border-radius: 15rpx;
  padding: 25rpx;
}

.command-gesture {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.command-action {
  font-size: 28rpx;
  color: #666;
  flex: 1;
  margin: 0 30rpx;
}

.edit-btn {
  background-color: #007AFF;
  color: #fff;
  font-size: 24rpx;
  padding: 10rpx 25rpx;
  border-radius: 15rpx;
}

.add-command-btn {
  background-color: #34C759;
  color: #fff;
  font-size: 32rpx;
  height: 80rpx;
  border-radius: 40rpx;
  width: 100%;
}
</style>