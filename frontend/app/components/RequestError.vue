<template>
  <div v-if="error" class="notice error" role="alert">
    <strong>Request failed<span v-if="statusCode"> (HTTP {{ statusCode }})</span></strong>
    <p>{{ message }}</p>
  </div>
</template>
<script setup>
const props = defineProps({ error: { default: null } });
const statusCode = computed(() => props.error?.statusCode || props.error?.status || props.error?.response?.status);
const message = computed(() => props.error?.data?.message || props.error?.message || String(props.error || ''));
</script>
