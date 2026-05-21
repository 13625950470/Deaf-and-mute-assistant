// 聊天相关接口
import request from './request.js'

/**
 * 获取助手响应
 * API文档: GET /chat/assistant
 * @param {number} userId - 用户ID（必需）
 * @param {string} [message] - 消息内容（可选）
 * @returns {Promise} - 请求结果
 */
export const getAssistantResponse = (userId, message) => {
  const params = {
    userId
  }
  
  if (message) {
    params.message = message
  }
  
  return request.get('/chat/assistant', { params })
}

/**
 * 获取角色助手响应
 * API文档: GET /chat/roleAssistant
 * @param {number} userId - 用户ID（必需）
 * @param {string} currentData - 当前数据（必需）
 * @param {string} [message] - 消息内容（可选）
 * @returns {Promise} - 请求结果
 */
export const getRoleAssistantResponse = (userId, currentData, message) => {
  const params = {
    userId,
    currentData: JSON.stringify(currentData), // ← 关键：转成字符串！
    ...(message ? { message: message.trim() } : {}) // 防止尾随空格
  }
  
  return request.get('/chat/roleAssistant', { params })
}

/**
 * 获取流式助手响应
 * API文档: GET /chat/stream/assistant
 * @param {number} userId - 用户ID（必需）
 * @param {string} [message] - 消息内容（可选）
 * @returns {Promise} - 请求结果
 */
// api/chat.js
export const getStreamAssistantResponse = (userId, message) => {
  // 手动双重编码 message
  const encodedMessage = encodeURI(encodeURIComponent(message))
  
  const url = `/chat/stream/assistant?userId=${userId}&message=${encodedMessage}`
  
  return fetch(url, {
    method: 'GET',
    headers: {
      'Accept': 'text/event-stream'
    }
  })
}

/**
 * SSE聊天接口
 * API文档: GET /chat/stream
 * @param {string} [message] - 消息内容（可选）
 * @returns {Promise} - 请求结果
 */
export const getChatSse = (message) => {
  const params = {}
  
  if (message) {
    params.message = message
  }
  
  return request.get('/chat/stream', { params })
}

/**
 * 部分SSE聊天接口
 * API文档: GET /chat/stream/partial
 * @param {string} [message] - 消息内容（可选）
 * @returns {Promise} - 请求结果
 */
export const getChatSsePartial = (message) => {
  const params = {}
  
  if (message) {
    params.message = message
  }
  
  // 设置特定的响应类型
  const options = {
    headers: {
      'Accept': 'text/event-stream;charset=utf-8'
    }
  }
  
  return request.get('/chat/stream/partial', { params, ...options })
}