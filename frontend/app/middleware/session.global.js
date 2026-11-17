import { useAuthStore } from '~/stores/auth-store'
export default defineNuxtRouteMiddleware(async (to) => {
  if (to.path === '/auth/login') return
  const auth = useAuthStore()
  if (!auth.token) return navigateTo('/auth/login')
  if (!auth.user) {
    try { await auth.restore() }
    catch (error) {
      if (error.response?.status === 401) return navigateTo('/auth/login')
      throw error
    }
  }
  if (to.path === '/users' && auth.user.role !== 'ADMIN') return navigateTo('/')
})
