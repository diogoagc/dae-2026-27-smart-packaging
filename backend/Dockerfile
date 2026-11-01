FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src src
RUN ./mvnw -B -ntp clean package

FROM quay.io/wildfly/wildfly:41.0.1.Final-jdk21

ARG POSTGRES_DRIVER_VERSION=42.7.13
ARG WILDFLY_ADMIN_USER=admin
ARG WILDFLY_ADMIN_PASSWORD=wildsecret

ENV POSTGRES_DRIVER_VERSION=${POSTGRES_DRIVER_VERSION}
ENV WILDFLY_HOME=/opt/jboss/wildfly
ENV DEPLOYMENTS_DIR=${WILDFLY_HOME}/standalone/deployments

WORKDIR $WILDFLY_HOME
RUN bin/add-user.sh "${WILDFLY_ADMIN_USER}" "${WILDFLY_ADMIN_PASSWORD}" --silent
COPY --chown=jboss:root --chmod=755 scripts/start-wildfly.sh bin/start-wildfly.sh
ADD --chown=jboss:root --chmod=644 https://jdbc.postgresql.org/download/postgresql-${POSTGRES_DRIVER_VERSION}.jar bin/
COPY --from=build --chown=jboss:root /build/target/academics.war standalone/deployments/academics.war

ENTRYPOINT ["bin/start-wildfly.sh"]
