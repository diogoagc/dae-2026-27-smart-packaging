<script setup>
const id = useRoute().params.id
</script>
<template><div><h1>Package #{{ id }}</h1>
<ApiTable title="Package" :path="'/packages/' + id" />
<ApiTable title="Status" :path="'/packages/' + id + '/status'" />
<ApiTable title="History" :path="'/packages/' + id + '/history'" />
<ApiTable title="Sensors" :path="'/packages/' + id + '/sensors'" :link="row => '/sensors/' + row.id" />
<ApiTable title="Readings" :path="'/packages/' + id + '/readings'" />
<ApiTable missing-is-empty empty="No GPS fix recorded." title="Last GPS position" :path="'/packages/' + id + '/location'" />
<ApiTable title="Events" :path="'/packages/' + id + '/events'" />
</div></template>
