<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()

</script>
<template><div><h1>Temperature readings</h1>
<ApiTable title="Latest readings" :path="auth.user?.role === 'CUSTOMER' ? '/readings/temperature/mine/latest' : '/readings/temperature/latest'" :link="row => '/sensors/' + row.sensorId" />
</div></template>
