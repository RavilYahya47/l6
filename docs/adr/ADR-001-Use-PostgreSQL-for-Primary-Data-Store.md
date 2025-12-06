# ADR-001: Use PostgreSQL for Primary Data Store

**Status**: Accepted
**Date**: 2024-11-17
**Authors**: Architecture Team

## Context

The Product Catalog Service requires a persistent data store for products, categories, and related metadata. Key requirements include:

**Functional Requirements**:
- CRUD operations for products and categories
- Complex queries with filtering, sorting, and pagination
- Full-text search capabilities
- Referential integrity between products and categories

**Non-Functional Requirements (NFRs)**:
- **Consistency**: ACID compliance for inventory management
- **Performance**: < 100ms response time for 95% of read queries
- **Scalability**: Support up to 1M products initially
- **Availability**: 99.9% uptime
- **Cost**: Optimize for operational costs in early stages
- **Operability**: Familiar technology for the team

**Constraints**:
- Team has strong PostgreSQL expertise
- Budget allows for managed database services
- Data access patterns are primarily relational

## Decision

Use PostgreSQL 15+ as the primary data store for the Product Catalog Service.

## Consequences

### Positive
- **ACID Compliance**: Strong consistency guarantees for critical operations
- **Rich Query Capabilities**: Advanced SQL features for complex queries
- **Full-Text Search**: Built-in text search without external dependencies
- **Team Expertise**: Reduced learning curve and faster development
- **Ecosystem**: Excellent tooling, monitoring, and managed service options
- **Data Integrity**: Foreign keys, constraints, and triggers for business rules
- **JSON Support**: Flexible schema evolution with JSONB columns if needed

### Negative
- **Horizontal Scaling**: More complex than NoSQL for sharding at massive scale
- **Write Performance**: Slower than some NoSQL databases for high write throughput
- **Schema Changes**: Migrations can be complex in production
- **Cost**: Higher operational cost than some NoSQL alternatives

### Neutral
- **Lock-in**: Vendor-specific features may create migration challenges
- **Resource Usage**: Requires tuning for optimal performance

## Alternatives Considered

### Alternative 1: MongoDB
**Pros**:
- Flexible schema for rapid iteration
- Horizontal scaling through built-in sharding
- Lower operational cost for small datasets
- Fast writes

**Cons**:
- No ACID transactions across documents (in older versions)
- Team lacks MongoDB expertise
- Relational queries are more cumbersome
- Index management complexity

**Why Rejected**: The relational nature of product-category data and team expertise favor PostgreSQL. ACID compliance is critical for inventory accuracy.

### Alternative 2: MySQL
**Pros**:
- Good performance for read-heavy workloads
- Wide adoption and tooling
- Lower resource usage than PostgreSQL

**Cons**:
- Less advanced features (JSON, full-text search, window functions)
- More limited data type support
- PostgreSQL offers better standards compliance

**Why Rejected**: PostgreSQL provides superior features for our use case without significant downsides.

### Alternative 3: Amazon DynamoDB
**Pros**:
- Serverless, fully managed
- Excellent horizontal scalability
- Pay-per-request pricing model

**Cons**:
- No joins or complex queries
- Learning curve for NoSQL design patterns
- Vendor lock-in to AWS
- Higher cost at moderate scale

**Why Rejected**: Relational access patterns don't align well with DynamoDB's key-value model.

## Trade-Off Analysis

| Quality Attribute | PostgreSQL | MongoDB | MySQL | DynamoDB |
|-------------------|------------|---------|-------|----------|
| Consistency       | Excellent  | Good    | Excellent | Eventual |
| Query Flexibility | Excellent  | Good    | Excellent | Limited |
| Scalability       | Good       | Excellent | Good   | Excellent |
| Cost (small scale)| Medium     | Low     | Low    | Medium   |
| Cost (large scale)| High       | Medium  | Medium | High     |
| Team Expertise    | High       | Low     | Medium | Low      |
| Operational Overhead | Medium  | Low     | Low    | Very Low |
| Write Performance | Good       | Excellent | Good  | Excellent |
| Data Integrity    | Excellent  | Good    | Excellent | Limited |

## Risks and Mitigation

| Risk | Likelihood | Impact | Mitigation Strategy |
|------|------------|--------|---------------------|
| Performance degradation at scale | Medium | High | Implement read replicas, connection pooling, and query optimization |
| Complex migrations | Medium | Medium | Use Liquibase for version-controlled migrations; test in staging first |
| Single point of failure | Low | High | Use managed PostgreSQL with automatic failover (RDS, Cloud SQL) |
| High cost at scale | Medium | Medium | Implement Redis caching layer (see ADR-002); optimize queries |

## Implementation Notes

- Use Liquibase for schema version control
- Configure connection pooling with HikariCP (max 10-20 connections initially)
- Set up read replicas for heavy read workloads
- Enable query logging and slow query analysis
- Create indexes on frequently queried columns (status, category_id, created_at)
- Use EXPLAIN ANALYZE to optimize query plans
- Consider partitioning for tables with > 10M rows
- Implement proper backup and disaster recovery procedures

## Performance Targets

Based on this decision, we commit to these performance targets:
- **Read Latency (p95)**: < 100ms
- **Write Latency (p95)**: < 200ms
- **Throughput**: 1000 reads/sec, 100 writes/sec
- **Availability**: 99.9% (managed service SLA)

## References
- [PostgreSQL Official Documentation](https://www.postgresql.org/docs/)
- [Use The Index, Luke](https://use-the-index-luke.com/) - SQL Performance Explained
- [Postgres at Scale](https://www.citusdata.com/blog/)
