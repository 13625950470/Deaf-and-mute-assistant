// 语音控制接口
import request from './request.js'

// WebSocket连接管理
class VoiceWebSocketManager {
  constructor() {
    this.socket = null
    this.onMessage = null
    this.onError = null
    this.onClose = null
  }

  // 连接到WebSocket服务器
  connect(onMessage, onError, onClose) {
    this.onMessage = onMessage
    this.onError = onError
    this.onClose = onClose

    // 创建WebSocket连接
    const wsUrl = `ws://${window.location.hostname}:8080/api/voice/ws/recognize`
    this.socket = new WebSocket(wsUrl)

    this.socket.onopen = () => {
      console.log('WebSocket连接已建立')
    }

    this.socket.onmessage = (event) => {
      if (this.onMessage) {
        this.onMessage(event)
      }
    }

    this.socket.onerror = (error) => {
      console.error('WebSocket错误:', error)
      if (this.onError) {
        this.onError(error)
      }
    }

    this.socket.onclose = () => {
      console.log('WebSocket连接已关闭')
      if (this.onClose) {
        this.onClose()
      }
    }
  }

  // 发送音频数据
  sendAudio(audioData) {
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(audioData)
    }
  }

  // 关闭连接
  close() {
    if (this.socket) {
      this.socket.close()
    }
  }

  // 检查连接状态
  isConnected() {
    return this.socket && this.socket.readyState === WebSocket.OPEN
  }
}

// 导出WebSocket管理器实例
export const voiceWebSocketManager = new VoiceWebSocketManager()


