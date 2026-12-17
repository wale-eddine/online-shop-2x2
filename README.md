# Online Shop

Final project for Development of Distributed Applications. Three independent business services with their own H2 databases and one Spring Cloud Gateway, following Sessions 2–5.

## Team

Team name: **2x2**.

Repository: [https://github.com/wale-eddine/online-shop-2x2](https://github.com/wale-eddine/online-shop-2x2) (private).

Members: Wale Eddine Djemel, Fedy Ammous, Yesmine BesBes, Zeineb Smaoui.

| Service | Owner | Internal port | Main endpoints | Calls |
|---|---|---|---|---|
| product-service | Fedy Ammous | 8081 | `/api/products`, `/api/products/{id}` | None |
| customer-service | Zeineb Smaoui | 8082 | `/api/customers`, `/api/customers/{id}` | None |
| order-service | Yesmine BesBes | 8083 | `/api/orders`, `/api/orders/{id}` | customer-service, product-service |
| gateway | Wale Eddine Djemel | 8080 | All `/api/...` routes | Routes to the three services |

Wale Eddine Djemel also manages Docker Compose and this README. Every member must understand and explain their own service.

## GitHub collaboration: start here

Read [COMMIT-ORDER.md](COMMIT-ORDER.md) before committing. This initial main branch contains shared documentation only. Fedy, Zeineb and Yesmine add their own services in parallel; Wale merges the gateway/Docker integration after those service PRs. The complete run instructions below apply once all four services are integrated. Use the full project ZIP in Drive to run the complete application meanwhile.

For detailed IntelliJ setup and Insomnia steps, see [RUN-IN-INTELLIJ.md](RUN-IN-INTELLIJ.md). Each member's ready commit messages and assigned paths are linked in [COMMIT-GUIDE.md](COMMIT-GUIDE.md).

## Run

Install and start Docker Desktop. From this folder:

```sh
docker compose up --build
```

The Dockerfiles build the jars with Maven and Java 21, so a fresh clone needs no local Java installation or prebuilt `target` folders. Allow time for the first image and dependency downloads, then wait for all four applications to start. Subsequent starts use `docker compose up`.

Only the gateway is published: **http://localhost:8080**. Business service ports are internal to Docker. All client requests below go through the gateway.

```sh
docker compose ps
docker compose down
```

Each service owns a separate in-memory H2 database (`productdb`, `customerdb`, `orderdb`). Restarting a business service resets its data. Products and customers are seeded from `data.sql`; orders start empty.

## API

Products and customers support `POST`, `GET` (list and by id), `PUT /{id}`, and `DELETE /{id}`. Orders support `POST`, `GET` (list and by id), and `DELETE /{id}`, as with the loan service in Session 4.

| Request | Body or result |
|---|---|
| `GET /api/products` | Seeded products: Keyboard (80.00), Mouse (35.00), Monitor (450.00) |
| `POST /api/products` | `{"name":"Headset","price":120.00}` |
| `POST /api/customers` | `{"name":"Ines","email":"ines@example.com"}` |
| `POST /api/orders` | `{"customerId":1,"items":[{"productId":1,"quantity":2},{"productId":2,"quantity":1}]}` |
| `GET /api/orders/{id}` | Order with customer name, product names, quantities, saved unit prices, subtotals and total |

For the order example, the total is `2 × 80 + 35 = 195`. The order service verifies the customer, then asks the product service for each price through OpenFeign. The client cannot choose prices or totals. Names and prices are saved as snapshots, so reading an existing order needs no remote call. Only ids cross service boundaries; there are no shared tables or Java model dependencies. The order and its items use a local JPA one-to-many relation.

Success statuses: GET/PUT 200, POST 201, DELETE 204. Errors use the Session 3 format:

```json
{"status":400,"message":"Validation failed","errors":{"name":"Name is required"}}
```

`errors` is empty for non-validation errors. Invalid input/malformed JSON gives 400, unknown ids give 404, duplicate product names/customer emails give 409, and duplicate product lines in an order give 409 (use quantity instead). If a required service is unavailable, creating an order gives 503. All controllers exchange DTOs, and every business service has a global exception handler.

## Insomnia and exam demo

In Insomnia, choose **Import → File** and select `insomnia/Online-Shop.insomnia.json`. Open **2x2 - Online Shop Tests** and use **Base Environment**. The `gateway` variable defaults to `http://localhost:8080`.

1. Start all containers with `docker compose up`.
2. Run the **Main scenario** folder in numbered order (or select that folder in the Collection Runner). It creates a customer and a product, updates them, creates and reads an order, checks 400/404/409 responses, and removes its test data. All requests use the gateway.
3. Show the 503 case:

   ```sh
   docker compose stop product-service
   ```

   Run the **Manual 503 demo** folder. Creating an order answers 503; listing existing orders still answers 200.

   ```sh
   docker compose start product-service
   ```

4. Each member explains their service, its layers, DTOs, validation, repository and HTTP contract.

## IntelliJ

Open the root `pom.xml` as a Maven project and use JDK 21 or newer. Each service has its own `pom.xml` and `main` class. For an IDE run, start ProductApplication (8081), CustomerApplication (8082), OrderApplication (8083), then GatewayApplication (8080). Their default URLs work locally. Stop IDE copies before running Docker to free port 8080.

Build all jars locally with `./mvnw clean package` (Windows: `mvnw.cmd clean package`). Docker builds use the same POMs. Spring Boot 4.2.0 and Spring Cloud 2026.0.0 are a compatible pair: https://docs.spring.io/spring-cloud-release/reference/index.html.

## Submission

See [the personal team guides](COMMIT-GUIDE.md): each member has their own commit instructions and a separate explanation of their service, code and design choices.

Use the shared repository linked above for these service folders, Dockerfiles, Compose file, README and test collections. The Postman export is also retained in `postman/` for the final brief's submission requirement; use the `insomnia/` export for your tests. Each member commits their own work under their own name. Work on branches and merge working services into `main`. Before the demo, clone into a new folder and run `docker compose up` there. Submit the repository link on Google Classroom. Real contribution history and submission must be supplied by the team.
