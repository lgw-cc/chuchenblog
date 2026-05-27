import request from '@/utils/request'

// 获取启用的音乐列表（公开）
export function getEnabledMusic() {
  return request.get('/music/enabled')
}

// 管理员 API
export function getMusicPage(params) {
  return request.get('/admin/music', { params })
}

export function getMusicById(id) {
  return request.get(`/admin/music/${id}`)
}

export function addMusic(data) {
  return request.post('/admin/music', data)
}

export function updateMusic(id, data) {
  return request.put(`/admin/music/${id}`, data)
}

export function deleteMusic(id) {
  return request.delete(`/admin/music/${id}`)
}

// 上传音乐文件
export function uploadMusic(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/admin/music/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
