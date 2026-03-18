import request from '@/utils/request'

export function getExpenseList(params) {
  return request({
    url: '/admin/expenses',
    method: 'get',
    params
  })
}

export function getExpenseDetail(id) {
  return request({
    url: `/admin/expenses/${id}`,
    method: 'get'
  })
}

export function deleteExpense(id) {
  return request({
    url: `/admin/expenses/${id}`,
    method: 'delete',
    headers: {
      'Content-Type': 'application/json'
    }
  })
}
