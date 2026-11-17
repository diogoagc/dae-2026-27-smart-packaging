<script setup>
const id = useRoute().params.id
</script>
<template><div><h1>Product #{{ id }}</h1>
<ApiTable title="Product" :path="'/products/' + id" />
</div></template>
