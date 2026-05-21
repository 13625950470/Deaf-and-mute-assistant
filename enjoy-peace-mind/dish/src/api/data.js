// data.js
import request from './request.js'

export const getLatestData = () => request.get('/data')
export const getLastNData = (limit = 20) => request.get('/data/last', { params: { limit } })
export const getDataPage = (params) => request.get('/data/page', { params })
export const addData = (data) => request.post('/data', data)
export const updateData = (data) => request.put('/data', data)
export const deleteData = (id) => request.delete(`/data/${id}`)

//查询mac最后一条数据
export const getDataMacLatest = (mac) => request.get('/data/mac?macaddress=' + mac)
