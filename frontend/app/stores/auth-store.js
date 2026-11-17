import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(sessionStorage.getItem('monitor-token'))
  const user = ref(null)
  const api = useRuntimeConfig().public.apiBase
  function clear() {
    token.value = null
    user.value = null
    sessionStorage.removeItem('monitor-token')
  }
  async function login(username, password) {
    const session = await $fetch(api + '/auth/login', { method: 'POST', body: { username, password } })
    token.value = session.token
    sessionStorage.setItem('monitor-token', session.token)
    await restore()
  }
  async function request(path, options = {}) {
    try {
      return await $fetch(api + path, { ...options, headers: { Authorization: 'Bearer ' + token.value } })
    } catch (error) {
      if (error.response?.status === 401) {
        clear()
        await navigateTo('/auth/login')
      }
      throw error
    }
  }
  async function restore() { user.value = await request('/auth/me') }
  async function logout() {
    await request('/auth/logout', { method: 'POST' })
    clear()
    await navigateTo('/auth/login')
  }
  return { token, user, clear, login, logout, request, restore }
})
