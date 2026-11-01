<template>
  <div class="breadcrumb"><NuxtLink to="/orders">Orders</NuxtLink> / #{{ id }}</div>
  <RequestError :error="orderError || packagesError || requestError" />
  <p v-if="status === 'pending'" class="loading" role="status">Loading order...</p>
  <template v-if="order">
    <div class="page-heading">
      <div>
        <h1>Order #{{ order.id }}</h1>
        <p>{{ order.customer.name }} &middot; Customer {{ order.customer.id }}</p>
      </div>
      <div class="actions">
        <StatusBadge :status="order.status" />
        <button class="secondary" :disabled="busy" @click="reload">Refresh</button>
      </div>
    </div>
    <div v-if="success" class="notice success" role="status">{{ success }}</div>
    <div v-if="order.status === 'DELIVERED'" class="notice">
      Monitoring is closed. All sensors are inactive; accepted readings and impacts are retained for inspection.
    </div>
    <div v-else class="notice">
      Volumes are delivered independently. The order stays in transit until Logistics explicitly confirms complete delivery.
    </div>
    <section class="panel">
      <div class="panel-header">
        <h2>Monitored volumes</h2>
        <NuxtLink v-if="profile.role === 'LOGISTICS' && order.status === 'IN_TRANSIT'" class="button secondary small" :to="`/orders/${id}/packages/create`">
          Add volume
        </NuxtLink>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Volume</th><th>Packaging</th><th>State</th><th>Sensors</th><th></th></tr></thead>
          <tbody>
            <tr v-for="item in packages" :key="item.number">
              <td>{{ item.number }}</td>
              <td>{{ item.packagingType.replaceAll('_', ' ') }}</td>
              <td><StatusBadge :status="item.status" /></td>
              <td><div v-for="sensor in item.sensorIds" :key="sensor"><NuxtLink :to="`/sensors/${sensor}`">{{ sensor }}</NuxtLink></div></td>
              <td><NuxtLink :to="`/orders/${id}/packages/${item.number}`">View volume</NuxtLink></td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
    <div class="actions">
      <NuxtLink class="button secondary" :to="`/readings?orderId=${id}`">Latest readings</NuxtLink>
      <NuxtLink class="button secondary" :to="`/impacts?orderId=${id}`">Impacts</NuxtLink>
      <button v-if="profile.role === 'LOGISTICS' && order.status !== 'DELIVERED'" class="danger" :disabled="busy" @click="deliver">
        Confirm complete delivery
      </button>
    </div>
    <details class="spaced">
      <summary>Order response JSON</summary>
      <pre>{{ JSON.stringify(order, null, 2) }}</pre>
    </details>
  </template>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const route = useRoute();
const id = route.params.id;
const { data: order, error: orderError, status, refresh: refreshOrder } = await useFetch(`${api}/orders/${id}`, { headers, key: `order-${id}-${profile.value.username}` });
const { data: packages, error: packagesError, refresh: refreshPackages } = await useFetch(`${api}/orders/${id}/packages`, { headers, key: `packages-${id}-${profile.value.username}` });
const busy = ref(false); const requestError = ref(null); const success = ref('');
async function reload() { await Promise.all([refreshOrder(), refreshPackages()]); }
async function deliver() {
  if (!confirm('Confirm that the whole order has reached the customer? All associated sensors will become inactive.')) return;
  busy.value = true; requestError.value = null;
  try { await $fetch(`${api}/orders/${id}/status`, { method: 'PUT', headers: headers.value, body: { status: 'DELIVERED' } }); await reload(); success.value = 'Complete delivery recorded. Subsequent sensor messages will be ignored.'; }
  catch (error) { requestError.value = error; }
  finally { busy.value = false; }
}
</script>
