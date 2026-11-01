# Smart Packaging Monitor - DAE 2026/2027

Implementation of the supplied smart-packaging monitoring assignment. The two applications are independent projects. The backend was built from `project_base_skeleton.rar`; the classroom `implementation_example.rar` is the architectural reference.

```text
smart-packaging-monitor/
  backend/     Jakarta EE REST, JPA, EJBs, PostgreSQL, WildFly and API documentation
  frontend/    Nuxt/Vue browser client and sensor/logistics simulation
  README.md
  TESTING.md
```

**Verification status:** implementation source, demo data and tests are included. This delivery has NOT been run end-to-end on WildFly/PostgreSQL. Docker was unavailable and Maven dependencies could not be downloaded in the authoring environment. The actual Nuxt production build was also blocked by missing platform-specific dependencies. Read `TESTING.md` for the exact checks performed and those still required locally.

## Start the backend

Install Docker with Docker Compose v2. The first build needs internet access to download the supplied project's images and Maven dependencies. After those are installed, application functionality does not depend on an external system.

Open a terminal in the extracted directory:

```sh
cd backend
docker compose up --build
```

The Dockerfile builds the WAR with Java 21 and the supplied Maven wrapper, then starts WildFly and PostgreSQL. A local Java/Maven installation is not needed for this Docker path. Compose has working demo defaults; copying `.env.example` to `.env` is optional.

In another terminal, check startup:

```sh
cd backend
docker compose ps
docker compose logs --tail=150 webserver
```

Wait for `webserver` to be healthy and `academics.war` to be deployed. Successful seeding is reported in the server log. The API base is `http://localhost:8080/academics/api`.

A first authenticated request:

```sh
curl -u manager:demo123 http://localhost:8080/academics/api/orders
```

On Windows PowerShell, use `curl.exe` when `curl` is an alias. Docker publishes ports 5432, 8080 and 9990 on the local machine only; they must be free.

## Start the frontend

Use Node.js 22.16+ or 24 and npm. In a separate terminal:

```sh
cd frontend
npm ci
npm run dev
```

Open `http://localhost:3000`. The API URL already points to the backend above. The source uses the original classroom Nuxt/Vue dependencies and lockfile; do not copy the example archive's `node_modules` directory. Install dependencies for your operating system with `npm ci`.

The top-right **Demo profile** selector switches between Manager, Logistics, Maria and Joao. This is deliberately a local teaching/demo selector, not a production login screen. Every API call is nevertheless authenticated, and customer ownership is checked on the backend.

| Username | Password | Role | Use |
| --- | --- | --- | --- |
| `manager` | `demo123` | MANAGER | Inspect all orders, sensors, readings and impacts. |
| `logistics` | `demo123` | LOGISTICS | Register orders/volumes and notify deliveries; inspect data. |
| `maria` | `demo123` | CUSTOMER | See customer 10001's orders only. |
| `joao` | `demo123` | CUSTOMER | See customer 10002's orders only. |
| `sensor` | `demo123` | SENSOR | Submit sensor messages; used by the simulator. |

The simulator uses the separate SENSOR credentials for message submission, even when accessed from the Manager or Logistics demo profile.

## Try the complete scenario

1. As Manager, inspect order **23456**. It contains four volumes in three warehouses, with product-attached and volume-attached sensors. Volume 3 is already delivered. `TEMP-NEW` is active without a reading.
2. Open **Sensor simulator**, choose `TEMP-001`, send a temperature, then inspect **Latest readings** or its history. GPS, atmospheric pressure and acceleration are also supported.
3. Choose `ACC-001` and trigger a 5 g impact. Inspect **Impacts** and its affected product. `ACC-VOLUME` demonstrates an impact affecting every product in a volume.
4. Switch to Logistics. Register a new order with one or more monitored volumes, and add a later volume through that order's detail page. The form shows the outgoing JSON.
5. Deliver one volume. Send another valid message to one of its inactive sensors: HTTP 200 with `accepted: false` means it was ignored, not stored. Other volumes remain active.
6. Mark the complete order delivered. All its sensors become inactive. Historical readings remain viewable, but inactive sensors disappear from the latest-active-readings query.
7. Switch to Maria and Joao. Each receives only their own data. Direct requests for another customer's resources return 404 rather than reveal their existence.

Order **23457** belongs to Joao and has all four sensor types. Order **23458** belongs to Maria and is already fully delivered, with accepted history retained.

**Important delivery choice:** delivering all currently known volumes does not automatically close an order. Logistics must notify complete-order delivery explicitly because another warehouse may still register a later volume. This is the design already recorded in the OpenAPI draft.

## Data reset warning

**The inherited JPA setting is `drop-and-create`. Restarting/redeploying the backend recreates the application tables and the test scenario. Do not store real or important data here.** The PostgreSQL Docker volume does not prevent that application-level reset. This preserves the supplied classroom setup and makes the demonstration repeatable; it is not a production persistence strategy.

To stop the projects, use Ctrl+C in their terminals. To remove backend containers:

```sh
cd backend
docker compose down
```

`docker compose down --volumes` also removes the PostgreSQL volume. It is destructive.

## Test locally

With Java 21 installed, from `backend`:

```sh
./mvnw test
python3 scripts/test_api.py
```

On Windows use `mvnw.cmd test` and `py scripts/test_api.py`. Run the API script against a freshly started backend, before manually changing the demo scenario. It uses Python 3.10+ and the standard library only. It exercises all 14 operations and creates additional, uniquely identified test orders; it does not delete them.

From `frontend`, verify the production build:

```sh
npm run build
npm run preview
```

See `backend/README.md`, `frontend/README.md` and `TESTING.md` for architecture, configuration and checks.

## API and assignment documents

`backend/docs/` contains the supplied assignment PDF, the previous OpenAPI YAML and the previous Word API specification, unchanged. The 14 operations and their request/response structures are the implementation target. Example sensor IDs in those documents are illustrative; the richer startup scenario is described above and in `backend/README.md`.

There is no payment/cart system, external logistics integration, dynamic product/package/sensor-type management, cloud API, email provider or external map dependency. Types are compile-time enums and frontend options, as allowed by the assignment. The frontend simulates the external systems.

## Local-demo security

All passwords are public demonstration credentials. HTTP Basic is used over local HTTP, and the UI embeds demo credentials. Do not expose this project to the public internet as delivered. A real deployment would need HTTPS, private credentials, a real login flow, schema migrations, persistent configuration and additional operational hardening.
