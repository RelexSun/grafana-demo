# observability-demo

One Spring Boot service (Gradle, JDK 21) plus Prometheus, Loki, Tempo and Grafana, all in Docker Compose.

## Run
    docker compose up -d --build
    ./scripts/load.sh          # generate traffic (separate terminal)

## URLs
- Grafana:     http://localhost:3000  (admin / admin) -> Dashboards -> Demo -> Demo Service
- Prometheus:  http://localhost:9090/targets
- App:         http://localhost:8080/api/hello
- Metrics:     http://localhost:8080/actuator/prometheus

## Endpoints
| Path | Purpose |
|---|---|
| /api/hello | fast baseline |
| /api/slow | random 100-1500 ms latency |
| /api/error | fails ~50% with HTTP 500 |
| /api/order | increments custom `orders_created_total` counter |
| /api/chain | calls /hello and /slow over HTTP -> multi-span trace |

## Try
1. Dashboard: watch request rate, p95 latency, 5xx, heap, orders.
2. Explore -> Loki: `{app="demo-service"}`; click a log line's TraceID link to open the trace in Tempo.
3. Explore -> Tempo: search service `demo-service`, open a `/api/chain` trace.
4. Run from IDE instead of Docker: `docker compose up -d prometheus loki tempo grafana`, change the Prometheus
   target to `host.docker.internal:8080`, and start the app with `./gradlew bootRun` (run `gradle wrapper` once first).
