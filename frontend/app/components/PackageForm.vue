<script setup>
const parcel = defineModel({ required: true })
function product() { parcel.value.products.push({ id: null, name: '', quantity: 1 }) }
function sensor() { parcel.value.sensors.push({ identifier: '', type: 'TEMPERATURE' }) }
</script>
<template><fieldset class="panel"><legend>Package {{ parcel.number }}</legend>
<label>Package number<input v-model.number="parcel.number" type="number" min="1" required /></label>
<label>Packaging<select v-model="parcel.packagingType"><option>ORIGINAL</option><option>ISOTHERMAL</option></select></label>
<h3>Products</h3><div v-for="(item,i) in parcel.products" :key="i" class="form-grid">
<label>Product ID<input v-model.number="item.id" type="number" min="1" required /></label>
<label>Name<input v-model.trim="item.name" required maxlength="160" /></label>
<label>Quantity<input v-model.number="item.quantity" type="number" min="1" required /></label>
<button v-if="parcel.products.length > 1" type="button" @click="parcel.products.splice(i,1)">Remove product</button></div>
<button type="button" class="secondary" @click="product">Add product</button>
<h3>Sensors</h3><div v-for="(item,i) in parcel.sensors" :key="i" class="form-grid">
<label>Identifier<input v-model.trim="item.identifier" required maxlength="64" /></label>
<label>Type<select v-model="item.type"><option v-for="t in ['TEMPERATURE','PRESSURE','ACCELERATION','GPS']" :key="t">{{ t }}</option></select></label>
<button v-if="parcel.sensors.length > 1" type="button" @click="parcel.sensors.splice(i,1)">Remove sensor</button></div>
<button type="button" class="secondary" @click="sensor">Add sensor</button></fieldset></template>
