<template>
  <div class="breadcrumb">
    <NuxtLink to="/orders">Orders</NuxtLink>
    /
    <NuxtLink :to="`/orders/${id}`">#{{ id }}</NuxtLink>
    / Volume
    {{ number }}
  </div>
  <RequestError :error="error || requestError" />
  <p v-if="status === 'pending'" class="loading" role="status">Loading volume...</p>
  <template v-if="shippingPackage">
    <div class="page-heading">
      <div>
        <h1>Volume {{ number }}</h1>
        <p>Order #{{ id }} &middot; Warehouse {{ shippingPackage.warehouseId }}</p>
      </div>
      <StatusBadge :status="shippingPackage.status" />
    </div>
    <div v-if="success" class="notice success" role="status">{{ success }}</div>
    <section class="panel">
      <dl class="definition-grid">
        <div><dt>Packaging</dt><dd>{{ shippingPackage.packagingType.replaceAll('_', ' ') }}</dd></div>
        <div><dt>Warehouse</dt><dd>{{ shippingPackage.warehouseId }}</dd></div>
        <div>
          <dt>Monitoring</dt>
          <dd>{{ shippingPackage.status === 'DELIVERED' ? 'Stopped - messages ignored' : 'Active' }}</dd>
        </div>
      </dl>
    </section>
    <section class="panel">
      <h2>Contained products</h2>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Code</th><th>Product</th><th>Type</th><th>Quantity</th></tr></thead>
          <tbody>
            <tr v-for="product in shippingPackage.products" :key="product.code">
              <td class="mono">{{ product.code }}</td>
              <td>{{ product.name }}</td>
              <td>{{ product.type }}</td>
              <td>{{ product.quantity }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
    <section class="panel">
      <h2>Associated sensors</h2>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Sensor</th><th>Type</th><th>Attached to</th><th>State</th><th></th></tr></thead>
          <tbody>
            <tr v-for="sensor in shippingPackage.sensors" :key="sensor.id">
              <td><NuxtLink :to="`/sensors/${sensor.id}`">{{ sensor.id }}</NuxtLink></td>
              <td>{{ sensor.type.replaceAll('_', ' ') }}</td>
              <td>{{ sensor.productCode || 'Volume packaging (all products)' }}</td>
              <td><StatusBadge :status="sensor.active ? 'ACTIVE' : 'INACTIVE'" /></td>
              <td><NuxtLink v-if="profile.role !== 'CUSTOMER'" :to="`/simulator?sensorId=${sensor.id}`">Send message</NuxtLink></td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
    <div class="actions">
      <button class="secondary" @click="refresh">Refresh</button>
      <NuxtLink class="button secondary" :to="`/readings?orderId=${id}&packageNumber=${number}`">
        Latest readings
      </NuxtLink>
      <NuxtLink class="button secondary" :to="`/impacts?orderId=${id}&packageNumber=${number}`">Impacts</NuxtLink>
      <button v-if="profile.role === 'LOGISTICS' && shippingPackage.status !== 'DELIVERED'" class="danger" :disabled="busy" @click="deliver">
        Confirm volume delivery
      </button>
    </div>
    <details class="spaced">
      <summary>Volume response JSON</summary>
      <pre>{{ JSON.stringify(shippingPackage, null, 2) }}</pre>
    </details>
  </template>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const route = useRoute(); const id = route.params.id; const number = route.params.number;
const { data: shippingPackage, error, status, refresh } = await useFetch(`${api}/orders/${id}/packages/${number}`, { headers, key: `volume-${id}-${number}-${profile.value.username}` });
const busy = ref(false); const requestError = ref(null); const success = ref('');
async function deliver() {
  if (!confirm('Confirm delivery of this volume only? Its sensors will become inactive.')) return;
  busy.value = true; requestError.value = null;
  try { await $fetch(`${api}/orders/${id}/packages/${number}/status`, { method: 'PUT', headers: headers.value, body: { status: 'DELIVERED' } }); await refresh(); success.value = 'Volume delivered. Other volumes are unchanged; the order must be closed separately.'; }
  catch (error) { requestError.value = error; }
  finally { busy.value = false; }
}
</script>
