.DEFAULT_GOAL := up

up:
	docker compose up --build -d

stop:
	docker compose stop

down:
	docker compose down

# Destructive: remove the local database volume.
reset:
	docker compose down --volumes
	docker compose up --build -d

build:
	./mvnw clean package

test:
	./mvnw test

api-test:
	python3 scripts/test_api.py

logs:
	docker compose logs -f webserver

sql:
	docker compose exec dbserver sh -c 'psql -U "$$POSTGRES_USER" -d "$$POSTGRES_DB"'

ps:
	docker compose ps

deploy: build
	docker compose cp target/academics.war webserver:/opt/jboss/wildfly/standalone/deployments/academics.war
