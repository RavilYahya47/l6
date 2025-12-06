# Key Concepts: Requirements & Trade-Offs

## 1. Functional vs Non-Functional Requirements

### What Are They?

**Functional Requirements (FRs)** describe **what** the system should do:
- Create a product
- Search products by keyword
- Update inventory quantities
- Delete a category

**Non-Functional Requirements (NFRs)** describe **how well** the system should perform:
- Response time < 100ms
- Support 1000 requests/second
- 99.9% availability
- Data must be consistent (ACID)

### Why Do They Matter?

- **FRs** drive features and user stories
- **NFRs** drive architectural decisions and technology choices
- NFRs often conflict with each other, requiring trade-offs
- Neglecting NFRs leads to slow, unreliable, or expensive systems

### When to Define Them?

- **Early**: During requirements gathering and design
- **Iteratively**: Refine as you learn about the system
- **Before choosing technologies**: NFRs guide database, architecture, and infrastructure choices

### Common Pitfall

❌ **Ignoring NFRs until production**: Leads to expensive rewrites
✅ **Define NFRs upfront**: Influences architecture from day one

---

## 2. Quality Attributes (Non-Functional Requirements)

### Most Important Quality Attributes

1. **Performance**: How fast does it respond?
   - Latency: Time for a single request
   - Throughput: Requests per second

2. **Scalability**: Can it handle growth?
   - Vertical: Add more CPU/RAM to one server
   - Horizontal: Add more servers

3. **Availability**: How often is it up?
   - 99.9% = ~8 hours downtime/year
   - 99.99% = ~52 minutes downtime/year

4. **Reliability**: Does it work correctly?
   - Mean Time Between Failures (MTBF)
   - Error rate (% of failed requests)

5. **Consistency**: Is data always correct?
   - Strong consistency: Always up-to-date
   - Eventual consistency: Eventually up-to-date

6. **Security**: Is it protected from threats?
   - Authentication, authorization, encryption
   - Vulnerability management

7. **Maintainability**: How easy is it to change?
   - Code complexity, modularity
   - Documentation quality

8. **Cost**: How much does it cost to build and run?
   - Development cost (time × engineers)
   - Infrastructure cost (servers, databases)
   - Operational cost (monitoring, on-call)

### Why They Matter

- Every architectural decision impacts multiple quality attributes
- **You cannot optimize for everything** - trade-offs are inevitable
- Different quality attributes are important at different stages:
  - Early stage: Development speed, cost
  - Growth stage: Performance, scalability
  - Mature stage: Reliability, maintainability

---

## 3. Architectural Trade-Offs

### What Is a Trade-Off?

A trade-off is when improving one quality attribute **negatively impacts** another.

### Classic Trade-Offs

| Choose | Gain | Lose |
|--------|------|------|
| **Monolith** | Faster development, simpler ops | Independent scaling, tech diversity |
| **Microservices** | Independent scaling, fault isolation | Complexity, network latency |
| **Strong Consistency** | Always correct data | Lower availability, slower writes |
| **Eventual Consistency** | Higher availability, faster writes | Temporary incorrect data |
| **Caching** | Faster reads, lower DB load | Stale data, added complexity |
| **Relational DB** | ACID, complex queries | Harder horizontal scaling |
| **NoSQL DB** | Easy horizontal scaling | Limited queries, eventual consistency |

### Why Trade-Offs Are Inevitable

- **Finite resources**: You have limited time, budget, and people
- **Physics**: Speed vs consistency (CAP theorem), network latency
- **Complexity**: More features = harder to maintain
- **Conflicting goals**: Fast + cheap + reliable (pick 2)

### How to Make Good Trade-Offs

1. **Identify your priorities**: What matters most for your system?
2. **Understand the options**: Research alternatives thoroughly
3. **Quantify the impact**: Use numbers (latency, cost, time) not feelings
4. **Document the decision**: Write an Architecture Decision Record (ADR)
5. **Review periodically**: Revisit decisions as requirements change

### Common Pitfall

