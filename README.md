# Online Shop

Final project for Development of Distributed Applications. Three independent business services with their own H2 databases, one Spring Cloud Gateway, a Eureka registry, and RabbitMQ, following Sessions 2–7, including Eureka discovery and RabbitMQ messaging.

## Team

Team name: **2x2**.

Repository: [https://github.com/wale-eddine/online-shop-2x2](https://github.com/wale-eddine/online-shop-2x2) (private).

Members: Wale Eddine Djemel, Fedy Ammous, Yesmine BesBes, Zeineb Smaoui.

| Service | Owner | Internal port | Main endpoints | Calls |
|---|---|---|---|---|
| product-service | Fedy Ammous | 8081 | `/api/products`, `/api/products/{id}` | None |
| customer-service | Zeineb Smaoui | 8082 | `/api/customers`, `/api/customers/{id}` | None |
| order-service | Yesmine BesBes | 8083 | `/api/orders`, `/api/orders/{id}` | customer-service, product-service |
| gateway | Wale Eddine Djemel | 8080 | All `/api/...` routes | Finds the three services through Eureka |
| eureka-server | Wale Eddine Djemel | 8761 | Registry dashboard | Registers gateway and three business services |
| rabbitmq | Wale: Docker; Yesmine: publisher; Zeineb: consumer | 5672 / 15672 | Broker / management dashboard | Order → Customer notifications |

Wale Eddine Djemel also manages Docker Compose and this README. Every member must understand and explain their own service.

## Team workflow

Personal commit guides and implementation explanations are distributed in each member's folder on [Team 2x2 Drive](https://drive.google.com/drive/u/2/folders/10EkT7HXin-4SAMBsiQmIbJ0nhLYKqPUd). Download your assigned package and follow its COMMIT.md. These personal instructions are not stored in this repository.

Fedy, Zeineb and Yesmine contribute their own service folders on separate branches in any order. Wale integrates the gateway, Eureka, Docker/RabbitMQ setup and test collections after the three service PRs are merged. Each person reviews and tests their contribution and commits using their own GitHub account. The initial main contains shared project documentation; the complete app runs from main after integration. The full project ZIP in Drive is available for rehearsal meanwhile.

See [RUN-IN-INTELLIJ.md](RUN-IN-INTELLIJ.md) for IntelliJ setup and Insomnia tests.

## Run

Install and start Docker Desktop. From this folder:

```sh
docker compose up --build
```

The Dockerfiles build the jars with Maven and Java 21, so a fresh clone needs no local Java installation or prebuilt `target` folders. Allow time for the first image and dependency downloads, then wait for the registry and all four applications to start. Allow discovery registration/fetching to settle before requests; the Eureka dashboard must show PRODUCT-SERVICE, CUSTOMER-SERVICE, ORDER-SERVICE and GATEWAY as UP. Subsequent starts use `docker compose up`.

The public API is **http://localhost:8080**. Business HTTP ports remain internal to Docker. Eureka is available at **http://localhost:8761** and RabbitMQ management at **http://localhost:15672** (username `shop`, password `shop-demo`, classroom credentials). RabbitMQ AMQP port 5672 is published on localhost for direct IntelliJ runs. All client requests below go through the gateway.

```sh
docker compose ps
docker compose down
```

Each service owns a separate in-memory H2 database (`productdb`, `customerdb`, `orderdb`). Restarting a business service resets its data. Products and customers are seeded from `data.sql`; orders start empty.

## Eureka and RabbitMQ (Sessions 6 and 7)

The gateway routes use `lb://product-service`, `lb://customer-service`, and `lb://order-service`. The Feign clients declare only their service names; they no longer configure fixed product/customer URLs. Each client registers in Eureka and fetches its registry. `EUREKA_URL` defaults to localhost in IntelliJ and points to `eureka-server` in Compose. The short renewal/eviction settings and disabled self-preservation are for the classroom stop/restart demo; disappearance from the dashboard is eventually consistent.

After an order database transaction commits, OrderEventPublisher sends an `OrderCreatedEvent` JSON message to the durable direct exchange `order.exchange`, routing key `order.created`. The durable queue `order.created.queue` is bound to that key. Customer's `@RabbitListener` consumes it and keeps notifications in an in-memory list, adapting the Session 7 listener to the existing customer service. There is no extra notification microservice. Each service owns its own event class with matching JSON fields and its own identical exchange/queue/binding declaration.

`GET /api/customers/{id}/notifications` through the gateway lists the customer's received order notifications, or 404 for an unknown customer. Delivery is asynchronous: retry the GET briefly until the order id appears. The list resets when Customer restarts, just like the lab's notification list. A saved order's notification remains a historical snapshot after that order is deleted.

For the queue demo, let Customer start and declare its queue, then stop Customer. Feign prevents creating NEW orders for an unavailable customer, so publish a demonstration JSON message from the RabbitMQ exchange UI (`orderId`, `customerId`, `customerName`, `total`) while Customer is stopped. Observe Ready increase on the queue, restart Customer, and observe it consume the message. This is a manually injected demo event, not a new persisted order. Do not change queue declarations during the demo.

For a broker-down demo, stop RabbitMQ after all services have started and create an order with existing customer/product ids. It still returns 201; the publisher logs a warning and the notification is lost, as in Session 7. Restart RabbitMQ afterward and allow its health check and client reconnection/DNS cache refresh to settle before expecting new events. This simple lab publisher has no automatic replay or transactional outbox, and the in-memory consumer is not a permanent audit store.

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

1. Start all containers with `docker compose up`, then wait for the four clients to be UP in Eureka.
2. Run the **Main scenario** folder in numbered order (or select that folder in the Collection Runner). It creates a customer and a product, updates them, creates and reads an order, checks 400/404/409 responses, and removes its test data. All requests use the gateway.
3. Show the 503 case:

   ```sh
   docker compose stop product-service
   ```

   Wait until a request sees the stopped service as unavailable, then run the **Manual 503 demo** folder. Creating an order answers 503; listing existing orders still answers 200.

   ```sh
   docker compose start product-service
   ```

4. Each member explains their service, its layers, DTOs, validation, repository and HTTP contract.

## IntelliJ

Open the root `pom.xml` as a Maven project and use JDK 21 or newer. Start RabbitMQ and Eureka first. Each service has its own `pom.xml` and `main` class. For an IDE run, start RabbitMQ with `docker compose up -d rabbitmq`, then run EurekaServerApplication (8761), ProductApplication (8081), CustomerApplication (8082), OrderApplication (8083), then GatewayApplication (8080). Wait for all four clients to be UP in Eureka. Eureka resolves their service names locally. Stop IDE copies before running Docker to free port 8080.

Build all jars locally with `./mvnw clean package` (Windows: `mvnw.cmd clean package`). Docker builds use the same POMs. Spring Boot 4.2.0 and Spring Cloud 2026.0.0 are a compatible pair: https://docs.spring.io/spring-cloud-release/reference/index.html.

## Submission

Each member uses their personal commit guide and implementation explanation from the shared Drive folder. The repository contains project source, deployment files and usage documentation.

Use the shared repository linked above for these service folders, Dockerfiles, Compose file, README and test collections. The Postman export is also retained in `postman/` for the final brief's submission requirement; use the `insomnia/` export for your tests. Each member commits their own work under their own name. Work on branches and merge working services into `main`. Before the demo, clone into a new folder and run `docker compose up` there. Submit the repository link on Google Classroom. Real contribution history and submission must be supplied by the team.

## View the actual H2 databases in your browser

Start the complete system and wait for the three business services and Gateway to show UP in Eureka. These pages go through Gateway port 8080, for Docker and IntelliJ alike. Business-service HTTP ports do not need to be published.

| Database | Browser link | JDBC URL | SQL to inspect tables |
|---|---|---|---|
| Product | http://localhost:8080/h2/product/ | `jdbc:h2:mem:productdb` | `SELECT * FROM PRODUCT;` |
| Customer | http://localhost:8080/h2/customer/ | `jdbc:h2:mem:customerdb` | `SELECT * FROM CUSTOMER;` |
| Order | http://localhost:8080/h2/order/ | `jdbc:h2:mem:orderdb` | `SELECT * FROM SHOP_ORDER;` and `SELECT * FROM ORDER_ITEM;` |

1. Open the link with its trailing slash.
2. Driver Class: `org.h2.Driver`.
3. Replace the login page's suggested JDBC URL with the exact URL in the table. Do not use `jdbc:h2:~/test`; that is a different database.
4. User Name: `sa`. Leave Password empty.
5. Click **Connect**. Click a table in the left panel or enter its SELECT statement and click **Run**.
6. Create an order using Insomnia through `http://localhost:8080/api/orders`, then run the SELECT again to see the saved order and items.
7. Use **Disconnect** when finished. Use Insomnia for create/update/delete demonstrations; the console is for inspecting the tables.

Each console is hosted inside its service's JVM, so it connects to that service's actual in-memory database. The gateway forwards its own distinct console path unchanged. Restarting a business service clears its in-memory data and requires reconnecting its console. Order tables are empty until an order is created. These local classroom consoles are enabled with Spring Boot's `spring-boot-h2console` module and the `spring.h2.console` settings. Allowing the proxied console connection is needed because Gateway connects to another process/container. The gateway binds to localhost for IntelliJ; Compose binds host port 8080 to 127.0.0.1 and sets SERVER_ADDRESS=0.0.0.0 inside the container. Keep this classroom setup local.
