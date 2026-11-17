// Same Nuxt page-based client and runtime API configuration as the classroom example.
export default defineNuxtConfig({
  ssr: false,
  modules: ['@pinia/nuxt'],
  runtimeConfig: {
    public: {
      apiBase: 'http://localhost:8080/academics/api',
    },
  },
  css: ['~/assets/css/main.css'],
  compatibilityDate: '2025-07-15',
  devtools: { enabled: false },
  app: {
    head: {
      title: 'Package Monitor | DAE',
      htmlAttrs: { lang: 'en' },
      meta: [{ name: 'description', content: 'Local smart packaging monitoring and simulation.' }],
      link: [{ rel: 'icon', type: 'image/svg+xml', href: '/favicon.svg' }],
    },
  },
})
