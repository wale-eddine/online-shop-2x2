# Wale Eddine Djemel: Gateway and Docker integration explanation

Team: **2x2**. Assigned contribution: **gateway, deployment integration, shared project setup, documentation and test collections**. These notes describe the implemented work you are responsible for reviewing, testing, committing and presenting. Your Git workflow is in [COMMIT.md](COMMIT.md).

## Your responsibility in the application

The online shop has three business services and one gateway. Your gateway gives clients one public address: **http://localhost:8080**. It forwards product, customer and order requests to the service that owns them. Your Docker Compose file starts all four applications together and connects them by container hostnames.

The business services keep their own models, repositories and H2 databases. The gateway has no business database: it routes requests and handles gateway-level failures. Your integration work connects the services without merging their data or source models.

## Your files and their roles

| Path | Responsibility |
|---|---|
| `gateway/src/main/java/tn/iit/shop/gateway/GatewayApplication.java` | Starts the gateway Spring Boot app. |
| `gateway/src/main/resources/application.yml` | Three routes, public port and HTTP timeouts. |
| `gateway/src/main/java/tn/iit/shop/gateway/exception/GlobalExceptionHandler.java` | Common JSON for a missing route or unreachable backend. |
| `gateway/pom.xml`, wrapper and `.mvn/` | Independent gateway build and dependencies. |
| `gateway/Dockerfile`, `.dockerignore` | Build and package the gateway container. |
| Root `docker-compose.yml` | Four service builds, internal URLs, startup dependencies and public port. |
| Root `pom.xml` | Maven aggregator listing all four independent modules. |
| Root Maven wrapper and `.mvn/` | One command to build all modules. |
| `.run/` | IntelliJ Application run configurations. |
| `insomnia/Online-Shop.insomnia.json` | Native Insomnia requests, variables and assertions. |
| `postman/Online-Shop.postman_collection.json` | Collection export retained for the brief's submission requirement. |
| `.gitignore` | Excludes generated build/IDE files. |
| `README.md`, `COMMIT-GUIDE.md`, `team-guides/wale/` | Shared usage, ownership, integration and your personal notes. |

The other members own their service Dockerfiles. You own how Compose builds and connects them.

## Gateway routes and why Web MVC was chosen

`gateway/pom.xml` uses Spring Cloud Gateway Server Web MVC, matching Session 5. The gateway is configured in YAML because a list of routes is readable as structured data. No controller for products/customers/orders is reimplemented here.

Each route has an id, a URI and a path predicate:

| Incoming path | Route id | Local default destination | Docker destination |
|---|---|---|---|
| `/api/products/**` | product-service | localhost:8081 | product-service:8081 |
| `/api/customers/**` | customer-service | localhost:8082 | customer-service:8082 |
| `/api/orders/**` | order-service | localhost:8083 | order-service:8083 |

A path predicate decides whether the request matches. The URI chooses the destination. `/**` includes nested resource paths such as `/api/products/1`; the whole path is forwarded, since the backend uses the same `/api/...` convention. There is no prefix-stripping rule.

URIs use environment placeholders such as `${PRODUCT_SERVICE_URL:http://localhost:8081}`. The default supports IDE runs; Compose supplies the container address. This is the same configurable-address pattern used in the labs. Eureka, Config Server, messaging and security were not needed for the chosen required scope, so the integration uses the direct configurable HTTP routes of Session 5.

## Follow one order request

1. Insomnia sends `POST http://localhost:8080/api/orders`.
2. The gateway matches the order route and forwards the body to order-service:8083.
3. The order service validates it, calls customer-service and product-service through OpenFeign, calculates and saves the order.
4. The order service returns 201 and the DTO; the gateway forwards that response to Insomnia.

The client talks to the gateway. Calls between business services are internal and can go directly to the owning service, as in Session 4. The gateway does not calculate totals, validate customer emails or query H2 databases.

## Error responses and timeouts

Business-service errors pass back through the gateway, preserving the intended status and JSON body. The gateway also needs to answer its own failures consistently. Its `@RestControllerAdvice` maps `RestClientException` to 503 when a requested backend cannot be reached, and `NoResourceFoundException` to 404 for an unknown route. Its body uses the same `status`, `message`, `errors` fields as Session 3.

`spring.http.clients.connect-timeout=2s` and `read-timeout=5s` bound the gateway's backend waits. This matters during the stopped-service demo: an unreachable container should produce a clean failure instead of leaving a request waiting for a long default timeout. The order service separately configures Feign timeouts; those belong to Yesmine's service.

## Compose: networks, ports and startup

The root Compose file defines exactly product-service, customer-service, order-service and gateway. Each `build` points at that module's Dockerfile. Compose creates a default network, and its service names become DNS hostnames on that network.

