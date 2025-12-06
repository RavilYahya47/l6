# ADR-004: Offset-Based Pagination for Product Listings

**Status**: Accepted
**Date**: 2024-11-17
**Authors**: Architecture Team

## Context

Product listings require pagination to handle large result sets efficiently.

**Requirements**:
- Support product catalog browsing with 1M+ products
- Enable users to navigate through pages
- Maintain reasonable response times (< 100ms p95)
- Support sorting by multiple fields (price, date, name)
- Work with caching layer (ADR-002)

**User Patterns**:
- Most users browse first 3-5 pages only
- Jump to specific page numbers rarely
- Filter/sort combinations are common
- Real-time inventory updates expected

## Decision

Implement **offset-based pagination** using Spring Data's `Pageable`:
- Default page size: 20 items
- Maximum page size: 100 items
- Support sorting by: createdAt, price, name
- Return metadata: total pages, total elements, current page

## Consequences

### Positive
- **Simple Implementation**: Built-in Spring Data support
- **User Familiarity**: Traditional page numbers (1, 2, 3...)
- **Random Access**: Users can jump to any page
- **Sorting Flexibility**: Easy to combine with dynamic sorting
- **Caching Friendly**: Predictable cache keys

### Negative
- **Performance Degradation**: Slow for large offsets (OFFSET 10000)
- **Inconsistent Results**: Data changes can shift items between pages
- **Database Load**: COUNT queries can be expensive
- **Deep Pagination**: Users rarely go beyond page 10

### Neutral
- **Total Count**: Requires separate COUNT query
- **Page Drift**: Items may appear twice if data changes

## Alternatives Considered

### Alternative 1: Cursor-Based Pagination (Keyset)
**Pros**:
- Consistent performance regardless of offset
- No duplicate/missing items when data changes
- More efficient for infinite scrolling
- Lower database load

**Cons**:
- Cannot jump to specific page numbers
- More complex implementation
- Harder to cache
- Sorting limitations
- Poor UX for traditional pagination

**Why Rejected**: Users expect traditional page numbers for product browsing.

### Alternative 2: Search Engine Pagination (Elasticsearch)
**Pros**:
- Extremely fast full-text search
- Faceted navigation support
- Relevance scoring
- Handles complex queries well

**Cons**:
- Additional infrastructure
- Operational complexity
- Data synchronization challenges
- Higher cost
- Eventual consistency

**Why Rejected**: Over-engineered for current needs; can add later if search becomes critical.

### Alternative 3: GraphQL Connections (Relay)
**Pros**:
- Standardized cursor pagination
- Flexible field selection
- Built-in pagination metadata

**Cons**:
- Requires GraphQL adoption
- More complex than REST
- Team learning curve
- Frontend changes required

**Why Rejected**: REST API is sufficient for current requirements.

## Trade-Off Analysis

| Quality Attribute | Offset-Based | Cursor-Based | Search Engine | GraphQL |
|-------------------|--------------|--------------|---------------|---------|
| Implementation Simplicity | Excellent | Good | Poor | Medium |
| Performance (small offset) | Excellent | Excellent | Excellent | Excellent |
| Performance (large offset) | Poor | Excellent | Excellent | Good |
| Data Consistency | Poor | Excellent | Good | Good |
| Random Page Access | Yes | No | Yes | No |
| User Experience | Excellent | Good | Excellent | Good |
| Caching | Excellent | Medium | Poor | Medium |
| Operational Cost | Low | Low | High | Medium |

## Risks and Mitigation

| Risk | Likelihood | Impact | Mitigation Strategy |
|------|------------|--------|---------------------|
| Slow queries at high offsets | High | Medium | Limit max page number; encourage filtering; add indexes |
| Page drift during browsing | Medium | Low | Accept as trade-off; most users stay on early pages |
| Expensive COUNT queries | Medium | Medium | Cache total count with short TTL; estimate for large datasets |
| Users trying to access page 1000+ | Low | Medium | Limit max offset (e.g., page 100); return 400 error |

## Implementation Notes

### API Contract
```
GET /api/products?page=0&size=20&sort=price,asc
```

**Response**:
```json
{
  "content": [...],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "sort": {...}
  },
  "totalPages": 500,
  "totalElements": 10000,
  "first": true,
  "last": false,
  "numberOfElements": 20
}
```

### Database Optimization
```sql
-- Create composite indexes for common sorts
CREATE INDEX idx_products_created_at ON products(created_at DESC, id);
CREATE INDEX idx_products_price ON products(price, id);
CREATE INDEX idx_products_name ON products(name, id);
```

### Query Limits
- **Default Page Size**: 20
- **Max Page Size**: 100
- **Max Page Number**: 100 (offset 2000)
- **Max Total Count**: Cache or estimate for > 100K results

### Performance Optimization
1. **Indexed Columns**: Always sort by indexed columns
2. **Covering Indexes**: Include all selected columns in index
3. **Count Caching**: Cache total count for 5 minutes
4. **Early Pages**: Optimize for pages 1-10 (90% of traffic)
5. **Deferred Count**: Skip COUNT for deep pages if not needed

### Code Example
```java
@GetMapping
public ResponseEntity<Page<ProductResponse>> getAllProducts(
    @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
    Pageable pageable
) {
    if (pageable.getPageNumber() > 100) {
        throw new InvalidPageException("Page number cannot exceed 100");
    }
    Page<ProductResponse> response = productService.getAllProducts(pageable);
    return ResponseEntity.ok(response);
}
```

## Performance Targets

| Page Number | Target Latency (p95) | Actual (Without Index) | Actual (With Index) |
|-------------|---------------------|------------------------|---------------------|
| 1-10        | < 50ms              | 40ms                   | 25ms                |
| 11-50       | < 100ms             | 120ms                  | 60ms                |
| 51-100      | < 200ms             | 500ms                  | 150ms               |

## Future Considerations

If we observe:
- High traffic on pages 20+
- Significant user complaints about page drift
- Need for infinite scroll
- Real-time updates requirement

Then consider:
- Hybrid approach (cursor for API, offset for UI)
- Move to cursor-based pagination
- Add Elasticsearch for better search

## References
- [Pagination in Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/repositories/query-methods-details.html)
- [Offset vs Cursor Pagination](https://www.citusdata.com/blog/2016/03/30/five-ways-to-paginate/)
- [Use The Index, Luke - Pagination](https://use-the-index-luke.com/sql/partial-results/fetch-next-page)
