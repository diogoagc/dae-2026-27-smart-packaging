# Verify the root API specification

## Backend and HTTP acceptance

Run these commands from the project root in PowerShell. The first command builds the WAR, runs the Java tests and starts the local classroom services. The existing schema-generation setting recreates the demo database during deployment.

```powershell
docker compose -f backend/docker-compose.yaml up --build -d --wait
py -3 backend/scripts/test_api.py
```

The Python 3 script uses the standard library. It exercises EP01 through EP43 through HTTP, including cross-customer access, separate service credentials, token invalidation, GPS readings, ignored inactive sensors, partial delivery, whole-order delivery and closure on delivery of the last package. Each run creates identifiable test records, including a deactivated user. Override the base URL with `--base-url` and the seeded user password with `--password`. If you configured custom service tokens, set `$env:LOGISTICS_TOKEN` and `$env:SENSOR_TOKEN` in the shell running the tests.

## Frontend

```powershell
Push-Location frontend
npm ci
npm run build
npm run dev
Pop-Location
```

Sign in as Maria, open one of her orders and follow its package and sensor links. Sign in as Joao to inspect a different order set. Use the admin account to view user history. Open the simulator with a manager account, enter the sensor service token and inspect the response when sending to an active or delivered package.
