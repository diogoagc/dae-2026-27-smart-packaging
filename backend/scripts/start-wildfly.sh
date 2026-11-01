#!/usr/bin/env bash
set -euo pipefail

readonly WILDFLY_CLI="$WILDFLY_HOME/bin/jboss-cli.sh"
readonly WILDFLY_SERVER="$WILDFLY_HOME/bin/standalone.sh"
readonly DEPLOYMENTS_TMP="/tmp/monitoring-deployments"
readonly STARTED_FILE="$WILDFLY_HOME/wildfly.started"

if [[ ! -f "$STARTED_FILE" ]]; then
    mkdir -p "$DEPLOYMENTS_TMP"
    shopt -s nullglob
    files=("$DEPLOYMENTS_DIR"/*)
    if (( ${#files[@]} )); then mv "${files[@]}" "$DEPLOYMENTS_TMP/"; fi

    # This preserves the skeleton's WildFly datasource setup, using current module names.
    if [[ ! -f "$WILDFLY_HOME/modules/org/postgresql/main/module.xml" ]]; then
        "$WILDFLY_CLI" --command="module add --name=org.postgresql --resources=$WILDFLY_HOME/bin/postgresql-$POSTGRES_DRIVER_VERSION.jar --dependencies=java.se,jakarta.transaction.api"
    fi
    "$WILDFLY_SERVER" -c standalone.xml > /tmp/wildfly-setup.log 2>&1 &
    wildfly_pid=$!
    trap 'kill "$wildfly_pid" 2>/dev/null || true' EXIT
    ready=false
    for ((attempt=0; attempt<120; attempt++)); do
        if "$WILDFLY_CLI" --connect ':read-attribute(name=server-state)' 2>/dev/null | grep -q '"result" => "running"'; then
            ready=true
            break
        fi
        if ! kill -0 "$wildfly_pid" 2>/dev/null; then break; fi
        sleep 1
    done
    if [[ "$ready" != true ]]; then
        cat /tmp/wildfly-setup.log
        echo "WildFly did not start for datasource configuration" >&2
        exit 1
    fi

    "$WILDFLY_CLI" --connect <<EOF
batch
/subsystem=datasources/jdbc-driver=postgres:add(driver-name="postgres",driver-module-name="org.postgresql",driver-class-name="org.postgresql.Driver")
data-source add --jndi-name=$DATASOURCE_JNDI --name=$DATASOURCE_NAME --connection-url="jdbc:postgresql://$POSTGRES_HOST:$POSTGRES_PORT/$POSTGRES_DB" --driver-name=postgres --user-name="$POSTGRES_USER" --password="$POSTGRES_PASSWORD" --check-valid-connection-sql="SELECT 1" --background-validation=true --background-validation-millis=60000 --flush-strategy=IdleConnections --min-pool-size=2 --max-pool-size=20 --pool-prefill=false
run-batch
:shutdown
EOF
    wait "$wildfly_pid" || true
    trap - EXIT
    files=("$DEPLOYMENTS_TMP"/*)
    if (( ${#files[@]} )); then mv "${files[@]}" "$DEPLOYMENTS_DIR/"; fi
    rmdir "$DEPLOYMENTS_TMP"
    touch "$STARTED_FILE"
fi

exec "$WILDFLY_SERVER" -c standalone.xml -b 0.0.0.0 -bmanagement 0.0.0.0
