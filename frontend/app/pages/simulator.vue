<template>
  <div class="page-heading">
    <div>
      <h1>Sensor simulator</h1>
      <p>Submit sensor messages to the real backend. No device, external API or map service is needed.</p>
    </div>
  </div>
  <div v-if="auth.user.role === 'CUSTOMER'" class="notice">
    Sensor simulation is available from the Manager and Admin accounts.
  </div>
  <template v-else>
    <RequestError :error="listError" />
    <div class="grid-two">
      <section class="panel">
        <div class="panel-header">
          <h2>Send a message</h2>
          <button class="secondary small" :disabled="busy" @click="refreshSensors">Refresh sensors</button>
        </div>
        <form @submit.prevent="send">
          <label>Sensor service token<input v-model="serviceToken" type="password" required /></label>
          <label>
            Registered sensor
            <select v-model="selectedId" required :disabled="running">
              <option value="" disabled>Select a sensor</option>
              <option v-for="sensor in sensors" :key="sensor.id" :value="sensor.id">
                {{ sensor.identifier }}
                -
                {{ sensor.type }}
                {{ sensor.status === 'ACTIVE' ? '' : ' (inactive)' }}
              </option>
            </select>
          </label>
          <template v-if="selected">
            <p class="help spaced">Order #{{ selected.orderId }}, volume {{ selected.packageId }} &middot; <StatusBadge :status="selected.status" /></p>
            <div v-if="selected.type === 'GPS'" class="form-grid two spaced">
              <label>
                Latitude
                <input v-model.number="latitude" type="number" min="-90" max="90" step="any" required />
              </label>
              <label>
                Longitude
                <input v-model.number="longitude" type="number" min="-180" max="180" step="any" required />
              </label>
            </div>
            <label v-else class="spaced">
              {{ valueLabel }}
              <input v-model.number="numericValue" type="number" step="any" :min="selected.type === 'PRESSURE' ? 0.000001 : selected.type === 'ACCELERATION' ? 0 : undefined" required />
            </label>
            <p v-if="selected.type === 'ACCELERATION'" class="help spaced">This simulated sensor's compile-time threshold is {{ accelerationThreshold }} g. A message is sent only above it. There is no periodic acceleration mode.</p>
            <div v-if="selected.status === 'INACTIVE'" class="notice spaced">
              This sensor is inactive. A valid message should return HTTP 204 with an empty body
              and must not change its history.
            </div>
            <div class="actions spaced">
              <button :disabled="busy || running">
                {{ busy ? 'Sending...' : selected.type === 'ACCELERATION' ? 'Trigger impact' : 'Send once' }}
              </button>
              <NuxtLink :to="`/sensors/${selectedId}`">View history</NuxtLink>
            </div>
            <div v-if="selected.type !== 'ACCELERATION'" class="subsection">
              <h3>Periodic simulation</h3>
              <div class="actions">
                <label>
                  Interval (seconds)
                  <input v-model.number="intervalSeconds" type="number" min="2" max="3600" required :disabled="running" />
                </label>
                <button v-if="!running" type="button" class="secondary" :disabled="busy" @click="start">
                  Start periodic sending
                </button>
                <button v-else type="button" class="danger" @click="stop">Stop</button>
              </div>
              <p class="help spaced">Short intervals are for demonstration. Sends the displayed value; stops on navigation, an error or an inactive-sensor response.</p>
            </div>
          </template>
        </form>
        <div v-if="message" class="notice spaced" role="status">{{ message }}</div>
        <RequestError :error="requestError" />
        <details v-if="selected" class="spaced">
          <summary>Outgoing JSON</summary>
          <pre>{{ JSON.stringify(payload, null, 2) }}</pre>
          <p class="help">Authenticated using the sensor service token. The payload deliberately has no timestamp, type, unit or order ID.</p>
        </details>
      </section>
      <section class="panel">
        <div class="panel-header">
          <h2>Responses</h2>
          <button class="secondary small" :disabled="!events.length" @click="events = []">Clear log</button>
        </div>
        <p v-if="!events.length" class="empty">Send a message to inspect the HTTP status and response JSON.</p>
        <div v-for="(event, index) in events" :key="index" class="event-item">
          <div class="actions">
            <strong>HTTP {{ event.status }}</strong>
            <span class="small-text muted">{{ event.at }}</span>
            <StatusBadge v-if="event.status === 204" status="INACTIVE" />
          </div>
          <pre>{{ JSON.stringify(event.data, null, 2) }}</pre>
        </div>
      </section>
    </div>
  </template>
