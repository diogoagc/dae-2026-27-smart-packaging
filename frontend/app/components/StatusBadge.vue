<template>
  <span class="badge" :class="String(status).toLowerCase()">{{ label }}</span>
</template>
<script setup>
const props = defineProps({ status: { type: String, required: true } });
const label = computed(() => ({ IN_TRANSIT: 'In transit', DELIVERED: 'Delivered', ACTIVE: 'Active', INACTIVE: 'Inactive', IMPACT: 'Impact' }[props.status] || props.status));
</script>
