# Backend

## Classroom structure retained

This project starts from the supplied backend skeleton. The Java package, Maven coordinates, WAR name, persistence unit, datasource name and `src/main` layout are retained so the reference setup remains recognizable.

```text
src/main/java/pt/ulo/estg/dei/ei/dae/academics/
  AcademicsApplication.java
  entities/              JPA entities, relationships, named queries and enums
  ejbs/                  Stateless business beans and startup ConfigBean
  dtos/                  Serializable DTOs with explicit accessors and static from mapping
  ws/                    JAX-RS resources with @EJB calls and DTO responses
  exceptions/            Checked application exceptions
    mappers/             JSON exception-to-HTTP mapping
  providers/             CORS, Basic authentication, JSON-B and strict input reading
src/main/resources/META-INF/
  persistence.xml
  beans.xml
src/test/java/pt/ulo/estg/dei/ei/dae/academics/
scripts/
  start-wildfly.sh
  test_api.py
docs/
  openapi.yaml
  DAE-2026-27-API-Projeto.docx
  DAE-2026-27-1S-ENUNCIADO_PROJETO.pdf
```

No Spring, repository/service abstraction, Lombok, frontend monorepo or alternative architecture was added. The reference's entities -> EJBs -> REST/DTO flow is retained. Authentication, strict JSON validation and domain classes extend those same folders for this assignment. These are adaptations, not claims that the classroom project already contained them.

The Dockerfile adds a Maven build stage, Compose adds health checks, and SMTP was removed because optional email is outside this implementation. Compiler/Surefire plugins were made explicit for the test sources. The startup script retains the skeleton's datasource/bootstrap approach with Jakarta-era module dependencies.

## Run

```sh
docker compose up --build
```

Base URL: `http://localhost:8080/academics/api`. See the root README for frontend startup and public demo accounts.

Optional `.env.example` settings configure the demo database/admin credentials and allowed frontend origins. Changing `DATASOURCE_JNDI` also requires changing `persistence.xml`; leave `java:/AcademicsDS` in place for the supplied setup. After changing runtime configuration, recreate the container. Published ports are loopback-only.

For a local Java 21 build:

```sh
./mvnw clean package
```

Windows: `mvnw.cmd clean package`. The artifact is `target/academics.war`. WildFly supplies Jakarta APIs; the PostgreSQL driver is installed by the supplied Docker setup. No compiled WAR or third-party dependencies are bundled in this ZIP.

## Operations

| ID | Method | Relative path | Roles |
| --- | --- | --- | --- |
| EP01 | POST | `/orders` | LOGISTICS |
| EP02 | POST | `/orders/{orderId}/packages` | LOGISTICS |
| EP03 | GET | `/orders` | LOGISTICS, MANAGER, CUSTOMER |
| EP04 | GET | `/orders/{orderId}` | LOGISTICS, MANAGER, CUSTOMER |
| EP05 | GET | `/orders/{orderId}/packages` | LOGISTICS, MANAGER, CUSTOMER |
| EP06 | GET | `/orders/{orderId}/packages/{packageNumber}` | LOGISTICS, MANAGER, CUSTOMER |
| EP07 | PUT | `/orders/{orderId}/status` | LOGISTICS |
| EP08 | PUT | `/orders/{orderId}/packages/{packageNumber}/status` | LOGISTICS |
| EP09 | GET | `/sensors` | LOGISTICS, MANAGER, CUSTOMER |
| EP10 | GET | `/sensors/{sensorId}` | LOGISTICS, MANAGER, CUSTOMER |
| EP11 | POST | `/readings` | SENSOR |
| EP12 | GET | `/sensors/{sensorId}/readings` | LOGISTICS, MANAGER, CUSTOMER |
| EP13 | GET | `/readings/latest` | LOGISTICS, MANAGER, CUSTOMER |
| EP14 | GET | `/impacts` | LOGISTICS, MANAGER, CUSTOMER |

`docs/openapi.yaml` defines complete JSON shapes and query parameters. No login, user administration or type-management endpoints are added. The Basic principal, not a request-supplied customer ID, determines CUSTOMER read scope.

