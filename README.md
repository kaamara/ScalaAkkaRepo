# ScalaAkkaLearning

![CI](https://github.com/kaamara/ScalaAkkaLearning/actions/workflows/ci.yml/badge.svg)

Portfolio DevOps: aplikacja z bazą danych na Kubernetesie, wdrażana Helmem i sprawdzana w CI. Aplikacje są w Scali i celowo proste.

**Stack:** Docker, Kubernetes (kind), Helm, Traefik, GitHub Actions, Trivy, PostgreSQL, nginx

## Architektura

Główny projekt: [04-scala-docker-app](04-scala-docker-app).

![Architektura aplikacji w klastrze](docs/architektura.svg)

## CI

![Pipeline CI](docs/ci.svg)

Dependabot co tydzień sprawdza wersje GitHub Actions i obrazów bazowych.

## Uruchomienie

Potrzebne: Docker, kind, kubectl, Helm i wolny port 8080.

```
git clone https://github.com/kaamara/ScalaAkkaLearning.git
cd ScalaAkkaLearning

kind create cluster --config kind/cluster.yaml
helm install traefik traefik --repo https://traefik.github.io/charts --version 43.3.1 -n traefik --create-namespace -f kind/traefik-values.yaml

docker build -t scala-docker-app:local 04-scala-docker-app
kind load docker-image scala-docker-app:local --name scala

kubectl create namespace scala-app
kubectl create secret generic db -n scala-app --from-literal=password=twoje-haslo
helm install scala-app 04-scala-docker-app/chart -n scala-app --wait
```

Aplikacja: http://localhost:8080. Sprzątanie: `kind delete cluster --name scala` (usuwa też dane).

## Decyzje

| Decyzja | Dlaczego |
|---|---|
| Baza jako StatefulSet z PVC | dane przetrwają usunięcie Poda |
| `/health` nie sprawdza bazy, `/ready` sprawdza | awaria bazy odcina ruch, ale nie restartuje backendu |
| Tag obrazu = SHA commita | wiadomo, jaki kod działa i do czego wrócić |
| Hasło tylko w Secrecie w klastrze | nie trafia do gita |
| Kontenery bez roota i bez tokena service account | mniejsze skutki włamania do kontenera |

## Projekty

| Folder | Co pokazuje |
|---|---|
| [04-scala-docker-app](04-scala-docker-app) | Kubernetes, Helm, Docker Compose, baza danych |
| [03-http-api](03-http-api) | sondy, metryki Prometheusa, zamykanie po SIGTERM |
| [02-licznik](02-licznik), [01-kalkulator](01-kalkulator) | podstawy Akki, obraz Dockera |

## W planie

- [ ] GitOps z Argo CD
- [ ] monitoring w klastrze: Prometheus, Grafana, alert
- [ ] runbook z awariami
