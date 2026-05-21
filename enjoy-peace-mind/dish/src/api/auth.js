// user.js
import request from './request.js'

export const login = (data) => request.post('/user/login', data)
export const register = (data) => request.post('/user/register', data) // 前端传 equipmentMac
export const getUserInfo = () => request.get('/user/me')
export const getUserList = (params) => request.get('/user/page', { params })
export const getUserById = (id) => request.get(`/user/${id}`)
export const addUser = (data) => request.post('/user', data)
export const updateUser = (data) => request.put('/user', data)
export const deleteUser = (id) => request.delete(`/user/${id}`)