import request from '@/utils/request'

export function getProjectMembers(projectId) {
  return request({
    url: `/teacher/projects/${projectId}/members`,
    method: 'get'
  })
}

export function addProjectMember(projectId, userId, role) {
  return request({
    url: `/teacher/projects/${projectId}/members`,
    method: 'post',
    params: { userId, role }
  })
}

export function removeProjectMember(projectId, userId) {
  return request({
    url: `/teacher/projects/${projectId}/members/${userId}`,
    method: 'delete'
  })
}

export function getTeacherList() {
  return request({
    url: '/admin/users',
    method: 'get',
    params: { role: 'teacher', size: 1000 }
  })
}

export function addProjectMemberByRealName(projectId, realName) {
  return request({
    url: `/teacher/projects/${projectId}/members/by-realname`,
    method: 'post',
    params: { realName }
  })
}
