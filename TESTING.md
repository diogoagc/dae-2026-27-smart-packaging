# Verification and local test plan

## What was actually checked during implementation

- All **16 Vue single-file components** were parsed and their scripts/templates compiled using the classroom archive's actual `@vue/compiler-sfc`. CSS parsed successfully.
- All **11 page views** were rendered using the real Vue components in Chromium at desktop (1440 px) and mobile (390 px) widths. There were no JavaScript page errors or document-level horizontal overflows in that isolated preview. The overview and registration layouts were visually inspected. A simulated sensor response was exercised in the preview.
- That preview used **mocked Nuxt helpers and mocked HTTP fixtures**. It does not prove Nuxt routing/build behavior, real authorization or real API integration. The mock harness is not shipped or used by the application.
- All production and test Java source files passed a Java 21 source/type check against temporary API-signature shims. The **28 isolated logic checks** passed in a small standalone assertion runner. These checks help catch Java errors and pure-logic mistakes, but the signatures are not actual Jakarta implementations and the runner is not JUnit. They are **not a substitute for Maven compilation, JUnit execution, JPA mapping validation or container tests**. No shims are included in the project.
- The WildFly startup shell script passed `bash -n`. The HTTP test script passed Python syntax compilation.
- The delivered XML/YAML files, local OpenAPI references and ZIP integrity were checked before packaging.

## Not verified in this environment

- `./mvnw test` / `./mvnw clean package` with the actual Maven dependencies: Maven Central DNS/download access was unavailable.
- Docker image build, PostgreSQL startup, WildFly deployment, EJB/CDI/provider discovery, ORM mapping, seed transactions and SQL concurrency: Docker was unavailable.
- `npm run build`: the reference archive contained Windows native tooling; Linux native dependencies were unavailable and could not be freshly installed here.
- `scripts/test_api.py` against the actual application: no live Jakarta/PostgreSQL stack was available.

Treat the local commands below as the acceptance gate before presenting or submitting the project. The source is implemented, but full runtime correctness is not asserted by this delivery.

## 1. Build and run the real stack

From `backend`:

```sh
docker compose up --build -d
docker compose ps
docker compose logs --tail=200 webserver
```

Both services must be healthy. Check that `academics.war` was deployed and that the monitoring scenario was initialized. Inspect any `.failed` deployment output rather than assuming the process running means the app deployed.

From `frontend`:

```sh
npm ci
npm run build
npm run dev
```

Use the API base configured in `.env.example`. On Windows, use equivalent terminal commands; no Bash-only wrapper is required for Docker Compose or npm.

## 2. Execute the supplied JUnit tests

With Java 21 available, from `backend`:

```sh
./mvnw test
```

Windows: `mvnw.cmd test`.

Six test classes contain 28 tests covering delivery propagation/idempotence, measurement validation and coordinates, package/product/sensor validation, DTO mapping, password hashing and query/date validation. Their source lives under `src/test/java` in the same package layout as production code.

## 3. Execute the real HTTP acceptance tests

With a freshly initialized backend:

```sh
python3 scripts/test_api.py
```

Windows: `py scripts/test_api.py`. Optional flags:

```sh
python3 scripts/test_api.py --base-url http://localhost:8080/academics/api --timeout 30
python3 scripts/test_api.py --skip-concurrency
```

The normal run includes concurrency checks. Do not use `--skip-concurrency` for final acceptance unless separately testing those cases. The script uses only Python's standard library.

Coverage includes all 14 operations, Basic authentication, role separation, customer ownership, missing/invalid data, duplicate identifiers, atomic failure, server timestamps, the four measurement shapes, latest readings including null, timestamp bounds, product-level/volume-level impacts, partial/whole delivery, rejected post-delivery additions, idempotent delivery and ignored messages without history changes. It also checks concurrent duplicate creation and the reading/delivery race.

The script adds test orders with generated IDs. Run it against the demo only. If the initial demo has been changed manually, restart the backend to reset the scenario, then rerun it. Repeating a run against an otherwise untouched scenario is supported.

## 4. Manual frontend checks

Use all four visible demo profiles. Check registration with multiple products/volumes, adding later volumes, filter changes, browser navigation, direct deep links, API errors, delivery confirmations, inactive-sensor responses and periodic simulation cleanup when navigating away. Check GPS coordinates and impacts without relying on a map service.

The simulator only transmits acceleration above its compile-time 2.5 g threshold and has no periodic acceleration mode. This threshold is a demonstration setting, not the assignment's example of a 5 g incident. Numeric temperature/pressure and GPS may be sent periodically; the backend assigns their timestamps.

Customer isolation must be verified with direct authenticated HTTP calls as well as the UI. Hiding an action in the frontend is not an authorization test.
