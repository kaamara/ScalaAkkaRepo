# 03-http-api

REST API licznika (Akka HTTP) z sondami, metrykami i czystym zamykaniem po SIGTERM.

| Endpoint | Co robi |
|---|---|
| `GET /counter` | aktualny stan |
| `POST /counter/increment`, `/decrement`, `/reset` | zmiana stanu |
| `GET /health` | czy proces żyje |
| `GET /ready` | czy przyjmuje ruch (503 podczas zamykania) |
| `GET /metrics` | metryki dla Prometheusa |

## Docker Compose

```
docker compose up -d --build --wait
curl -X POST localhost:8080/counter/increment
docker compose down
```

API: http://localhost:8080, Prometheus: http://localhost:9090.

## Kubernetes

```
kubectl apply -f k8s/
kubectl port-forward svc/api 8080:8080
```

Jedna replika, bo licznik żyje w pamięci Poda i każda kolejna miałaby własny stan.
