# Podman-only test runtime

Quarkus Dev Services and Testcontainers connect to a Docker-API-compatible socket. With Podman, that socket is provided by `podman system service`; no Docker daemon is involved.

## Local setup (Linux, rootless)

```bash
systemctl --user enable podman.socket --now
export DOCKER_HOST=unix://$(podman info --format '{{.Host.RemoteSocket.Path}}')
export TESTCONTAINERS_RYUK_DISABLED=true
podman info
```

Or source the shared helper:

```bash
source scripts/podman-env.sh
```

Without systemd:

```bash
podman system service --time=0 unix://${XDG_RUNTIME_DIR}/podman/podman.sock &
```

On macOS or Windows with Podman Machine, use the machine socket:

```bash
export DOCKER_HOST="unix://$(podman machine inspect --format '{{.ConnectionInfo.PodmanSocket.Path}}')"
export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
```

## Commands

```bash
./mvnw test
./mvnw test -Dtest=GreetingResourceTest
./mvnw verify -DskipITs=false
./mvnw verify -Dnative
```

## GitHub Actions

```yaml
- name: Install Podman
  run: |
    sudo apt-get update
    sudo apt-get install -y podman

- name: Start Podman socket
  run: |
    rm -f /tmp/podman.sock
    sudo podman system service --time=0 unix:///tmp/podman.sock >/tmp/podman.log 2>&1 &
    for i in $(seq 1 30); do [ -S /tmp/podman.sock ] && break; sleep 1; done
    sudo chmod 666 /tmp/podman.sock
    test -S /tmp/podman.sock

- name: Build
  env:
    DOCKER_HOST: unix:///tmp/podman.sock
    TESTCONTAINERS_RYUK_DISABLED: "true"
  run: ./mvnw verify -B
```

## Troubleshooting

### `Previous attempts to find a Docker environment failed. Will not retry.`

The socket is not reachable. Check:

```bash
echo "$DOCKER_HOST"
podman info
ls -l "$(podman info --format '{{.Host.RemoteSocket.Path}}')"
```

Start the socket and re-source `scripts/podman-env.sh` in the same shell.

### `permission denied` on the socket

Use the path reported by `podman info`, not a hard-coded `/var/run/docker.sock`. In CI with rootful Podman, make the socket readable (`sudo chmod 666 /tmp/podman.sock`).

### Podman asks to choose a registry

Testcontainers uses short image names. Disable the prompt:

```toml
# /etc/containers/registries.conf
short-name-mode="disabled"
```

Prefer fully qualified image names in project Dockerfiles/Containerfiles.

### Warning about Ryuk

Rootless Podman cannot run Ryuk the way Testcontainers expects. Keep `TESTCONTAINERS_RYUK_DISABLED=true`; Quarkus stops its own containers when the JVM exits.

### Rootless user namespaces

If `podman run` fails with namespace errors, verify `/etc/subuid` and `/etc/subgid` have an entry for your user, or run the CI socket rootful as shown above.
