# Practice Exercises: Requirements & Trade-Offs

## Exercise 1: Cache Strategy Experiment

**Objective**: Understand the performance impact of caching and trade-offs with data freshness.

### Tasks

1. **Measure Performance Without Cache**:
   - Modify `application-dev.yml` to disable caching:
     ```yaml
     spring:
       cache:
         type: none
     ```
   - Restart the application
   - Use Apache Bench or curl to make 100 requests to `/api/products/1`
   - Record average response time

2. **Measure Performance With Cache**:
   - Re-enable Redis caching (default config)
   - Restart the application
   - Make the same 100 requests
   - Record average response time

3. **Test Data Freshness Trade-Off**:
   - With cache enabled, GET `/api/products/1`
   - Update the product using PUT `/api/products/1`
   - Immediately GET `/api/products/1` again
   - **Question**: Do you see the updated data? Why or why not?

4. **Experiment with TTL**:
   - Change cache TTL in `CacheConfig.java` from 5 minutes to 30 seconds
   - Repeat the freshness test
   - **Question**: How does shorter TTL affect the freshness vs performance trade-off?

### Expected Results

- Without cache: 80-120ms avg
- With cache: 10-20ms avg (first request slower, subsequent requests fast)
- After update: Cache may still serve stale data until eviction or TTL expires

### Discussion Questions

1. What cache hit ratio would justify the operational complexity of Redis?
2. For which types of data would you use longer TTL? Shorter TTL?
3. How would you handle cache invalidation across multiple application instances?

---

## Exercise 2: Pagination Performance Analysis

**Objective**: Compare performance of offset-based pagination at different page depths.

### Tasks

1. **Benchmark Early Pages**:
   - Use Apache Bench: `ab -n 100 -c 10 http://localhost:8080/api/products?page=0&size=20`
   - Record response time for page 0

2. **Benchmark Deep Pages**:
   - Test page 10: `ab -n 100 -c 10 http://localhost:8080/api/products?page=10&size=20`
   - Test page 50: `ab -n 100 -c 10 http://localhost:8080/api/products?page=50&size=20`
   - Record response times

3. **Analyze Database Queries**:
   - Enable SQL logging in `application-dev.yml`:
     ```yaml
     logging:
       level:
         org.hibernate.SQL: DEBUG
     ```
   - Make requests to page 0 and page 50
   - Compare the SQL queries generated

4. **Implement Cursor-Based Pagination** (Advanced):
   - Create a new endpoint `/api/products/cursor`
   - Implement cursor-based pagination using `WHERE id > :lastId`
   - Compare performance with offset-based approach

### Expected Results

- Page 0: Fast (< 50ms)
- Page 10: Slightly slower (< 80ms)
- Page 50: Noticeably slower (> 150ms)
- SQL: Offset-based uses `LIMIT 20 OFFSET 1000`, cursor-based uses `WHERE id > X LIMIT 20`

### Discussion Questions

1. At what page number does performance become unacceptable (> 200ms)?
2. When would cursor-based pagination be worth the added complexity?
3. How would you prevent users from accessing page 1000+?

---

## Exercise 3: Write Your Own ADR

**Objective**: Practice documenting architectural decisions with trade-off analysis.

### Scenario

Your team is debating whether to add Elasticsearch for product search. Currently, you're using PostgreSQL full-text search.

**Requirements**:
- Support fuzzy search ("lapto" finds "laptop")
- Search across product name, description, category
- Faceted navigation (filter by category, price range)
- < 100ms search response time
- Budget: $200/month for search infrastructure

### Tasks

1. **Research Options**:
   - PostgreSQL full-text search (current)
   - Elasticsearch
   - PostgreSQL + trigram indexes
   - Managed search services (Algolia, AWS OpenSearch)

2. **Create Trade-Off Matrix**:
   | Quality Attribute | PostgreSQL FTS | Elasticsearch | Algolia |
   |-------------------|----------------|---------------|---------|
   | Search Relevance | | | |
   | Performance | | | |
   | Complexity | | | |
   | Cost | | | |
   | Ops Overhead | | | |

