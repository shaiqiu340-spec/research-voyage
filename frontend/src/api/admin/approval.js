import request from '@/utils/request'

export function getPendingList(params) {
  return request({
    url: '/admin/approvals/pending',
    method: 'get',
    params
  })
}

export function getApprovalDetail(id) {
  return request({
    url: `/admin/approvals/${id}`,
    method: 'get'
  })
}

export function approve(id, data) {
  return request({
    url: `/admin/approvals/${id}/approve`,
    method: 'post',
    data
  })
}

export function reject(id, data) {
  return request({
    url: `/admin/approvals/${id}/reject`,
    method: 'post',
    data
  })
}
