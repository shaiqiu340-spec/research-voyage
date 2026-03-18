import request from '@/utils/request'

export function getProjectList(params) {
  return request({
    url: '/admin/projects',
    method: 'get',
    params
  })
}

export function getProjectDetail(id) {
  return request({
    url: `/admin/projects/${id}`,
    method: 'get'
  })
}

export function terminateProject(id) {
  return request({
    url: `/admin/projects/${id}/terminate`,
    method: 'put'
  })
}

export function deleteProject(id) {
  return request({
    url: `/admin/projects/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

export function getDashboardStat() {
  return request({
    url: '/admin/dashboard/stat',
    method: 'get'
  })
}
