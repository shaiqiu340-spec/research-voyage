import request from '@/utils/request'

export function getProjectMembers(projectId) {
  return request({
    url: '/teacher/members',
    method: 'get',
    params: { projectId }
  })
}

export function addProjectMember(projectId, studentNo) {
  return request({
    url: '/teacher/members',
    method: 'post',
    params: { projectId, studentNo }
  })
}

export function removeProjectMember(memberId) {
  return request({
    url: `/teacher/members/${memberId}`,
    method: 'delete'
  })
}
