# Movie Ticket Booking System Design

A high-throughput, distributed movie ticket booking system powered by a **Java Spring Boot Primary Backend** (at project root), a **Next.js 16 Frontend**, and a **Fastify v5 Secondary Backend** (in `backend-node/`) with **Redis 7**, **MongoDB 7**, and **Elasticsearch 8.15**.

---

## Tech Stack

| Layer | Technology | Purpose |
|---|---|---|
| **Primary Backend** | Java 21 LTS + Spring Boot 3.4 (Maven) | Primary REST API, Virtual Threads, Swagger UI, Prometheus `/metrics` |
| **Secondary Backend** | Node.js 22+ & Fastify v5 (`backend-node/`) | High-throughput asynchronous I/O & load-testing reference engine |
| **Frontend** | Next.js 16 + Redux Toolkit + TailwindCSS | Adaptive light/dark booking UI & concurrency simulator |
| **Primary Database** | MongoDB 7 | Document store for cities, cinemas, shows, and bookings |
| **Cache & Locks** | Redis 7 | Sub-millisecond caching and atomic seat concurrency locking |
| **Search Engine** | Elasticsearch 8.15 | Full-text search for movies, cinemas, and shows |
| **Observability** | Prometheus & Grafana | Time-series metrics collection and visual monitoring |
| **API Docs** | Springdoc OpenAPI / Swagger UI | Interactive UI documentation at `/swagger-ui.html` (Java) & `/docs` (Node) |
| **Load Testing** | Grafana k6 | Performance and stress testing |

---

## Architecture & Design Highlights

* **Clean 3-Tier Layered Architecture (Primary Java Backend)**: Organized into `controller/`, `service/`, `repository/`, `bootstrap/`, `integrations/`, `model/`, and `dto/`.
* **Graceful Degradation**: If Redis or external databases are down, the server does not crash. It automatically falls back to thread-safe in-memory locks and repositories.
* **Atomic Seat Locking**: Uses Redis `SET NX EX` (10-minute TTL) with automatic rollback on multi-seat partial contention.
* **Polyglot Isolation**: Java backend lives cleanly at root (`pom.xml`, `src/`) while the Fastify TypeScript backend is neatly encapsulated in `backend-node/`.

---

## Architectural Decisions: Why Fastify vs Express & Spring Boot?

### 1. Real-World Problem: Flash Traffic & Ticket Drops
During high-demand events (e.g., marquee movie releases, concert tours), ticketing platforms face sudden bursts of 100,000+ concurrent users within seconds. Traditional monolithic architectures or uncached databases collapse under this load due to connection pool exhaustion and disk I/O bottlenecks. 

This architecture addresses that challenge through:
* **Redis Cache-Aside Pattern**: Serves 99% of read traffic (cities, cinemas, shows) directly from in-memory cache, keeping response latencies sub-10ms.
* **Non-Blocking Asynchronous I/O**: Offloads network waiting to the OS kernel, allowing a lightweight single-core process to handle thousands of concurrent requests.

---

### 2. Technology Trade-offs & Comparisons

Why choose **Fastify** over other industry standards like **Express** or **Spring Boot** for high-throughput ticket discovery?

| Architectural Factor | Fastify v5 (Selected) | Express.js | Spring Boot (Java) |
|---|---|---|---|
| **Memory Footprint (Idle)** | **~40 MiB** | ~50 MiB | **~400-600 MiB (Heavy)** |
| **Throughput (Single Core)** | **~8,000 req/s** | ~4,000 req/s | ~6,500 req/s |
| **Cold Start / Autoscaling** | **< 1 second** | < 1 second | 10 to 20 seconds |
| **Routing Algorithm** | Radix Trie (O(1) lookup) | Linear Regex Matching | Reflection & Path Matching |
| **JSON Serialization** | V8 Schema-Compiled | Native `JSON.stringify()` | Jackson ObjectMapper |
| **Best Architectural Fit** | High-concurrency I/O & Discovery | Fast MVPs & Simple APIs | Core Banking & ACID Ledger |

#### Key Rationales:
* **Fastify vs Express**: Fastify delivers **2x higher throughput** (~8,000 req/s vs ~4,000 req/s) at zero additional RAM overhead, thanks to Radix Trie routing (`find-my-way`) and schema-compiled serialization (`fast-json-stringify`).
* **Fastify vs Spring Boot**: While Spring Boot excels in strict ACID financial ledgers and CPU-heavy cryptography, its thread-per-request model and heavy JVM footprint (~500MB) make it expensive to horizontally scale for I/O-bound ticket discovery. In contrast, 10 Fastify container instances can run within the exact same memory footprint required by a single Spring Boot container, booting up in under 1 second during autoscaling events.

