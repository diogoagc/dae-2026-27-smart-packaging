<template>
  <fieldset class="package-editor">
    <legend>Volume {{ model.number || 'new' }}</legend>
    <div class="form-grid">
      <label>
        Volume number
        <input v-model.number="model.number" type="number" min="1" max="9007199254740991" required />
      </label>
      <label>
        Warehouse ID
        <input v-model.number="model.warehouseId" type="number" min="1" max="9007199254740991" required />
      </label>
      <label>
        Packaging
        <select v-model="model.packagingType">
          <option value="ISOTHERMAL_BOX">Isothermal box</option>
          <option value="PRODUCT_PACKAGING">Original product packaging</option>
          <option value="STANDARD_BOX">Standard box</option>
        </select>
      </label>
    </div>
    <section class="subsection">
      <div class="panel-header">
        <h3>Contained products</h3>
        <button type="button" class="secondary small" @click="addProduct">Add product</button>
      </div>
      <div v-for="(product, index) in model.products" :key="index" class="form-row">
        <label>
          Code
          <input v-model="product.code" maxlength="64" pattern="[A-Za-z0-9][A-Za-z0-9._-]*" required />
        </label>
        <label>Name<input v-model="product.name" maxlength="160" required /></label>
        <label>
          Type
          <select v-model="product.type">
            <option>FOOD</option>
            <option>ELECTRONICS</option>
            <option>OTHER</option>
          </select>
        </label>
        <label>
          Quantity
          <input v-model.number="product.quantity" type="number" min="1" max="2147483647" required />
        </label>
        <button type="button" class="secondary small" :disabled="model.products.length === 1" @click="removeProduct(index)">
          Remove
        </button>
      </div>
    </section>
    <section class="subsection">
      <div class="panel-header">
        <h3>Sensors</h3>
        <button type="button" class="secondary small" @click="addSensor">Add sensor</button>
      </div>
      <div v-for="(sensor, index) in model.sensors" :key="index" class="form-row sensors">
        <label>
          Unique sensor ID
          <input v-model="sensor.id" maxlength="64" pattern="[A-Za-z0-9][A-Za-z0-9._-]*" required />
        </label>
        <label>
          Type
          <select v-model="sensor.type">
            <option>TEMPERATURE</option>
            <option>ATMOSPHERIC_PRESSURE</option>
            <option>ACCELERATION</option>
            <option>GPS</option>
          </select>
        </label>
        <label>
          Attached to
          <select v-model="sensor.productCode">
            <option :value="null">Volume packaging (all products)</option>
            <option v-for="product in model.products" :key="product.code" :value="product.code">
              Product:
              {{ product.code || '(enter code)' }}
            </option>
          </select>
        </label>
        <button type="button" class="secondary small" :disabled="model.sensors.length === 1" @click="model.sensors.splice(index, 1)">
          Remove
        </button>
      </div>
      <p class="help spaced">At least one sensor per volume. Registration activates it immediately. Sensor IDs cannot be reused.</p>
    </section>
  </fieldset>
</template>
<script setup>
const model = defineModel({ required: true });
function addProduct() { model.value.products.push({ code: '', name: '', type: 'OTHER', quantity: 1 }); }
function removeProduct(index) {
  const code = model.value.products[index].code;
  model.value.sensors.forEach(sensor => { if (sensor.productCode === code) sensor.productCode = null; });
  model.value.products.splice(index, 1);
}
function addSensor() { model.value.sensors.push({ id: '', type: 'TEMPERATURE', productCode: null }); }
</script>
