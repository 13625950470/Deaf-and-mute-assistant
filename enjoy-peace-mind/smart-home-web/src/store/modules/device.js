import { sendDeviceCommand, getDeviceStatus } from '../../api/device.js'

const state = {
  // 交通灯状态
  trafficLight: {
    color: 'red', // 当前亮的灯：red, yellow, green
    autoMode: false, // 是否自动模式
    durations: {
      red: 30,
      yellow: 5,
      green: 30
    }
  },
  // RGB灯状态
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
  // 舵机状态
  steering: {
    angle: 90 // 默认90度居中
  }
}

const mutations = {
  // 设置交通灯状态
  SET_TRAFFIC_LIGHT(state, data) {
    Object.assign(state.trafficLight, data)
  },
  
  // 设置交通灯颜色
  SET_TRAFFIC_LIGHT_COLOR(state, color) {
    state.trafficLight.color = color
  },
  
  // 设置交通灯自动模式
  SET_TRAFFIC_LIGHT_AUTO_MODE(state, autoMode) {
    state.trafficLight.autoMode = autoMode
  },
  
  // 更新交通灯时长
  UPDATE_TRAFFIC_LIGHT_DURATION(state, { color, duration }) {
    if (state.trafficLight.durations.hasOwnProperty(color)) {
      state.trafficLight.durations[color] = duration
    }
  },
  
  // 设置RGB灯状态
  SET_RGB_LIGHT(state, data) {
    Object.assign(state.rgbLight, data)
  },
  
  // 设置RGB灯电源
  SET_RGB_LIGHT_POWER(state, power) {
    state.rgbLight.power = power
  },
  
  // 设置RGB灯颜色
  SET_RGB_LIGHT_COLOR(state, color) {
    Object.assign(state.rgbLight.color, color)
  },
  
  // 设置RGB灯亮度
  SET_RGB_LIGHT_BRIGHTNESS(state, brightness) {
    state.rgbLight.brightness = brightness
  },
  
  // 设置RGB灯闪烁模式
  SET_RGB_LIGHT_FLASH_MODE(state, flashMode) {
    state.rgbLight.flashMode = flashMode
  },
  
  // 设置舵机角度
  SET_STEERING_ANGLE(state, angle) {
    state.steering.angle = angle
  },
  
  // 批量更新设备状态
  UPDATE_DEVICE_STATUS(state, status) {
    if (status.trafficLight) {
      Object.assign(state.trafficLight, status.trafficLight)
    }
    if (status.rgbLight) {
      Object.assign(state.rgbLight, status.rgbLight)
    }
    if (status.steering) {
      Object.assign(state.steering, status.steering)
    }
  }
}

const actions = {
  // 发送设备控制命令
  async sendCommand({ commit, state }, command) {
    try {
      // 在实际项目中，这里会调用API
      const res = await sendDeviceCommand(command)
      
      // 根据命令类型更新本地状态
      switch (command.type) {
        case 'trafficLight':
          if (command.action === 'changeColor' && command.params.color) {
            commit('SET_TRAFFIC_LIGHT_COLOR', command.params.color)
          } else if (command.action === 'toggleAutoMode' && typeof command.params.autoMode === 'boolean') {
            commit('SET_TRAFFIC_LIGHT_AUTO_MODE', command.params.autoMode)
          } else if (command.action === 'updateDuration' && command.params.color && command.params.duration) {
            commit('UPDATE_TRAFFIC_LIGHT_DURATION', command.params)
          }
          break
          
        case 'rgbLight':
          if (command.action === 'togglePower' && typeof command.params.power === 'boolean') {
            commit('SET_RGB_LIGHT_POWER', command.params.power)
          } else if (command.action === 'changeColor' && command.params.color) {
            commit('SET_RGB_LIGHT_COLOR', command.params.color)
          } else if (command.action === 'updateBrightness' && command.params.brightness) {
            commit('SET_RGB_LIGHT_BRIGHTNESS', command.params.brightness)
          } else if (command.action === 'changeFlashMode' && command.params.flashMode) {
            commit('SET_RGB_LIGHT_FLASH_MODE', command.params.flashMode)
          }
          break
          
        case 'steering':
          if (command.action === 'setAngle' && typeof command.params.angle === 'number') {
            commit('SET_STEERING_ANGLE', command.params.angle)
          }
          break
      }
      
      return res
    } catch (error) {
      console.error('发送设备命令失败:', error)
      throw error
    }
  },
  
  // 获取设备状态
  async fetchDeviceStatus({ commit }) {
    try {
      const res = await getDeviceStatus()
      // 更新本地状态
      commit('UPDATE_DEVICE_STATUS', res.data || {})
      return res
    } catch (error) {
      console.error('获取设备状态失败:', error)
      // 如果API调用失败，返回模拟数据
      const mockStatus = {
        trafficLight: state.trafficLight,
        rgbLight: state.rgbLight,
        steering: state.steering
      }
      return { success: true, data: mockStatus }
    }
  }
}

const getters = {
  // 获取所有设备状态
  deviceStatus: state => ({
    trafficLight: state.trafficLight,
    rgbLight: state.rgbLight,
    steering: state.steering
  }),
  
  // 获取单个设备状态
  getDeviceStatus: state => (deviceType) => {
    return state[deviceType] || null
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}