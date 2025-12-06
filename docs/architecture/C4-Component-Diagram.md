# Component Diagram for Product Catalog API

```mermaid
graph TB
    Client[🌐 Web Browser<br/>HTTP Client]

    subgraph "Product Catalog API"
        subgraph "Controller Layer"
            PC[🎮 Product Controller<br/>Spring MVC<br/>HTTP endpoints for products]
            CC[🎮 Category Controller<br/>Spring MVC<br/>HTTP endpoints for categories]
            EH[⚠️ Exception Handler<br/>RestControllerAdvice<br/>Global error handling]
        end

        subgraph "Service Layer"
            PS[⚙️ Product Service<br/>Spring Service<br/>Product business logic]
            CS[⚙️ Category Service<br/>Spring Service<br/>Category business logic]
            CM[⚡ Cache Manager<br/>Spring Cache<br/>Redis caching layer]
        end

        subgraph "Repository Layer"
            PR[(📚 Product Repository<br/>Spring Data JPA<br/>Product data access)]
            CR[(📚 Category Repository<br/>Spring Data JPA<br/>Category data access)]
        end
    end

    subgraph "External Data Stores"
        DB[(🗄️ PostgreSQL Database<br/>Relational DB<br/>Product catalog data)]
        Redis[(⚡ Redis Cache<br/>In-Memory Cache<br/>Cached product data)]
    end

    Client -->|HTTPS/JSON| PC
    Client -->|HTTPS/JSON| CC

    PC -.->|Handled by| EH
    CC -.->|Handled by| EH

    PC -->|Uses| PS
    CC -->|Uses| CS

    PS -->|Uses| PR
    PS -->|Uses| CM
    CS -->|Uses| CR
    CS -->|Uses| CM

    PR -->|JDBC| DB
    CR -->|JDBC| DB
    CM -->|Redis Protocol| Redis

    style Client fill:#08427B,stroke:#052E56,color:#fff
    style PC fill:#4A90E2,stroke:#2E5C8A,color:#fff
    style CC fill:#4A90E2,stroke:#2E5C8A,color:#fff
    style EH fill:#E67E22,stroke:#A04000,color:#fff
    style PS fill:#27AE60,stroke:#196F3D,color:#fff
    style CS fill:#27AE60,stroke:#196F3D,color:#fff
    style CM fill:#C62828,stroke:#8E0000,color:#fff
    style PR fill:#8E44AD,stroke:#5B2C6F,color:#fff
    style CR fill:#8E44AD,stroke:#5B2C6F,color:#fff
    style DB fill:#2E7D32,stroke:#1B5E20,color:#fff
    style Redis fill:#DC3545,stroke:#A71D2A,color:#fff

    linkStyle 2,3 stroke:#E67E22,stroke-width:2px,stroke-dasharray:5
```
