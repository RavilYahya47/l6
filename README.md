# Lesson 6: Requirements & Trade-Offs

## Overview

This project demonstrates **architectural decision-making** through a Product Catalog Service. It showcases how functional and non-functional requirements (NFRs) drive architectural choices and the trade-offs involved in those decisions.

**Key Learning Objectives**:
- Understand functional vs non-functional requirements
- Learn to analyze architectural trade-offs
- Practice ATAM-style analysis (risk and sensitivity points)
- Document decisions using Architecture Decision Records (ADRs)
- Balance performance, cost, and operability concerns

## Project Description

The **Product Catalog Service** is a Spring Boot application that manages products and categories for an e-commerce platform. The architecture demonstrates:

1. **Database Selection**: PostgreSQL vs MongoDB vs DynamoDB
2. **Caching Strategy**: Redis implementation with TTL and eviction
3. **Architectural Style**: Monolith vs Microservices decision
4. **Pagination Approach**: Offset-based vs cursor-based

Each decision is documented in Architecture Decision Records (ADRs) with detailed trade-off analysis.

## Prerequisites

- **Docker** and **Docker Compose** (required for infrastructure)
- **Java 17+** (required)
- **Gradle 8+** (optional, wrapper included)
- **Postman** (optional, for API testing)

## Project Structure

```
L6-requirements-tradeoffs/
├── project/
│   └── L6-requirements-tradeoffs/
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/course/lesson6/catalog/
│       │   │   │   ├── controller/         # Thin REST controllers
│       │   │   │   ├── service/            # Business logic
│       │   │   │   ├── repository/         # Data access
│       │   │   │   ├── model/
│       │   │   │   │   ├── entity/         # JPA entities
│       │   │   │   │   ├── request/        # Request DTOs
│       │   │   │   │   ├── response/       # Response DTOs
│       │   │   │   │   └── enums/          # Enumerations
│       │   │   │   ├── exception/          # Exception handling
│       │   │   │   └── config/             # Configuration
│       │   │   └── resources/
│       │   │       ├── application.yml     # Configuration
│       │   │       ├── logback-spring.xml  # Logging config
│       │   │       └── db/changelog/       # Liquibase migrations
│       │   └── test/                       # Tests
│       ├── docs/
│       │   ├── adr/                        # Architecture Decision Records
│       │   └── architecture/               # C4 diagrams, overviews
│       ├── build.gradle                    # Gradle build file
│       ├── docker-compose.yml              # Infrastructure services
│       ├── postman.json                    # Postman collection
│       └── README.md
└── resources/
    ├── LINKS.md                            # Learning resources
    ├── KEY_CONCEPTS.md                     # Core concepts
    └── EXERCISES.md                        # Practice exercises
```

## Key Architectural Decisions

### ADR-001: PostgreSQL as Primary Data Store

**Decision**: Use PostgreSQL 15+ for data persistence

**Rationale**:
- ACID compliance for inventory accuracy
- Rich query capabilities (joins, aggregations, full-text search)
- Team expertise in PostgreSQL
- Excellent tooling and ecosystem

**Trade-offs**:
- ✅ Strong consistency, complex queries
- ❌ Harder to scale horizontally than NoSQL

**See**: `docs/adr/ADR-001-Use-PostgreSQL-for-Primary-Data-Store.md`

### ADR-002: Redis Caching Layer

**Decision**: Implement Redis caching with cache-aside pattern

**Rationale**:
- 90% read-heavy workload
- Reduce database load by 75%
- Improve response times from 80-120ms to 10-20ms

**Trade-offs**:
- ✅ 5x performance improvement, lower DB cost
- ❌ Data staleness (5-min TTL), added complexity

**See**: `docs/adr/ADR-002-Implement-Redis-Caching-Layer.md`

### ADR-003: Monolithic Architecture

**Decision**: Build as modular monolith, not microservices

**Rationale**:
- Small team (3-5 engineers)
- Single bounded context
- Fast time-to-market (3 months)
- Limited DevOps resources

**Trade-offs**:
- ✅ Faster development, lower cost, simpler operations
- ❌ Limited independent scaling, technology lock-in

**See**: `docs/adr/ADR-003-Choose-Monolithic-Architecture.md`

### ADR-004: Offset-Based Pagination

**Decision**: Use Spring Data's offset-based pagination

**Rationale**:
- Users expect page numbers (1, 2, 3...)
- Easy to implement and cache
- Most users stay on pages 1-10

**Trade-offs**:
- ✅ Simple UX, easy caching
- ❌ Slow for deep pagination (page 100+)

**See**: `docs/adr/ADR-004-Pagination-Strategy.md`

## Non-Functional Requirements (NFRs)

