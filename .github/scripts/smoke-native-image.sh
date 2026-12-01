#!/usr/bin/env bash
set -euo pipefail

image=$1
expected_arch=$2
test "$(docker image inspect --format '{{.Architecture}}' "$image")" = "$expected_arch"

docker run --rm -d --name native-smoke -p 127.0.0.1:18080:8080 "$image"
cleanup() {
    status=$?
    if [ "$status" -ne 0 ]; then docker logs native-smoke; fi
    docker stop native-smoke >/dev/null
}
trap cleanup EXIT

for attempt in {1..60}; do
    if curl --silent --fail http://127.0.0.1:18080/ >/dev/null; then break; fi
    sleep 2
done
curl --silent --show-error --fail http://127.0.0.1:18080/ >/dev/null
curl --silent --show-error --fail http://127.0.0.1:18080/env >/dev/null
curl --silent --show-error --fail http://127.0.0.1:18080/webjars/bootstrap/css/bootstrap.min.css >/dev/null
curl --silent --show-error --fail http://127.0.0.1:18080/webjars/bootstrap/js/bootstrap.min.js >/dev/null
curl --silent --show-error --fail 'http://127.0.0.1:18080/ready?set=false' >/dev/null
test "$(curl --silent --output /dev/null --write-out '%{http_code}' http://127.0.0.1:18080/ready)" = 503
curl --silent --show-error --fail 'http://127.0.0.1:18080/ready?set=true' >/dev/null
curl --silent --show-error --fail http://127.0.0.1:18080/ready >/dev/null
