<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()
const { data: users, refresh, error: listError } = await useAsyncData('admin-users', () => auth.request('/users'))
const selected = ref('')
const mode = ref('create')
const form = reactive({ username: '', password: '', name: '', email: '', role: 'CUSTOMER', active: true })
const error = ref(null)
const notice = ref('')
const busy = ref(false)
const historyKey = ref(0)
watch(selected, id => {
  const user = users.value?.find(u => u.id === id)
  if (user) Object.assign(form, { name: user.name, email: user.email, role: user.role, active: user.active })
})
async function submit() {
  error.value = null
  notice.value = ''
  busy.value = true
  const path = '/users/' + selected.value
  try {
    let result
    switch (mode.value) {
      case 'create':
        result = await auth.request('/users', { method: 'POST', body: { username: form.username, password: form.password, name: form.name, email: form.email, role: form.role } })
        form.password = ''
        break
      case 'edit':
        result = await auth.request(path, { method: 'PUT', body: { name: form.name, email: form.email } })
        break
      case 'role':
        result = await auth.request(path + '/role', { method: 'PUT', body: { role: form.role } })
        break
      case 'status':
        result = await auth.request(path + '/status', { method: 'PATCH', body: { active: form.active } })
        break
    }
    notice.value = 'Saved user ' + result.username
    await refresh()
    historyKey.value++
  } catch (e) { error.value = e }
  finally { busy.value = false }
}
</script>
<template><section class="panel"><h1>User administration</h1><RequestError :error="listError || error" />
<form @submit.prevent="submit">
<label>Operation<select v-model="mode"><option value="create">Create user</option><option value="edit">Edit profile</option>
<option value="role">Change role</option><option value="status">Change status</option><option value="history">View activity</option></select></label>
<label v-if="mode !== 'create'">User<select v-model="selected" required><option value="" disabled>Select user</option>
<option v-for="u in users" :key="u.id" :value="u.id">{{ u.username }} · {{ u.role }} · {{ u.active ? 'Active' : 'Inactive' }}</option></select></label>
<template v-if="mode === 'create'"><label>Username<input v-model.trim="form.username" maxlength="64" required /></label>
<label>Password<input v-model="form.password" type="password" autocomplete="new-password" required /></label></template>
<template v-if="['create','edit'].includes(mode)"><label>Name<input v-model.trim="form.name" required maxlength="120" /></label>
<label>Email<input v-model.trim="form.email" type="email" required /></label></template>
<label v-if="['create','role'].includes(mode)">Role<select v-model="form.role"><option>CUSTOMER</option><option>MANAGER</option><option>ADMIN</option></select></label>
<label v-if="mode === 'status'"><input v-model="form.active" type="checkbox" /> Active</label>
<button v-if="mode !== 'history'" :disabled="busy">Save</button></form><p role="status">{{ notice }}</p>
<ApiTable v-if="selected && mode === 'history'" :key="historyKey" title="Activity history" :path="'/users/' + selected + '/history'" />
</section></template>