---

## Project Structure

```
movie-ticket-booking/
├── pom.xml                              # Primary Java Spring Boot Maven configuration
├── Dockerfile                           # Production Docker image (Java 21 LTS + Maven)
├── src/                                 # Primary Java Spring Boot Backend (Port 8080)
│   └── main/
│       ├── java/com/movieticketbooking/
│       │   ├── MovieTicketBookingApplication.java
│       │   ├── bootstrap/               # Startup-only runners (DatabaseSeedBootstrap, RedisConnectionBootstrap)
│       │   ├── config/                  # SecurityHeadersFilter, CorsConfig, RedisConfig
│       │   ├── controller/              # City, Show, Booking, Auth & Metrics REST endpoints (zero try-catch)
│       │   ├── exception/               # AppException hierarchy + GlobalExceptionHandler
│       │   ├── service/                 # Service interfaces + service/impl/ implementations
│       │   ├── repository/              # Repository interfaces + repository/impl/ InMemory adapters
│       │   ├── integrations/            # NotificationService & PaymentGateway adapters (Email, WhatsApp, Razorpay)
│       │   ├── model/                   # Domain POJO entities (City, Cinema, Show, Seat, User, Booking)
│       │   └── dto/                     # Request/Response DTOs
│       └── resources/
│           └── application.properties   # Server port (8080), Redis, Swagger & Logging config
├── frontend/                            # Next.js 16 + Redux Toolkit Theater & Concurrency UI (Port 5173)
│   ├── app/                             # Next.js App Router
│   │   ├── layout.tsx                   # Dark & Light mode root layout with StoreProvider
│   │   ├── page.tsx                     # Movie Ticket Booking Homepage (hero spotlight, movie cards)
│   │   └── book/[showId]/page.tsx       # Dedicated cinema seat booking & concurrency test lab
│   ├── components/                      # Adaptive Light & Dark cinema UI components
│   │   ├── Navbar.tsx                   # Top navigation with city pill, search, theme switch
│   │   ├── CityModal.tsx                # Movie Ticket Booking city selector modal with live GPS & search
│   │   ├── AuthModal.tsx                # JWT Sign In & Sign Up modal
│   │   ├── ThemeToggle.tsx              # Sun / Moon theme toggle (Obsidian Dark & Clean Light)
│   │   ├── Header.tsx                   # Topbar with movie metadata and dynamic show switcher
│   │   ├── TheaterScreen.tsx            # Minimal curved IMAX screen graphic with ambient light beam
│   │   ├── SeatLegend.tsx               # Seat status visual guide
│   │   ├── SeatGrid.tsx                 # Interactive seat grid (Recliner, Prime, Classic)
│   │   ├── CountdownBanner.tsx          # Real-time TTL lock countdown ticker
│   │   ├── ConcurrencySimulator.tsx     # In-browser concurrent-user race simulator
│   │   └── CheckoutBar.tsx              # Bottom drawer with lock action & checkout
│   ├── store/                           # Redux Toolkit centralized state
│   │   ├── index.ts                     # Store configuration and typed hooks
│   │   ├── seatSlice.ts                 # Seat selection, lock TTL, and optimistic updates
│   │   └── types.ts                     # Frontend domain types
│   └── lib/                             # Utility & service clients
│       ├── api.ts                       # Fetch client (defaults to Java Backend on :8080)
│       └── location.ts                  # Hybrid browser GPS & IP geolocation service
├── backend-node/                        # Secondary Fastify v5 + TypeScript Backend (Port 3000)
│   ├── src/                             # Fastify app, bootstrap, modules & integrations
│   ├── seeds/                           # Standalone MongoDB & Elasticsearch seed data files
│   ├── scripts/                         # Seed runner, health-check & k6 load-testing scripts
│   ├── test/                            # Node test runner integration & smoke tests
│   ├── Dockerfile                       # Node.js 22 Fastify Docker image
│   ├── package.json                     # Node backend scripts & dependencies
│   └── tsconfig.json                    # TypeScript configuration
├── docker/                              # Shared Compose & infrastructure configurations
│   ├── docker-compose.yml               # MongoDB, Redis, Elasticsearch, Prometheus, Grafana
│   ├── grafana/provisioning/            # Auto-provisioned Prometheus data source
│   ├── prometheus/                      # Prometheus scrape configurations (5s interval)
│   ├── mongodb/                         # MongoDB init scripts
│   └── redis/                           # Redis 7 server configs
├── .env.example                         # Safe template environment variables
├── .env                                 # Local development environment (gitignored)
├── .dockerignore                        # Docker build ignore rules
└── .gitignore
```

---

## Quickstart Guide

