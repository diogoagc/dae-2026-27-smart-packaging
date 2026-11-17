<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()
const username = ref('')
const password = ref('')
const error = ref(null)
const busy = ref(false)
async function login() {
  busy.value = true
  error.value = null
  try {
    await auth.login(username.value, password.value)
    await navigateTo('/orders')
  } catch (e) { error.value = e }
  finally { busy.value = false }
}
</script>
<template><section class="panel"><h1>Sign in</h1>
  <form @submit.prevent="login">
    <label>Username<input v-model.trim="username" autocomplete="username" required /></label>
    <label>Password<input v-model="password" type="password" autocomplete="current-password" required /></label>
    <button :disabled="busy">Sign in</button><RequestError :error="error" />
  </form>
</section></template>
