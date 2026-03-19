import request from '@/utils/request'

export function getAchievementList(params) {
  return request({
    url: '/admin/achievements',
    method: 'get',
    params
  })
}

export function getAchievementDetail(id) {
  return request({
    url: `/admin/achievements/${id}`,
    method: 'get'
  })
}

export function deleteAchievement(id) {
  return request({
    url: `/admin/achievements/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

export function adminTogglePublicStatus(id) {
  return request({
    url: `/admin/achievements/${id}/public`,
    method: 'put'
  })
}
