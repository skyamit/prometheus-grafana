# Microservices Observability with Prometheus and Grafana

## Overview

This project demonstrates a basic microservices architecture with monitoring using Prometheus and Grafana.

### Services:

* API Gateway (Spring Boot - WebMVC)
* User Service
* Order Service

### Observability:

* Spring Boot Actuator + Micrometer for metrics
* Prometheus for scraping metrics
* Grafana for visualization

---

## Architecture Flow

Client → API Gateway → Order Service → User Service
Each service exposes metrics via `/actuator/prometheus`
Prometheus scrapes metrics → Grafana visualizes

---

## Dependencies (All Services)

Add the following dependencies in `pom.xml`:

```xml
<dependencies>

    <!-- Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Actuator -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>

    <!-- Prometheus -->
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-registry-prometheus</artifactId>
    </dependency>

</dependencies>
```

---

## Application Configuration

### application.yml (All Services)

```yaml
server:
  port: 808X

spring:
  application:
    name: service-name

management:
  endpoints:
    web:
      exposure:
        include: prometheus,health,info
  endpoint:
    prometheus:
      enabled: true
  metrics:
    tags:
      application: ${spring.application.name}
```

Ports:

* API Gateway → 8080
* User Service → 8081
* Order Service → 8082

---

## Inter-Service Communication

Inside Docker, use service names instead of localhost:

```java
restTemplate.getForObject(
    "http://user-service:8081/user/101",
    String.class
);
```

---

## Dockerfile (All Services)

```dockerfile
FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
```

---

## Prometheus Configuration

### monitoring/prometheus.yml

```yaml
global:
  scrape_interval: 5s

scrape_configs:

  - job_name: 'api-gateway'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['api-gateway:8080']

  - job_name: 'user-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['user-service:8081']

  - job_name: 'order-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['order-service:8082']
```

---

## Docker Compose Configuration

### docker-compose.yml

```yaml
services:

  api-gateway:
    build: ./apigateway
    ports:
      - "8080:8080"
    depends_on:
      - user-service
      - order-service

  user-service:
    build: ./userservice
    ports:
      - "8081:8081"

  order-service:
    build: ./orderservice
    ports:
      - "8082:8082"
    depends_on:
      - user-service

  prometheus:
    image: prom/prometheus
    ports:
      - "9090:9090"
    volumes:
      - ./monitoring:/etc/prometheus
    depends_on:
      - api-gateway
      - user-service
      - order-service

  grafana:
    image: grafana/grafana
    ports:
      - "3000:3000"
    depends_on:
      - prometheus
```

---

## Running the Project

### Step 1: Build JARs

```bash
mvn clean package -DskipTests
```

### Step 2: Start Services

```bash
docker-compose up --build
```

---

## Access URLs

* API Gateway → http://localhost:8080
* Prometheus → http://localhost:9090
* Grafana → http://localhost:3000

---

## Grafana Setup

1. Login → `admin / admin`
2. Add Data Source:

   ```
   http://prometheus:9090
   ```
3. Save & Test

---

## Important Prometheus Queries

### Request Count

```
http_server_requests_seconds_count
```

### Success Requests (2xx)

```
rate(http_server_requests_seconds_count{status=~"2.."}[1m])
```

### Client Errors (4xx)

```
rate(http_server_requests_seconds_count{status=~"4.."}[1m])
```

### Server Errors (5xx)

```
rate(http_server_requests_seconds_count{status=~"5.."}[1m])
```

### Latency

```
rate(http_server_requests_seconds_sum[1m])
/
rate(http_server_requests_seconds_count[1m])
```

---

## Key Learnings

* Prometheus uses pull-based metrics collection
* Spring Boot exposes metrics via `/actuator/prometheus`
* Docker service names act as internal DNS
* Grafana visualizes time-series data from Prometheus

---

## Common Issues

* Using `localhost` inside Docker → use service name
* Using `/metrics` instead of `/actuator/prometheus`
* Prometheus target DOWN → wrong path or port
* No data in Grafana → no traffic generated

---

## Interview Summary

This project demonstrates:

* Microservices architecture using Spring Boot
* Centralized monitoring using Prometheus and Grafana
* Metrics exposure using Actuator and Micrometer
* Containerized deployment using Docker Compose

---
