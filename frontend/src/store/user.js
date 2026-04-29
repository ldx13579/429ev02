import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, getUserInfo } from '@/api/auth'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const token = ref(localStorage.getItem('token') || '')

  const handleLogin = async (loginData) => {
    try {
      const res = await login(loginData)
      if (res.code === 200) {
        token.value = res.data.token
        userInfo.value = {
          userId: res.data.userId,
          username: res.data.username,
          name: res.data.name,
          role: res.data.role,
          department: res.data.department
        }
        localStorage.setItem('token', res.data.token)
        return true
      } else {
        ElMessage.error(res.message)
        return false
      }
    } catch (error) {
      ElMessage.error('登录失败，请稍后重试')
      return false
    }
  }

  const getUserInfoAsync = async () => {
    try {
      const res = await getUserInfo()
      if (res.code === 200) {
        userInfo.value = res.data
        return true
      } else {
        return false
      }
    } catch (error) {
      return false
    }
  }

  const logout = () => {
    userInfo.value = null
    token.value = ''
    localStorage.removeItem('token')
  }

  const isStudent = () => {
    return userInfo.value?.role === 'STUDENT'
  }

  const isTeacher = () => {
    return userInfo.value?.role === 'TEACHER'
  }

  const isAdmin = () => {
    return userInfo.value?.role === 'ADMIN'
  }

  return {
    userInfo,
    token,
    handleLogin,
    getUserInfo: getUserInfoAsync,
    logout,
    isStudent,
    isTeacher,
    isAdmin
  }
})
