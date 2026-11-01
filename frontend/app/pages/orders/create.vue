<template>
  <div class="breadcrumb"><NuxtLink to="/orders">Orders</NuxtLink> / Register</div>
  <div class="page-heading">
    <div>
      <h1>Register an order</h1>
      <p>Announce the first ready volumes. Additional volumes can be registered later.</p>
    </div>
  </div>
  <div v-if="profile.role !== 'LOGISTICS'" class="notice">
    Switch to the Logistics demo profile to register orders.
  </div>
  <form v-else class="panel" @submit.prevent="create">
    <RequestError :error="requestError" />
    <div class="form-grid">
      <label>
        Order ID
        <input v-model.number="form.id" type="number" min="1" max="9007199254740991" required />
      </label>
      <label>
        Customer ID
        <input v-model.number="form.customer.id" type="number" min="1" max="9007199254740991" required />
      </label>
      <label>Customer name<input v-model="form.customer.name" maxlength="120" required /></label>
    </div>
    <p class="help spaced">Seeded customers: Maria Silva (10001), Joao Santos (10002). Use the same name for an existing customer ID.</p>
    <div v-for="(_, index) in form.packages" :key="index">
      <PackageForm v-model="form.packages[index]" />
      <button v-if="form.packages.length > 1" class="secondary small" type="button" @click="form.packages.splice(index, 1)">
        Remove this volume
      </button>
    </div>
    <div class="actions spaced">
      <button type="button" class="secondary" @click="addPackage">Add initial volume</button>
      <button type="submit" :disabled="busy">{{ busy ? 'Registering...' : 'Register order' }}</button>
      <NuxtLink to="/orders">Cancel</NuxtLink>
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

function newPackage(number) {
  return { number, warehouseId: 1, packagingType: 'ISOTHERMAL_BOX', products: [{ code: `PRODUCT-${number}`, name: 'Example product', type: 'FOOD', quantity: 1 }], sensors: [{ id: `TEMP-${Date.now()}-${number}`, type: 'TEMPERATURE', productCode: null }] };
}
const form = reactive({ id: Date.now(), customer: { id: 10001, name: 'Maria Silva' }, packages: [newPackage(1)] });
const busy = ref(false);
const requestError = ref(null);
function addPackage() { form.packages.push(newPackage(Math.max(...form.packages.map(item => Number(item.number) || 0)) + 1)); }
async function create() {
  busy.value = true; requestError.value = null;
  try {
    const order = await $fetch(`${api}/orders`, { method: 'POST', headers: headers.value, body: form });
    await navigateTo(`/orders/${order.id}`);
  } catch (error) { requestError.value = error; }
  finally { busy.value = false; }
}
</script>
