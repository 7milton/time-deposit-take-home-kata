# Java solution

Java 21, Spring Boot 4.1.1, Spring Data JPA, PostgreSQL, Flyway, MapStruct, and Lombok builders. The shared `TimeDeposit` class is unchanged. The original `org.ikigaidigital.TimeDepositCalculator` supports `new TimeDepositCalculator()` and preserves the `updateBalance(List<TimeDeposit>)` signature and per-call calculation behavior.

## Run locally

Requires Java 21, Maven 3.9+, and Docker. Run from `java/`:

```sh
docker compose up -d --wait db
SPRING_PROFILES_ACTIVE=demo mvn spring-boot:run
```

The demo profile inserts three deposits and one historical withdrawal when the database is empty. Each demo instance locks the deposits table before checking it, so simultaneous starts create one set of sample data. The default profile starts with an empty migrated database. PostgreSQL defaults are `localhost:5433`, database/user/password `time_deposit`; override them with `DB_URL`, `DB_USER`, and `DB_PASSWORD`.

```sh
curl -i http://localhost:8080/api/time-deposits
curl -i -X POST http://localhost:8080/api/time-deposits/update-balances
```

GET returns the deposits and their withdrawals ordered by ID. POST returns `204 No Content` after the transaction commits.

## Swagger UI

The [OpenAPI contract](openapi.yaml) describes the two application endpoints. With the demo running, launch Swagger UI in a second terminal from `java/`:

```sh
docker run --rm -p 8081:8080 -e SWAGGER_JSON=/spec/openapi.yaml \
  -v "$PWD/openapi.yaml:/spec/openapi.yaml:ro" swaggerapi/swagger-ui:v5.18.2
```

Open [Swagger UI](http://localhost:8081), expand GET or POST, then select **Try it out → Execute**. The demo profile permits the `http://localhost:8081` browser origin. The contract's `apiHost` server variable defaults to `localhost`.

## Business assumptions

- **Rates:** the assignment describes monthly interest, while the original calculator divides each rate by 12. Preserving that behavior takes precedence: each eligible call credits one-twelfth of the stated rate.
- **Eligibility:** no plan accrues during days 0–30. Basic uses 1% from day 31, student uses 3% from day 31 through day 365, and premium uses 5% from day 46. Unknown or differently cased plan names earn no interest.
- **Invocation:** every POST accrues again on the current balance. It does not advance `days`. The assignment supplies no accrual period or idempotency key, so retries are separate accruals.
- **Rounding.** The API multiplies the stored decimal balance by the plan rate and divides by 12, rounding the interest once to the nearest cent. At an exact half-cent, it takes the nearest of the two candidate cents to the starter's result. For example, a basic deposit of `18.00` on day 31 still becomes `18.01`. The public Java calculator keeps the starter's `Double` arithmetic.
- **Withdrawals:** they are historical records already reflected in `balance`. GET includes them; accrual does not deduct them again. Creating withdrawals is outside the two-endpoint scope.
- **Database naming.** Use the assignment names directly in SQL, for example `SELECT planType FROM timeDeposits` and `SELECT timeDepositId FROM withdrawals`. PostgreSQL stores these unquoted identifiers in lowercase. Flyway migration `V2` renames the original table and columns in place, preserving existing IDs, balances, and withdrawal links.
- **Access:** authentication and custom invalid-input handling are outside the assignment. Swagger CORS is enabled only by the demo profile.

## Architecture

| Package | Responsibility |
| --- | --- |
| `domain` | Calculator and interest policies, independent of Spring and persistence. |
| `application` | Transactional facade and immutable result views. |
| `application.port.in` | `TimeDepositUseCase`, implemented by the facade. |
| `application.port.out` | `TimeDepositRepository`, required by the facade. |
| `adapter.in.web` | REST controller calling the input port. |
| `adapter.out.persistence` | `JpaTimeDepositAdapter`, Spring Data repositories, entities, MapStruct mapper, and demo data. |
| `config` | Spring bean registration and demo CORS configuration. |

The Spring entry point, unchanged shared `TimeDeposit` class, and original public `TimeDepositCalculator` entry point remain in the root package. The public calculator delegates to the domain calculator with the original three policies, so existing callers can keep their imports and no-argument construction. Spring injects registered policies into the domain calculator directly. Both paths share the plan rates and eligibility rules.

The core has no dependency on adapter packages or JPA. Spring transaction annotations on the facade keep transaction management explicit without a separate decorator.

The facade loads deposits with pessimistic write locks, calculates interest, and saves balances in one transaction. A failed update rolls back the whole operation. The locks remain held until commit or rollback; they protect existing rows from competing writes. This all-deposit operation loads and locks the current rows, which suits the kata's scope. It does not deduplicate requests or prevent concurrent inserts.

Spring Data derives queries from method names. `@Lock` controls accrual locking, and `@EntityGraph` loads withdrawal history. MapStruct handles entity-to-domain and result mapping. Hibernate persists changes to the locked deposit entities when the transaction commits. Generated code stays in `target/`.

To add a plan, implement `InterestPolicy` and register it as a Spring bean. Each policy normally matches a distinct plan name. If policies intentionally overlap, set their order explicitly with Spring's `@Order`: the first match wins, including when it returns zero. The calculator, facade, and persistence adapter need no plan-specific edits.

## Verification

From the repository root:

```sh
mvn -f java/pom.xml clean verify
npx --yes @redocly/cli@1.34.5 lint java/openapi.yaml --config .redocly.yaml
```

The Java check requires Docker and builds the executable JAR. The tests use real PostgreSQL through Testcontainers and in-memory ports for the application test.

On 2026-11-30 all **53 tests passed** with Java 21 and PostgreSQL Testcontainers. The suite includes 21 domain calculator cases, 3 public-API compatibility tests, 1 facade test, 23 database/API tests, 1 schema migration test, and 4 demo-profile tests. The HTTP tests cover repeated accrual, rollback, locking, large balances, half-cent rounding across all three plans, and withdrawal amounts with cents. They also check that GET returns an empty JSON array for an empty database and a JSON integer for `days`. Two concurrent demo initializers on an empty database produce three deposits and one withdrawal. OpenAPI lint passed.

Mutation checks in temporary source copies confirmed that the assertions catch early interest accrual, incorrect plan names, changes in rounding, and incorrect JSON types.

The [AI workflow](../docs/AI_WORKFLOW.md) records the tools, repository instructions, and three prompts for reproducing the development stages.

## CI and artifact delivery

The [CI workflow](../.github/workflows/ci.yml) runs on pushes to `main`, pull requests targeting `main`, and manual dispatches. It uses an Ubuntu runner with Java 21, Maven dependency caching, and Node.js 22 for the pinned OpenAPI linter. Testcontainers starts its own PostgreSQL instances using the runner's Docker daemon.

Each run executes `mvn --batch-mode --no-transfer-progress -f java/pom.xml clean verify` and the OpenAPI lint command above. Available Surefire reports are uploaded even when verification fails and retained for 14 days. The executable JAR is uploaded only after all preceding steps succeed and retained for 30 days under `time-deposit-<commit-sha>`.

After pushing the workflow to your fork, open **Actions → CI** to inspect a run or select **Run workflow**. Download reports or the JAR archive from the run's **Artifacts** section. Extract the JAR, start PostgreSQL using the local setup instructions, then run:

```sh
SPRING_PROFILES_ACTIVE=demo java -jar time-deposit-kata-1.0-SNAPSHOT.jar
```

Delivery stops at the downloadable JAR; hosting and automatic deployment are not configured. The workflow uses read-only repository permissions and actions pinned to commit SHAs. It requires no custom secrets.
