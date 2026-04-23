# CI/CD Pipeline for Microservices Architecture
### MCA Final Semester Project

## Overview

This project implements a complete **CI/CD pipeline** for a **microservices architecture** using Jenkins, Docker, Kubernetes, and Git. It demonstrates automated build, test, and deployment processes for three Spring Boot microservices.

## Architecture

```
                        ┌─────────────────────────────────┐
                        │         API Gateway (Nginx)     │
                        └────────┬──────────┬─────────────┘
                                 │          │         │
               ┌─────────────────┘    ┌─────┘    ┌────┘
               ▼                      ▼           ▼
      ┌──────────────┐    ┌───────────────┐  ┌──────────────┐
      │ user-service │    │product-service│  │order-service │
      │   (8081)     │    │   (8082)      │  │   (8083)     │
      └──────┬───────┘    └──────┬────────┘  └──────┬───────┘
             │                   │                  │
      ┌──────┘            ┌──────┘            ┌─────┘
      ▼                   ▼                   ▼
   MySQL-User         MySQL-Product       MySQL-Order
```

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Database | MySQL 8.0 |
| Containerization | Docker (multi-stage builds) |
| Orchestration | Kubernetes |
| CI/CD | Jenkins |
| Version Control | Git |
| Testing | JUnit 5, Mockito |
| Code Quality | SonarQube |
| Security Scan | Trivy |

## Project Structure

```
cicd-microservices-project/
├── services/
│   ├── user-service/          # User management microservice (port 8081)
│   ├── product-service/       # Product catalog microservice (port 8082)
│   └── order-service/         # Order management microservice (port 8083)
├── jenkins/
│   └── Jenkinsfile            # Full CI/CD pipeline definition
├── kubernetes/
│   ├── deployments/           # K8s Deployments + HPA
│   ├── services/              # K8s Services (ClusterIP)
│   └── configmaps/            # ConfigMaps + Secrets + Namespace
├── docker/
│   ├── docker-compose.yml     # Local development stack
│   └── nginx.conf             # API Gateway config
└── scripts/
    ├── deploy.sh              # Kubernetes deployment script
    ├── smoke-tests.sh         # Post-deploy smoke tests
    └── integration-tests.sh   # End-to-end integration tests
```

## Quick Start (Local)

### Prerequisites
- Docker & Docker Compose
- Java 17
- Maven 3.9+

### Run locally with Docker Compose

```bash
# Clone the repository
git clone https://github.com/manishbittu0999/cicd-microservices-project.git
cd cicd-microservices-project

# Build and start all services
docker-compose -f docker/docker-compose.yml up --build -d

# Check status
docker-compose -f docker/docker-compose.yml ps

# View logs
docker-compose -f docker/docker-compose.yml logs -f user-service
```

### API Endpoints

**User Service** (`http://localhost:8081`)
```
GET    /api/users          - List all users
GET    /api/users/{id}     - Get user by ID
POST   /api/users          - Create user
PUT    /api/users/{id}     - Update user
DELETE /api/users/{id}     - Delete user
```

**Product Service** (`http://localhost:8082`)
```
GET    /api/products              - List all products
GET    /api/products/{id}         - Get product by ID
GET    /api/products/available    - Get in-stock products
POST   /api/products              - Create product
PUT    /api/products/{id}         - Update product
PATCH  /api/products/{id}/stock   - Update stock
DELETE /api/products/{id}         - Delete product
```

**Order Service** (`http://localhost:8083`)
```
GET    /api/orders                  - List all orders
GET    /api/orders/{id}             - Get order by ID
GET    /api/orders/user/{userId}    - Get orders by user
POST   /api/orders                  - Create order
PATCH  /api/orders/{id}/status      - Update order status
DELETE /api/orders/{id}             - Delete order (PENDING only)
```

## CI/CD Pipeline Stages

```
Checkout → Build & Test (parallel) → SonarQube → Package → Docker Build/Push → Trivy Scan → Deploy Staging → Integration Tests → [Manual Approval] → Deploy Production → Smoke Tests
```

## Running Tests

```bash
# Unit tests for a single service
cd services/user-service
mvn test

# All services
for svc in user-service product-service order-service; do
  cd services/$svc && mvn test && cd ../..
done
```

## Kubernetes Deployment

```bash
# Apply all manifests
kubectl apply -f kubernetes/configmaps/configmaps.yaml
kubectl apply -f kubernetes/services/services.yaml
kubectl apply -f kubernetes/deployments/deployments.yaml

# Check pods
kubectl get pods -n microservices

# Run deploy script
./scripts/deploy.sh production v1.0.0
```

## Jenkins Setup

1. Install Jenkins with recommended plugins plus: Docker Pipeline, Kubernetes, SonarQube Scanner, Slack Notification
2. Configure credentials: `docker-hub-credentials`, `kubeconfig`, `sonar-token`
3. Create a Pipeline job pointing to `jenkins/Jenkinsfile`
4. Configure a webhook in Git to trigger on push

## Author

**Manish Kumar Gupta** | MCA Final Semester | 2024–2026 | Enrollment Number - O24MCA111558