</template>
<script setup>

import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore();
const serviceToken = ref('');
const config = useRuntimeConfig();
const api = config.public.apiBase;
const route = useRoute();
const { data: sensors, error: listError, refresh: refreshSensors } = await useAsyncData('simulation-' + auth.user.id, () => auth.request('/sensors'), { default: () => [] });
const selectedId = ref(Number(route.query.sensorId) || '');
const selected = computed(() => sensors.value?.find(sensor => sensor.id === selectedId.value));
const numericValue = ref(-18); const latitude = ref(39.744); const longitude = ref(-8.807);
const accelerationThreshold = 2.5; // Compile-time simulator setting, not the brief's example of 5g.
const intervalSeconds = ref(5); const running = ref(false); const busy = ref(false);
const requestError = ref(null); const message = ref(''); const events = ref([]); let timer;
const valueLabel = computed(() => ({ TEMPERATURE: 'Temperature (degrees Celsius)', PRESSURE: 'Atmospheric pressure (hPa)', ACCELERATION: 'Acceleration (g)' }[selected.value?.type] || 'Value'));
const payload = computed(() => ({ identifier: selected.value?.identifier, value: selected.value?.type === 'GPS' ? { latitude: Number(latitude.value), longitude: Number(longitude.value) } : Number(numericValue.value) }));
watch(selected, sensor => {
  if (!sensor) return;
  numericValue.value = ({ TEMPERATURE: -18, PRESSURE: 1013.2, ACCELERATION: 5 })[sensor.type] ?? 0;
}, { immediate: true });

function stop() { running.value = false; clearTimeout(timer); }
async function send() {
  if (busy.value || !selected.value || auth.user.role === 'CUSTOMER') return;
  requestError.value = null; message.value = '';
  if (selected.value.type === 'ACCELERATION' && Number(numericValue.value) <= accelerationThreshold) {
    message.value = `No message sent: ${numericValue.value} g does not exceed this sensor's ${accelerationThreshold} g threshold.`; return;
  }
  const value = payload.value.value;
  if (typeof value === 'number' && !Number.isFinite(value)) { message.value = 'Enter a finite numeric value.'; stop(); return; }
  busy.value = true;
  try {
    const response = await $fetch.raw(`${api}/sensors/${selectedId.value}/readings`, { method: 'POST', headers: { Authorization: 'Bearer ' + serviceToken.value }, body: payload.value });
    events.value.unshift({ at: new Date().toLocaleTimeString(), status: response.status, data: response._data });
    events.value = events.value.slice(0, 20);
    if (response.status === 204) { stop(); message.value = 'Ignored as expected: no reading or impact was stored.'; }
    else message.value = 'Reading accepted. Open Latest readings or History to verify it.';
  } catch (error) {
    requestError.value = error; stop();
    if (error.data) { events.value.unshift({ at: new Date().toLocaleTimeString(), status: error.statusCode || error.status, data: error.data }); events.value = events.value.slice(0, 20); }
  } finally { busy.value = false; }
}
async function tick() { if (!running.value) return; await send(); if (running.value) timer = setTimeout(tick, Number(intervalSeconds.value) * 1000); }
function start() {
  if (!serviceToken.value) { message.value = 'Enter the sensor service token.'; return; }
  if (!selected.value || selected.value.type === 'ACCELERATION' || !Number.isFinite(Number(intervalSeconds.value)) || intervalSeconds.value < 2 || intervalSeconds.value > 3600) { message.value = 'Choose a periodic sensor and an interval between 2 and 3600 seconds.'; return; }
  running.value = true; tick();
}
onBeforeUnmount(stop);
</script>
