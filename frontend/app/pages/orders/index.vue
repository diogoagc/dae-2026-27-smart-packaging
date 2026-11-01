<template>
  <div class="page-heading">
    <div>
      <h1>Orders</h1>
      <p>{{ profile.role === 'CUSTOMER' ? 'Your shipments and their monitoring history.' : 'Orders announced by Logistics, including shipments across multiple warehouses.' }}</p>
    </div>
    <NuxtLink v-if="profile.role === 'LOGISTICS'" class="button" to="/orders/create">Register order</NuxtLink>
  </div>
  <section class="panel">
    <div class="filter-bar">
      <label>
        Delivery state
        <select v-model="deliveryStatus">
          <option value="IN_TRANSIT">In transit</option>
          <option value="DELIVERED">Delivered (history)</option>
        </select>
      </label>
      <button class="secondary" :disabled="status === 'pending'" @click="refresh">Refresh</button>
    </div>
    <RequestError :error="error" />
    <p v-if="status === 'pending'" class="loading" role="status">Loading orders...</p>
    <div v-if="orders?.length" class="table-wrap">
      <table>
        <thead><tr><th>Order</th><th>Customer</th><th>State</th><th>Monitored volumes</th><th></th></tr></thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id">
            <td class="mono">#{{ order.id }}</td>
            <td>{{ order.customer.name }}<div class="muted small-text">Customer {{ order.customer.id }}</div></td>
            <td><StatusBadge :status="order.status" /></td>
            <td>{{ order.packageNumbers.join(', ') }}</td>
            <td><NuxtLink :to="`/orders/${order.id}`">Open order</NuxtLink></td>
          </tr>
        </tbody>
      </table>
    </div>
    <p v-else-if="status !== 'pending' && !error" class="empty">No {{ deliveryStatus === 'DELIVERED' ? 'delivered' : 'in-transit' }} orders.</p>
  </section>
  <p v-if="profile.role !== 'LOGISTICS' && profile.role !== 'CUSTOMER'" class="help">Use the Logistics demo profile to register orders or notify delivery.</p>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const deliveryStatus = ref('IN_TRANSIT');
const query = computed(() => ({ status: deliveryStatus.value }));
const { data: orders, error, status, refresh } = await useFetch(`${api}/orders`, { headers, query, key: `orders-${profile.value.username}` });
</script>
