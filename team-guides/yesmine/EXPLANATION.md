# Yesmine BesBes: Order service explanation

Team: **2x2**. Assigned contribution: **`order-service/`**. These notes explain the actual implementation assigned to you for review, testing, commits and presentation. Your Git commands are in [COMMIT.md](COMMIT.md).

## Your service's job

The order service accepts orders only after checking the customer and obtaining each product's current price over HTTP. It calculates the total and owns the saved order history. Its internal port is **8083**, its database is **`orderdb`**, and clients use **`http://localhost:8080/api/orders`** through the gateway.

This is the main inter-service scenario from Session 4, adapted from a loan checking a book to an order checking a customer and reading product prices. Your service is the HTTP client of Zeineb's customer service and Fedy's product service.

## Your files

Java files are under `src/main/java/tn/iit/shop/order/`.

| File or group | Responsibility |
|---|---|
| `OrderApplication.java` | Starts Spring Boot; `@EnableFeignClients` enables Feign interfaces. |
| `model/ShopOrder.java` | Order header: customer snapshot, total, item list. |
| `model/OrderItem.java` | Product snapshot, unit price, quantity and subtotal. |
| `dto/OrderRequest.java`, `OrderItemRequest.java` | Validated input; no client-controlled prices or totals. |
| `dto/OrderDTO.java`, `OrderItemDTO.java` | Response representation of the saved order. |
| `client/CustomerClient.java`, `ProductClient.java` | Declarative HTTP GET calls to the other services. |
| `client/CustomerInfo.java`, `ProductInfo.java` | Local representations of remote JSON responses. |
| `repository/OrderRepository.java` | JPA access to the service's own orders. |
| `service/OrderService.java` | Remote checks, totals, persistence and DTO conversion. |
| `controller/OrderController.java` | Create/list/get/delete endpoints and success codes. |
| `exception/` | Not-found/conflict exceptions, common error body and global handler. |
| `src/main/resources/application.properties` | Port, H2, remote URLs and Feign timeouts. |

## Input and validation

A request contains only the customer id and product ids/quantities:

```json
{"customerId":1,"items":[{"productId":1,"quantity":2},{"productId":2,"quantity":1}]}
```

`OrderRequest` requires a non-null positive customer id and a nonempty items list. Each list element must be non-null and is validated with `@Valid`. `OrderItemRequest` requires a non-null positive product id and a non-null quantity of at least 1. Quantity uses `Integer`, so an omitted value can be distinguished from a number. The controller uses `@Valid @RequestBody` to validate before creating an order.

The request has no price, subtotal, total, customer name or product name fields. These values come from trusted service responses or server calculations. The caller therefore cannot submit a cheap price for an expensive product.

## Creation, step by step

1. `OrderController` accepts and validates the request.
2. `OrderService.create()` calls `CustomerClient.findById(customerId)` to establish that the customer exists.
3. It creates a local `ShopOrder` and copies the returned customer id/name.
4. A `HashSet<Long>` records seen product ids. Repeating a product in two lines throws `ConflictException` → 409; the client should increase that line's quantity instead.
5. For each line, `ProductClient.findById(productId)` retrieves the current product id, name and price.
6. It creates an `OrderItem`, saves the unit price, computes `subtotal = price × quantity`, and adds that subtotal to the total.
7. It links the item to its order with `addItem()`, sets the order total and saves the order through JPA.
8. The service converts the saved entities into DTOs, and the controller returns 201.

For the seed data, two Keyboards at 80.00 and one Mouse at 35.00 give `2 × 80 + 35 = 195.00`. `BigDecimal` is used for prices, subtotals and total to keep arithmetic decimal. Order money columns explicitly use precision 19 and scale 2.

No order is saved before the required customer/product lookups succeed. The service does not mutate the customer or product service, so there is no remote update to undo if an order fails.

## OpenFeign and failure handling

Each client has `@FeignClient` with a service name and no fixed URL. Its `@GetMapping` and `@PathVariable` describe the HTTP request that Feign sends. Spring generates the implementation; you do not write HTTP transport code.

The customer endpoint is `/api/customers/{id}` and the product endpoint is `/api/products/{id}`. `CustomerInfo` and `ProductInfo` are copies of the expected JSON shape inside your own project, not shared entity classes.

The `findCustomer()` and `findProduct()` helpers catch `FeignException.NotFound` and throw your own `ResourceNotFoundException`, preserving a clean 404 for a missing remote resource. Other Feign failures propagate to the global handler and return 503. The service's Feign configuration uses a 2000 ms connection timeout and 3000 ms read timeout so calls have bounded waits.

