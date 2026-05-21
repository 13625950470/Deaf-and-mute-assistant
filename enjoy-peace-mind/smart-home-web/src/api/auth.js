// 认证相关接口
import request from './request.js'

// 登录 - GET /user/login
export const login = (data) => {
 return request.post('/user/login', {
    username: data.username,
    password: data.password
  });
}

// 注册 - POST /user/register
export const register = (data) => {
  // 直接将用户数据作为 JSON body 发送
  return request.post('/user/register', {
    username: data.username,
    password: data.password,
    phone: data.phone,
    email: data.email,
    equipmentMac: data.equipment_mac  // 注意：Java 字段是 equipmentMac（驼峰）
  });
}

// 获取用户信息
export const getUserInfo = () => {
  return request.get('/user')
}