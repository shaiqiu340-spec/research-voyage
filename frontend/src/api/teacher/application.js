import request from '@/utils/request'

export function getMyApplications(params) {
  return request({
    url: '/teacher/applications',
    method: 'get',
    params
  })
}

export function getApplicationDetail(id) {
  return request({
    url: `/teacher/applications/${id}`,
    method: 'get'
  })
}

export function withdrawApplication(id) {
  return request({
    url: `/teacher/applications/${id}/withdraw`,
    method: 'post'
  })
}

export function submitProjectApproval(data) {
  return request({
    url: '/teacher/projects/approval',
    method: 'post',
    data
  })
}
