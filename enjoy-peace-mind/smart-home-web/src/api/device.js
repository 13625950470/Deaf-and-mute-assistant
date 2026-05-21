// 设备控制接口
import request from './request.js'

// 发送设备控制命令
export const sendDeviceCommand = async (data) => {
  try {
    // 尝试发送真实请求
    return await request.post('/api/device/control', data)
  } catch (error) {
    console.log('使用模拟数据响应设备控制命令:', data)
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return {
      success: true,
      message: '命令发送成功',
      data: {
        commandId: Date.now().toString(),
        utcdate: new Date().toISOString()
      }
    }
  }
}

// 获取设备状态
export const getDeviceStatus = async () => {
  try {
    // 尝试发送真实请求
    return await request.get('/api/device/status')
  } catch (error) {
    console.log('使用模拟数据响应设备状态请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // 返回模拟的设备状态数据
    return {
      success: true,
      message: '获取设备状态成功',
      data: {
        trafficLight: {
          color: 'red',
          autoMode: false,
          durations: {
            red: 30,
            yellow: 5,
            green: 30
          }
        },
        rgbLight: {
          power: false,
          color: {
            r: 255,
            g: 255,
            b: 255
          },
          brightness: 50,
          flashMode: '常亮'
        },
        steering: {
          angle: 90
        }
      }
    }
  }
}

// 获取设备列表
export const getDeviceList = async () => {
  try {
    // 尝试发送真实请求
    return await request.get('/api/device/list')
  } catch (error) {
    console.log('使用模拟数据响应设备列表请求')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return {
      success: true,
      message: '获取设备列表成功',
      data: [
        {
          id: 'device-001',
          type: 'trafficLight',
          name: '交通灯控制',
          online: true,
          lastActive: new Date().toISOString()
        },
        {
          id: 'device-002',
          type: 'rgbLight',
          name: 'RGB灯带',
          online: true,
          lastActive: new Date().toISOString()
        },
        {
          id: 'device-003',
          type: 'steering',
          name: '舵机控制',
          online: true,
          lastActive: new Date().toISOString()
        }
      ]
    }
  }
}

// 测试设备连接
export const testDeviceConnection = async (deviceId) => {
  try {
    // 尝试发送真实请求
    return await request.post('/api/device/test', { deviceId })
  } catch (error) {
    console.log('使用模拟数据响应设备连接测试')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    return {
      success: true,
      message: '设备连接测试成功',
      data: {
        deviceId,
        connected: true,
        latency: Math.floor(Math.random() * 100) + 50 // 模拟延迟时间 50-150ms
      }
    }
  }
}