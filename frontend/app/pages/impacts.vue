<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()

</script>
<template><div><h1>Alerts</h1>
<ApiTable title="Impacts" :path="auth.user?.role === 'CUSTOMER' ? '/alerts/mine' : '/alerts'" :link="row => '/alerts/' + row.id" />
</div></template>