3. **Write ADR-005**:
   - Use the template from `docs/adr/ADR-TEMPLATE.md`
   - Include context, decision, consequences, alternatives
   - Justify your choice based on the requirements and constraints

### Evaluation Criteria

- Did you consider all alternatives?
- Are trade-offs clearly articulated?
- Is the decision justified with data (not just opinions)?
- Are risks identified and mitigated?

---

## Exercise 4: NFR Trade-Off Analysis

**Objective**: Analyze trade-offs between competing non-functional requirements.

### Scenario

The Product Catalog Service is successful and growing. New requirements:

**Business Goal**: Support Black Friday traffic spike
- **Current**: 100 requests/sec average, 200 peak
- **Target**: 2000 requests/sec average, 5000 peak
- **Timeline**: 2 months
- **Budget**: $500/month infrastructure increase

**Competing NFRs**:
1. **Performance**: p95 latency < 100ms (currently 80ms)
2. **Availability**: 99.9% uptime (currently 99.5%)
3. **Cost**: < $500/month infrastructure (currently $150/month)
4. **Development Speed**: Launch in 2 months

### Tasks

1. **Identify Options**:
   - Vertical scaling (bigger servers)
   - Horizontal scaling (more servers)
   - Extract read-heavy endpoints to separate service
   - Add CDN for static content
   - Aggressive caching

2. **Analyze Each Option**:
   For each option, estimate:
   - **Cost**: Monthly infrastructure increase
   - **Development Time**: Weeks to implement
   - **Performance Impact**: Improvement in throughput/latency
   - **Operational Complexity**: Low/Medium/High

3. **Make a Recommendation**:
   - Which option(s) would you choose?
   - What trade-offs are you making?
   - What NFRs are you prioritizing?
   - What NFRs are you compromising on?

### Discussion Questions

1. Would your answer change if the timeline was 6 months instead of 2 months?
2. What if the budget was $200/month instead of $500/month?
3. How would you validate your decision after implementation?

---

## Exercise 5: Database Trade-Off Comparison

**Objective**: Understand database selection trade-offs through hands-on comparison.

### Tasks

1. **Analyze Current PostgreSQL Performance**:
   - Enable query logging
   - Run complex query: search products by category + keyword + price range
   - Measure query time with EXPLAIN ANALYZE

2. **Model Same Data in MongoDB** (Conceptual):
   - Design a MongoDB schema for products and categories
   - Consider: Embed categories in products? Separate collections? Denormalize?
   - **Question**: How would you handle the many-to-one relationship?

3. **Compare Trade-Offs**:
   | Aspect | PostgreSQL | MongoDB |
   |--------|------------|---------|
   | Schema Flexibility | | |
   | Query Complexity | | |
   | Horizontal Scaling | | |
   | Consistency | | |
   | Team Expertise | | |

4. **Performance Estimation**:
   - For the complex query above, estimate MongoDB performance
   - Consider: Does MongoDB require multiple queries? Index design?

5. **Calculate Migration Cost**:
   - How many developer-weeks to migrate from PostgreSQL to MongoDB?
   - What's the risk of data loss during migration?
   - What's the operational learning curve?

### Discussion Questions

1. At what scale (records, requests/sec) would MongoDB become a better choice?
2. What specific use case would make MongoDB clearly superior?
3. Could you use both PostgreSQL and MongoDB? What would each store?

---

## Exercise 6: Cost Optimization Challenge

**Objective**: Optimize infrastructure costs without compromising critical NFRs.

### Scenario

Current monthly costs:
- PostgreSQL (AWS RDS db.m5.large): $120
- Redis (AWS ElastiCache cache.m5.large): $80
- Application Servers (2x EC2 t3.medium): $60
- Load Balancer: $20
- **Total**: $280/month

**Challenge**: Reduce costs to < $150/month while maintaining:
- p95 latency < 150ms (relaxed from 100ms)
- 99.5% availability (relaxed from 99.9%)
- Support 500 req/sec (current: 100 req/sec)

### Tasks

1. **Identify Cost Reduction Options**:
   - Downsize instances
   - Use reserved instances
   - Reduce redundancy
   - Eliminate unnecessary services
   - Optimize resource utilization