❌ **Premature optimization**: Optimizing for scale before you need it
✅ **Right-sized solutions**: Choose the simplest thing that meets NFRs

---

## 4. Architecture Decision Records (ADRs)

### What Are ADRs?

ADRs are documents that capture **important architectural decisions** along with:
- **Context**: Why did we need to decide?
- **Decision**: What did we choose?
- **Consequences**: What are the impacts (good and bad)?
- **Alternatives**: What else did we consider?

### Why Use ADRs?

- **Knowledge preservation**: New team members understand why things are the way they are
- **Avoid revisiting settled decisions**: "We already discussed this, see ADR-003"
- **Learn from mistakes**: Document what didn't work and why
- **Track evolution**: See how the architecture changed over time
- **Improve decision quality**: Writing forces you to think critically

### When to Write an ADR?

Write an ADR when:
- The decision is **hard to reverse** (database choice, architectural style)
- It has **significant impact** on NFRs (performance, cost, scalability)
- There's **disagreement** among the team
- You're **diverging from a standard** (using NoSQL instead of PostgreSQL)

Don't write an ADR for:
- Trivial decisions (code formatting, variable naming)
- Easily reversible choices (library versions)
- Obvious choices with no alternatives

### ADR Template Structure

```markdown
# ADR-XXX: Title

**Status**: Proposed | Accepted | Deprecated | Superseded
**Date**: YYYY-MM-DD

## Context
What problem are we solving? What are the constraints?

## Decision
What did we decide to do?

## Consequences
### Positive
- Benefit 1
- Benefit 2

### Negative
- Drawback 1
- Drawback 2

## Alternatives Considered
What else did we evaluate? Why did we reject it?
```

### Common Pitfall

❌ **Writing ADRs after the fact**: Loses context and alternative options
✅ **Write ADRs during the decision**: Captures the full reasoning

---

## 5. ATAM (Architecture Tradeoff Analysis Method)

### What Is ATAM?

ATAM is a method for **analyzing architectural decisions** by evaluating their impact on quality attributes. It helps identify:
- **Sensitivity Points**: Where a small change has big impact
- **Tradeoff Points**: Where improving one attribute hurts another
- **Risks**: Potential problems with the architecture

### Key Steps in ATAM

1. **Identify Quality Attribute Scenarios**: Define specific, measurable scenarios
2. **Map Architectural Decisions to Scenarios**: How does each decision impact each scenario?
3. **Find Sensitivity Points**: Which decisions have the biggest impact?
4. **Find Tradeoff Points**: Where do decisions conflict?
5. **Document Risks**: What could go wrong?

### Example: Caching Decision (ADR-002)

**Scenario**: Customer searches for "laptop" - system returns results in < 100ms (p95)

**Sensitivity Point**:
- Cache TTL: 1-minute TTL = better freshness, worse hit rate
- Cache TTL: 30-minute TTL = worse freshness, better hit rate

**Tradeoff Point**:
- Adding cache **improves** performance but **reduces** data freshness
- Adding cache **reduces** DB cost but **increases** operational complexity

**Risks**:
- Cache failures cause latency spikes → Mitigation: Fallback to database
- Cache stampede on popular items → Mitigation: Cache warming

### Why Use ATAM?

- **Systematic**: Forces you to consider all quality attributes
- **Quantitative**: Uses specific scenarios with measurable targets
- **Communication**: Makes trade-offs explicit and discussable
- **Risk identification**: Surfaces potential problems early

---

## 6. Cost as a First-Class Concern

### Why Cost Matters

- **Runway**: Limited budget for early-stage startups
- **Profitability**: High infrastructure costs reduce margins
- **Waste**: Overprovisioned resources cost money for no benefit

### Types of Costs

1. **Development Cost**: Engineer time to build features
2. **Infrastructure Cost**: Servers, databases, storage, bandwidth
3. **Operational Cost**: Monitoring, on-call, incident response
4. **Opportunity Cost**: What else could you build with the same resources?

### Cost Trade-Offs in This Project