Only gateway has `ports: ["8080:8080"]`: host port 8080 forwards to gateway container port 8080. The business ports are available inside the network but are not published on the host. `EXPOSE` in a Dockerfile documents a port; it does not publish that port by itself.

Inside the order container, localhost would refer to the order container itself, not the product container. That is why Compose supplies `http://product-service:8081` and `http://customer-service:8082`. It also supplies all three backend URLs to the gateway.

`depends_on` starts product/customer containers before order, then starts the gateway after its backends. It orders container startup, but does not wait for each Spring application to be ready. Wait for the startup logs before running the tests, as the README explains.

H2 runs inside each business-service JVM, so Compose needs no separate database container or volume. Each service's in-memory data resets when that service restarts. Restarting product-service restores its seed products; it does not erase orders or customers in the other running JVMs.

## Dockerfile design

All four Dockerfiles follow the same build pattern:

1. Start with a Maven image containing Java 21.
2. Copy the module POM and sources, then run Maven to package an executable Spring Boot jar.
3. Start a Java 21 runtime stage and copy only that jar into `/app/app.jar`.
4. Run it with `java -jar app.jar`.

The build is performed inside Docker, so a fresh clone can use `docker compose up --build` without locally prebuilding jars. The runtime stage does not need Maven or the source tree. A BuildKit Maven cache mount reuses downloaded dependencies and uses a shared lock while builds access that cache. `.dockerignore` keeps local `target`, `.idea` and `.git` data out of build contexts.

The build uses `-DskipTests`; the project has no optional unit-test suite. API behavior is checked through the saved request collections. This flag does not mean the API requests were skipped in integration verification.

## Maven, Java and IntelliJ choices

The brief's Java convention is JDK 21+. The POMs target Java 21, matching the Docker runtime. Product/customer need Spring Boot's normal Web MVC/JPA/H2/Validation dependencies. Order and gateway also need Spring Cloud. Spring Boot 4.2.0 and Spring Cloud 2026.0.0 are a matching pair, as listed in the [Spring Cloud train reference](https://docs.spring.io/spring-cloud-release/reference/index.html).

The root POM has `packaging=pom` and lists modules. It is an aggregator, not a shared business service or a parent that replaces the modules' Spring Boot parents. Each module still has its own POM and can build independently. The root wrapper builds all modules with `./mvnw clean package`, and opening the root POM imports them together in IntelliJ. `.run/` provides one Application configuration per module.

`.gitignore` excludes `target/`, `.idea/`, `*.iml` and `.DS_Store`, including nested build/IDE directories. `.mvn/` and `.run/` are intentional portable project setup and should be committed.

## Insomnia and the exam demo

The native collection is named **2x2 - Online Shop Tests**. Base Environment defines `gateway=http://localhost:8080`; pre-request scripts generate unique demo product/email values. After-response scripts save customer/product/order ids for later requests and assert statuses, the error shape, the computed order total and the customer-name snapshot.

**Main scenario** has 23 requests and 36 assertions. It covers CRUD, order creation via both Feign clients, validation, unknown ids, conflicts and cleanup. Run the folder in order. **Manual 503 demo** has two requests and three assertions: stop product-service first, create an order expecting 503, then list orders expecting 200. Restart product-service afterward. These 39 assertions passed directly in Insomnia during preparation.

For the live demo:

```sh
docker compose up --build
# Wait for all applications, then run Main scenario in Insomnia.
docker compose stop product-service
# Run Manual 503 demo in Insomnia.
docker compose start product-service
```

Show `docker compose ps` to demonstrate that only port 8080 is published. Use `docker compose logs <service>` to explain a startup issue. `docker compose down` stops this deployment. Before submission, stop the old copy, clone the actual GitHub repository into a new folder and run the same startup/test flow there.

## GitHub integration and what to explain

Start with the shared documentation/ignore rules and all personal guides. Let Fedy, Zeineb and Yesmine add their reviewed service folders through their own feature branches and accounts. You can push the gateway/Docker branch while they work; merge the three services from main into that branch and verify the full application before merging your integration PR. Your [commit guide](COMMIT.md) lists the exact paths, real repository URL and ready-to-use commit messages.

Be ready to explain the difference between a gateway and a business service, why only 8080 is public, why Docker URLs use service names, why `depends_on` is not a readiness check, and why each service keeps its own database. The scope is the required backend; a browser at the gateway root is not an online shop frontend.

A short opening: “My responsibility is the API gateway and deployment integration. I route all client requests through one public port, connect the four applications with Docker Compose, maintain the shared build setup, and verify the end-to-end scenario and failure cases in Insomnia.”
