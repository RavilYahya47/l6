# Product Catalog Service - Architecture Overview

## Purpose

This document provides a comprehensive overview of the Product Catalog Service architecture, highlighting key architectural decisions, trade-offs, and quality attribute considerations.

## System Goals

### Functional Requirements (FRs)
1. **Product Management**: CRUD operations for products
2. **Category Management**: Organize products into categories
3. **Search & Browse**: Find products by keywords, category, status
4. **Pagination**: Support browsing large product catalogs
5. **Inventory Tracking**: Track stock quantities and product availability

### Non-Functional Requirements (NFRs)

| Quality Attribute | Requirement | Current Achievement | Target |
|-------------------|-------------|---------------------|--------|
| **Performance** | p95 latency < 100ms | 80-120ms (DB), 10-20ms (cache) | < 100ms |
| **Availability** | 99.9% uptime | Dependent on infrastructure | 99.9% |
| **Scalability** | Support 1000 req/sec | Tested to 500 req/sec | 1000 req/sec |
| **Consistency** | ACID compliance | Strong consistency (PostgreSQL) | ✓ |
| **Operability** | Simple deployment | Single artifact deployment | ✓ |
| **Cost** | Minimize early-stage costs | ~$150/month infrastructure | < $200/month |

## Architectural Style: Modular Monolith

**Chosen Style**: Modular Monolith (see ADR-003)

**Rationale**:
- Small team (3-5 engineers)
- Single bounded context
- Tight time-to-market constraints
- Limited DevOps resources
- Proven technology stack

**Trade-offs**:
- ✅ **Faster development** vs ❌ **Limited independent scaling**
- ✅ **Simpler operations** vs ❌ **Technology lock-in**
- ✅ **ACID transactions** vs ❌ **Single point of failure**
- ✅ **Lower cost** vs ❌ **Coupling risk**

## Key Architectural Decisions

### 1. Data Store: PostgreSQL (ADR-001)

**Decision**: Use PostgreSQL 15+ as primary data store

**Trade-offs**:
| Aspect | Choice | Alternative | Reason |
|--------|--------|-------------|--------|
| Consistency | Strong (ACID) | Eventual (NoSQL) | Inventory accuracy critical |
| Query Flexibility | SQL | Key-Value | Complex filtering/sorting needed |
| Team Expertise | High | Low | Faster development |
| Horizontal Scaling | Moderate | Excellent | Sufficient for current scale |

**Performance Implications**:
- Read: 80-120ms without cache
- Write: 150-200ms
- Complex queries: 200-400ms

### 2. Caching: Redis (ADR-002)

**Decision**: Implement Redis caching with cache-aside pattern

**Trade-offs**:
| Aspect | With Cache | Without Cache | Impact |
|--------|------------|---------------|--------|
| Read Performance | 10-20ms | 80-120ms | 4-6x faster |
| Database Load | 25% | 100% | 75% reduction |
| Data Freshness | 5-min stale | Always fresh | Acceptable trade-off |
| Operational Cost | +$30/month | $0 | Offset by DB savings |
| Complexity | Medium | Low | Manageable |

**Cache Strategy**:
- **TTL**: Products (5 min), Categories (30 min)
- **Eviction**: On updates/deletes
- **Fallback**: Graceful degradation to database

### 3. Pagination: Offset-Based (ADR-004)

**Decision**: Use offset-based pagination with Spring Data

**Trade-offs**:
| Aspect | Offset-Based | Cursor-Based | Reason |
|--------|--------------|--------------|--------|
| UX | Page numbers | Infinite scroll | User preference |
| Performance (page 1) | Excellent | Excellent | Equal |
| Performance (page 100) | Poor | Excellent | Rare use case |
| Implementation | Simple | Complex | Development speed |
| Cacheability | High | Medium | Better cache hit rate |

**Mitigation**: Limit max page to 100, encourage filtering

## System Architecture

### Layered Architecture

```
┌─────────────────────────────────────────┐
│         Controllers (Thin Layer)        │  ← HTTP/JSON
├─────────────────────────────────────────┤
│      Services (Business Logic)          │  ← Orchestration
├─────────────────────────────────────────┤
│    Repositories (Data Access)           │  ← Persistence
├─────────────────────────────────────────┤
│   Entities & Models (Data)              │  ← Domain
└─────────────────────────────────────────┘
```

### Request Flow

