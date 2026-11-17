<script setup>
import { useAuthStore } from '~/stores/auth-store'

definePageMeta({ layout: false })

const auth = useAuthStore()
const username = ref('')
const password = ref('')
const error = ref(null)
const showPassword = ref(false)
const busy = ref(false)
async function login() {
  busy.value = true
  error.value = null
  try {
    await auth.login(username.value, password.value)
    await navigateTo('/orders')
  } catch (e) { error.value = e }
  finally { busy.value = false }
}
</script>
<template>
  <main class="login-page">
    <div class="login-box">
      <div class="login-brand">
        <img src="/favicon.svg" width="34" height="34" alt="" />
        <span>Package Monitor</span>
      </div>
      <section class="login-card" aria-labelledby="login-heading">
        <h1 id="login-heading">Sign in</h1>
        <form class="login-form" :aria-busy="busy" @submit.prevent="login">
          <div class="login-field">
            <label for="username">Username</label>
            <input id="username" v-model.trim="username" name="username" autocomplete="username"
              autocapitalize="none" :spellcheck="false" required />
          </div>
          <div class="login-field">
            <label for="password">Password</label>
            <div class="password-field">
              <input id="password" v-model="password" name="password" :type="showPassword ? 'text' : 'password'"
                autocomplete="current-password" required />
              <button type="button" class="visibility" aria-controls="password"
                :aria-label="showPassword ? 'Hide password' : 'Show password'" @click="showPassword = !showPassword">
                {{ showPassword ? 'Hide' : 'Show' }}
              </button>
            </div>
          </div>
          <RequestError :error="error" />
          <button class="login-submit" type="submit" :disabled="busy">
            {{ busy ? 'Signing in…' : 'Sign in' }}
            <span v-if="!busy" aria-hidden="true">→</span>
          </button>
        </form>
      </section>
    </div>
  </main>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  min-height: 100svh;
  display: grid;
  place-items: center;
  padding: 32px 20px;
  background-color: #f1f5f5;
  background-image: radial-gradient(#cad6d7 0.85px, transparent 0.85px);
  background-size: 18px 18px;
}
.login-box { width: min(100%, 420px); min-width: 0; }
.login-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 25px;
  color: #153b50;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: -0.04em;
}
.login-card {
  padding: clamp(24px, 4vw, 38px);
  border: 1px solid #d6dfe1;
  border-radius: 16px;
  background: white;
  box-shadow: 0 14px 40px -20px #203c4a45;
}
.login-card h1 { margin: 0 0 26px; color: #172f3b; font-size: 30px; line-height: 1.15; }
.login-form, .login-field { display: grid; }
.login-form { gap: 20px; }
.login-field { gap: 7px; }
.login-field label { color: #354953; font-size: 14px; }
.login-field input {
  width: 100%;
  min-width: 0;
  height: 46px;
  padding: 0 12px;
  border-radius: 7px;
  border-color: #aabcc3;
  font-size: 16px;
}
.password-field { position: relative; }
.password-field input { padding-right: 68px; }
.visibility {
  position: absolute;
  inset: 3px 3px 3px auto;
  padding: 0 12px;
  background: transparent;
  border: 0;
  color: #28596b;
  font-size: 13px;
}
.visibility:hover { background: #edf3f5; }
.login-submit {
  width: 100%;
  min-height: 46px;
  margin-top: 3px;
  padding-inline: 16px;
  justify-content: space-between;
  border: 0;
  border-radius: 7px;
  background: #153b50;
}
.login-submit:hover { background: #204e62; }
.login-submit span { font-size: 20px; line-height: 1; }
</style>
