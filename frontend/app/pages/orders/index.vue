<script setup>
import { useAuthStore } from '~/stores/auth-store'
const auth = useAuthStore()

</script>
<template><div><h1>Orders</h1>
<button
  v-if="auth.user?.role === 'CUSTOMER'"
  type="button"
  @click="navigateTo('/orders/new')"
>
  Criar encomenda
</button>
<ApiTable title="Orders" :path="auth.user?.role === 'CUSTOMER' ? '/orders/mine' : '/orders'" :link="row => '/orders/' + row.id" />
</div></template>
