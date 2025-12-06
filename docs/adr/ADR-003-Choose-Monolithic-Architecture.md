# ADR-003: Choose Monolithic Architecture Over Microservices

**Status**: Accepted
**Date**: 2024-11-17
**Authors**: Architecture Team

## Context

The Product Catalog needs an architectural style that balances business requirements, team capabilities, and operational constraints.

**Business Context**:
- Early-stage product with evolving requirements
- Small development team (3-5 engineers)
- Limited DevOps resources
- Tight time-to-market constraints (3-month MVP)
- Moderate traffic expectations (< 100 req/sec initially)

**Technical Context**:
- Single bounded context (product catalog)
- No plans for independent scaling of components
- Shared data model across features
- Team lacks microservices experience

**Non-Functional Requirements**:
- **Time to Market**: Launch MVP in 3 months
- **Operability**: Simple deployment and monitoring
- **Development Speed**: Rapid iteration and feature delivery
- **Cost**: Minimize infrastructure and operational costs
- **Scalability**: Support growth to 1000 req/sec over 12 months
- **Reliability**: 99.9% uptime

## Decision

Build the Product Catalog Service as a **modular monolith** with:
- Single deployable unit
- Well-defined internal module boundaries (packages)
- Layered architecture (controller, service, repository)
- Option to extract microservices later if needed

## Consequences

### Positive
- **Faster Development**: No inter-service communication overhead
- **Simplified Debugging**: Single codebase, easier to trace issues
- **Simpler Deployment**: One artifact to deploy
- **Lower Operational Cost**: One server, one database, simpler monitoring
- **ACID Transactions**: Database transactions work across all features
- **Better IDE Support**: Refactoring, navigation, and testing are straightforward
- **Easier Onboarding**: New developers can understand the entire system
- **Consistent Patterns**: Unified error handling, logging, and configuration

### Negative
- **Scaling Limitations**: Must scale entire application, not individual components
- **Deployment Risk**: Single point of failure; one bug affects everything
- **Technology Lock-in**: Harder to use different tech stacks for different features
- **Long Build Times**: As codebase grows, build and test times increase
- **Coupling Risk**: Without discipline, modules can become tightly coupled

### Neutral
- **Future Migration**: Can extract services later using Strangler Fig pattern
- **Team Structure**: Aligns with small team working on shared codebase

## Alternatives Considered

### Alternative 1: Microservices Architecture
**Pros**:
- Independent scalability of components
- Technology diversity
- Fault isolation
- Independent deployment cycles
- Team autonomy

**Cons**:
- High operational complexity (service discovery, distributed tracing, API gateway)
- Network latency and reliability issues
- Distributed transaction challenges
- Steep learning curve for team
- Higher infrastructure costs (multiple services, databases, load balancers)
- Slower initial development
- Complex testing (integration, contract testing)

**Why Rejected**: The team size, MVP timeline, and bounded context don't justify the complexity.

### Alternative 2: Serverless Functions (Lambda/Cloud Functions)
**Pros**:
- No server management
- Auto-scaling
- Pay-per-use pricing
- Simple deployment for individual functions

**Cons**:
- Cold start latency
- Vendor lock-in
- Debugging complexity
- State management challenges
- Limited execution time
- Difficult local development

**Why Rejected**: Shared state and complex queries don't fit serverless model well.

### Alternative 3: Event-Driven Architecture
**Pros**:
- Loose coupling
- High scalability
- Asynchronous processing
- Better resilience

**Cons**:
- Eventual consistency complexity
- Message ordering challenges
- Debugging distributed flows
- Operational overhead (message brokers)
- Overengineered for current needs

**Why Rejected**: Current requirements don't need async processing or event sourcing.

## Trade-Off Analysis

| Quality Attribute | Monolith | Microservices | Serverless | Event-Driven |
|-------------------|----------|---------------|------------|--------------|
| Development Speed | Excellent | Poor | Good | Poor |
| Deployment Complexity | Excellent | Poor | Good | Poor |
| Scalability | Good | Excellent | Excellent | Excellent |
| Operational Cost | Excellent | Poor | Good | Medium |
| Fault Isolation | Poor | Excellent | Excellent | Good |
| Consistency | Excellent | Poor | Poor | Poor |
| Team Learning Curve | Excellent | Poor | Medium | Poor |
| Debugging | Excellent | Poor | Poor | Poor |
| Time to Market | Excellent | Poor | Good | Poor |

## Risks and Mitigation

| Risk | Likelihood | Impact | Mitigation Strategy |
|------|------------|--------|---------------------|
| Monolith becomes unmaintainable | Medium | High | Enforce package structure; use ArchUnit for architecture tests |
| Scaling bottlenecks | Medium | Medium | Implement caching (ADR-002); vertical scaling; read replicas |
| Deployment failures affect all features | Low | High | Implement comprehensive testing; canary deployments; feature flags |
| Long-term migration to microservices | Medium | Medium | Design with bounded contexts; avoid tight coupling; document seams |
| Team productivity drops as code grows | Medium | Medium | Enforce coding standards; regular refactoring; modular design |

## Implementation Notes

### Module Structure
Organize code by feature modules with clear boundaries:
```
com.course.lesson6.catalog/
├── product/          # Product module
├── category/         # Category module
└── shared/           # Shared utilities
```

### Architecture Guardrails
1. **Package Rules**: Use ArchUnit to enforce layer boundaries
2. **No Circular Dependencies**: Modules should have acyclic dependencies
3. **API Contracts**: Define clear interfaces between modules
4. **Shared Kernel**: Minimize shared code; prefer duplication over coupling

### Future Extraction Strategy
If we need to extract microservices later:
1. Identify bounded contexts (likely: products, orders, users)
2. Use Strangler Fig pattern to gradually extract
3. Start with least coupled modules
4. Implement API compatibility layer
5. Migrate data using dual-write or CDC

### Performance Targets
- **Throughput**: 100 req/sec initially, 1000 req/sec within 12 months
- **Latency**: p95 < 100ms
- **Availability**: 99.9%
- **Build Time**: < 2 minutes
- **Deployment Time**: < 5 minutes

## Decision Review

We will review this decision in 6 months or when:
- Traffic exceeds 1000 req/sec
- Team grows beyond 10 engineers
- We identify genuinely independent services
- Different scaling needs emerge for components
- Regulatory requirements demand fault isolation

## Cost Analysis

**Development Cost**:
- Microservices: 6-8 months for MVP
- Monolith: 3 months for MVP
- **Savings**: $150K in developer time

**Infrastructure Cost** (Monthly):
- Microservices: $500-800 (3-5 services, databases, load balancers, orchestration)
- Monolith: $100-150 (1 app server, 1 database, simple load balancer)
- **Savings**: $400-650/month

**Operational Cost**:
- Microservices: 1 dedicated DevOps engineer ($120K/year)
- Monolith: Part-time DevOps (<$30K/year)
- **Savings**: $90K/year

**Total First-Year Savings**: ~$240K

## References
- [Monolith to Microservices by Sam Newman](https://samnewman.io/books/monolith-to-microservices/)
- [The Majestic Monolith by DHH](https://m.signalvnoise.com/the-majestic-monolith/)
- [When To Use Microservices (And When Not To!) by Martin Fowler](https://martinfowler.com/articles/microservice-trade-offs.html)
- [Modular Monoliths by Simon Brown](https://www.youtube.com/watch?v=5OjqD-ow8GE)
