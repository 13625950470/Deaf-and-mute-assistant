// 智能场景接口
import request from './request.js'

// 获取场景列表
export const getScenes = async () => {
  // 发送真实请求
  const response = await request.get('/api/scene/user')
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    // 为每个场景添加默认图标
    const scenesWithIcons = response.data.map(scene => ({
      ...scene,
      icon: getSceneIcon(scene.name)
    }))
    return {
      success: true,
      message: response.message || '获取场景列表成功',
      data: scenesWithIcons
    }
  }
  throw new Error(response.message || '获取场景列表失败')
}

// 获取推荐场景
export const getRecommendedScenes = async () => {
  // 发送真实请求
  const response = await request.get('/api/scene/recommended')
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    // 为每个场景添加默认图标
    const scenesWithIcons = response.data.map(scene => ({
      ...scene,
      icon: getSceneIcon(scene.name)
    }))
    return {
      success: true,
      message: response.message || '获取推荐场景成功',
      data: scenesWithIcons
    }
  }
  throw new Error(response.message || '获取推荐场景失败')
}

// 根据场景名称获取对应图标
function getSceneIcon(sceneName) {
  const iconMap = {
    '欢迎回家': '🏠',
    '影院模式': '🎬',
    '睡眠模式': '😴',
    '阅读模式': '📚',
    '派对模式': '🎉'
  }
  return iconMap[sceneName] || '🎬'
}

// 创建场景
export const createScene = async (sceneData) => {
  // 发送真实请求
  const response = await request.post('/api/scene', sceneData)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '场景创建成功',
      data: {
        ...response.data,
        icon: getSceneIcon(response.data.name),
        status: response.data.status ? 'enabled' : 'disabled'
      }
    }
  }
  throw new Error(response.message || '创建场景失败')
}

// 更新场景
export const updateScene = async (sceneId, sceneData) => {
  // 发送真实请求
  const response = await request.put(`/api/scene/${sceneId}`, sceneData)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '场景更新成功',
      data: {
        ...response.data,
        icon: getSceneIcon(response.data.name),
        status: response.data.status ? 'enabled' : 'disabled'
      }
    }
  }
  throw new Error(response.message || '更新场景失败')
}

// 删除场景
export const deleteScene = async (sceneId) => {
  // 发送真实请求
  const response = await request.delete(`/api/scene/${sceneId}`)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '场景删除成功'
    }
  }
  throw new Error(response.message || '场景删除失败')
}

// 切换场景状态
export const toggleSceneStatus = async (sceneId) => {
  // 发送真实请求
  const response = await request.put(`/api/scene/${sceneId}/status`)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '场景状态切换成功',
      data: {
        ...response.data,
        status: response.data.status ? 'enabled' : 'disabled'
      }
    }
  }
  throw new Error(response.message || '切换场景状态失败')
}

// 添加场景设备
export const addSceneDevice = async (sceneDevice) => {
  // 发送真实请求
  const response = await request.post('/api/scene/device', sceneDevice)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '场景设备添加成功',
      data: response.data
    }
  }
  throw new Error(response.message || '添加场景设备失败')
}

// 添加场景命令
export const addSceneCommand = async (sceneCommand) => {
  // 发送真实请求
  const response = await request.post('/api/scene/command', sceneCommand)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '场景命令添加成功',
      data: response.data
    }
  }
  throw new Error(response.message || '添加场景命令失败')
}

// 执行场景
export const executeScene = async (sceneId) => {
  // 发送真实请求
  const response = await request.post(`/api/scene/execute/${sceneId}`)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '场景执行成功',
      data: {
        scene: {
          id: sceneId
        },
        executedAt: new Date().toISOString(),
        status: 'success',
        result: response.data
      }
    }
  }
  throw new Error(response.message || '场景执行失败')
}

// 获取设备命令列表
export const getDeviceCommands = async (deviceId) => {
  // 发送真实请求
  const response = await request.get(`/api/scene/device/${deviceId}/commands`)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '获取设备命令列表成功',
      data: response.data
    }
  }
  throw new Error(response.message || '获取设备命令列表失败')
}

// 获取场景执行历史
export const getSceneHistory = async () => {
  // 发送真实请求
  const response = await request.get('/api/scene/history')
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '获取场景执行历史成功',
      data: response.data
    }
  }
  throw new Error(response.message || '获取场景执行历史失败')
}

// 获取用户调度列表
export const getUserSchedules = async () => {
  // 发送真实请求
  const response = await request.get('/api/schedules')
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '获取调度列表成功',
      data: response.data
    }
  }
  throw new Error(response.message || '获取调度列表失败')
}

// 获取场景调度列表
export const getSceneSchedules = async (sceneId) => {
  // 发送真实请求
  const response = await request.get(`/api/schedules/scene/${sceneId}`)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '获取场景调度列表成功',
      data: response.data
    }
  }
  throw new Error(response.message || '获取场景调度列表失败')
}

// 创建调度
export const createSchedule = async (scheduleData) => {
  // 发送真实请求
  const response = await request.post('/api/schedules', scheduleData)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '创建调度成功',
      data: response.data
    }
  }
  throw new Error(response.message || '创建调度失败')
}

// 更新调度
export const updateSchedule = async (scheduleId, scheduleData) => {
  // 发送真实请求
  const response = await request.put(`/api/schedules/${scheduleId}`, scheduleData)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '更新调度成功',
      data: response.data
    }
  }
  throw new Error(response.message || '更新调度失败')
}

// 删除调度
export const deleteSchedule = async (scheduleId) => {
  // 发送真实请求
  const response = await request.delete(`/api/schedules/${scheduleId}`)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '删除调度成功'
    }
  }
  throw new Error(response.message || '删除调度失败')
}

// 切换调度状态
export const toggleScheduleStatus = async (scheduleId) => {
  // 发送真实请求
  const response = await request.patch(`/api/schedules/${scheduleId}/status`)
  // 适配后端响应格式
  if (response.code === 200 || response.success) {
    return {
      success: true,
      message: response.message || '切换调度状态成功',
      data: response.data
    }
  }
  throw new Error(response.message || '切换调度状态失败')
}
