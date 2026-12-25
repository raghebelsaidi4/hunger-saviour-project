# Hunger Saviour

Food ordering app built with microservices.

- **UI:** Angular 16
- **API:** Spring Boot 3.2 (Eureka, Spring Cloud Gateway)
- **Data:** MySQL, MongoDB, Kafka

## Requirements

Java 17+, Node.js 18 or 20, Docker Desktop, Git (for `openssl` on Windows).

## Setup (PowerShell, from the project root)

### 1. Start databases and Kafka

```powershell
docker compose up -d
```

### 2. Create the RSA keys (once)

```powershell
$dir = "$env:USERPROFILE\hunger-saviour-secrets"
mkdir $dir
$openssl = "C:\Program Files\Git\usr\bin\openssl.exe"
& $openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$dir\private.pem"
& $openssl pkey -in "$dir\private.pem" -pubout -out "$dir\public.pem"
```

To keep the keys elsewhere, set `RSA_PUBLIC_KEY` and `RSA_PRIVATE_KEY` (for example `file:D:/keys/public.pem`).

### 3. Start the services

Run each one in its own window, in this order:

| Service | Port | Environment variable |
|---|---|---|
| registry-service | 8761 | |
| user-service | 6060 | `USER_DB_PASSWORD` |
| api-gateway | 8765 | |
| restaurant-service | 9090 | `RESTAURANT_DB_PASSWORD` |
| order-service | 9092 | |
| payment-service | 9091 | `PAYMENT_DB_PASSWORD` |

The local MySQL password in `docker-compose.yml` is `root123`.

```powershell
cd hunger-saviour-portal-api\user-service
$env:USER_DB_PASSWORD = "root123"
.\mvnw.cmd spring-boot:run
```

Restaurant data is loaded automatically on first start.

### 4. Start the UI

```powershell
cd hunger-saviour-portal-ui
npm ci
npm start
```

Open http://localhost:4200

## Main endpoints (through the gateway)

| Method | Path | Token |
|---|---|---|
| POST | `/users/signup` | No |
| POST | `/users/login` | No |
| GET | `/restaurants/{page}/{size}` | Yes |
| GET | `/restaurants/{id}` | Yes |
| POST | `/payments` | Yes |
| GET | `/orders/{username}` | Yes |

## Limitations (development only)

- Payment is mocked. No money is charged or verified.
- Services trust the `X-Authenticated-User` header, so only the gateway should be reachable in a deployment.

## Architecture

```mermaid
flowchart LR
    UI[Angular UI] --> GW[API Gateway]
    GW --> US[user-service]
    GW --> RS[restaurant-service]
    GW --> PS[payment-service]
    GW --> OS[order-service]
    US --> M1[(MySQL)]
    RS --> M2[(MySQL)]
    PS --> M3[(MySQL)]
    PS -- price check --> RS
    PS -- orders topic --> K{{Kafka}}
    K --> OS
    OS --> MG[(MongoDB)]
```

All services register with Eureka (registry-service).

## Run the backend with Docker

```powershell
docker compose -f docker-compose.yml -f docker-compose.apps.yml up -d --build
```

The RSA keys must exist first (see Setup).

## What I improved

- Rejected expired JWTs, which were previously accepted.
- Stopped users from reading or creating orders under another username.
- Moved price calculation to the server.
- Removed public endpoints that could insert restaurant data.
- Added unit tests, a Jenkins pipeline and Docker Compose setup.

## Architecture

```mermaid
flowchart LR
    UI[Angular UI] --> GW[API Gateway]
    GW --> US[user-service]
    GW --> RS[restaurant-service]
    GW --> PS[payment-service]
    GW --> OS[order-service]
    US --> M1[(MySQL)]
    RS --> M2[(MySQL)]
    PS --> M3[(MySQL)]
    PS -- price check --> RS
    PS -- orders topic --> K{{Kafka}}
    K --> OS
    OS --> MG[(MongoDB)]
```

All services register with Eureka (registry-service).

## Run the backend with Docker

```powershell
docker compose -f docker-compose.yml -f docker-compose.apps.yml up -d --build
```

The RSA keys must exist first (see Setup).

## What I improved

- Rejected expired JWTs, which were previously accepted.
- Stopped users from reading or creating orders under another username.
- Moved price calculation to the server.
- Removed public endpoints that could insert restaurant data.
- Added unit tests, a Jenkins pipeline and Docker Compose setup.## Architecture

```mermaid
flowchart LR
    UI[Angular UI] --> GW[API Gateway]
    GW --> US[user-service]
    GW --> RS[restaurant-service]
    GW --> PS[payment-service]
    GW --> OS[order-service]
    US --> M1[(MySQL)]
    RS --> M2[(MySQL)]
    PS --> M3[(MySQL)]
    PS -- price check --> RS
    PS -- orders topic --> K{{Kafka}}
    K --> OS
    OS --> MG[(MongoDB)]
```

All services register with Eureka (registry-service).

## Run the backend with Docker

```powershell
docker compose -f docker-compose.yml -f docker-compose.apps.yml up -d --build
```

The RSA keys must exist first (see Setup).

## What I improved

- Rejected expired JWTs, which were previously accepted.
- Stopped users from reading or creating orders under another username.
- Moved price calculation to the server.
- Removed public endpoints that could insert restaurant data.
- Added unit tests, a Jenkins pipeline and Docker Compose setup.