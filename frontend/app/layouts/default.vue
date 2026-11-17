<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()
const error = ref(null)
async function signOut() {
  try { await auth.logout() } catch (e) { error.value = e }
}
</script>
<template>
  <header class="site-header"><div class="header-inner">
    <NuxtLink class="brand" to="/">Package Monitor</NuxtLink>
    <span v-if="auth.user">{{ auth.user.name }} · {{ auth.user.role }}</span>
  </div>
  <nav v-if="auth.user" class="main-nav" aria-label="Main navigation">
    <NuxtLink to="/orders">Orders</NuxtLink><NuxtLink to="/readings">Temperatures</NuxtLink>
    <NuxtLink v-if="auth.user.role !== 'CUSTOMER'" to="/sensors">Sensors</NuxtLink>
    <NuxtLink to="/impacts">Alerts</NuxtLink><NuxtLink to="/account">Account</NuxtLink>
    <NuxtLink v-if="auth.user.role === 'ADMIN'" to="/users">Users</NuxtLink>
    <NuxtLink v-if="auth.user.role !== 'CUSTOMER'" to="/orders/create">Logistics</NuxtLink>
    <NuxtLink v-if="auth.user.role !== 'CUSTOMER'" to="/simulator">Sensor simulator</NuxtLink>
    <button class="secondary small" @click="signOut">Sign out</button>
  </nav></header>
  <main class="page-shell"><RequestError :error="error" /><slot /></main>
</template>
