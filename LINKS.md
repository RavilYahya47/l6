# Learning Resources for Lesson 6: Requirements & Trade-Offs

## Official Documentation

- [ISO/IEC 25010 - Software Product Quality Model](https://iso25000.com/index.php/en/iso-25000-standards/iso-25010) - International standard defining quality attributes including performance, reliability, and maintainability
- [SEI Architecture Tradeoff Analysis Method (ATAM)](https://insights.sei.cmu.edu/library/architecture-tradeoff-analysis-method-collection/) - Official SEI guide to analyzing architecture trade-offs and quality attributes
- [C4 Model for Software Architecture](https://c4model.com/) - Official documentation for C4 architecture diagrams (Context, Container, Component, Code)

## Architecture & Design - Community Expert Articles

- [Martin Fowler - MonolithFirst](https://martinfowler.com/bliki/MonolithFirst.html) - Why starting with a monolith often makes sense before moving to microservices
- [Martin Fowler - Microservice Trade-Offs](https://martinfowler.com/articles/microservice-trade-offs.html) - Honest assessment of when (and when not) to use microservices
- [Simon Brown - Modular Monoliths](https://www.youtube.com/watch?v=5OjqD-ow8GE) - How to build maintainable monolithic systems with clear module boundaries
- [Neal Ford - Evolutionary Architecture](https://evolutionaryarchitecture.com/) - Building systems that can adapt to changing requirements over time
- [Gregor Hohpe - Software Architect Elevator](https://architectelevator.com/architecture/trade-off/) - Practical guide to understanding and communicating architectural trade-offs

## Architecture Decision Records (ADRs)

- [Michael Nygard - Documenting Architecture Decisions](https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions) - The original blog post that introduced ADRs to the software community
- [ADR GitHub Organization](https://adr.github.io/) - Community-maintained collection of ADR tools, templates, and examples
- [Joel Parker Henderson - Architecture Decision Records](https://github.com/joelparkerhenderson/architecture-decision-record) - Comprehensive repository with templates and real-world examples
- [Spotify Engineering - When Should I Write an ADR?](https://engineering.atspotify.com/2020/04/when-should-i-write-an-architecture-decision-record/) - Practical guidance on when and how to document architectural decisions

## Non-Functional Requirements (NFRs)

- [Microsoft - Non-Functional Requirements in Architectural Decisions](https://learn.microsoft.com/en-us/azure/architecture/guide/design-principles/) - Azure architecture design principles focused on NFRs
- [Baeldung - Performance vs Scalability](https://www.baeldung.com/cs/performance-vs-scalability) - Clear explanation of the difference between performance and scalability
- [High Scalability - Real-World Architecture Trade-Offs](http://highscalability.com/) - Blog with case studies from companies like Netflix, Uber, and Twitter
- [Gergely Orosz - Pragmatic Engineer - System Design](https://blog.pragmaticengineer.com/system-design-interview-an-insiders-guide-review/) - Practical system design with focus on trade-offs

## Caching Strategies & Trade-Offs

- [Vlad Mihalcea - Hibernate Second-Level Caching](https://vladmihalcea.com/hibernate-second-level-cache/) - Deep dive into caching strategies for JPA/Hibernate applications
- [AWS - Caching Best Practices](https://aws.amazon.com/caching/best-practices/) - Comprehensive guide to caching patterns and trade-offs
- [Martin Kleppmann - Designing Data-Intensive Applications (Chapter on Caching)](https://dataintensive.net/) - Authoritative book on data systems with detailed caching discussion
- [Redis - Caching Patterns](https://redis.io/docs/manual/patterns/) - Official Redis documentation on cache-aside, write-through, and other patterns

## Database Selection & Trade-Offs

- [Vlad Mihalcea - High-Performance Java Persistence](https://vladmihalcea.com/books/high-performance-java-persistence/) - Comprehensive guide to SQL database performance and optimization
- [Martin Kleppmann - CAP Theorem and Trade-Offs](https://martin.kleppmann.com/2015/05/11/please-stop-calling-databases-cp-or-ap.html) - Nuanced take on database consistency trade-offs beyond CAP
- [AWS - Database Selection Guide](https://aws.amazon.com/getting-started/decision-guides/databases-on-aws-how-to-choose/) - Decision framework for choosing between SQL, NoSQL, graph, and time-series databases
- [Use The Index, Luke - SQL Performance](https://use-the-index-luke.com/) - Essential resource for understanding SQL query performance and indexes

## Performance & Scalability

- [Brendan Gregg - Systems Performance](http://www.brendangregg.com/systems-performance-2nd-edition-book.html) - Industry-standard book on performance analysis and optimization
- [Google SRE Book - Service Level Objectives](https://sre.google/sre-book/service-level-objectives/) - How to define and measure SLOs/SLIs for performance targets
- [Gil Tene - How NOT to Measure Latency](https://www.youtube.com/watch?v=lJ8ydIuPFeU) - Eye-opening talk about correctly measuring and interpreting latency metrics

## Video Tutorials & Talks

- [Java Brains - System Design for Beginners](https://www.youtube.com/playlist?list=PLqq-6Pq4lTTYUUdpOVeHgBIpqQr-aZfGp) - Accessible playlist on system design fundamentals and trade-offs
- [GOTO Conference - Evolutionary Architecture](https://www.youtube.com/results?search_query=goto+conference+evolutionary+architecture) - Conference talks on building adaptive systems
- [Spring I/O - Spring Boot Performance Tuning](https://www.youtube.com/c/SpringIOConference) - Official Spring conference talks on optimizing Spring Boot applications
- [InfoQ - Architecture & Design Track](https://www.infoq.com/architecture-design/) - High-quality talks and articles on architecture patterns and trade-offs

## Cost Optimization & Trade-Offs

- [AWS Well-Architected Framework - Cost Optimization](https://docs.aws.amazon.com/wellarchitected/latest/cost-optimization-pillar/welcome.html) - Framework for balancing cost with other quality attributes
- [Google Cloud - Cost Optimization Best Practices](https://cloud.google.com/architecture/framework/cost-optimization) - Practical guide to cloud cost management and trade-offs
- [The Pragmatic Engineer - Infrastructure Cost Optimization](https://blog.pragmaticengineer.com/software-engineering-cost-estimates/) - Real-world examples of infrastructure cost trade-offs

## Interactive & Hands-On Resources

- [System Design Primer on GitHub](https://github.com/donnemartin/system-design-primer) - Interactive guide to system design with diagrams and examples
- [C4 Model - PlantUML Examples](https://github.com/plantuml-stdlib/C4-PlantUML) - Ready-to-use templates for creating C4 architecture diagrams
- [Architecture Decision Records Examples](https://github.com/adr/madr/tree/main/examples) - Real-world ADR examples from open-source projects

## Additional Reading

- [Sam Newman - Monolith to Microservices](https://samnewman.io/books/monolith-to-microservices/) - Comprehensive guide to incremental migration strategies and trade-offs
- [Len Bass, Paul Clements - Software Architecture in Practice](https://www.oreilly.com/library/view/software-architecture-in/9780136885979/) - Classic textbook on quality attributes and architectural tactics
- [Release It! by Michael Nygard](https://pragprog.com/titles/mnee2/release-it-second-edition/) - Patterns for building production-ready systems with focus on trade-offs and resilience
