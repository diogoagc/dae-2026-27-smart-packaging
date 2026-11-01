<template>
  <div class="page-heading">
    <div>
      <h1>Latest readings</h1>
      <p>One result for each active sensor. Sensors without a message are shown explicitly.</p>
    </div>
    <label class="inline-label"><input v-model="autoRefresh" type="checkbox" /> Refresh every 5 seconds</label>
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
      <button>Apply filters</button>
      <button type="button" class="secondary" :disabled="status === 'pending'" @click="refresh">Refresh</button>
    </form>
    <RequestError :error="error" />
    <p v-if="status === 'pending'" class="loading" role="status">Refreshing readings...</p>
    <div v-if="readings?.length" class="table-wrap">
      <table>
        <thead>
          <tr><th>Sensor</th><th>Type</th><th>Order / volume</th><th>Latest value</th><th>Server receipt time</th></tr>
        </thead>
        <tbody>
          <tr v-for="item in readings" :key="item.sensorId">
            <td><NuxtLink :to="`/sensors/${item.sensorId}`">{{ item.sensorId }}</NuxtLink><div class="muted small-text">{{ item.productCode || 'Volume packaging' }}</div></td>
            <td>{{ item.type.replaceAll('_', ' ') }}</td>
            <td><NuxtLink :to="`/orders/${item.orderId}/packages/${item.packageNumber}`">#{{ item.orderId }} / {{ item.packageNumber }}</NuxtLink></td>
            <td><ReadingValue :reading="item.reading" /></td>
            <td>{{ item.reading ? new Date(item.reading.timestamp).toLocaleString() : '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <p v-else-if="status !== 'pending' && !error" class="empty">No active sensors match these filters.</p>
  </section>
  <p class="help">Delivered sensors are excluded. Use a sensor's history page to inspect previously accepted readings. Times are received in UTC and displayed in your browser's timezone.</p>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const route = useRoute();
const filters = reactive({ type: String(route.query.type || ''), orderId: String(route.query.orderId || ''), packageNumber: String(route.query.packageNumber || '') });
const query = ref(Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== '')));
function applyFilters() { query.value = Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== '')); }
const { data: readings, error, status, refresh } = await useFetch(`${api}/readings/latest`, { headers, query, key: `latest-${profile.value.username}` });
const autoRefresh = ref(false); let timer;
onMounted(() => { timer = setInterval(() => { if (autoRefresh.value && status.value !== 'pending') refresh(); }, 5000); });
onBeforeUnmount(() => clearInterval(timer));
</script>