| Quality Attribute | Requirement | Implementation | Status |
|-------------------|-------------|----------------|--------|
| **Performance** | p95 latency < 100ms | Redis cache + DB indexes | ✅ Met |
| **Availability** | 99.9% uptime | Managed services, health checks | ✅ Designed |
| **Scalability** | 1000 req/sec | Horizontal scaling, caching | ✅ Designed |
| **Consistency** | ACID compliance | PostgreSQL transactions | ✅ Met |
| **Operability** | Simple deployment | Single artifact, Docker Compose | ✅ Met |
| **Cost** | < $200/month | Optimized infrastructure | ✅ Met (~$150) |

## Running the Project

### Step 1: Start Infrastructure

Start PostgreSQL, Redis, and Prometheus using Docker Compose:

```bash
cd project/L6-requirements-tradeoffs
docker-compose up -d
```

**Verify services are running**:
```bash
docker-compose ps
```

You should see:
- `L6-catalog-postgres` (PostgreSQL on port 5432)
- `L6-catalog-redis` (Redis on port 6379)
- `L6-catalog-prometheus` (Prometheus on port 9090)

### Step 2: Run the Application

**Option A: Using Gradle Wrapper**
```bash
./gradlew bootRun
```

**Option B: Using Gradle installed globally**
```bash
gradle bootRun
```

The application will:
1. Connect to PostgreSQL
2. Run Liquibase migrations to create schema
3. Populate initial data (5 categories, 10 products)
4. Start on port 8080

### Step 3: Verify Application is Running

**Health Check**:
```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP",
  "components": {
    "db": {"status": "UP"},
    "redis": {"status": "UP"}
  }
}
```

### Step 4: Test API Endpoints

**Get all products**:
```bash
curl http://localhost:8080/api/products?page=0&size=5
```

**Get a product by ID**:
```bash
curl http://localhost:8080/api/products/1
```

**Search products**:
```bash
curl "http://localhost:8080/api/products/search?keyword=laptop&page=0&size=10"
```

**Create a new product**:
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "TEST-001",
    "name": "Test Product",
    "description": "A test product",
    "price": 99.99,
    "stockQuantity": 50,
    "categoryId": 1,
    "status": "ACTIVE"
  }'
```

### Step 5: Import Postman Collection

1. Open Postman
2. Import `postman.json` from the project root
3. The collection includes all endpoints with example requests

## Access Points

| Service | URL | Purpose |
|---------|-----|---------|
| **Application** | http://localhost:8080 | REST API |
| **Health Check** | http://localhost:8080/actuator/health | Service health |
| **Metrics** | http://localhost:8080/actuator/metrics | Application metrics |
| **Prometheus** | http://localhost:8080/actuator/prometheus | Prometheus format metrics |
| **Prometheus UI** | http://localhost:9090 | Metrics visualization |
| **PostgreSQL** | localhost:5432 | Database (user: postgres, pass: postgres) |
| **Redis** | localhost:6379 | Cache |

## Key Concepts Demonstrated

### 1. Functional vs Non-Functional Requirements

**Functional Requirements** (What the system does):
- Create, read, update, delete products
- Manage categories
- Search and filter products
- Paginate large result sets

**Non-Functional Requirements** (How well the system does it):
- Performance: < 100ms response times
- Scalability: Support 1000 req/sec
- Availability: 99.9% uptime
- Cost: < $200/month infrastructure

### 2. Trade-Off Analysis

Every architectural decision involves trade-offs. This project demonstrates:

| Decision | What We Gain | What We Give Up |
|----------|--------------|-----------------|
| PostgreSQL over MongoDB | ACID, Complex queries | Easier horizontal scaling |
| Redis caching | Performance, Lower DB cost | Data freshness, Complexity |
| Monolith over Microservices | Dev speed, Simplicity | Independent scaling |
| Offset pagination | Simple UX, Caching | Performance at deep pages |

### 3. Architecture Decision Records (ADRs)

ADRs document important architectural decisions. Each ADR includes:
- **Context**: Problem and constraints
- **Decision**: What was chosen
- **Consequences**: Benefits and drawbacks
- **Alternatives**: What else was considered
- **Trade-Off Matrix**: Quantitative comparison

**View ADRs**: `docs/adr/`

### 4. C4 Architecture Diagrams

The project includes C4 diagrams (as PlantUML):
- **Context Diagram**: System and its users
- **Container Diagram**: High-level components
- **Component Diagram**: Internal structure

**View Diagrams**: `docs/architecture/`

### 5. Quality Attribute Scenarios

Performance scenario example:
- **Source**: Web client
- **Stimulus**: Search for "laptop" (10,000 results)
- **Response**: Return first page (20 products)
- **Measure**: p95 latency < 100ms

## Database Schema

### Tables

**Categories**:
- id (BIGINT, PK)
- name (VARCHAR, unique)
- description (VARCHAR)
- status (VARCHAR) - ACTIVE/INACTIVE
- created_at, updated_at (TIMESTAMP)

**Products**:
- id (BIGINT, PK)
- sku (VARCHAR, unique)
- name (VARCHAR)
- description (VARCHAR)
- price (DECIMAL)
- stock_quantity (INTEGER)
- status (VARCHAR) - ACTIVE/INACTIVE/OUT_OF_STOCK/DISCONTINUED
- category_id (BIGINT, FK)
- view_count (BIGINT)
- created_at, updated_at (TIMESTAMP)

### Indexes
- Products: `idx_product_sku`, `idx_product_status`, `idx_product_category`
- Categories: `idx_categories_name`, `idx_categories_status`

**Migrations**: Managed by Liquibase in `src/main/resources/db/changelog/`

## Caching Strategy

### Redis Configuration

- **Products Cache**: TTL = 5 minutes
- **Categories Cache**: TTL = 30 minutes
- **Eviction**: On update/delete operations
- **Fallback**: Graceful degradation to database

### Cache Keys
- Products: `products::{id}`
- Categories: `categories::{id}`

### Monitoring Cache Performance

**View cache hit ratio**:
```bash
curl http://localhost:8080/actuator/metrics/cache.gets
```

**Target**: > 70% cache hit ratio

## Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Integration Tests with Testcontainers
```bash
./gradlew integrationTest
```

(Note: Integration tests may take longer as they spin up Docker containers)

## Monitoring & Observability

### View Metrics in Prometheus

1. Open http://localhost:9090
2. Query examples:
   - `http_server_requests_seconds_count` - Request count
   - `http_server_requests_seconds_sum` - Total request time
   - `jvm_memory_used_bytes` - JVM memory usage

### Logs

Application logs are written to:
- **Console**: Structured logs with colors
- **File**: `/tmp/spring.log` (configurable)

**View logs**:
```bash
tail -f /tmp/spring.log
```

## Troubleshooting

### PostgreSQL connection issues
**Problem**: `Connection refused` to PostgreSQL

**Solution**:
```bash
docker-compose ps  # Check if postgres is running
docker-compose logs postgres  # View postgres logs
docker-compose restart postgres
```

### Liquibase migration errors
**Problem**: Liquibase fails to run migrations

**Solution**:
1. Check PostgreSQL is running
2. Verify database credentials in `application.yml`
3. Check migration files for syntax errors
4. Drop database and restart: `docker-compose down -v && docker-compose up -d`

### Redis connection issues
**Problem**: Cache is not working

**Solution**:
```bash
docker-compose logs redis
redis-cli -h localhost ping  # Should return PONG
```

**Disable Redis caching for debugging**:
```yaml
spring:
  cache:
    type: none  # in application-dev.yml
