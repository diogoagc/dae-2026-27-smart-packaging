<template>
  <div class="page-heading">
    <div>
      <h1>Sensors</h1>
      <p>Inspect sensor associations and monitoring state. Inactive sensors retain their reading history.</p>
    </div>
  </div>
  <section class="panel">
    <form class="filter-bar" @submit.prevent="applyFilters">
      <label>
        Sensor type
        <select v-model="filters.type">
          <option value="">All four types</option>
          <option>TEMPERATURE</option>
          <option>ATMOSPHERIC_PRESSURE</option>
          <option>ACCELERATION</option>
          <option>GPS</option>
        </select>
      </label>
      <label>
        Order ID
        <input v-model="filters.orderId" type="number" min="1" placeholder="All accessible orders" />
      </label>
      <label>
        Volume number
        <input v-model="filters.packageNumber" type="number" min="1" placeholder="Requires order ID" />
      </label>
      <label>
        State
        <select v-model="filters.active">
          <option value="true">Active</option>
          <option value="false">Inactive</option>
        </select>
      </label>
      <button>Apply filters</button>
    </form>
    <RequestError :error="error" />
    <p v-if="status === 'pending'" class="loading" role="status">Loading sensors...</p>
    <div v-if="sensors?.length" class="table-wrap">
      <table>
        <thead>
          <tr><th>Sensor</th><th>Type</th><th>State</th><th>Order / volume</th><th>Product</th><th></th></tr>
        </thead>
        <tbody>
          <tr v-for="sensor in sensors" :key="sensor.id">
            <td><NuxtLink :to="`/sensors/${sensor.id}`">{{ sensor.id }}</NuxtLink></td>
            <td>{{ sensor.type.replaceAll('_', ' ') }}</td>
            <td><StatusBadge :status="sensor.active ? 'ACTIVE' : 'INACTIVE'" /></td>
            <td><NuxtLink :to="`/orders/${sensor.orderId}/packages/${sensor.packageNumber}`">#{{ sensor.orderId }} / {{ sensor.packageNumber }}</NuxtLink></td>
            <td>{{ sensor.productCode || 'All products in volume' }}</td>
            <td><NuxtLink v-if="profile.role !== 'CUSTOMER'" :to="`/simulator?sensorId=${sensor.id}`">Simulate</NuxtLink></td>
          </tr>
        </tbody>
      </table>
    </div>
    <p v-else-if="status !== 'pending' && !error" class="empty">No sensors match the selected filters.</p>
    <button class="secondary spaced" :disabled="status === 'pending'" @click="refresh">Refresh</button>
  </section>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const route = useRoute();
const filters = reactive({ type: String(route.query.type || ''), orderId: String(route.query.orderId || ''), packageNumber: String(route.query.packageNumber || ''), active: String(route.query.active || 'true') });
const query = ref(Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== '')));
function applyFilters() { query.value = Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== '')); }
const { data: sensors, error, status, refresh } = await useFetch(`${api}/sensors`, { headers, query, key: `sensors-${profile.value.username}` });
</script>
