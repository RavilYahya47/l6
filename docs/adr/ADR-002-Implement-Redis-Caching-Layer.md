# ADR-002: Implement Redis Caching Layer

**Status**: Accepted
**Date**: 2024-11-17
**Authors**: Architecture Team
**Depends On**: ADR-001 (PostgreSQL Decision)

## Context

Product catalog data is read-heavy with specific performance requirements:

**Observed Access Patterns**:
- 90% reads, 10% writes
- Product details are frequently accessed (hot products)
- Category lists rarely change
- Response time requirements: < 50ms for p95

**Non-Functional Requirements**:
- **Performance**: Reduce database load and improve response times
- **Scalability**: Handle 10,000+ requests per second
- **Cost**: Optimize database costs by reducing queries
- **Availability**: Maintain service during database issues

**Current Issues**:
- Database queries average 80-120ms
- High database CPU usage during peak traffic
- Repeated queries for same product data

## Decision

Implement a Redis caching layer with the following strategy:
- **Cache-Aside Pattern**: Application manages cache population
- **TTL Configuration**:
  - Products: 5 minutes
  - Categories: 30 minutes
- **Eviction Policy**: Evict cache on updates/deletes
- **Serialization**: JSON serialization for flexibility

## Consequences

### Positive
- **Performance Improvement**: 10-20ms cache hits vs 80-120ms database queries
- **Database Load Reduction**: 70-80% fewer database queries
- **Cost Savings**: Reduced database CPU and I/O costs
- **Scalability**: Redis handles 100K+ ops/sec
- **High Availability**: Cache failures don't break the application
- **Flexibility**: Easy to adjust TTL and eviction policies

### Negative
- **Data Staleness**: Cache may serve outdated data for up to 5 minutes
- **Complexity**: Added operational overhead (monitoring, troubleshooting)
- **Cache Invalidation**: Challenging to coordinate across multiple instances
- **Memory Cost**: Redis requires dedicated infrastructure
- **Cache Warming**: Cold starts have slower performance

### Neutral
- **Consistency**: Eventual consistency between cache and database
- **Development Overhead**: Requires careful consideration for every cached operation

## Alternatives Considered

### Alternative 1: No Caching
**Pros**:
- Simpler architecture
- Always fresh data
- Fewer moving parts

**Cons**:
- High database load
- Slower response times
- Higher infrastructure costs
- Limited scalability

**Why Rejected**: Performance and cost requirements cannot be met without caching.

### Alternative 2: Application-Level Caching (Caffeine/Guava)
**Pros**:
- No external dependencies
- Lower latency (in-process)
- Lower operational cost

**Cons**:
- Memory limited by JVM heap
- Cache not shared across instances
- Inconsistency in distributed deployments
- Higher application memory usage

**Why Rejected**: Multi-instance deployment requires shared cache.

### Alternative 3: Memcached
**Pros**:
- Simple, mature, fast
- Lower memory overhead than Redis
- Multi-threaded

**Cons**:
- No persistence
- Limited data structures (key-value only)
- No built-in data expiration per key
- Less feature-rich than Redis

**Why Rejected**: Redis offers richer features and better Spring integration.

### Alternative 4: Database Query Result Caching
**Pros**:
- Handled by database
- No application changes
- Transparent to developers

**Cons**:
- Limited control over invalidation
- Still requires database connection
- Less flexible than application-level caching

**Why Rejected**: Insufficient performance improvement and flexibility.

## Trade-Off Analysis

| Quality Attribute | Redis Cache | No Cache | In-Memory Cache | Memcached |
|-------------------|-------------|----------|-----------------|-----------|
| Read Performance  | Excellent   | Poor     | Excellent       | Excellent |
| Consistency       | Good        | Excellent| Poor            | Good      |
| Scalability       | Excellent   | Poor     | Poor            | Excellent |
| Operational Cost  | Medium      | Low      | Low             | Low       |
| Infrastructure Cost| Medium     | High     | Low             | Low       |
| Complexity        | Medium      | Low      | Low             | Medium    |
| Feature Richness  | Excellent   | N/A      | Good            | Poor      |

## Risks and Mitigation

| Risk | Likelihood | Impact | Mitigation Strategy |
|------|------------|--------|---------------------|
| Stale data served to users | High | Medium | Set appropriate TTLs; implement cache eviction on updates |
| Cache stampede on popular items | Medium | High | Implement cache warming; use lock-based cache population |
| Redis outage causing cascading failures | Low | High | Graceful degradation; fallback to database on cache errors |
| Memory exhaustion | Medium | Medium | Monitor memory usage; configure maxmemory-policy; set appropriate eviction |
| Cache invalidation bugs | High | Medium | Comprehensive testing; logging and monitoring of cache operations |

## Implementation Notes

### Configuration
```yaml
spring:
  cache:
    type: redis
    redis:
      time-to-live: 600000  # 10 minutes default
  data:
    redis:
      host: localhost
      port: 6379
```

### Cache Strategy
- **Cache Keys**: `products:{id}`, `categories:{id}`
- **Eviction**: On update/delete operations
- **TTL**: Products (5 min), Categories (30 min)
- **Serialization**: JSON for compatibility

### Monitoring
- Cache hit/miss ratio (target: > 70%)
- Cache memory usage (alert at 80%)
- Eviction rate
- Connection pool metrics

### Best Practices
1. Always handle cache failures gracefully
2. Log cache operations for debugging
3. Implement circuit breaker for Redis connections
4. Use Spring Cache abstraction for consistency
5. Set up Redis sentinel or cluster for HA in production

## Performance Targets

| Metric | Without Cache | With Cache | Target |
|--------|---------------|------------|--------|
| p50 Read Latency | 80ms | 10ms | < 20ms |
| p95 Read Latency | 120ms | 15ms | < 50ms |
| p99 Read Latency | 200ms | 25ms | < 100ms |
| Cache Hit Ratio | N/A | 75% | > 70% |
| Database Load | 100% | 25% | < 30% |

## Cost Analysis

**Infrastructure Cost**:
- Redis instance: $30/month (small instance)
- Database cost reduction: -$20/month (less CPU/IO)
- **Net Impact**: +$10/month

**Performance Benefit**:
- 5x faster response times
- 4x reduction in database load
- Better user experience
- **ROI**: Positive at current scale

## References
- [Caching Strategies and How to Choose the Right One](https://codeahoy.com/2017/08/11/caching-strategies-and-how-to-choose-the-right-one/)
- [Redis Best Practices](https://redis.io/docs/manual/patterns/)
- [Spring Cache Abstraction](https://docs.spring.io/spring-framework/reference/integration/cache.html)
