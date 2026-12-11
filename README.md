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

## Architectural Decisions: Java 21 Virtual Threads vs Fastify (Node.js)

### 1. Real-World Problem: Flash Traffic & Ticket Drops
During marquee movie releases or ticket drops, booking platforms receive sudden bursts of concurrent users attempting to reserve the same seats simultaneously. Traditional blocking database locks and uncached queries collapse under connection exhaustion and double-booking race conditions.

This architecture addresses that challenge through:
* **In-Memory Catalog & Redis Cache-Aside Tiering**: Serves read traffic (73 cities, 42 cinemas, 100 shows, with Top 25 Hot Shows prioritized) without disk bottlenecks, maintaining sub-2ms read latency in the primary Java engine.
* **Java 21 Virtual Threads (`spring.threads.virtual.enabled=true`)**: Allows standard, clean Spring Boot synchronous code to scale effortlessly across all CPU cores without OS platform-thread starvation.
* **Atomic Redis Distributed Locking (`SET NX EX 600`)**: Prevents double bookings on the exact same seat with multi-seat partial-contention rollback and a 3-state Circuit Breaker (`CLOSED` / `OPEN` / `HALF_OPEN`) backed by in-memory `ConcurrentHashMap` fallback.

---

### 2. Runtime Architecture Comparison

| Architectural Factor | Java 21 + Virtual Threads (Primary) | Fastify v5 + Node.js (Secondary) | Express.js |
|---|---|---|---|
| **Concurrency Model** | **Multi-Core JVM + Lightweight Virtual Threads** | Single-Threaded Event Loop (PM2 required for multi-core) | Single-Threaded Event Loop |
| **Measured Throughput (300 VUs, 15s)** | **12,827 req/s (`192,705` reqs)** | **4,695 req/s** single-core (`8,955 req/s` PM2 4-core) | ~4,000 req/s baseline |
| **Average Read Latency** | **1.55 ms** (`p95: 5.66 ms`) | 43.25 ms single-core (`10.87 ms` PM2 4-core) | ~55+ ms |
| **Memory Footprint Under Load** | **92 MB** used heap (`160 MB` committed) | ~40-60 MiB per worker process | ~50 MiB |
| **Failure Resilience** | 3-State Redis Circuit Breaker + `memoryLocks` fallback | Cache-Aside MongoDB fallback | Manual |
| **Best Architectural Fit** | Unified low-latency REST + strict booking correctness | Fast single-core I/O prototyping | Simple MVPs |

#### Key Takeaways:
* **Why Java 21 + Virtual Threads Replaced Traditional Thread Pools**: Classic Spring Boot created ~200 heavy OS platform threads (~1 MB stack each) that stalled on Redis/network I/O. Java 21 Virtual Threads unmount during I/O wait, while the JVM natively schedules work across all available CPU cores without needing external process managers like PM2.
* **Fastify Secondary Reference Engine (`backend-node/`)**: Retained as an isolated Node.js 22 + Fastify v5 + MongoDB + Elasticsearch + Redis Hot-Tier comparison engine to benchmark single-core Event Loop behavior and PM2 4-core cluster scaling side-by-side against Java 21.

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
| `GET` | `/api/v1/cities` | List all 73 Pan-India cities |
| `GET` | `/api/v1/cities/{cityId}/cinemas` | List cinema multiplexes within a city (42 multiplexes seeded) |
| `GET` | `/api/v1/shows` | List all 100 distinct shows (supports `?trending=true` for Top 25 Hot Tier) |
| `GET` | `/api/v1/shows/trending` | List Top 25 hot-tier trending shows |
| `GET` | `/api/v1/shows/{showId}` | Get show details, pricing, and availability |
| `GET` | `/api/v1/shows/{showId}/seats` | 100-seat (10 rows x 10 seats) dynamic layout with live Redis lock states |
| `POST` | `/api/v1/shows/{showId}/lock` | Atomic distributed seat reservation (10-min TTL + multi-seat rollback) |
| `POST` | `/api/v1/shows/{showId}/unlock` | Release active seat locks held by user |
| `POST` | `/api/v1/bookings` / `/confirm` | Verify lock ownership, confirm ticket booking with dynamic tier pricing, unlock seats & notify |
| `POST` | `/api/v1/auth/login` | Authenticate user (salted SHA-256) and return 24-hour JWT access token |
| `POST` | `/api/v1/auth/register` | Register new customer account with salted SHA-256 password hash |
| `GET` | `/api/v1/auth/me` | Verify Bearer JWT and return user profile (`@JsonIgnore` strips passwordHash) |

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

