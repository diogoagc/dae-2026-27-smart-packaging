<template>
  <div class="breadcrumb">
    <NuxtLink to="/orders">Orders</NuxtLink>
    /
    <NuxtLink :to="`/orders/${id}`">#{{ id }}</NuxtLink>
    / Add volume
  </div>
  <div class="page-heading">
    <div>
      <h1>Add a monitored volume</h1>
      <p>Announce an additional volume for order #{{ id }}, including another warehouse.</p>
    </div>
  </div>
  <RequestError :error="loadError" />
  <div v-if="profile.role !== 'LOGISTICS'" class="notice">
    Switch to the Logistics demo profile to add volumes.
  </div>
  <form v-else class="panel" @submit.prevent="create">
    <RequestError :error="requestError" />
    <PackageForm v-model="form" />
    <div class="actions">
      <button :disabled="busy">{{ busy ? 'Registering...' : 'Register volume' }}</button>
      <NuxtLink :to="`/orders/${id}`">Cancel</NuxtLink>
    </div>
    <details class="spaced">
      <summary>Request JSON</summary>
      <pre>{{ JSON.stringify(form, null, 2) }}</pre>
    </details>
  </form>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const route = useRoute(); const id = route.params.id;
const { data: order, error: loadError } = await useFetch(`${api}/orders/${id}`, { headers, key: `add-volume-order-${id}-${profile.value.username}` });
const number = Math.max(0, ...(order.value?.packageNumbers || [])) + 1;
const form = ref({ number, warehouseId: 2, packagingType: 'STANDARD_BOX', products: [{ code: `PRODUCT-${number}`, name: 'Example product', type: 'OTHER', quantity: 1 }], sensors: [{ id: `TEMP-${Date.now()}-${number}`, type: 'TEMPERATURE', productCode: null }] });
watch(order, value => { if (value) form.value.number = Math.max(0, ...value.packageNumbers) + 1; }, { immediate: true });
const busy = ref(false); const requestError = ref(null);
async function create() {
  busy.value = true; requestError.value = null;
  try { const result = await $fetch(`${api}/orders/${id}/packages`, { method: 'POST', headers: headers.value, body: form.value }); await navigateTo(`/orders/${id}/packages/${result.number}`); }
  catch (error) { requestError.value = error; }
  finally { busy.value = false; }
}
</script>
