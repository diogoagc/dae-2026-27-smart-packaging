<script setup>
const props = defineProps({ orderId: Number })
const api = useRuntimeConfig().public.apiBase + '/integration/logistics'
const token = ref('')
const order = reactive({ id: props.orderId || null, customer: { id: null, name: '' } })
const action = ref(props.orderId ? 'packages' : 'register')
const parcels = ref([])
const packageId = ref(null)
const deliveryDate = ref('')
const error = ref(null)
const result = ref(null)
const busy = ref(false)
function add() {
  parcels.value.push({
    number: Math.max(0, ...parcels.value.map(p => p.number)) + 1,
    packagingType: 'ORIGINAL',
    products: [{ id: null, name: '', quantity: 1 }],
    sensors: [{ identifier: '', type: 'TEMPERATURE' }],
  })
}
add()
async function submit() {
  error.value = null
  result.value = null
  busy.value = true
  let path = '/orders/' + order.id
  let method = 'PATCH'
  let body
  switch (action.value) {
    case 'register':
      path = '/orders'
      method = 'POST'
      body = { ...order, packages: parcels.value }
      break
    case 'packages':
      path += '/packages'
      method = 'POST'
      body = { packages: parcels.value }
      break
    case 'dispatch':
      path += '/status'
      body = { status: 'IN_TRANSIT' }
      break
    case 'package-delivery':
      path = '/packages/' + packageId.value + '/delivery'
      body = { deliveryDate: deliveryDate.value }
      break
    case 'order-delivery':
      path += '/delivery'
      break
  }
  try { result.value = await $fetch(api + path, { method, body, headers: { Authorization: 'Bearer ' + token.value } }) }
  catch (e) { error.value = e }
  finally { busy.value = false }
}
</script>
<template><section class="panel"><h1>Logistics integration</h1>
<form @submit.prevent="submit">
<label>Logistics service token<input v-model="token" type="password" required /></label>
<label>Operation<select v-model="action"><option value="register">Register order</option><option value="packages">Add packages</option>
<option value="dispatch">Dispatch order</option><option value="package-delivery">Deliver package</option><option value="order-delivery">Deliver whole order</option></select></label>
<label v-if="action !== 'package-delivery'">Order ID<input v-model.number="order.id" type="number" min="1" required /></label>
<template v-if="action === 'register'"><label>Customer ID<input v-model.number="order.customer.id" type="number" min="1" required /></label>
<label>Customer name<input v-model.trim="order.customer.name" maxlength="120" required /></label></template>
<template v-if="['register','packages'].includes(action)"><div v-for="(p,i) in parcels" :key="i">
<PackageForm v-model="parcels[i]" /><button v-if="parcels.length > 1" type="button" @click="parcels.splice(i,1)">Remove package</button></div>
<button type="button" class="secondary" @click="add">Add package</button></template>
<template v-if="action === 'package-delivery'"><label>Package ID<input v-model.number="packageId" type="number" min="1" required /></label>
<label>Delivery date (UTC)<input v-model="deliveryDate" type="datetime-local" step="1" required /></label></template>
<button :disabled="busy">Submit</button></form><RequestError :error="error" /><pre v-if="result">{{ JSON.stringify(result,null,2) }}</pre></section></template>
