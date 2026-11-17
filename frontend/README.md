# Package Monitor client

Use Node 24. Run `npm ci`, then `npm run dev` from this directory. Open `http://localhost:3000`. Set `NUXT_PUBLIC_API_BASE` to use a different backend.

Sign in on the login page. The Pinia store restores the user profile after a refresh and clears expired sessions. The orders, packages, sensors and alerts pages link to resource details. The Account page supports password changes and the Users page gives administrators access to user management and activity history.

Managers and administrators can open the local simulators. Submitting an integration command requires entering the corresponding service token. Sensor simulation supports periodic numeric and GPS messages and threshold-triggered acceleration messages.
