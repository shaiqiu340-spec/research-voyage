import request from '@/utils/request'

export function getStudentList(params) {
  return request({
    url: '/teacher/students',
    method: 'get',
    params
  })
}

export function getStudentDetail(id) {
  return request({
    url: `/teacher/students/${id}`,
    method: 'get'
  })
}

export function createStudent(data) {
  return request({
    url: '/teacher/students',
    method: 'post',
    data
  })
}

export function updateStudent(id, data) {
  return request({
    url: `/teacher/students/${id}`,
    method: 'put',
    data
  })
}

export function deleteStudent(id) {
  return request({
    url: `/teacher/students/${id}`,
    method: 'delete'
  })
}
