# 04-scala-docker-app

Zapis i odczyt wiadomości: nginx, backend w Scali i PostgreSQL.

![Architektura](../docs/architektura.svg)

| Endpoint | Co robi |
|---|---|
| `POST /api/add` | zapisuje wiadomość (maks. 500 znaków) |
| `GET /api/messages` | pięć ostatnich wiadomości |
| `GET /api/health` | czy proces żyje (liveness) |
| `GET /api/ready` | czy baza odpowiada (readiness) |

## Kubernetes

Chart Helm jest w [`chart/`](chart), ustawienia w [`values.yaml`](chart/values.yaml). Uruchomienie: [główne README](../README.md#uruchomienie).

## Docker Compose

Utwórz plik `.env` z linią `POSTGRES_PASSWORD=twoje-haslo`, potem:

```
docker compose up -d --build --wait
```

Aplikacja: http://localhost:8080. `docker compose down -v` usuwa też dane.
