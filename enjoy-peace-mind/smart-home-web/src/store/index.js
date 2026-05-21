// src/store/index.js
import Vue from 'vue'
import Vuex from 'vuex'
import auth from './modules/auth.js'
import device from './modules/device.js'
import environment from './modules/environment.js'

Vue.use(Vuex)

// 从环境变量读取 API 基础地址（推荐方式）
const apiBaseUrl = process.env.VUE_APP_API_BASE_URL || 'http://mysvip.fun:8080'

export default new Vuex.Store({
  // ✅ 在根 state 中添加 apiBaseUrl
  state: {
    apiBaseUrl
  },
  getters: {
    // 可选：提供 getter 便于访问
    apiBaseUrl: (state) => state.apiBaseUrl
  },
  mutations: {
    // 可选：允许动态修改（一般开发阶段不需要）
    SET_API_BASE_URL(state, url) {
      state.apiBaseUrl = url
    }
  },
  actions: {},
  modules: {
    auth,
    device,
    environment
  }
})