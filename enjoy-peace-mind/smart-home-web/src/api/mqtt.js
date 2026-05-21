// MQTT相关接口 - 智能家居终端典型交互场景库
import request from './request.js'

/**
 * 发送MQTT消息
 * API文档: GET /mqtt/send
 * @param {Object} params - MQTT发送参数
 * @returns {Promise} - 请求结果
 */
export const sendMqttMessage = (params) => {
  // 手动将 params 对象拼成查询字符串
  const queryString = new URLSearchParams(params).toString();
  const url = `/mqtt/send?${queryString}`;
  return request.get(url);
}
/**
 * 场景1：开启警示红灯
 * 控制GPIO 15输出HIGH，黄灯、绿灯保持关闭
 * @returns {Promise} - 请求结果
 */
export const turnOnRedLight = () => {
  const params = { trafficlight: '0,1,1' }
  return sendMqttMessage(params)
}

/**
 * 场景2：关闭所有交通灯
 * GPIO 15、45、46均输出LOW
 * @returns {Promise} - 请求结果
 */
export const turnOffAllTrafficLights = () => {
  const params = { trafficlight: '1,1,1' }
  return sendMqttMessage(params)
}

/**
 * 场景3：设置氛围灯为蓝色
 * 控制WS2812B RGB灯带显示纯蓝
 * @returns {Promise} - 请求结果
 */
export const setRgbToBlue = () => {
  const params = { rgb: '0,0,255' }
  return sendMqttMessage(params)
}

/**
 * 场景4：设置暖白色灯光
 * RGB灯带显示白色（R=G=B=255）
 * @returns {Promise} - 请求结果
 */
export const setRgbToWhite = () => {
  const params = { rgb: '255,255,255' }
  return sendMqttMessage(params)
}

/**
 * 场景5：关闭RGB灯带
 * 关闭WS2812B灯带
 * @returns {Promise} - 请求结果
 */
export const turnOffRgbLights = () => {
  const params = { rgb: '0,0,0' }
  return sendMqttMessage(params)
}

/**
 * 场景6：打开智能窗帘
 * 舵机旋转至180°（完全打开）
 * @returns {Promise} - 请求结果
 */
export const openCurtain = () => {
  const params = { steering: 180 }
  return sendMqttMessage(params)
}

/**
 * 场景7：关闭智能窗帘
 * 舵机旋转至0°（完全关闭）
 * @returns {Promise} - 请求结果
 */
export const closeCurtain = () => {
  const params = { steering: 0 }
  return sendMqttMessage(params)
}

/**
 * 场景9：夜间模式（组合指令）
 * 组合控制：关窗帘 + 开微弱红灯 + 关RGB
 * @returns {Promise} - 请求结果
 */
export const activateNightMode = () => {
  const params = {
    steering: 0,      // 关闭窗帘
    trafficlight: '0,1,1',  // 开启红灯
    rgb: '0,0,0'      // 关闭RGB灯带
  }
  return sendMqttMessage(params)
}

/**
 * 设置RGB灯颜色
 * @param {number} r - 红色通道值 (0-255)
 * @param {number} g - 绿色通道值 (0-255)
 * @param {number} b - 蓝色通道值 (0-255)
 * @returns {Promise} - 请求结果
 */
export const setRgbColor = (r, g, b) => {
  // 参数验证
  const validateColor = (color) => Math.max(0, Math.min(255, Math.floor(color || 0)))
  
  const params = {
    rgb: `${validateColor(r)},${validateColor(g)},${validateColor(b)}`
  }
  return sendMqttMessage(params)
}

/**
 * 控制交通灯
 * @param {boolean} redOn - 红灯是否开启
 * @param {boolean} yellowOn - 黄灯是否开启
 * @param {boolean} greenOn - 绿灯是否开启
 * @returns {Promise} - 请求结果
 */
export const controlTrafficLight = (redOn, yellowOn, greenOn) => {
  // 注意：API使用0表示开，1表示关
  const red = redOn ? '0' : '1'
  const yellow = yellowOn ? '0' : '1'
  const green = greenOn ? '0' : '1'
  
  const params = {
    trafficlight: `${red},${yellow},${green}`
  }
  return sendMqttMessage(params)
}

/**
 * 设置舵机角度
 * @param {number} angle - 舵机角度 (0-180)
 * @returns {Promise} - 请求结果
 */
export const setSteeringAngle = (angle) => {
  // 参数验证
  const validatedAngle = Math.max(0, Math.min(180, Math.floor(angle || 0)))
  
  const params = { steering: validatedAngle }
  return sendMqttMessage(params)
}

/**
 * 发送TTS语音消息
 * @param {string} text - 要转换为语音的文本
 * @returns {Promise} - 请求结果
 */
