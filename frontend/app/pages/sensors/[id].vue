<template>
  <div class="breadcrumb"><NuxtLink to="/sensors">Sensors</NuxtLink> / {{ id }}</div>
  <RequestError :error="sensorError" />
  <div class="page-heading">
    <div>
      <h1>{{ id }}</h1>
      <p v-if="sensor">{{ sensor.type.replaceAll('_', ' ') }} &middot; <NuxtLink :to="`/orders/${sensor.orderId}/packages/${sensor.packageNumber}`">Order #{{ sensor.orderId }}, volume {{ sensor.packageNumber }}</NuxtLink></p>
    </div>
    <StatusBadge v-if="sensor" :status="sensor.active ? 'ACTIVE' : 'INACTIVE'" />
  </div>
  <section v-if="sensor" class="panel">
    <dl class="definition-grid">
      <div><dt>Attachment</dt><dd>{{ sensor.productCode || 'Volume packaging (all products)' }}</dd></div>
      <div><dt>Sensor state</dt><dd>{{ sensor.active ? 'Accepting readings' : 'Messages are ignored' }}</dd></div>
      <div>
        <dt>Simulation</dt>
        <dd><NuxtLink v-if="profile.role !== 'CUSTOMER'" :to="`/simulator?sensorId=${id}`">Send a sensor message</NuxtLink><span v-else>Read-only customer access</span></dd>
      </div>
    </dl>
  </section>
  <section class="panel">
    <h2>Accepted reading history</h2>
    <form class="filter-bar" @submit.prevent="applyFilters">
      <label>From (your local time)<input v-model="from" type="datetime-local" step="1" /></label>
      <label>To (your local time)<input v-model="to" type="datetime-local" step="1" /></label>
      <button>Apply range</button>
      <button type="button" class="secondary" :disabled="status === 'pending'" @click="refresh">Refresh</button>
    </form>
    <RequestError :error="error" />
    <p v-if="status === 'pending'" class="loading" role="status">Loading readings...</p>
    <div v-if="readings?.length" class="table-wrap">
      <table>
        <thead><tr><th>Reading ID</th><th>Server receipt time (local display)</th><th>Value</th></tr></thead>
        <tbody>
          <tr v-for="reading in readings" :key="reading.id">
            <td class="mono">{{ reading.id }}</td>
            <td><time :datetime="reading.timestamp" :title="reading.timestamp">{{ new Date(reading.timestamp).toLocaleString() }}</time></td>
            <td><ReadingValue :reading="reading" /></td>
          </tr>
        </tbody>
      </table>
    </div>
    <p v-else-if="status !== 'pending' && !error" class="empty">No accepted readings in this interval. Ignored messages never enter the history.</p>
    <details v-if="readings?.length" class="spaced">
      <summary>History response JSON</summary>
      <pre>{{ JSON.stringify(readings, null, 2) }}</pre>
    </details>
  </section>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const route = useRoute(); const id = route.params.id;
const from = ref(''); const to = ref(''); const query = ref({});
function applyFilters() { query.value = { ...(from.value ? { from: new Date(from.value).toISOString() } : {}), ...(to.value ? { to: new Date(to.value).toISOString() } : {}) }; }
const { data: sensor, error: sensorError } = await useFetch(`${api}/sensors/${encodeURIComponent(id)}`, { headers, key: `sensor-${id}-${profile.value.username}` });
const { data: readings, error, status, refresh } = await useFetch(`${api}/sensors/${encodeURIComponent(id)}/readings`, { headers, query, key: `history-${id}-${profile.value.username}` });
</script>
