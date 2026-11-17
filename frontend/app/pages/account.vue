<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()
const currentPassword = ref('')
const newPassword = ref('')
const error = ref(null)
async function update() {
  try {
    await auth.request('/auth/password', { method: 'PUT', body: { currentPassword: currentPassword.value, newPassword: newPassword.value } })
    auth.clear()
    await navigateTo('/auth/login')
  } catch (e) { error.value = e }
}
</script>
<template><section class="panel"><h1>{{ auth.user?.name }}</h1><p>{{ auth.user?.email }}</p>
<form @submit.prevent="update"><h2>Change password</h2>
<label>Current password<input v-model="currentPassword" type="password" autocomplete="current-password" required /></label>
<label>New password<input v-model="newPassword" type="password" autocomplete="new-password" required /></label>
<button>Change password and sign out</button><RequestError :error="error" />
</form></section></template>
