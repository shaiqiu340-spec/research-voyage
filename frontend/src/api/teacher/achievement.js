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
