Project: Enterprise E-Commerce Microservices (OnlineShoppingWebService)

What I changed and added so far
- Converted root POM into a multi-module Maven parent, added Spring Boot and Spring Cloud BOMs.
- Updated module POMs (discovery-server, api-gateway, auth-service, product-service, cart-service, order-service, payment-service, common-lib) to inherit from parent and declare appropriate dependencies.
- Added a Eureka Discovery Server (main class + application.yml).
- Added API Gateway (Spring Cloud Gateway main class + application.yml) to route via service discovery.
- Implemented Auth Service skeleton with JWT-based auth: main class, controller (register/login), UserService (JPA + BCrypt), JwtUtil, JwtAuthenticationFilter, SecurityConfig, application.yml.
- Created common-lib DTO (UserDTO) used by auth-service.
- Added Dockerfiles for services and docker-compose.yml to run infra (MySQL, Redis, Zookeeper, Kafka) and build/run services.
- Added CI workflow (GitHub Actions) to build project and images.

Quick setup and notes
1) The CI/build attempt inside this environment failed because the 'mvn' command is not available here. Build must be run on your machine or CI runner that has Maven and JDK 17 installed.

2) Local quickstart (recommended):
   - Start infra: docker-compose up -d
   - Build jars/images locally (on your machine): mvn -T 1C -DskipTests package
   - Start services via docker-compose (services are configured to build from local Dockerfiles)

3) If you prefer running services from your IDE instead of containers: run DiscoveryServerApplication first, then AuthService, ProductService, CartService, OrderService, PaymentService, and finally ApiGateway.

Next steps I can take (pick one or I will continue automatically):
- Implement product/order/payment business flows (Kafka events, resiliency, validations).
- Add monitoring/tracing (Prometheus + Grafana + OpenTelemetry) and centralized logging.
- Create Helm charts / Kubernetes manifests for production deployment.
- Harden security (rate limiting, OAuth2, API key management, CORS policies) and add tests.
