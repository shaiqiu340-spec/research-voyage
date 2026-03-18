import request from '@/utils/request'

export function getDocumentList(params) {
  return request({
    url: '/teacher/documents',
    method: 'get',
    params
  })
}

export function getDocumentDetail(id) {
  return request({
    url: `/teacher/documents/${id}`,
    method: 'get'
  })
}

export function uploadDocument(data) {
  const formData = new FormData()
  formData.append('file', data.file)
  formData.append('title', data.title)
  if (data.category) {
    formData.append('category', data.category)
  }
  return request({
    url: '/teacher/documents',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function deleteDocument(id) {
  return request({
    url: `/teacher/documents/${id}`,
    method: 'delete'
  })
}

export function downloadDocument(id) {
  return request({
    url: `/teacher/documents/${id}/download`,
    method: 'get',
    responseType: 'blob'
  })
}
