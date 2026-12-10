# {{SERVICE}}

Quarkus 4.0.1 service on Java 25, part of the bgg Podman-only microservices portfolio.

## Podman setup

```bash
systemctl --user enable podman.socket --now
source scripts/podman-env.sh
podman info
```

## Dev mode

```bash
./mvnw quarkus:dev
```

Dev UI: <http://localhost:{{PORT}}/q/dev/>.

## Tests

```bash
source scripts/podman-env.sh && ./mvnw test
source scripts/podman-env.sh && ./mvnw verify -DskipITs=false
```

Dev Services starts PostgreSQL through Podman.

## Package and container

```bash
./mvnw package
podman build -f src/main/docker/Containerfile.jvm -t quarkus/{{SERVICE}}-jvm .
podman run -i --rm -p {{PORT}}:8080 quarkus/{{SERVICE}}-jvm
```

## Native

```bash
./mvnw package -Dnative
podman build -f src/main/docker/Containerfile.native-micro -t quarkus/{{SERVICE}}-native .
podman run -i --rm -p {{PORT}}:8080 quarkus/{{SERVICE}}-native
```
