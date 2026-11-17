# Smart Packaging Monitor · DAE 2026/2027

The root API document defines EP01–EP43. The matching machine-readable contract is `backend/docs/openapi.yaml`. The Word file inside `backend/docs` is the earlier proposal. The Java 21 backend uses Jakarta REST, JPA, stateless EJBs, WildFly and PostgreSQL. The Nuxt client uses a Pinia authentication store.

## Run locally

From `backend`, run `docker compose up --build`. The API is available at `http://localhost:8080/academics/api` when the webserver passes its health check. The existing classroom persistence configuration recreates the database on deployment, including any orders or users added during a previous session.

From `frontend`, run `npm ci` and `npm run dev` with Node 24. Open `http://localhost:3000`. Sign in as `maria`, `joao`, `manager` or `admin` with the local demo password `demo123`.

The two customers own different orders. Managers can inspect all monitoring data. Administrators can also manage users. External systems use separate bearer tokens. The local Compose defaults are `local-logistics-demo` and `local-sensor-demo`. Override them with `LOGISTICS_TOKEN` and `SENSOR_TOKEN` in `backend/.env`. Enter the matching token in the logistics form or sensor simulator.

See [TESTING.md](TESTING.md) for verification commands.
