# Transaction Order API

## Overview
This project is an orchestration API that implements the SAGA pattern using a workflow engine, specifically [Orkes Conductor](https://www.orkes.io/what-is-conductor). The API coordinates distributed transactions by communicating with external services to execute tasks defined in workflows. It is designed to ensure data consistency and reliability across microservices.

## Workflows
There are two main workflows implemented:

- [Regular Workflow](./workflows/merchantTransactionFlow_1.json): Handles the standard transaction process, orchestrating calls to external services as defined by the business logic.
- [Compensation Workflow](./workflows/merchantTransactionRollbackFlow_1.json): Executes compensating actions in case any step in the regular workflow fails, ensuring the system can revert to a consistent state.

Workflows are defined and managed by Orkes Conductor, which provides visibility, monitoring, and control over the execution of each step.

## Benefits of Using a Workflow Engine
- **Reliability:** Ensures that distributed transactions are managed consistently, even in the presence of failures.
- **Scalability:** Decouples orchestration logic from business services, allowing each to scale independently.
- **Observability:** Provides tools for monitoring, debugging, and tracing workflow executions.
- **Flexibility:** Makes it easy to modify, extend, or add new workflows without changing core business logic.

## References
- [Orkes Conductor Documentation](https://www.orkes.io/content/)
- [Saga Pattern in Microservices](https://www.baeldung.com/orkes-conductor-saga-pattern-spring-boot)
- [Workflow as a Distributed Transactional Backend](https://orkes.io/blog/workflows-as-a-distributed-transactional-backend/)
- [Compensation Transaction Patterns](https://orkes.io/blog/compensation-transaction-patterns/)
- [Event-Driven Microservices With Orkes](https://www.baeldung.com/orkes-conductor-guide)

---

Feel free to explore the source code and workflow definitions in the `src/main/java/io/orkes/merchant/` and `workflows/` directories.