import { login as apiLogin, register as apiRegister } from '../../api/auth.js'

const state = {
  userInfo: uni.getStorageSync('userInfo') || null,
  token: uni.getStorageSync('token') || ''
}

const mutations = {
  SET_USER_INFO(state, userInfo) {
    state.userInfo = userInfo
    uni.setStorageSync('userInfo', userInfo)
  },
  SET_TOKEN(state, token) {
    state.token = token
    uni.setStorageSync('token', token)
  },
  LOGOUT(state) {
    state.userInfo = null
    state.token = ''
    uni.removeStorageSync('userInfo')
    uni.removeStorageSync('token')
  }
}

const actions = {
  async login({ commit }, userInfo) {
    const res = await apiLogin(userInfo)
    // 处理API返回的数据格式
    const token = res.data // 实际API返回的token在data字段中
    
    // 尝试获取完整的用户信息
    try {
      const { getUserInfo } = require('../../api/auth.js')
      const userInfoRes = await getUserInfo()
      if (userInfoRes.success) {
        commit('SET_USER_INFO', userInfoRes.data)
      } else {
        // 如果获取用户信息失败，使用登录时的用户名
        const mockUserInfo = {
          username: userInfo.username
        }
        commit('SET_USER_INFO', mockUserInfo)
      }
    } catch (error) {
      // 如果获取用户信息失败，使用登录时的用户名
      const mockUserInfo = {
        username: userInfo.username
      }
      commit('SET_USER_INFO', mockUserInfo)
    }
    
    commit('SET_TOKEN', token)
    return res
  },
  
  async register({ commit }, userInfo) {
    const res = await apiRegister(userInfo)
    return res
  },
  
  logout({ commit }) {
    commit('LOGOUT')
  }
}

const getters = {
  isLoggedIn: state => !!state.token,
  userInfo: state => state.userInfo,
  token: state => state.token
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}