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
<template>
  <div class="pm-settings">
    <h1>User administration</h1>
    <div class="pm-admin-grid">
      <aside class="panel pm-controls">
        <h2>Manage users</h2>
        <label>Operation
          <select v-model="mode" :disabled="busy">
            <option value="create">Create user</option>
            <option value="edit">Edit profile</option>
            <option value="role">Change role</option>
            <option value="status">Change status</option>
            <option value="history">View activity</option>
          </select>
        </label>
        <label v-if="mode !== 'create'">User
          <select v-model="selected" :disabled="busy">
            <option value="" disabled>Select user</option>
            <option v-for="u in users" :key="u.id" :value="u.id">
              {{ u.username }} · {{ u.role }} · {{ u.active ? 'Active' : 'Inactive' }}
            </option>
          </select>
        </label>
        <RequestError :error="listError" />
      </aside>

      <section v-if="mode !== 'history'" class="panel pm-editor">
        <h2>{{ { create: 'Create user', edit: 'Edit profile', role: 'Change role', status: 'Change status' }[mode] }}</h2>
        <p v-if="mode !== 'create' && !selected" class="pm-empty">Select a user to continue.</p>

        <form v-else class="pm-form" @submit.prevent="submit">
          <div v-if="mode === 'create' || mode === 'edit'" class="pm-field-pair">
            <label>Name
              <input v-model.trim="form.name" maxlength="120" autocomplete="off" required />
            </label>
            <label>Email
              <input v-model.trim="form.email" type="email" maxlength="254" autocomplete="off" required />
            </label>
          </div>

          <div v-if="mode === 'create'" class="pm-field-pair">
            <label>Username
              <input v-model.trim="form.username" maxlength="64" autocapitalize="none"
                :spellcheck="false" autocomplete="off" required />
            </label>
            <label>Password
              <input v-model="form.password" type="password" autocomplete="new-password" required />
            </label>
          </div>

          <label v-if="mode === 'create' || mode === 'role'" class="pm-role-field">Role
            <select v-model="form.role">
              <option>CUSTOMER</option><option>MANAGER</option><option>ADMIN</option>
            </select>
          </label>
          <label v-if="mode === 'status'" class="pm-check">
            <input v-model="form.active" type="checkbox" /> Active
          </label>

          <RequestError :error="error" />
          <div class="pm-actions">
            <button :disabled="busy">{{ busy ? 'Saving…' : mode === 'create' ? 'Create user' : 'Save changes' }}</button>
          </div>
          <p v-if="notice" role="status" class="pm-success">{{ notice }}</p>
        </form>
      </section>

      <ApiTable v-else-if="selected" :key="historyKey" title="Activity history"
        :path="'/users/' + selected + '/history'" />
      <section v-else class="panel">
        <h2>Activity history</h2>
        <p class="pm-empty">Select a user to see their activity.</p>
      </section>
    </div>
  </div>
</template>
