<template>
  <span v-if="reading" class="value-number">
    <template v-if="reading.value && typeof reading.value === 'object'">
      {{ reading.value.latitude.toFixed(5) }}
      ,
      {{ reading.value.longitude.toFixed(5) }}
      &deg;
    </template>
    <template v-else>{{ reading.value }} {{ reading.unit === 'C' ? '°C' : reading.unit }}</template>
  </span>
  <span v-else class="muted">No reading yet</span>
</template>
<script setup>
defineProps({ reading: { default: null } });
</script>
