# Monitoring backend

The Jakarta application exposes the 43 operations in the API specification at the project root. The WAR context is `/academics` and the JAX-RS application path is `/api`.

Run `docker compose up --build` from this directory. The build stage runs Maven tests and packages the WAR using Java 21. PostgreSQL and WildFly start with the supplied datasource script. The existing persistence configuration uses `drop-and-create` on deployment.

## Authentication and identifiers

POST the username and password to `auth/login`. Send the returned JWT as `Authorization: Bearer <token>`. The signature key belongs to the running application and tokens expire after 15 minutes. Logging out, changing the password, changing the role or toggling account status invalidates the account's outstanding tokens. Customer ownership uses the customer account's numeric ID. The logistics and sensor interfaces require their respective service tokens.

Orders and product lines use the IDs supplied by logistics. Package and sensor resource IDs are database-generated. A package number is local to its order. A sensor identifier is the hardware identifier supplied alongside the numeric sensor ID when posting a reading.

## Lifecycle

Registration creates ready packages with active sensors. Dispatch stamps the shipment time and moves ready packages into transit. Package delivery closes the order when every package has been delivered. The whole-order delivery operation closes all pending packages and returns the count of newly deactivated sensors. The order write lock serializes deliveries, package additions and incoming readings.

Dates without offsets use UTC. An impact is an acceleration message emitted after the simulator's threshold is crossed. If a package has one product, the alert identifies it. For several products the alert belongs to the package and its product field is null. A sensor without readings has a null latestReading in its detail view. Requests for a single missing measurement or GPS fix return 404.
