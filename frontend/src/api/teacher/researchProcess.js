import request from '@/utils/request'

export function getProcessPage(params) {
  return request({
    url: '/teacher/research-process/page',
    method: 'get',
    params
  })
}

export function getProcessById(id) {
  return request({
    url: `/teacher/research-process/${id}`,
    method: 'get'
  })
}

export function createProcess(data) {
  return request({
    url: '/teacher/research-process',
    method: 'post',
    data
  })
}

export function updateProcess(data) {
  return request({
    url: '/teacher/research-process',
    method: 'put',
    data
  })
}

export function deleteProcess(id) {
  return request({
    url: `/teacher/research-process/${id}`,
    method: 'delete'
  })
}
