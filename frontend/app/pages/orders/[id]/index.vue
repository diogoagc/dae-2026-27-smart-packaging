<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()
const id = useRoute().params.id
</script>
<template><div><h1>Order #{{ id }}</h1>
<ApiTable title="Order" :path="'/orders/' + id" />
<ApiTable title="Status" :path="'/orders/' + id + '/status'" />
<ApiTable title="History" :path="'/orders/' + id + '/history'" />
<ApiTable title="Packages" :path="'/orders/' + id + '/packages'" :link="row => '/packages/' + row.id" />
<ApiTable title="Products" :path="'/orders/' + id + '/products'" :link="row => '/products/' + row.id" />
<ApiTable title="Alerts" :path="'/orders/' + id + '/alerts'" :link="row => '/alerts/' + row.id" />
<NuxtLink v-if="auth.user?.role !== 'CUSTOMER'" :to="'/orders/' + id + '/packages/create'">Add packages or update delivery</NuxtLink></div></template>
