# Microservices and cloud awareness

## Architecture decision

SportX currently fits a modular monolith: one Spring Boot application, one relational database, and one independently served React client. This is easier to understand, test and deploy for a capstone, keeps tournament operations transactional, and avoids service discovery, distributed tracing and network failure handling.

Microservices become useful when domains need independent ownership, deployment or scaling and a team can operate the added infrastructure. A future split might isolate identity, tournament operations and live scoring, but only after clear boundaries, API contracts, data ownership, observability and failure/retry behavior are designed. Avoid shared tables across independently deployed services.

## Concepts in context

- **Domain-driven design:** identify domain language and boundaries such as tournament administration, identity and match scoring. Current package layers reflect a single application, not formal bounded contexts.
- **API gateway:** a single external entry point that can route and apply shared edge policies. Not required for this one backend.
- **Service discovery/load balancing:** locate and distribute calls among replicated services. Platform infrastructure often supplies these when scaling a distributed system.
- **Spring Cloud / Feign:** Spring ecosystem options for configuration, discovery and declarative service-to-service calls. No current inter-service call requires them.
- **REST client:** the React client calls REST endpoints; if services are split later, prefer explicit, timeout-aware service clients and resilient boundaries.

## Docker, CI/CD and Kubernetes roadmap

No Dockerfile, Compose file, Jenkins pipeline or Kubernetes manifest was found in the inspected project. A sensible next step is a multi-stage Java 21 image and Compose file for backend plus MySQL, with credentials supplied via ignored local environment file. CI should run core/backend tests and frontend type-check/build, then dependency and image security scans. Deployment should require protected approvals and environment-specific secrets.

Kubernetes concepts map to a later managed deployment: Deployment maintains backend replicas, Service provides stable discovery, Pods run containers, ConfigMaps hold non-secret configuration and Secrets reference credentials. Add probes, resource limits, ingress/TLS, autoscaling and persistent managed database storage before production use. Do not use Kubernetes just to run this local training app.

## Cloud service mapping

IaaS provides virtual machines/networks; PaaS runs managed application/database services; SaaS is a complete hosted product. For AWS, Azure or GCP, a reasonable learning design is a managed container/app service for Spring, static hosting/CDN for React, managed MySQL, object storage for uploads, a managed API edge/gateway, centralized logs/metrics, and a secret manager. Serverless functions could handle independent event-driven tasks, but are not needed for core tournament transactions.

This is a conceptual deployment proposal only. No cloud account, paid service or deployment was used.