* **Seat Layout & Dynamic Tier Pricing**: 100-seat cinema hall (Rows `A` to `J` x `10` seats) dynamically priced per show across Normal (`1.0x`), Executive (`1.25x`), and VIP Recliner (`1.6x`) tiers on both frontend and backend.
* **Distributed Lock Acquisition & Ownership Guard**: Selecting seats and clicking **"Reserve Seats (10m Lock)"** invokes `POST /api/v1/shows/{showId}/lock` acquiring atomic Redis keys (`lock:show:<showId>:seat:<seatId>` with `600s` TTL). Confirming a booking verifies active lock ownership inside a per-show synchronized block before marking seats `BOOKED`.
* **Active 10-Minute TTL Countdown**: A real-time countdown banner (`600s`) decrements every second, survives page reloads via `localStorage`, and auto-releases expired holds.
* **In-Browser Concurrency Simulator**: Fire 30 simultaneous HTTP requests against any seat directly from the UI to observe 1 winner (`200 OK`) and 29 conflicts (`409 Conflict`) in real time.
* **Live Catalog Search & Geolocation**: Instant search across all 100 movies (with `?q=` cross-route support) plus hybrid browser GPS and IP city detection across 73 Indian cities.
* **Background Polling**: Seat map polls every 4 seconds to reflect live locks acquired by other users.

### Running the Frontend

```powershell
cd frontend
npm run dev
```

Visit [http://localhost:3000](http://localhost:3000) in your browser.

---

## Live Cloud Deployment

| Layer | Host | URL |
|---|---|---|
| **Frontend UI** | Vercel | `https://book-my-show-kappa-sand.vercel.app` |
| **Java 21 API** | Render (Docker) | `https://movie-ticket-booking-api-cxxm.onrender.com` |
| **API Health** | Render | `https://movie-ticket-booking-api-cxxm.onrender.com/api/v1/health` |

---

## Production Security, Demo Payments & Operational Notes

* **Mandatory `JWT_SECRET` in Production**: Always configure a fresh 32+ character `JWT_SECRET` environment variable on Render. Never reuse historical repo secrets. If `JWT_SECRET` is omitted locally, an ephemeral random 256-bit key is generated at startup (meaning active tokens invalidate on restart).
* **Authentication Required for Seat Locking & Booking**: Guest lock/booking is disabled. Users must sign in via JWT (`/api/v1/auth/login` or `/register`), and `userId` is strictly extracted from the Bearer token while `lockedBy` is omitted from `/seats`.
* **Demo Payments Mode**: When `RAZORPAY_KEY_SECRET` or `STRIPE_WEBHOOK_SECRET` is not set, gateways run in **demo payments** mode (issuing and verifying server-signed order signatures and binding the confirmed seat total to the created order amount, without charging real money). Set `RAZORPAY_KEY_SECRET` / `STRIPE_WEBHOOK_SECRET` for live HMAC verification.
* **Multi-Instance Redis Safety (`ALLOW_MEMORY_LOCK_FALLBACK`)**: Defaults to `true` for single-instance/free-tier graceful degradation. **Set `ALLOW_MEMORY_LOCK_FALLBACK=false` when running multiple backend replicas** so Redis outages fail closed (`503`) rather than risking split-brain double bookings across instances.
* **MongoDB Graceful Degradation**: Primary repositories persist bookings to MongoDB (`MONGODB_URI`) when connected and intentionally fail over to `InMemorySeedStore` if MongoDB is unreachable (note: bookings saved only in memory fallback will not survive a container restart).
* **Rate Limiting & Reverse Proxy Headers (`TRUST_PROXY_HEADERS`)**: Per-IP rate limiting defaults to `request.getRemoteAddr()`. Enable `TRUST_PROXY_HEADERS=true` only behind Render or a trusted reverse proxy so rightmost `X-Forwarded-For` hops are honored without allowing client header spoofing.

---

## License

ISC License. Built for System Design & High-Throughput Engineering demonstrations.
