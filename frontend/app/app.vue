<template>
  <div>
    <a class="skip-link" href="#main">Skip to content</a>
    <header class="site-header">
      <div class="header-inner">
        <NuxtLink to="/" class="brand">
          <span class="brand-icon" aria-hidden="true">&#9633;</span>
          Package Monitor
          <small>DAE</small>
        </NuxtLink>
        <label class="profile-picker">
          Demo profile
          <select :value="profile.username" @change="changeProfile($event.target.value)">
            <option v-for="item in profiles" :key="item.username" :value="item.username">{{ item.label }}</option>
          </select>
        </label>
      </div>
      <nav class="main-nav" aria-label="Main navigation">
        <NuxtLink to="/">Overview</NuxtLink>
        <NuxtLink to="/orders">Orders</NuxtLink>
        <NuxtLink to="/readings">Latest readings</NuxtLink>
        <NuxtLink to="/sensors">Sensors</NuxtLink>
        <NuxtLink to="/impacts">Impacts</NuxtLink>
        <NuxtLink v-if="profile.role !== 'CUSTOMER'" to="/simulator">Sensor simulator</NuxtLink>
      </nav>
    </header>
    <main id="main" class="page-shell">
      <div class="context-line">
        <span>{{ profile.label }}</span>
        <span>Local demonstration &middot; data resets on backend redeployment</span>
      </div>
      <NuxtPage :key="profile.username" />
    </main>
    <footer class="site-footer">
      Smart Packaging Monitoring &middot; DAE 2026/2027 &middot; Jakarta EE + Nuxt
    </footer>
  </div>
</template>

<script setup>
const profiles = [
  { username: 'manager', role: 'MANAGER', label: 'Manager - all customers' },
  { username: 'logistics', role: 'LOGISTICS', label: 'Logistics - register and deliver' },
  { username: 'maria', role: 'CUSTOMER', label: 'Customer - Maria Silva' },
  { username: 'joao', role: 'CUSTOMER', label: 'Customer - Joao Santos' },
];
const profile = useState('profile', () => profiles[0]);
async function changeProfile(username) {
  profile.value = profiles.find(item => item.username === username) || profiles[0];
  await navigateTo('/');
}
</script>
