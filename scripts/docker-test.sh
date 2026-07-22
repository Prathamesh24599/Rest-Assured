#!/usr/bin/env bash

set -euo pipefail

mkdir -p docker-test-output

USER_ID="$(id -u)" GROUP_ID="$(id -g)" docker compose run --rm api-tests "$@"