1. **Controller**: Validates input, delegates to service
2. **Service**: Implements business logic, checks cache
3. **Cache**: Returns data if present (cache hit)
4. **Repository**: Queries database if cache miss
5. **Database**: Returns data
6. **Service**: Populates cache, returns response
7. **Controller**: Maps to DTO, returns HTTP response

### Data Flow with Caching

```
Client → Controller → Service → Cache?
                         ├─ Hit → Return
                         └─ Miss → Repository → PostgreSQL
                                        ↓
                                   Update Cache
                                        ↓
                                     Return
```

## Quality Attribute Scenarios

### Performance

**Scenario**: Customer searches for "laptop" with 10,000 matching products
- **Source**: Web client
- **Stimulus**: Search query with keyword "laptop"
- **Artifact**: Product Service
- **Environment**: Normal operation, cold cache
- **Response**: Return first page (20 products) with pagination metadata
- **Measure**: p95 latency < 100ms

**Current**: 85ms (with cache), 150ms (cold)
**Mitigation**: Pre-warm cache for popular searches, add database indexes

### Scalability

**Scenario**: Black Friday traffic spike to 5000 req/sec
- **Source**: 5000 concurrent users
- **Stimulus**: Increased load
- **Artifact**: Entire system
- **Environment**: Peak traffic
- **Response**: System continues to serve requests
- **Measure**: < 5% error rate, p95 latency < 500ms

**Current**: Untested at this scale
**Mitigation**: Horizontal scaling (replicas), connection pool tuning, Redis cluster

### Availability

**Scenario**: PostgreSQL database fails
- **Source**: Database infrastructure
- **Stimulus**: Database outage
- **Artifact**: Product Service
- **Environment**: Normal operation
- **Response**: Serve cached data, return 503 for writes
- **Measure**: Degrade gracefully, no crashes

**Current**: Not implemented
**Mitigation**: Redis fallback for reads, circuit breaker pattern, database replicas

## Trade-Off Analysis Matrix

| Decision | Optimized For | Compromised On | Rationale |
|----------|---------------|----------------|-----------|
| Monolithic Architecture | Dev Speed, Cost | Scalability, Fault Isolation | Early-stage product |
| PostgreSQL | Consistency, Query Power | Horizontal Scaling | Data model is relational |
| Redis Caching | Performance, Cost | Data Freshness | Read-heavy workload |
| Offset Pagination | UX, Simplicity | Performance at Scale | Users stay on early pages |
| Sync REST API | Simplicity | Throughput | No async requirements |

## Risk Register

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|-----------|
| Database becomes bottleneck | Medium | High | Read replicas, caching, query optimization |
| Cache failures cause latency spikes | Low | Medium | Circuit breaker, graceful degradation |
| Monolith becomes unmaintainable | Medium | High | Enforce modular boundaries, ArchUnit tests |
| Deep pagination performance issues | Low | Low | Limit max page, encourage filtering |
| Data staleness from caching | High | Low | Appropriate TTLs, cache invalidation |

## Future Evolution

### Short-Term (3-6 months)
- Add Elasticsearch for advanced search
- Implement read replicas for PostgreSQL
- Add circuit breakers for resilience
- Performance testing and optimization

### Medium-Term (6-12 months)
- Extract authentication service if user base grows
- Implement async processing for analytics
- Add GraphQL for flexible queries
- Kubernetes deployment for better scaling

### Long-Term (12+ months)
- Evaluate microservices extraction
- Implement event-driven architecture for orders
- Add CDC (Change Data Capture) for analytics
- Multi-region deployment

## Monitoring & Observability

### Key Metrics
- **Request Rate**: req/sec by endpoint
- **Latency**: p50, p95, p99 by endpoint
- **Error Rate**: 4xx, 5xx errors
- **Cache Hit Ratio**: Target > 70%
- **Database Connection Pool**: Active, idle connections
- **JVM Metrics**: Heap, GC, threads

### Tools
- **Metrics**: Prometheus + Grafana
- **Logs**: Logback to stdout/file
- **Health Checks**: Spring Actuator
- **Tracing**: (Future: Zipkin/Jaeger)

## References
- ADR-001: PostgreSQL Selection
- ADR-002: Redis Caching
- ADR-003: Monolithic Architecture
- ADR-004: Pagination Strategy
- C4 Diagrams: docs/architecture/
