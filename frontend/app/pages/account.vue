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
<template>
  <div class="pm-settings">
    <h1>Account</h1>
    <div class="pm-account-grid">
      <section class="panel pm-profile">
        <span class="pm-avatar pm-avatar-large" aria-hidden="true">
          {{ auth.user?.name?.charAt(0)?.toUpperCase() }}
        </span>
        <h2>{{ auth.user?.name }}</h2>
        <p>{{ auth.user?.email }}</p>
        <dl class="pm-profile-data">
          <div><dt>Username</dt><dd>{{ auth.user?.username }}</dd></div>
          <div><dt>Role</dt><dd>{{ auth.user?.role }}</dd></div>
        </dl>
      </section>

      <section class="panel">
        <h2>Change password</h2>
        <form class="pm-form" @submit.prevent="update">
          <label>Current password
            <input v-model="currentPassword" type="password" autocomplete="current-password" required />
          </label>
          <label>New password
            <input v-model="newPassword" type="password" autocomplete="new-password" required />
          </label>
          <RequestError :error="error" />
          <div class="pm-actions"><button>Change password and sign out</button></div>
        </form>
      </section>
    </div>
  </div>
</template>
