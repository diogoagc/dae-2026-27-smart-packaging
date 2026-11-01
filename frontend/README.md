# Frontend

A separate Nuxt/Vue application following the classroom client's `app/pages`, `<script setup>`, `useFetch`, `$fetch` and `runtimeConfig.public.apiBase` approach. There is no frontend framework added on top of Nuxt, no global state library, and no server-side business logic here.

## Run

```sh
npm ci
npm run dev
```

Use Node.js 22.16+ or 24. Open `http://localhost:3000`. Start the real backend first. The default API is `http://localhost:8080/academics/api`.

To override it, copy `.env.example` to `.env` and set `NUXT_PUBLIC_API_BASE`. Restart Nuxt after changing it. If using another frontend port/origin, update backend `FRONTEND_ORIGINS` too.

```sh
npm run build
npm run preview
```

Dependencies and the lockfile come from the supplied classroom project. `node_modules` and generated Nuxt output are deliberately excluded; run `npm ci` on the target operating system. The application is client-rendered (`ssr: false`) because it is a local simulation client using demo browser credentials.

## Layout

```text
app/
  app.vue                         App shell, navigation and demonstration profile selector
  assets/css/main.css             Shared simple responsive styling
  components/
    PackageForm.vue               Product/sensor rows reused in registration forms
    ReadingValue.vue              Numeric and GPS value formatting
    RequestError.vue              API error presentation
    StatusBadge.vue               Consistent status display
  pages/
    index.vue                     Overview
    orders/index.vue              Orders and delivery-status filter
    orders/create.vue             Initial order and volume registration
    orders/[id]/index.vue         Order detail and whole-order delivery
    orders/[id]/packages/create.vue
    orders/[id]/packages/[number].vue
    sensors/index.vue             Active/inactive and type/order/volume filters
    sensors/[id].vue               Sensor detail and dated accepted-reading history
    readings/index.vue            Latest active readings, optional refresh
    impacts.vue                   Impact/product/customer context
    simulator.vue                 Numeric/GPS/impact sender and response log
public/favicon.svg
nuxt.config.ts
package.json
package-lock.json
```

Pages call the REST API directly as in the classroom example. `useState('profile')` holds the selected demo profile in memory. The app remounts the page when the profile changes, and request cache keys include the profile. Reloading the page returns to the default Manager profile.

## Demonstration profiles

Manager and Logistics can inspect all data. Only Logistics is offered registration/delivery actions. Maria and Joao have customer-scoped views. The profile selector is for exercising the assignment, not secure authentication UX. Demo credentials are intentionally embedded and must not be used outside a local demonstration.

The backend independently validates every request. The UI is not the security boundary. A forbidden action still fails when called directly, and customer IDs cannot be changed through a frontend request to widen read access.

## Simulator

The simulator discovers registered active and inactive sensors using the selected staff profile. It posts with the dedicated SENSOR account. Request JSON contains only `sensorId` and `value`; timestamps are never sent. GPS is latitude/longitude, not an external map call.

Temperature, pressure and GPS can send once or periodically. The periodic loop uses a serial timer, stops on navigation/unmount and stops on failed or inactive responses. Acceleration sends only when the value exceeds the compile-time `accelerationThreshold` (2.5 g); it has no periodic mode. A 5 g demo impact is an example, not a backend-wide threshold rule.

The response log shows HTTP status and JSON. A delivered sensor's 200 response with `accepted: false` is intentionally different from a stored reading's 201 response. Follow the history/latest links to inspect results from the backend.

The frontend does not require a map API, CDN, email provider or external service. Its fonts have system fallbacks. Empty data, loading, errors and null readings have visible states.

## Verification

See the root `TESTING.md`. Vue parsing/compilation and an isolated mocked-API UI render were checked, but the real Nuxt production build and live integration require local execution.