EUREKA_URL defaults to http://localhost:8761/eureka/ for an IDE run. Docker uses http://eureka-server:8761/eureka/. Spring Cloud LoadBalancer resolves customer-service and product-service through Eureka. The Java clients do not need the remote host/port in their annotation.

## Local relationship, database and transactions

`ShopOrder` maps to `shop_order`, avoiding the SQL keyword `ORDER` as a table name. It has a one-to-many relationship to `OrderItem`; `mappedBy="order"` points to the `OrderItem.order` field. `OrderItem` owns the foreign key through `@ManyToOne` and `@JoinColumn(name="order_id")`.

`cascade=ALL` saves/deletes owned items with the order, and `orphanRemoval=true` removes items detached from that order's list. `addItem()` sets both Java sides of the relationship. `@OrderBy("id ASC")` gives a stable saved-item order. This is a Session 3 relationship entirely within your database.

Customer and product references are ordinary ids, not `@ManyToOne` relations: those records belong to other databases. There are no shared tables or cross-service foreign keys.

`OrderRepository` extends `JpaRepository<ShopOrder, Long>`. `OrderService` uses `@Transactional` so local order/item changes form one database transaction. Reads use `readOnly=true`; DTO conversion occurs while the transaction is open, so the lazy item association can be read with `open-in-view=false`. This transaction does not include remote services or make their prices immutable during a network call.

The database URL is `jdbc:h2:mem:orderdb`. It is independent from productdb/customerdb and resets on restart. Orders start empty; they are created by the demo. No `data.sql` is used for this service.

## Snapshots and independence when reading

Orders store customer name, product names and unit prices as snapshots. Later price/name changes do not rewrite the order history. `findAll()` and `findById()` read only local data; they do not call Feign. That is why saved orders still load when a dependency is stopped. It also means a renamed customer/product can appear under its old name on an old order.

Response DTOs avoid serializing the bidirectional JPA relationship, which would otherwise expose persistence details and risk recursive JSON. Deleting an order removes its local items; it does not delete customers/products.

## HTTP contract and errors

| Method | Gateway path | Result |
|---|---|---|
| POST | `/api/orders` | 201, computed and saved order |
| GET | `/api/orders` | 200, order list |
| GET | `/api/orders/{id}` | 200, one order; 404 if unknown |
| DELETE | `/api/orders/{id}` | 204; 404 if unknown |

There is no general order update endpoint, matching the simple create/read/delete workflow of the Session 4 loan service. `ResourceNotFoundException` is used for missing local or remote resources, and `ConflictException` for repeated product lines. `GlobalExceptionHandler` also handles validation/malformed JSON/type errors as 400, database conflicts as 409, and Feign failures as 503. The JSON body always uses `status`, `message` and `errors` for these handled cases.

## Build and Docker

The POM includes Web MVC, JPA, H2, Validation and OpenFeign, with the matching Spring Cloud BOM managing Cloud versions. The module remains independently buildable. Its Dockerfile builds the executable jar with Maven/Java 21 and copies it into a Java 21 runtime image. Wale supplies the cross-container URLs through Compose.

## Your demonstration and questions

Use the full **Main scenario** in Insomnia to show a created customer/product, order creation, the remotely obtained price, the correct total and the saved order response. Show invalid quantity → 400, missing remote id → 404, and repeated product line → 409. Then run **Manual 503 demo** with product-service stopped, show the 503 and the successful existing-order list, and restart the service.

Be ready to explain why prices are read from products, why DTOs exclude input prices, why snapshots are saved, why a local JPA relationship is allowed but a cross-service one is not, and why `@Transactional` covers the local database only.

A short opening: “My responsibility is the order service. It verifies the customer and reads product prices with OpenFeign, calculates totals, saves an order and its items in its own H2 database, and converts remote failures into clean HTTP errors.”

## Sessions 6 and 7 additions: discovery and order publisher

You also own Order's Eureka client and RabbitMQ publisher. The Feign interfaces now use name="customer-service" and name="product-service" without url, so Spring Cloud LoadBalancer asks Eureka for instances. Include discovery and RabbitMQ dependencies/configuration in your service commit. OrderService saves the order and publishes a local Spring OrderCreatedEvent containing orderId, customerId, customerName and total. messaging/OrderEventPublisher uses @TransactionalEventListener (AFTER_COMMIT by default) to send the JSON to order.exchange with order.created. A failed validation, missing remote record, duplicate line or rolled-back transaction emits no successful-order event. RabbitConfig declares the exchange, durable queue/binding and JSON converter, matching Customer's declarations. If the broker is down, AmqpException is logged and the committed order still returns 201; this lab design does not replay lost events. Customer owns the consumer. Start RabbitMQ and Eureka before testing; verify an order id appears in GET /api/customers/{id}/notifications shortly after a successful POST /api/orders.
