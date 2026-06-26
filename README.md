# eCommerce Application

Spring Boot eCommerce application with H2, Hibernate/JPA, JWT authentication, protected cart and order APIs, metric logging, Splunk guidance, Docker, and Jenkins CI/CD configuration.

## Run

```bash
./gradlew bootRun
```

## Test and coverage

```bash
./gradlew clean test jacocoTestReport jacocoTestCoverageVerification
```

Coverage report:

```text
build/reports/jacoco/test/html/index.html
```

## API

Create user:

```bash
curl -i -X POST http://localhost:8080/api/user/create \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"Password123","confirmPassword":"Password123"}'
```

Login:

```bash
curl -i -X POST http://localhost:8080/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"Password123"}'
```

Use the returned `Authorization: Bearer ...` header for protected endpoints:

```bash
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/user/me
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/cart
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/order/history
```

## Splunk

See `splunk/queries.md` for the required indexed metrics, dashboard queries, and alert setup.

## Jenkins and Docker

The `Jenkinsfile` runs checkout, tests, JaCoCo coverage, packaging, and Docker image build.

Build locally:

```bash
./gradlew bootJar
docker build -t ecommerce-application .
docker compose up
```
