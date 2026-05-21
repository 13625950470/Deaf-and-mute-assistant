// 请求封装
import axios from 'axios'

// 创建axios实例
const request = axios.create({
  baseURL: 'http://mysvip.fun:8081',
  timeout: 5000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 添加token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    
    // 根据实际项目的响应码处理
    if (res.code !== 200) {
      // 登录失效处理
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        // 跳转到登录页面或刷新当前页面
        window.location.reload()
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    // 使用Element Plus的消息提示
    console.error('网络错误，请稍后重试', error)
    return Promise.reject(error)
  }
)

export default request