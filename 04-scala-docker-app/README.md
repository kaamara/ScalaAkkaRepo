# 04-scala-docker-app

Trzy kontenery w Docker Compose: nginx (strona i proxy `/api/`), backend w Scali (Cask) i PostgreSQL. Na hoście port ma tylko nginx.

Utwórz plik `.env` z linią `POSTGRES_PASSWORD=twoje-haslo`, potem:

```
docker compose up -d --build --wait
```

Aplikacja: http://localhost:8080. `docker compose down -v` kasuje też dane z bazy. Testy: `sbt test`.

- `GET /api/`: czy backend żyje
- `POST /api/add`: zapis wiadomości (maks. 500 znaków)
- `GET /api/messages`: pięć ostatnich wiadomości

## Kubernetes (kind)

Potrzebne: Docker, kind, kubectl, Helm. Port 8080 musi być wolny, więc najpierw zatrzymaj wersję z Compose. Komendy uruchamiaj w głównym folderze repo.

```
kind create cluster --config kind/cluster.yaml
helm install traefik traefik --repo https://traefik.github.io/charts --version 43.3.1 -n traefik --create-namespace -f kind/traefik-values.yaml
docker build -t scala-docker-app:local 04-scala-docker-app
kind load docker-image scala-docker-app:local --name scala
kubectl apply -f 04-scala-docker-app/k8s/namespace.yaml
kubectl create secret generic db -n scala-app --from-literal=password=twoje-haslo
kubectl apply -k 04-scala-docker-app
kubectl rollout status deployment/scala-app -n scala-app
```

Aplikacja: http://localhost:8080. Hasło do bazy jest tylko w klastrze, nie w repo.

- `/health`: czy proces żyje (liveness), nie zależy od bazy
- `/ready`: czy baza odpowiada (readiness)

Sprzątanie: `kind delete cluster --name scala` usuwa też dane z bazy.