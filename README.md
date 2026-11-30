# XA Bank time deposits

Java 21 solution to the [Time Deposit Refactoring Kata](docs/ASSIGNMENT.md), built with Spring Boot, PostgreSQL, Spring Data JPA, Flyway, MapStruct, and Testcontainers.

The application uses a facade with explicit input and output ports. Plan-specific policies preserve the original calculator behavior and support additional plans.

| Operation | Endpoint | Result |
| --- | --- | --- |
| GET | `/api/time-deposits` | All deposits with their withdrawal history. |
| POST | `/api/time-deposits/update-balances` | One monthly interest increment for every eligible deposit; returns 204. |

## Run

Use JDK 21, Maven 3.9+, and Docker. Check that `mvn -version` reports Java 21 before starting the demo.

```sh
cd java
docker compose up -d --wait db
SPRING_PROFILES_ACTIVE=demo mvn spring-boot:run
```

The demo seeds three deposits and one historical withdrawal. The API listens on `http://localhost:8080`.

## Verify and review

From the repository root:

```sh
mvn -f java/pom.xml clean verify
```

- [Runbook, business assumptions, and architecture](java/README.md)
- [OpenAPI contract](java/openapi.yaml) and [Swagger UI instructions](java/README.md#swagger-ui)
- [AI workflow and three reusable prompts](docs/AI_WORKFLOW.md)
- [Original assignment](docs/ASSIGNMENT.md)
