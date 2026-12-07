#!/usr/bin/env bash
# Simple load generator. Ctrl+C to stop.
BASE=${1:-http://localhost:8080}
while true; do
  for path in hello slow error order chain; do
    curl -s -o /dev/null "$BASE/api/$path" &
  done
  sleep 1
done
