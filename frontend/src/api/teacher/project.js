import request from '@/utils/request'

export function getMyProjects(params) {
  return request({
    url: '/teacher/projects',
    method: 'get',
    params
  })
}

export function getProjectDetail(id) {
  return request({
    url: `/teacher/projects/${id}`,
    method: 'get'
  })
}

export function createProject(data) {
  return request({
    url: '/teacher/projects',
    method: 'post',
    data
  })
}

export function updateProject(id, data) {
  return request({
    url: `/teacher/projects/${id}`,
    method: 'put',
    data
  })
}

export function updateProgress(id, progress) {
  return request({
    url: `/teacher/projects/${id}/progress`,
    method: 'put',
    params: { progress }
  })
}

export function getDashboardStat() {
  return request({
    url: '/teacher/dashboard/stat',
    method: 'get'
  })
}