2. **Calculate Savings**:
   For each option, calculate:
   - Monthly cost savings
   - Performance impact
   - Availability impact
   - Risk level

3. **Propose Cost-Optimized Architecture**:
   - List specific changes
   - Show new monthly cost
   - Document trade-offs made

### Example Analysis

| Change | Savings | Performance Impact | Risk |
|--------|---------|-------------------|------|
| PostgreSQL: db.m5.large → db.t3.medium | -$70 | +20ms latency | Medium (CPU may spike) |
| Redis: cache.m5.large → cache.t3.small | -$50 | +5ms latency | Low (cache still covers 70%+ hits) |
| App Servers: 2x t3.medium → 1x t3.large | -$20 | 0ms | Medium (single point of failure) |

### Discussion Questions

1. Which costs are fixed vs variable (scale with usage)?
2. What would you optimize first? Last?
3. How would you validate that cost cuts don't hurt performance?

---

## Exercise 7: Evolutionary Architecture Planning

**Objective**: Plan how the architecture should evolve as requirements change.

### Current State (MVP)
- Monolithic Spring Boot app
- PostgreSQL database
- Redis cache
- 3-person team
- 100 users
- $150/month infrastructure

### Future Scenarios

**Scenario A: Rapid Growth (6 months)**
- 10,000 users
- 1000 requests/sec
- 5-person team
- $1000/month budget

**Scenario B: Feature Expansion (12 months)**
- Add user accounts and authentication
- Add order management
- Add payment processing
- Separate teams for catalog, orders, users

**Scenario C: International Expansion (18 months)**
- Multiple geographic regions
- Multi-currency support
- Data residency requirements
- 24/7 operations needed

### Tasks

1. **For Each Scenario, Design Evolution**:
   - What architectural changes are needed?
   - What stays the same?
   - What new technologies/services are required?
   - Estimate development time and cost

2. **Create Migration Path**:
   - Define stages: MVP → Scenario A → Scenario B → Scenario C
   - For each stage, document:
     - Trigger (what causes you to move to next stage)
     - Changes required
     - Migration strategy (big bang vs incremental)

3. **Identify Risks**:
   - What could go wrong during evolution?
   - How would you mitigate these risks?

### Discussion Questions

1. Should you build for Scenario C from day 1? Why or why not?
2. At what point would you extract microservices?
3. How do you avoid over-engineering while staying prepared for growth?

---

## Bonus Challenge: Build a Trade-Off Dashboard

**Objective**: Create a monitoring dashboard to track trade-offs in production.

### Tasks

1. **Identify Metrics**:
   - Performance: p50, p95, p99 latency
   - Cost: Daily infrastructure spend
   - Reliability: Error rate, uptime %
   - Caching: Cache hit ratio, evictions
   - Database: Query time, connection pool usage

2. **Set Up Prometheus Queries**:
   - Example: `rate(http_server_requests_seconds_sum[5m]) / rate(http_server_requests_seconds_count[5m])` for avg latency

3. **Create Grafana Dashboard** (if available):
   - Panel 1: Request Rate vs Cost
   - Panel 2: Latency Percentiles
   - Panel 3: Cache Hit Ratio
   - Panel 4: Database Query Performance

4. **Define Alerts**:
   - Latency p95 > 150ms
   - Cache hit ratio < 60%
   - Error rate > 1%
   - Daily cost > $10

### Expected Outcome

A dashboard that shows the **live trade-offs** between performance, cost, and reliability, helping you make data-driven decisions.

---

## Reflection Questions

After completing these exercises, reflect on:

1. **Which trade-off was hardest to make?** Why?
2. **When did simplicity win over performance?** When did performance win?
3. **How would you explain trade-offs to non-technical stakeholders?**
4. **What's one decision you would change now that you understand the trade-offs?**
5. **How do you balance "build for now" vs "build for the future"?**

## Next Steps

- Review ADRs in `docs/adr/` for real-world examples
- Read about companies' architecture evolution (Netflix, Airbnb, Uber)
- Practice writing ADRs for your own projects
- Build intuition for recognizing trade-offs in daily decisions