Orders default to `status=IN_TRANSIT`; use `status=DELIVERED` for retained historical orders. Sensors default to `active=true`; request `active=false` for inactive ones. Latest readings only include active sensors and explicitly return `reading: null` before a first message. `packageNumber` filters require an `orderId`. History bounds are inclusive and require a timezone offset. History sorts by timestamp then ID ascending; impacts sort descending. API timestamps are UTC strings; the frontend displays local browser time.

JSON bodies are validated before DTO binding, including unknown fields. Value shape is checked against the registered sensor type only for an active sensor. Inactive sensors still require a structurally valid request, then return `{sensorId, accepted:false, reason:"INACTIVE_SENSOR"}` without storing anything.

Accepted messages return 201. Inactive messages return 200. Domain failures use `{code, message}` with 400/401/403/404/409 as defined by the API. Creation responses include a Location header. Errors do not expose database exception details.

## Model and transaction choices

An order belongs to one customer and has numbered shipping volumes. A volume belongs to a warehouse, contains product lines and has one or more registered sensors. A sensor may refer to one product code in that volume or to the whole volume. Warehouse IDs come from the simulated logistics system; this is not warehouse administration.

Sensor IDs are globally unique and never reassigned in this version, including after delivery, so retained history cannot be attributed to a new order accidentally. Product codes are unique within a volume. Reusing a customer ID with a different name is a 409 rather than an implicit customer update. Registration is atomic. Product quantities use positive Java `int` values; external IDs use positive Java `long` values. Use JavaScript-safe numeric IDs when working through the browser UI.

All mutations of an existing order acquire its pessimistic database lock. Adding a volume, accepting a reading and delivering an order/volume therefore serialize on the same root. The sensor is refreshed after obtaining that lock to avoid accepting a stale active flag after concurrent delivery. Entity versions and database uniqueness constraints provide additional protection. Reading timestamps are generated at acceptance using server UTC, truncated to PostgreSQL microsecond precision so exact history bounds round-trip.

Individual delivery only closes that volume. Whole-order delivery is explicit and idempotent. Read-only history is retained. Acceleration readings represent already-triggered sensor events: the backend does not invent a universal impact threshold. The frontend sensor simulator has its own compile-time threshold.

The startup `ConfigBean` creates the scenario through the same business methods. It fails startup if seeding fails rather than hide a partial scenario. There is no development reset endpoint.

## Seed data

| Order / customer | Volumes and sensors |
| --- | --- |
| 23456 / Maria (10001) | Volume 1: `TEMP-001`; volume 2: `GPS-001`, `ACC-001`; delivered volume 3: `GPS-002`, `ACC-002`, `PRES-001`; volume 4: `TEMP-NEW`, `ACC-VOLUME`. |
| 23457 / Joao (10002) | `TEMP-002`, `PRES-002`, `GPS-003`, `ACC-003`, all active. |
| 23458 / Maria (10001) | `TEMP-OLD`, `ACC-OLD`, fully delivered, accepted history retained. |

`TEMP-NEW` has no reading. `ACC-VOLUME` affects both products in its volume. Initial attempts to send after delivery are asserted to be ignored without changing history.

**Data is intentionally reset on backend restart/redeployment** by the inherited `drop-and-create` JPA setting. For this school scenario, the database volume is not a promise of durable application data.

## Common startup issues

- Missing image/artifact download: inspect the named image/version in the supplied files and verify network access. Versions were retained from the uploaded references rather than guessed replacements.
- Port already bound: free the port or adjust Compose's host binding and the frontend API base. Container database port remains 5432.
- Frontend CORS error: `FRONTEND_ORIGINS` must include the exact browser origin. The defaults allow localhost and 127.0.0.1 on port 3000 only.
- HTTP 404 on the API base alone is not a health endpoint. Test `/orders` with credentials.
- Backend running but not healthy: inspect `docker compose logs webserver`; the deployment must succeed and the seed must finish.
- Database credential mismatch after changing `.env`: an existing PostgreSQL volume keeps its original database credentials. Do not delete a valuable volume; for this disposable demo, the documented destructive reset creates a clean database.
