<template>
  <div class="page-heading">
    <div>
      <h1>Recorded impacts</h1>
      <p>Accepted acceleration events, with the products, volume, order and customer they affect.</p>
    </div>
  </div>
  <section class="panel">
    <form class="filter-bar" @submit.prevent="applyFilters">
      <label>
        Order ID
        <input v-model="filters.orderId" type="number" min="1" placeholder="All accessible orders" />
      </label>
      <label>
        Volume number
        <input v-model="filters.packageNumber" type="number" min="1" placeholder="Requires order ID" />
      </label>
      <label>From (local time)<input v-model="filters.from" type="datetime-local" step="1" /></label>
      <label>To (local time)<input v-model="filters.to" type="datetime-local" step="1" /></label>
      <button>Apply filters</button>
      <button type="button" class="secondary" :disabled="status === 'pending'" @click="refresh">Refresh</button>
    </form>
    <RequestError :error="error" />
    <p v-if="status === 'pending'" class="loading" role="status">Loading impacts...</p>
    <div v-if="impacts?.length" class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Received at</th>
            <th>Impact</th>
            <th>Affected products</th>
            <th>Order / volume</th>
            <th>Customer</th>
            <th>Sensor</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="impact in impacts" :key="impact.readingId">
            <td class="nowrap"><time :datetime="impact.timestamp" :title="impact.timestamp">{{ new Date(impact.timestamp).toLocaleString() }}</time></td>
            <td><span class="badge impact">{{ impact.acceleration }} g</span></td>
            <td><div v-for="product in impact.products" :key="product.code">{{ product.name }} <span class="muted small-text">({{ product.code }}, qty {{ product.quantity }})</span></div></td>
            <td><NuxtLink :to="`/orders/${impact.orderId}/packages/${impact.packageNumber}`">#{{ impact.orderId }} / {{ impact.packageNumber }}</NuxtLink></td>
            <td>{{ impact.customer.name }}</td>
            <td><NuxtLink :to="`/sensors/${impact.sensorId}`">{{ impact.sensorId }}</NuxtLink></td>
          </tr>
        </tbody>
      </table>
    </div>
    <p v-else-if="status !== 'pending' && !error" class="empty">No recorded impacts match these filters.</p>
  </section>
  <p class="help">An impact on volume packaging concerns every product inside; a product-mounted sensor concerns only that product. Delivery does not delete earlier impacts.</p>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const route = useRoute();
const filters = reactive({ orderId: String(route.query.orderId || ''), packageNumber: String(route.query.packageNumber || ''), from: '', to: '' });
const query = ref(Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== '')));
function applyFilters() { query.value = Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== '').map(([key, value]) => [key, key === 'from' || key === 'to' ? new Date(value).toISOString() : value])); }
const { data: impacts, error, status, refresh } = await useFetch(`${api}/impacts`, { headers, query, key: `impacts-${profile.value.username}` });
</script>
