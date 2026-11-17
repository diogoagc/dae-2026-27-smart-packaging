<script setup>
import { useAuthStore } from '~/stores/auth-store'
const props = defineProps({ path: String, title: String, link: Function, missingIsEmpty: Boolean, empty: { type: String, default: 'No records.' } })
const auth = useAuthStore()
const { data, error, refresh } = await useAsyncData(() => auth.user?.id + ':' + props.path, () => auth.request(props.path))
const rows = computed(() => Array.isArray(data.value) ? data.value : data.value ? [data.value] : [])
const columns = computed(() => [...new Set(rows.value.flatMap(row => Object.keys(row)))])
function display(value) {
  if (value == null) return '—'
  if (Array.isArray(value)) return value.map(display).join(', ')
  if (typeof value === 'object') return Object.entries(value).map(([key, item]) => key + ': ' + display(item)).join(' · ')
  return value
}
</script>
<template><section class="panel"><div class="panel-header"><h2>{{ title }}</h2>
<button class="secondary small" @click="refresh()">Refresh</button></div>
<RequestError v-if="!(missingIsEmpty && error?.statusCode === 404)" :error="error" /><div v-if="rows.length" class="table-wrap">
<table><thead><tr><th v-for="key in columns" :key="key">{{ key }}</th><th v-if="link">Details</th></tr></thead>
<tbody><tr v-for="(row, index) in rows" :key="row.id ?? index">
<td v-for="key in columns" :key="key">{{ display(row[key]) }}</td>
<td v-if="link"><NuxtLink :to="link(row)">View</NuxtLink></td>
</tr></tbody></table></div><p v-else-if="!error || (missingIsEmpty && error.statusCode === 404)">{{ empty }}</p>
</section></template>
