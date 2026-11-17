<script setup>
const id = useRoute().params.id
</script>
<template><div><h1>Sensor #{{ id }}</h1>
<ApiTable title="Sensor" :path="'/sensors/' + id" />
<ApiTable missing-is-empty empty="No reading recorded." title="Latest reading" :path="'/sensors/' + id + '/latest-reading'" />
<ApiTable title="Reading history" :path="'/sensors/' + id + '/readings'" />
<ApiTable title="Acceleration readings" :path="'/sensors/' + id + '/readings/acceleration'" />
</div></template>
