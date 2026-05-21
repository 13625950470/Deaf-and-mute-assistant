// 环境数据接口
import request from './request.js'

// 获取最新的环境数据
export const getLatestEnvironmentData = () => {
  return request.get('/data')
}

// 获取历史环境数据
export const getEnvironmentHistory = (params) => {
  return request.get('/data/last', { params })
}