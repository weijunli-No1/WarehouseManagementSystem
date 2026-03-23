import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('wms_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('wms_user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

  function setLogin(data) {
    token.value = data.token
    userInfo.value = data.user
    localStorage.setItem('wms_token', data.token)
    localStorage.setItem('wms_user', JSON.stringify(data.user))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('wms_token')
    localStorage.removeItem('wms_user')
  }

  return { token, userInfo, isLoggedIn, isAdmin, setLogin, logout }
})
