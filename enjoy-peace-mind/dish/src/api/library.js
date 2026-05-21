// library.js
import request from './request.js'

export const getLibraryList = () => request.get('/library')
export const getLibraryById = (id) => request.get(`/library/${id}`)
export const addLibrary = (data) => request.post('/library', data)
export const updateLibrary = (data) => request.put('/library', data)
export const deleteLibrary = (id) => request.delete(`/library/${id}`)
export const uploadLibraryFile = (formData) => request.post('/library/upload', formData, {
  headers: {
    'Content-Type': 'multipart/form-data'
  }
})
export const getLibraryFiles = () => request.get('/library/files')
export const deleteLibraryFile = (filename) => request.delete(`/library/file/${filename}`)
export const getLibraryFileContent = (filename) => request.get(`/library/file/content/${filename}`)
