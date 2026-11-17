<script setup>
const id = useRoute().params.id
</script>
<template><div><h1>Alert #{{ id }}</h1>
<ApiTable title="Impact" :path="'/alerts/' + id" />
</div></template>
