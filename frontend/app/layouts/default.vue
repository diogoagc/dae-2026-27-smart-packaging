<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()
const error = ref(null)
async function signOut() {
  try { await auth.logout() } catch (e) { error.value = e }
}
</script>
<template>
  <div class="pm-workspace">
    <a class="pm-skip" href="#pm-main">Skip to content</a>

    <header class="pm-header">
      <div class="pm-bar">
        <NuxtLink to="/" class="pm-brand">
          <img src="/favicon.svg" width="32" height="32" alt="" />
          <span>Package Monitor</span>
        </NuxtLink>

        <div v-if="auth.user" class="pm-session">
          <NuxtLink to="/account" class="pm-identity" aria-label="Open account">
            <span class="pm-avatar" aria-hidden="true">
              {{ auth.user.name?.charAt(0)?.toUpperCase() }}
            </span>
            <span class="pm-identity-text">
              <strong>{{ auth.user.name }}</strong>
              <small>{{ auth.user.role }}</small>
            </span>
          </NuxtLink>
          <button type="button" class="pm-signout" @click="signOut">Sign out</button>
        </div>
      </div>

      <nav v-if="auth.user" class="pm-nav" aria-label="Main navigation">
        <div class="pm-nav-inner">
          <NuxtLink to="/orders">Orders</NuxtLink>
          <NuxtLink to="/readings">Temperatures</NuxtLink>
          <NuxtLink v-if="auth.user.role !== 'CUSTOMER'" to="/sensors">Sensors</NuxtLink>
          <NuxtLink to="/impacts">Alerts</NuxtLink>
          <NuxtLink v-if="auth.user.role !== 'CUSTOMER'" to="/orders/create">Logistics</NuxtLink>
          <NuxtLink v-if="auth.user.role !== 'CUSTOMER'" to="/simulator">Sensor simulator</NuxtLink>
          <NuxtLink v-if="auth.user.role === 'ADMIN'" to="/users">Users</NuxtLink>
          <NuxtLink to="/account">Account</NuxtLink>
        </div>
      </nav>
    </header>

    <main id="pm-main" class="pm-main">
      <RequestError :error="error" />
      <slot />
    </main>
  </div>
</template>

<style src="~/assets/css/workspace.css"></style>
