<template><div><h1>Sensors</h1>
<ApiTable title="All sensors" :path="'/sensors'" :link="row => '/sensors/' + row.id" />
<ApiTable title="Active sensors" :path="'/sensors/active'" :link="row => '/sensors/' + row.id" />
</div></template>
