# Hunger Saviour

A food ordering application built with microservices. Users sign up, browse restaurants and menus, add items to a cart, place an order and follow its status.

## Tech stack

| Layer | Technology |
|---|---|
| UI | Angular 16 |
| Services | Java, Spring Boot 3.2 |
| Gateway and discovery | Spring Cloud Gateway, Eureka |
| Security | JWT signed with RSA keys |
| Data | MySQL, MongoDB |
| Messaging | Apache Kafka |
| Tests and CI | JUnit 5, Mockito, Jenkins |
| Deployment | Docker Compose, Kubernetes, Helm, OpenShift manifest |

## Architecture

```mermaid
flowchart LR
    UI[Angular UI] --> GW[API Gateway]
    GW --> US[user-service]
    GW --> RS[restaurant-service]
    GW --> PS[payment-service]
    GW --> OS[order-service]
    US --> M[(MySQL)]
    RS --> M
    PS --> M
    PS -- price check --> RS
    PS -- orders topic --> K{{Kafka}}
    K --> OS
    OS --> MG[(MongoDB)]
```

| Service | Port | Responsibility |
|---|---|---|
| registry-service | 8761 | Eureka service registry |
| api-gateway | 8765 | Single entry point, token check |
| user-service | 6060 | Sign up, login, token validation |
| restaurant-service | 9090 | Restaurants and menus |
| payment-service | 9091 | Price calculation and mock payment |
| order-service | 9092 | Order storage and status |

### Order flow

1. The UI sends the cart to the gateway.
2. The gateway validates the token and forwards the username in the `X-Authenticated-User` header.
3. `payment-service` calculates the total using prices from `restaurant-service`.
4. It stores the payment and publishes the order to Kafka.
5. `order-service` consumes the message and saves it in MongoDB.
6. A scheduler moves the order from `PENDING` to `APPROVED` to `DELIVERED` (a simulation).

## Requirements

Java 17 or newer, Node.js 18 or 20, Docker Desktop and Git (which includes `openssl` on Windows).

All commands below are PowerShell, run from the project root.

## Create the RSA keys (once)

```powershell
$dir = "$env:USERPROFILE\hunger-saviour-secrets"
mkdir $dir
$openssl = "C:\Program Files\Git\usr\bin\openssl.exe"
& $openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$dir\private.pem"
& $openssl pkey -in "$dir\private.pem" -pubout -out "$dir\public.pem"
```

Never commit these files.

## Option 1: Docker Compose (recommended)

```powershell
docker compose -f docker-compose.yml -f docker-compose.apps.yml up -d --build
```

Eureka is at http://localhost:8761 and the gateway at http://localhost:8765. Then [start the UI](#start-the-ui).

## Option 2: Run the services locally

Start the databases and Kafka:

```powershell
docker compose up -d
```

Run each service in its own window, starting with `registry-service`:

```powershell
cd hunger-saviour-portal-api\<service-name>
.\mvnw.cmd spring-boot:run
```

These services need a password variable set first:

| Service | Variable |
|---|---|
| user-service | `USER_DB_PASSWORD` |
| restaurant-service | `RESTAURANT_DB_PASSWORD` |
| payment-service | `PAYMENT_DB_PASSWORD` |

For local development the password is `root`:

```powershell
$env:USER_DB_PASSWORD = "root"
```

## Start the UI

```powershell
cd hunger-saviour-portal-ui
npm ci
npm start
```

Open http://localhost:4200. Restaurant data is loaded automatically on first start.

## API (through the gateway)

| Method | Path | Token | Description |
|---|---|---|---|
| POST | `/users/signup` | No | Create an account |
| POST | `/users/login` | No | Get a token |
| GET | `/restaurants/{page}/{size}` | Yes | List restaurants |
| GET | `/restaurants/{id}` | Yes | Restaurant with menu |
| POST | `/payments` | Yes | Place an order |
| GET | `/orders/{username}` | Yes | Your own orders |

Send the token as `Authorization: Bearer <token>`. Sign up and login take:

```json
{ "username": "test1", "password": "Test@12345" }
```

## Tests

```powershell
cd hunger-saviour-portal-api\<service-name>
.\mvnw.cmd test
```

The tests cover token validation, access to orders, server-side pricing, order status changes and the gateway.

## Jenkins

The `Jenkinsfile` tests every service and publishes JUnit reports. Create a **Pipeline** job with **Pipeline script from SCM**, branch `*/master`, script path `Jenkinsfile`.

## Kubernetes (Docker Desktop)

Stop Docker Compose first. Build the images:

```powershell
"registry-service","api-gateway","user-service","restaurant-service","order-service","payment-service" | ForEach-Object {
  docker build -t "hunger/$($_):1" --build-arg SERVICE=$_ -f hunger-saviour-portal-api\Dockerfile hunger-saviour-portal-api
}
```

Create the namespace and secrets:

```powershell
$dir = "$env:USERPROFILE\hunger-saviour-secrets"
kubectl create namespace hunger
kubectl create secret generic db-secret --from-literal=password=root123 -n hunger
kubectl create secret generic rsa-keys -n hunger --from-file=public.pem="$dir\public.pem" --from-file=private.pem="$dir\private.pem"
```

Then deploy with **plain manifests**:

```powershell
kubectl apply -f k8s -n hunger
```

**or** with **Helm**:

```powershell
helm install hunger .\helm -n hunger
```

Check the status with `kubectl get pods -n hunger`.

## OpenShift

`OpenShift.yml` targets the Red Hat Developer Sandbox. Push the images to Docker Hub, log in with `oc login`, create the `db-secret` and `rsa-keys` secrets, then:

```powershell
(Get-Content OpenShift.yml) -replace "DOCKERHUB_USER", "your-user" | oc apply -f -
```

## What I improved

- Expired tokens are now rejected.
- Users can no longer read or create orders under another username.
- Prices are calculated on the server.
- The UI no longer treats failed requests as successful.
- Added the orders page, unit tests, Jenkins and deployment files.

## Limitations and next steps

- Payment is mocked. No money is charged or verified.
- `POST /restaurants` has no admin role, so any logged-in user can add a restaurant.
- Repeated transaction IDs are not rejected.
- An order can be lost if Kafka is unavailable.
- Services trust the `X-Authenticated-User` header, so only the gateway should be reachable.
- Passwords and settings are for development only.