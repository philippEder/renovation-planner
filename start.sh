#!/usr/bin/env bash
set -eu

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

HOST_PORTS="8080 4200"

free_port() {
  local port="$1"
  local names
  names="$(docker ps --format '{{.Names}}|{{.Ports}}' \
    | awk -F'|' -v needle=":${port}->" 'index($2, needle) { print $1 }')"

  if [ -n "$names" ]; then
    echo "[ports] stopping containers on :$port -> $(printf '%s ' $names)"
    # shellcheck disable=SC2086
    docker stop $names >/dev/null
  else
    echo "[ports] :$port is free"
  fi
}

echo "[docker] redeploying renovation-planner"

for port in $HOST_PORTS; do
  free_port "$port"
done

docker compose up -d --build

echo "[done] frontend: http://localhost:4200  backend: http://localhost:8080"
