# System Context Diagram for Product Catalog Service

```mermaid
graph TB
    subgraph Users
        Customer[👤 Customer<br/>End user browsing products]
        Admin[👤 Admin User<br/>Manages products and categories]
    end

    subgraph "Product Catalog System"
        Catalog[🏪 Product Catalog Service<br/>Product catalog management<br/>and browsing capabilities]
    end

    subgraph "External Systems"
        Payment[💳 Payment System<br/>Handles payment processing]
        Inventory[📦 Inventory System<br/>Manages stock levels]
        Analytics[📊 Analytics Platform<br/>Collects usage metrics]
    end

    Customer -->|Browses products, searches<br/>HTTPS/JSON| Catalog
    Admin -->|Manages products and categories<br/>HTTPS/JSON| Catalog

    Catalog -->|Validates pricing<br/>REST API| Payment
    Catalog -->|Checks stock availability<br/>REST API| Inventory
    Catalog -->|Sends view events<br/>HTTPS/JSON| Analytics

    style Customer fill:#08427B,stroke:#052E56,color:#fff
    style Admin fill:#08427B,stroke:#052E56,color:#fff
    style Catalog fill:#1168BD,stroke:#0B4884,color:#fff
    style Payment fill:#999,stroke:#666,color:#fff
    style Inventory fill:#999,stroke:#666,color:#fff
    style Analytics fill:#999,stroke:#666,color:#fff
```
