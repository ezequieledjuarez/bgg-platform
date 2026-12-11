#!/bin/sh
# Creates one PostgreSQL role and database per service on first container init.
# Keep one database per service; never share databases between services.
#
# This runs only when the data volume is empty. To re-run it, remove the
# service-db-data volume, which destroys local dev data.
# ponytail: dev-only bootstrap; production databases are provisioned externally.
set -eu

create_service_db() {
  db="$1"
  role="$2"
  password="$3"

  psql -v ON_ERROR_STOP=1 \
    --username "$POSTGRES_USER" \
    --dbname "$POSTGRES_DB" \
    -v role="$role" \
    -v pw="$password" \
    -v db="$db" <<-'EOSQL'
    SELECT format('CREATE ROLE %I LOGIN PASSWORD %L', :'role', :'pw')
    WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = :'role')\gexec

    SELECT format('CREATE DATABASE %I OWNER %I', :'db', :'role')
    WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = :'db')\gexec

    GRANT ALL PRIVILEGES ON DATABASE :"db" TO :"role";
EOSQL
}

create_service_db "$BGG_PRODUCTS_DB" "$BGG_PRODUCTS_USER" "$BGG_PRODUCTS_PASSWORD"

# Future services: add their variables to .env and uncomment when the service
# repository exists. One database per service, each with its own role.
# create_service_db "$BGG_AUTH_DB" "$BGG_AUTH_USER" "$BGG_AUTH_PASSWORD"
# create_service_db "$BGG_PAYMENTS_DB" "$BGG_PAYMENTS_USER" "$BGG_PAYMENTS_PASSWORD"
