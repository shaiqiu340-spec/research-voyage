import { ref } from 'vue'
import { defineStore } from 'pinia'
import { login, logout, getUserInfo } from '@/api/auth'
import { setToken, removeToken, setUserInfo, removeUserInfo, getToken } from '@/utils/storage'
import router from '@/router'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const userInfo = ref({})
  const role = ref('')

  const loginAction = async (loginForm) => {
    try {
      const res = await login(loginForm)
      token.value = res.data.token
      role.value = res.data.role
      setToken(res.data.token)
      setUserInfo(res.data)
      userInfo.value = res.data
      
      ElMessage.success('登录成功')
      
      if (role.value === 'admin') {
        router.push('/admin/dashboard')
      } else {
        router.push('/teacher/dashboard')
      }
    } catch (error) {
      ElMessage.error(error.message || '登录失败')
      throw error
    }
  }

  const getUserInfoAction = async () => {
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
      role.value = res.data.role
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  const logoutAction = async () => {
    try {
      await logout()
    } catch (error) {
      console.error('登出失败:', error)
    } finally {
      token.value = ''
      userInfo.value = {}
      role.value = ''
      removeToken()
      removeUserInfo()
      router.push('/login')
    }
  }

  return {
    token,
    userInfo,
    role,
    loginAction,
    getUserInfoAction,
    logoutAction
  }
})
