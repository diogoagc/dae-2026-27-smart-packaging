<template>
  <div class="page-heading">
    <div>
      <h1>Monitoring overview</h1>
      <p>Follow active shipments, inspect sensor readings and test the complete delivery flow.</p>
    </div>
    <button class="secondary" :disabled="status === 'pending'" @click="reload">Refresh</button>
  </div>
  <RequestError :error="error || latestError || impactError" />
  <div v-if="status === 'pending'" class="loading" role="status">Loading monitoring data...</div>
  <div class="metrics">
    <div class="metric"><strong>{{ orders?.length ?? '-' }}</strong><span>Orders in transit</span></div>
    <div class="metric"><strong>{{ latest?.length ?? '-' }}</strong><span>Active sensors</span></div>
    <div class="metric">
      <strong>{{ latest?.filter(item => !item.reading).length ?? '-' }}</strong>
      <span>Waiting for first reading</span>
    </div>
    <div class="metric">
      <strong>{{ impacts?.length ?? '-' }}</strong>
      <span>Recorded impacts (incl. history)</span>
    </div>
  </div>
  <div class="grid-two">
    <section class="panel">
      <div class="panel-header">
        <h2>{{ profile.role === 'CUSTOMER' ? 'Your current orders' : 'Current orders' }}</h2>
        <NuxtLink to="/orders">View all</NuxtLink>
      </div>
      <div v-if="orders?.length" class="table-wrap">
        <table>
          <thead><tr><th>Order</th><th>Customer</th><th>Volumes</th></tr></thead>
          <tbody>
            <tr v-for="order in orders.slice(0, 6)" :key="order.id">
              <td><NuxtLink :to="`/orders/${order.id}`">#{{ order.id }}</NuxtLink></td>
              <td>{{ order.customer.name }}</td>
              <td>{{ order.packageNumbers.join(', ') }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-else-if="status !== 'pending'" class="empty">No orders in transit for this profile.</p>
    </section>
    <section class="panel">
      <h2>{{ profile.role === 'CUSTOMER' ? 'Track your delivery' : 'Try the test scenario' }}</h2>
      <ol v-if="profile.role !== 'CUSTOMER'" class="steps">
        <li>Open order <NuxtLink to="/orders/23456">#23456</NuxtLink>: it spans several volumes and warehouses.</li>
        <li>Use the <NuxtLink to="/simulator">sensor simulator</NuxtLink> to send readings or trigger an impact.</li>
        <li>Switch to <strong>Logistics</strong> to register or deliver volumes.</li>
        <li>Send to a delivered sensor: the backend acknowledges but ignores the message.</li>
        <li>Switch customer profiles to verify server-enforced ownership.</li>
      </ol>
      <p v-else>Only your orders, sensors and impacts are returned by the backend. Delivered orders and accepted historical readings remain available.</p>
      <NuxtLink v-if="profile.role === 'LOGISTICS'" class="button spaced" to="/orders/create">
        Register an order
      </NuxtLink>
      <NuxtLink v-else-if="profile.role === 'CUSTOMER'" class="button spaced" to="/readings">
        View your latest readings
      </NuxtLink>
    </section>
  </div>
  <section class="panel">
    <div class="panel-header">
      <h2>Latest temperature readings</h2>
      <NuxtLink to="/readings?type=TEMPERATURE">View readings</NuxtLink>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Sensor</th><th>Order / volume</th><th>Temperature</th><th>Received at</th></tr></thead>
        <tbody>
          <tr v-for="item in temperature" :key="item.sensorId">
            <td><NuxtLink :to="`/sensors/${item.sensorId}`">{{ item.sensorId }}</NuxtLink></td>
            <td>#{{ item.orderId }} / {{ item.packageNumber }}</td>
            <td><ReadingValue :reading="item.reading" /></td>
            <td>{{ item.reading ? new Date(item.reading.timestamp).toLocaleString() : '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <p v-if="!temperature.length" class="empty">No active temperature sensors.</p>
  </section>
</template>
<script setup>

const config = useRuntimeConfig();
const api = config.public.apiBase;
const profile = useState('profile');
const headers = computed(() => ({ Authorization: 'Basic ' + btoa(`${profile.value.username}:demo123`) }));

const { data: orders, error, status, refresh } = await useFetch(`${api}/orders`, { headers, key: `overview-orders-${profile.value.username}` });
const { data: latest, error: latestError, refresh: refreshLatest } = await useFetch(`${api}/readings/latest`, { headers, key: `overview-latest-${profile.value.username}` });
const { data: impacts, error: impactError, refresh: refreshImpacts } = await useFetch(`${api}/impacts`, { headers, key: `overview-impacts-${profile.value.username}` });
const temperature = computed(() => (latest.value || []).filter(item => item.type === 'TEMPERATURE'));
async function reload() { await Promise.all([refresh(), refreshLatest(), refreshImpacts()]); }
</script>
