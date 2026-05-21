// 请求封装
import Fly from 'flyio/dist/npm/fly'

const request = new Fly()

// 配置基础URL
request.config.baseURL = 'http://mysvip.fun:8081'

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 添加token
    const token = uni.getStorageSync('token')
    if (token) {
      // 添加Bearer前缀，这是JWT token的标准格式
      config.headers['Authorization'] = 'Bearer ' + token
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
    
    // 检查是否是错误响应（code格式）
    if (res.code && res.code !== 200) {
      // 登录失效处理
      if (res.code === 401) {
        uni.removeStorageSync('token')
        uni.removeStorageSync('userInfo')
        uni.navigateTo({ url: '/pages/auth/login' })
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    // 检查是否是success格式的响应
    if (res.success !== undefined) {
      return res
    }
    // 如果没有code字段，直接返回数据（适用于后端直接返回列表或对象的情况）
    return res
  },
  error => {
    uni.showToast({
      title: '网络错误，请稍后重试',
      icon: 'none'
    })
    // 确保返回的是字符串错误信息，而不是错误对象
    const errorMessage = error.message || error.msg || error.errMsg || '网络请求失败'
    return Promise.reject(new Error(errorMessage))
  }
)

export default request