| Decision | Infrastructure Cost | Development Cost | Operational Cost |
|----------|---------------------|------------------|------------------|
| Monolith vs Microservices | -$400/mo | -$150K | -$90K/year |
| Redis Caching | +$30/mo | +$10K | +$5K/year |
| PostgreSQL vs DynamoDB | -$50/mo (small scale) | $0 (team knows PG) | -$20K/year |

**Net Impact**: Savings of ~$200K in year 1

### How to Optimize Costs

1. **Right-size infrastructure**: Don't overprovision
2. **Use managed services**: Lower operational cost
3. **Implement caching**: Reduce database queries
4. **Auto-scaling**: Scale down during low traffic
5. **Monitor usage**: Identify waste

### Common Pitfall

❌ **Optimizing for scale you don't have**: Wasting money on unused capacity
✅ **Start small, scale as needed**: Match infrastructure to actual load

---

## 7. Performance vs Operability vs Cost

### The Three-Way Tradeoff

You generally cannot optimize all three simultaneously:

**High Performance + Simple Operations = High Cost**
- Example: Over-provisioned servers, premium database instances

**High Performance + Low Cost = Complex Operations**
- Example: Self-managed Kubernetes, extensive tuning

**Simple Operations + Low Cost = Lower Performance**
- Example: Shared hosting, basic configurations

### Finding the Right Balance

**Early Stage (MVP)**:
- **Priority**: Low cost, simple operations
- **Accept**: Lower performance (50-100 users is fine)
- **Example**: Monolith, managed services, minimal infrastructure

**Growth Stage**:
- **Priority**: High performance, managed cost growth
- **Accept**: Some operational complexity
- **Example**: Caching, read replicas, auto-scaling

**Mature Stage**:
- **Priority**: Reliability, performance at scale
- **Accept**: Higher operational cost
- **Example**: Microservices, dedicated infrastructure, SRE team

---

## 8. Pagination: Offset vs Cursor

### Offset-Based Pagination

**How it works**: Skip N records, take M records
```sql
SELECT * FROM products ORDER BY id LIMIT 20 OFFSET 100;
```

**Pros**:
- Users can jump to any page (page 1, 2, 3...)
- Easy to implement (Spring Data support)
- Easy to cache (predictable URLs)

**Cons**:
- Slow for deep pagination (OFFSET 10000)
- Inconsistent results if data changes during browsing

**When to use**: Traditional web UIs, most users on pages 1-10

### Cursor-Based Pagination

**How it works**: Use last seen ID to get next page
```sql
SELECT * FROM products WHERE id > 100 ORDER BY id LIMIT 20;
```

**Pros**:
- Consistent performance regardless of page depth
- No duplicate/missing items when data changes
- More efficient for infinite scroll

**Cons**:
- Cannot jump to specific page numbers
- More complex to implement
- Harder to cache

**When to use**: Mobile apps, infinite scroll, real-time feeds

### Trade-Off Matrix

| Quality Attribute | Offset-Based | Cursor-Based |
|-------------------|--------------|--------------|
| User Experience | Better (page numbers) | Good (infinite scroll) |
| Performance (page 1) | Excellent | Excellent |
| Performance (page 100) | Poor | Excellent |
| Implementation Complexity | Simple | Medium |
| Cacheability | Excellent | Medium |

---

## Summary: Key Takeaways

1. **NFRs drive architecture**: Performance, scalability, and cost requirements determine technology choices

2. **Trade-offs are inevitable**: Optimizing one quality attribute usually compromises another

3. **Document decisions**: Use ADRs to capture why you made specific choices

4. **Be systematic**: Use ATAM to analyze trade-offs quantitatively

5. **Cost matters**: Balance performance with infrastructure and operational costs

6. **Start simple**: Don't optimize for scale you don't have (YAGNI applies to architecture too)

7. **Review regularly**: Re-evaluate decisions as requirements change

8. **Measure, don't guess**: Use real metrics (latency, cost, throughput) to drive decisions

9. **There is no perfect architecture**: Every choice has trade-offs; choose based on your priorities

10. **Optimize for change**: Build systems that can evolve as requirements change