export const sendTtsMessage = (text) => {
  const params = { tts: text }
  return sendMqttMessage(params)
}

/**
 * 构建标准的MQTT参数格式（通用函数）
 * @param {Object} options - 控制选项
 * @param {number} options.steering - 舵机角度 (0-180)
 * @param {string} options.trafficlight - 交通灯状态，格式为"0,1,1"（红,黄,绿）
 * @param {string} options.rgb - RGB灯颜色，格式为"0,0,0"（R,G,B）
 * @param {string} options.tts - TTS语音文本
 * @returns {Object} 格式化后的参数对象
 */
export const buildMqttParams = (options = {}) => {
  const {
    steering,
    trafficlight,
    rgb,
    tts
  } = options
  
  const params = {}
  
  if (typeof steering === 'number') {
    params.steering = Math.max(0, Math.min(180, Math.floor(steering)))
  }
  
  if (typeof trafficlight === 'string' && /^[01],[01],[01]$/.test(trafficlight)) {
    params.trafficlight = trafficlight
  }
  
  if (typeof rgb === 'string' && /^\d{1,3},\d{1,3},\d{1,3}$/.test(rgb)) {
    params.rgb = rgb
  }
  
  if (typeof tts === 'string' && tts.trim()) {
    params.tts = tts.trim()
  }
  
  return params
}

/**
 * 生成AI回复模板
 * @param {string} action - 执行的动作类型
 * @returns {string} - 建议的回复文本
 */
export const getAiResponseTemplate = (action) => {
  const responseMap = {
    'turnOnRedLight': '已开启红色警示灯。',
    'turnOffAllTrafficLights': '所有交通灯已关闭。',
    'setRgbToBlue': '氛围灯已切换为蓝色。',
    'setRgbToWhite': '灯光已设为白色。',
    'turnOffRgbLights': 'RGB灯带已关闭。',
    'openCurtain': '窗帘已打开。',
    'closeCurtain': '窗帘已关闭。',
    'activateNightMode': '已进入夜间模式：窗帘关闭，红灯开启，彩灯关闭。',
    'customRgb': '已应用自定义颜色。',
    'setCurtainAngle': '窗帘角度已调整。',
    'controlTrafficLight': '交通灯状态已更新。',
    'sendTtsMessage': '语音消息已发送。'
  }
  
  return responseMap[action] || '控制命令已发送。'
}

/**
 * 格式化环境数据回复
 * @param {Object} data - 环境数据对象
 * @param {number} data.temperature - 温度(℃)
 * @param {number} data.humidity - 湿度(%)
 * @param {number} data.luminance - 光照强度(lux)
 * @returns {string} - 格式化的回复文本
 */
export const formatEnvironmentResponse = (data) => {
  const getValueText = (value, unit, errorText) => {
    return value === -1 ? errorText : `${value}${unit}`
  }
  
  const temperature = getValueText(data.temperature, '℃', '暂无法获取')
  const humidity = getValueText(data.humidity, '%', '暂无法获取')
  const luminance = getValueText(data.luminance, ' lux', '暂无法获取')
  
  return `当前室温 ${temperature}，湿度 ${humidity}，光照强度 ${luminance}。`
}

/**
 * 获取传感器异常提示
 * @param {Object} data - 环境数据对象或传感器类型
 * @returns {string|null} - 错误提示文本，如果没有异常则返回null
 */
export const getSensorErrorTips = (data) => {
  // 支持直接传入传感器类型字符串
  if (typeof data === 'string') {
    const errorTips = {
      'temperature': '温湿度传感器未响应，请检查连接。',
      'humidity': '温湿度传感器未响应，请检查连接。',
      'luminance': '光照传感器未就绪，可能未供电或I2C通信异常。',
      'steering': '舵机可能供电不足，请确认使用外接5V电源。'
    }
    return errorTips[data] || '传感器异常，请检查设备连接。'
  }
  
  // 支持传入环境数据对象
  if (data.temperature === -1 || data.humidity === -1) {
    return '温湿度传感器未响应，请检查连接。'
  }
  if (data.luminance === -1) {
    return '光照传感器未就绪，可能未供电或I2C通信异常。'
  }
  return null
}

// 默认导出所有函数，方便整体引入
export default {
  sendMqttMessage,
  turnOnRedLight,
  turnOffAllTrafficLights,
  setRgbToBlue,
  setRgbToWhite,
  turnOffRgbLights,
  openCurtain,
  closeCurtain,
  activateNightMode,
  setRgbColor,
  controlTrafficLight,
  setSteeringAngle,
  sendTtsMessage,
  buildMqttParams,
  getAiResponseTemplate,
  formatEnvironmentResponse,
  getSensorErrorTips
}