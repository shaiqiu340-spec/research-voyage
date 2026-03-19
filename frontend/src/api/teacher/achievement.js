import request from '@/utils/request'

export function getMyAchievements(params) {
  return request({
    url: '/teacher/achievements',
    method: 'get',
    params
  })
}

export function getAchievementDetail(id) {
  return request({
    url: `/teacher/achievements/${id}`,
    method: 'get'
  })
}

export function submitAchievement(data) {
  return request({
    url: '/teacher/achievements',
    method: 'post',
    data
  })
}

export function togglePublicStatus(id) {
  return request({
    url: `/teacher/achievements/${id}/public`,
    method: 'put'
  })
}

export function getPublicAchievements(params) {
  return request({
    url: '/teacher/achievements/public',
    method: 'get',
    params
  })
}
