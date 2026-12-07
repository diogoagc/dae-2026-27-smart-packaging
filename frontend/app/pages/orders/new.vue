<script setup>
import { useAuthStore } from '~/stores/auth-store'

const auth = useAuthStore()
const parcels = ref([makeParcel(1)])
const busy = ref(false)
const error = ref(null)

function makeParcel(number) {
  return {
    number,
    packagingType: 'ORIGINAL',
    products: [{ id: null, name: '', quantity: 1 }],
    sensors: [{ identifier: '', type: 'TEMPERATURE' }],
  }
}

function addPackage() {
  const number = Math.max(0, ...parcels.value.map(p => p.number)) + 1
  parcels.value.push(makeParcel(number))
}

async function submit() {
  error.value = null
  busy.value = true

  try {
    await auth.request('/orders', {
      method: 'POST',
      body: { packages: parcels.value },
    })
    await navigateTo('/orders')
  } catch (e) {
    error.value = e
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <section class="panel">
    <h1>Create order</h1>

    <form @submit.prevent="submit">
      <div v-for="(parcel, i) in parcels" :key="i">
        <PackageForm v-model="parcels[i]" />

        <button
          v-if="parcels.length > 1"
          type="button"
          @click="parcels.splice(i, 1)"
        >
          Remove package
        </button>
      </div>

      <button type="button" class="secondary" @click="addPackage">
        Add package
      </button>

      <button type="submit" :disabled="busy">
        {{ busy ? 'Saving...' : 'Create order' }}
      </button>
    </form>

    <RequestError :error="error" />
  </section>
</template>