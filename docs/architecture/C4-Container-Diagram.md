# Container Diagram for Product Catalog Service

```mermaid
graph TB
    subgraph Users
        Customer[👤 Customer<br/>Browses products]
        Admin[👤 Admin User<br/>Manages catalog]
    end

    subgraph "Product Catalog Service"
        API[☕ Product Catalog API<br/>Spring Boot, Java 17<br/>REST API with business logic]

        subgraph "Data Layer"
            DB[(🗄️ PostgreSQL Database<br/>PostgreSQL 15<br/>Products, categories,<br/>and metadata)]
            Cache[(⚡ Redis Cache<br/>Redis 7<br/>Frequently accessed<br/>product data)]
        end
    end

    subgraph "External Systems"
        Monitoring[📊 Prometheus<br/>Metrics collection<br/>and monitoring]
    end

    Customer -->|Makes API calls<br/>HTTPS/JSON| API
    Admin -->|Manages catalog<br/>HTTPS/JSON| API

    API -->|Reads/writes<br/>JDBC/SQL| DB
    API -->|Reads/writes<br/>Redis Protocol| Cache
    API -->|Exposes metrics<br/>HTTP/Prometheus| Monitoring

    style Customer fill:#08427B,stroke:#052E56,color:#fff
    style Admin fill:#08427B,stroke:#052E56,color:#fff
    style API fill:#1168BD,stroke:#0B4884,color:#fff
    style DB fill:#2E7D32,stroke:#1B5E20,color:#fff
    style Cache fill:#C62828,stroke:#8E0000,color:#fff
    style Monitoring fill:#999,stroke:#666,color:#fff
```
