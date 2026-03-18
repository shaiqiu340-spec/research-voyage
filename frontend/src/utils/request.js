import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      ElMessage.error(res.message || '请求失败')
      if (res.code === 401) {
        localStorage.removeItem('token')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    console.error('Request Error:', error)
    let message = error.message || '网络错误'
    if (error.response) {
      const { status, data } = error.response
      if (data && data.message) {
        message = data.message
      } else {
        switch (status) {
          case 400: message = '请求参数错误 (400)'; break
          case 401:
            message = '未授权，请重新登录 (401)'
            localStorage.removeItem('token')
            router.push('/login')
            break
          case 403: message = '拒绝访问 (403)'; break
          case 404: message = '请求地址出错 (404)'; break
          case 408: message = '请求超时 (408)'; break
          case 500: message = '服务器内部错误 (500)'; break
          case 501: message = '服务未实现 (501)'; break
          case 502: message = '网关错误 (502)'; break
          case 503: message = '服务不可用 (503)'; break
          case 504: message = '网关超时 (504)'; break
          case 505: message = 'HTTP版本不受支持 (505)'; break
          default: message = `连接出错 (${status})`
        }
      }
    }
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  }
)

export default request