### 1. Prerequisites
* Java 21 LTS+ & Apache Maven 3.9+ (Primary Backend)
* Node.js 22.6.0+ & pnpm (Frontend & Secondary Node Backend)
* Docker Desktop (Optional for local Redis/MongoDB/Prometheus)

### 2. Run Primary Java Backend (Port 8080)
```powershell
# Compile & run Spring Boot server directly from root
mvn spring-boot:run

# Or build executable JAR
mvn clean package -DskipTests
java -jar target/movie-ticket-booking-backend-1.0.0.jar
```

The primary API server will listen at `http://localhost:8080`.

### 3. Start Infrastructure Services (Optional)
```powershell
docker compose -f docker/docker-compose.yml up -d
```

### 4. Run Secondary Fastify Node Backend (Port 3000)
```powershell
cd backend-node
pnpm install
pnpm dev
```

---

## API Documentation & Observability

Interactive documentation, metrics, and real-time observability dashboards:

| Service / Interface | URL | Description / Credentials |
|---|---|---|
| **Java Swagger UI (Primary)** | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) | Interactive API exploration and testing |
| **Java Health Check** | [http://localhost:8080/api/v1/health](http://localhost:8080/api/v1/health) | System status, JVM heap & Redis status |
| **Prometheus Metrics** | [http://localhost:8080/metrics](http://localhost:8080/metrics) | JVM runtime & HTTP Prometheus metrics |
| **Node Swagger UI (Secondary)** | [http://localhost:3000/docs](http://localhost:3000/docs) | Secondary Fastify OpenAPI documentation |
| **Prometheus UI** | [http://localhost:9090](http://localhost:9090) | Time-series query interface & target health |
| **Grafana Dashboard** | [http://localhost:3001](http://localhost:3001) | Real-time monitoring dashboards (`admin` / `admin`) |

### Key Endpoints (Java 21 Primary Backend - Port 8080)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/health` | Server health, JVM memory, total request count & Redis status |
| `GET` | `/metrics` | Prometheus text metrics (`bms_http_requests_total`, JVM memory & threads) |
| `GET` | `/swagger-ui.html` | Swagger interactive documentation UI |
| `GET` | `/api/v1/cities` | List all 25 Indian cities |
| `GET` | `/api/v1/cities/{cityId}/cinemas` | List all cinema multiplexes within a city |
| `GET` | `/api/v1/shows` | List shows (supports `?trending=true`) |
| `GET` | `/api/v1/shows/trending` | List trending hot-tier shows |
| `GET` | `/api/v1/shows/{showId}` | Get show details, pricing, and availability |
| `GET` | `/api/v1/shows/{showId}/seats` | 180-seat dynamic layout with live Redis lock states |
| `POST` | `/api/v1/shows/{showId}/lock` | Atomic distributed seat reservation (10-min TTL + multi-seat rollback) |
| `POST` | `/api/v1/shows/{showId}/unlock` | Release active seat locks held by user |
| `POST` | `/api/v1/bookings` / `/confirm` | Confirm ticket booking, unlock seats & dispatch notifications |
| `POST` | `/api/v1/auth/login` | Authenticate user and return 24-hour JWT access token |
| `POST` | `/api/v1/auth/register` | Register new customer account |
| `GET` | `/api/v1/auth/me` | Verify Bearer JWT and return user profile |

---

## Secondary Node.js Backend Scripts (`backend-node/`)

| Script | Command | Purpose |
|---|---|---|
| **dev** | `pnpm dev` | Run Fastify development server with watch mode (Port 3000) |
| **start** | `pnpm start` | Run Fastify production entry point |
| **build** | `pnpm build` | Bundle application into `dist/server.js` using esbuild |
| **typecheck** | `pnpm typecheck` | Run TypeScript type checking without emit |
| **lint** | `pnpm lint` | Run fast code linting via Oxlint |
| **test** | `pnpm test` | Run native Node.js test runner |
| **seed** | `pnpm seed` | Populate MongoDB with initial seed data |

---

## Load Testing

Load testing scripts are written using [k6](https://k6.io/) and located in `scripts/load-testing/`:

```powershell
# Run API read throughput test (300 VUs, 15 seconds)
k6 run scripts/load-testing/1.api-test.js

# Run 200 VUs seat locking race condition benchmark
k6 run scripts/load-testing/2.seat-lock-race.js
```

### Java 21 Primary Backend vs Fastify Node Benchmarks (300 VUs, 15s, 20ms Sleep)

| Engine | Total Requests | Throughput (RPS) | Avg Latency | p50 (Median) | p95 Latency | Data Transfer | Success Rate |
|---|---|---|---|---|---|---|---|
| **Java 21 + Virtual Threads** (Tuned Tomcat) | **192,705** | **12,827 req/s** | **1.55 ms** | **0.92 ms** | **5.66 ms** | **701 MB** (`47 MB/s`) | **100.00%** (`0` fails) |
| **Fastify v5 (Node.js Single Core)** | 70,698 | 4,695 req/s | 43.25 ms | 38.76 ms | 76.18 ms | 88 MB | **99.98%** (`18` drops) |

### Distributed Seat Locking Benchmark (`2.seat-lock-race.js`)

Simulated a real-world flash sale where **200 concurrent users attack the exact same seat (`B6`) simultaneously**:

```powershell
k6 run scripts/load-testing/2.seat-lock-race.js
```

| Concurrency Scenario | Total Requests | Race Duration | Winner (200 OK) | Blocked (409 Conflict) | Errors | Double Bookings |
|---|---|---|---|---|---|---|
| **200 VUs on Same Seat (`B6`)** | 200 requests | **0.6s** | **Exactly 1** (`User_53`) | **199 requests** | **0** | **0 (Zero)** |

> **Resilience & Concurrency Highlights**:
> * **Java 21 Virtual Threads**: Enabling `spring.threads.virtual.enabled=true` allowed Spring Boot Tomcat to sustain **12,827 req/s** at **1.55 ms** average latency with `0.00%` failed requests.
> * **3-State Redis Circuit Breaker (`CLOSED` / `OPEN` / `HALF_OPEN`)**: `SeatLockServiceImpl` detects Redis outages, trips to `OPEN` for a 10s cooldown to fail fast (`< 2ms` in-memory `ConcurrentHashMap` fallback), and auto-probes `HALF_OPEN` to heal when Redis recovers.
> * **Tomcat & OS Queue Tuning**: Configured `server.tomcat.accept-count=2048` and `server.tomcat.max-connections=10000` (with 200 VUs matching Windows Winsock `SOMAXCONN=200` cold burst ceiling).
> * **Atomic Locking + Rollback**: Multi-seat reservations roll back previously acquired locks automatically if any seat in the batch hits contention (`409 Conflict`).

---

### Fastify Node.js Historical Cluster Scaling (Single Core vs PM2 4-Core)

| Architecture | Total Requests | Throughput (RPS) | Avg Latency | p50 (Median) | p95 Latency | Success Rate |
|---|---|---|---|---|---|---|
| **Single Core (Node.js, 20ms sleep)** | 70,698 | 4,695 req/s | 43.25 ms | 38.76 ms | 76.18 ms | **99.98%** |
| **Single Core (Zero-Pause Stress)** | 120,121 | 7,995 req/s | 37.38 ms | 34.35 ms | 60.33 ms | **99.94%** |
| **PM2 4-Core Cluster** | 134,749 | 8,955 req/s | 10.87 ms | 7.57 ms | 29.63 ms | **99.97%** |

---

### JVM & Observability Verification

* **JVM Footprint Under Load**: After processing **192,705+ requests**, `/api/v1/health` reported only **92 MB** used heap memory (`160 MB` total allocated) across **40 active threads**.
* **Global Request Filter**: `RequestMetricsFilter` intercepts every API request at the entry gate and updates `bms_http_requests_total` exposed at `/metrics`.

---

## Frontend Architecture & Concurrency Demo UI

A dedicated interactive cinema booking UI built with **Next.js 16 (App Router)**, **TailwindCSS**, and **Redux Toolkit (RTK)** to visually demonstrate distributed seat locking in action.

### Key Capabilities

* **Seat Layout & Categories**: 100-seat cinema hall divided into VIP (₹350), Executive (₹250), and Normal (₹150) tiers.
* **Distributed Lock Acquisition**: Selecting seats and clicking **"Reserve Seats"** invokes `POST /api/v1/shows/:showId/lock` acquiring an atomic Redis key (`SET seat_lock:<showId>:<seatNumber> <userId> EX 480 NX`).
* **Active 8-Minute TTL Countdown**: A real-time timer decrements every second. Once the timer reaches zero or Redis TTL expires, the lock is released automatically.
* **In-Browser Concurrency Simulator**: Fire 30 simultaneous parallel HTTP requests against any seat directly from the UI. Visual results show the single 200 OK winner and 29 blocked requests (409 Conflict) with round-trip response times.
* **Background Polling**: State synchronizes every 4 seconds to reflect seat locks acquired by external users in real time.

### Running the Frontend

```powershell
cd frontend
pnpm dev
```

Visit [http://localhost:5173](http://localhost:5173) in your browser.

---

## License

ISC License. Built for System Design & High-Throughput Engineering demonstrations.
