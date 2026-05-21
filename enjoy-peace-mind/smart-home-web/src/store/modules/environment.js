import { getLatestEnvironmentData, getEnvironmentHistory } from '../../api/environment.js'

const state = {
  currentData: {
    temperature: 0,
    humidity: 0,
    luminance: 0,
    utcdate: []
  },
  historyData: []
}

const mutations = {
  SET_CURRENT_DATA(state, data) {
    state.currentData = data
  },
  SET_HISTORY_DATA(state, data) {
    state.historyData = data
  }
}

const actions = {
  // 获取最新的环境数据
  async fetchCurrentData({ commit }) {
    const res = await getLatestEnvironmentData()
    commit('SET_CURRENT_DATA', res.data)
    return res
  },
  
  // 获取历史环境数据
  async fetchHistoryData({ commit }, params) {
    const res = await getEnvironmentHistory(params)
    console.log('获取历史环境数据:', res.data)
    commit('SET_HISTORY_DATA', res.data)
    return res
  }
}

const getters = {
  currentData: state => state.currentData,
  historyData: state => state.historyData
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}