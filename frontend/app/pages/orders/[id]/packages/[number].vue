<script setup>
import { useAuthStore } from '~/stores/auth-store'
const route = useRoute()
const auth = useAuthStore()
const packages = await auth.request('/orders/' + route.params.id + '/packages')
const item = packages.find(p => p.number === Number(route.params.number))
if (!item) throw createError({ statusCode: 404, statusMessage: 'Package not found' })
await navigateTo('/packages/' + item.id, { replace: true })
</script><template><div /></template>