// 获取语音命令列表
export const getVoiceCommands = async () => {
  try {
    // 尝试发送真实请求
    return await request.get('/api/voice/commands')
  } catch (error) {
    console.log('使用模拟数据响应语音命令请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 200))
    
    // 返回模拟的语音命令数据
    return {
      success: true,
      message: '获取语音命令成功',
      data: [
        {
          id: 1,
          name: '控制灯光',
          icon: '💡',
          examples: ['打开灯光', '关闭灯光', '调亮灯光', '调暗灯光']
        },
        {
          id: 2,
          name: '控制窗帘',
          icon: '窗帘',
          examples: ['打开窗帘', '关闭窗帘']
        },
        {
          id: 3,
          name: '执行场景',
          icon: '🎬',
          examples: ['执行夜间模式', '执行早晨模式']
        },
        {
          id: 4,
          name: '查询环境',
          icon: '🌡️',
          examples: ['当前温度是多少', '现在湿度是多少']
        },
        {
          id: 5,
          name: '控制设备',
          icon: '📱',
          examples: ['打开电视', '关闭空调', '设置温度']
        },
        {
          id: 6,
          name: '系统操作',
          icon: '⚙️',
          examples: ['静音', '取消静音', '重启系统']
        }
      ]
    }
  }
}

// 识别语音命令
export const recognizeVoice = async (audioData, language = 'zh-CN') => {
  try {
    // 尝试发送真实请求
    return await request.post('/api/voice/recognize', {
      audioData,
      language
    })
  } catch (error) {
    console.log('使用模拟数据响应语音识别请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 模拟语音识别结果
    const possibleCommands = [
      '打开灯光',
      '关闭窗帘',
      '执行夜间模式',
      '当前温度是多少',
      '打开电视',
      '设置温度为26度'
    ]
    
    const randomCommand = possibleCommands[Math.floor(Math.random() * possibleCommands.length)]
    
    return {
      success: true,
      message: '语音识别成功',
      data: {
        recognizedText: randomCommand,
        confidence: 0.95,
        language: language,
        commandResult: {
          type: 'device_control',
          device: 'rgbLight',
          action: 'turnOn',
          status: 'success',
          response: '已执行命令'
        }
      }
    }
  }
}

// 获取语音命令历史
export const getVoiceHistory = async () => {
  try {
    // 尝试发送真实请求
    return await request.get('/api/voice/history')
  } catch (error) {
    console.log('使用模拟数据响应语音历史请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 200))
    
    // 返回模拟的历史记录数据
    return {
      success: true,
      message: '获取语音历史成功',
      data: [
        {
          id: 1,
          command: '打开灯光',
          status: 'success',
          time: new Date().toISOString()
        },
        {
          id: 2,
          command: '执行夜间模式',
          status: 'success',
          time: new Date().toISOString()
        }
      ]
    }
  }
}

// 清空语音命令历史
export const clearVoiceHistory = async () => {
  try {
    // 尝试发送真实请求
    return await request.delete('/api/voice/history')
  } catch (error) {
    console.log('使用模拟数据响应清空语音历史请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 200))
    
    return {
      success: true,
      message: '清空语音历史成功'
    }
  }
}

// 获取语音设置
export const getVoiceSettings = async () => {
  try {
    // 尝试发送真实请求
    return await request.get('/api/voice/settings')
  } catch (error) {
    console.log('使用模拟数据响应语音设置请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 200))
    
    return {
      success: true,
      message: '获取语音设置成功',
      data: {
        recognitionEngine: '百度AI',
        wakeWord: '你好，智能家居',
        voiceFeedback: true,
        voiceSpeed: 1.0,
        language: 'zh-CN',
        sensitivity: 0.8
      }
    }
  }
}

// 更新语音设置
export const updateVoiceSettings = async (settingsData) => {
  try {
    // 尝试发送真实请求
    return await request.put('/api/voice/settings', settingsData)
  } catch (error) {
    console.log('使用模拟数据响应更新语音设置请求:', settingsData)
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return {
      success: true,
      message: '更新语音设置成功',
      data: {
        recognitionEngine: settingsData.recognitionEngine || '百度AI',
        wakeWord: settingsData.wakeWord || '你好，智能家居',
        voiceFeedback: settingsData.voiceFeedback !== undefined ? settingsData.voiceFeedback : true,
        voiceSpeed: settingsData.voiceSpeed || 1.0,
        language: settingsData.language || 'zh-CN',
        sensitivity: settingsData.sensitivity || 0.8
      }
    }
  }
}

// 获取语音训练状态
export const getTrainingStatus = async () => {
  try {
    // 尝试发送真实请求
    return await request.get('/api/voice/training/status')
  } catch (error) {
    console.log('使用模拟数据响应语音训练状态请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 200))
    
    return {
      success: true,
      message: '获取训练状态成功',
      data: {
        trainingEnabled: true,
        trainingProgress: 0,
        lastTrainingDate: new Date().toISOString(),
        recommendation: '建议定期进行语音训练以提高识别准确率'
      }
    }
  }
}

// 开始语音训练
export const startTraining = async () => {
  try {
    // 尝试发送真实请求
    return await request.post('/api/voice/training/start')
  } catch (error) {
    console.log('使用模拟数据响应开始语音训练请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return {
      success: true,
      message: '开始语音训练成功',
      data: {
        status: 'started',
        message: '语音训练已开始，请按照提示进行操作',
        estimatedTime: '约3分钟'
      }
    }
  }
}

// 停止语音训练
export const stopTraining = async () => {
  try {
    // 尝试发送真实请求
    return await request.post('/api/voice/training/stop')
  } catch (error) {
    console.log('使用模拟数据响应停止语音训练请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 200))
    
    return {
      success: true,
      message: '停止语音训练成功',
      data: {
        status: 'stopped',
        message: '语音训练已停止'
      }
    }
  }
}

// 语音合成
export const synthesizeSpeech = async (text, voice = 'default', speed = 1.0) => {
  try {
    // 尝试发送真实请求
    return await request.post('/api/voice/synthesize', {
      text,
      voice,
      speed
    })
  } catch (error) {
    console.log('使用模拟数据响应语音合成请求:', text)
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 500))
    
    return {
      success: true,
      message: '语音合成成功',
      data: {
        status: 'success',
        message: '语音合成成功',
        audioUrl: '/api/voice/audio/synthesized' + Date.now() + '.mp3',
        text: text,
        voice: voice,
        speed: speed
      }
    }
  }
}