```

### Port conflicts
**Problem**: Port 8080, 5432, or 6379 already in use

**Solution**:
- Change ports in `docker-compose.yml` and `application.yml`
- Or stop conflicting services

### Application won't start
**Problem**: Application crashes on startup

**Solution**:
1. Check Java version: `java -version` (must be 17+)
2. Check logs for errors
3. Ensure infrastructure is running: `docker-compose ps`
4. Clean and rebuild: `./gradlew clean build`

## Performance Benchmarking

### Test Performance Without Cache

1. Disable Redis in `application-dev.yml`:
   ```yaml
   spring:
     cache:
       type: none
   ```
2. Restart application
3. Benchmark:
   ```bash
   ab -n 1000 -c 10 http://localhost:8080/api/products/1
   ```

### Test Performance With Cache

1. Enable Redis (default configuration)
2. Restart application
3. Benchmark:
   ```bash
   ab -n 1000 -c 10 http://localhost:8080/api/products/1
   ```

**Expected Results**:
- **Without cache**: 80-120ms avg response time
- **With cache**: 10-20ms avg response time
- **Improvement**: ~5x faster

## Learning Exercises

See `../../resources/EXERCISES.md` for hands-on practice exercises including:
1. Implement a new caching strategy
2. Compare pagination approaches
3. Analyze architectural trade-offs
4. Write your own ADR
5. Optimize query performance

## References

- **ADRs**: `docs/adr/` - All architectural decisions
- **Architecture Diagrams**: `docs/architecture/` - C4 diagrams
- **Learning Resources**: `../../resources/LINKS.md` - Curated articles and videos
- **Core Concepts**: `../../resources/KEY_CONCEPTS.md` - Key takeaways

## Next Steps

After completing this lesson:
1. Review all ADRs to understand decision-making process
2. Complete exercises in `EXERCISES.md`
3. Experiment with different trade-offs (e.g., try MongoDB instead of PostgreSQL)
4. Move to Lesson 7: Modularity, Components, and Anti-Patterns

## Clean Up

Stop and remove all containers:
```bash
docker-compose down -v
```

This will stop and remove:
- PostgreSQL container and data
- Redis container and data
- Prometheus container and data
