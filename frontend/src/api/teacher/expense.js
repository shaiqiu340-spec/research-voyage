import request from '@/utils/request'

export function getMyExpenses(params) {
  return request({
    url: '/teacher/expenses',
    method: 'get',
    params
  })
}

export function getExpenseDetail(id) {
  return request({
    url: `/teacher/expenses/${id}`,
    method: 'get'
  })
}

export function applyExpense(data) {
  return request({
    url: '/teacher/expenses',
    method: 'post',
    data
  })
}
