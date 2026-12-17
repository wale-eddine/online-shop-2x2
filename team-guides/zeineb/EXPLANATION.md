# Zeineb Smaoui: Customer service explanation

Team: **2x2**. Assigned contribution: **`customer-service/`**. These notes describe the implemented service you are responsible for reviewing, testing, committing and explaining. Your commands are in [COMMIT.md](COMMIT.md).

## Your service's job

The customer service owns customer identity data used by the shop: id, name and email. Its internal port is **8082**, its database is **`customerdb`**, and clients use **`http://localhost:8080/api/customers`** through the gateway. Before accepting an order, Yesmine's order service asks your API whether the submitted customer exists.

Your responsibility is customer CRUD, input validation, email uniqueness and normalization, database access and HTTP errors. This service manages customer records; it does not implement login, passwords or authentication, which are outside this project's required scope.

## Your files and what they do

Java files are under `src/main/java/tn/iit/shop/customer/`.

| File | Responsibility |
|---|---|
| `CustomerApplication.java` | Starts the independent Spring Boot service. |
| `model/Customer.java` | Local JPA entity with generated id, name and unique email. |
| `dto/CustomerDTO.java` | API representation and name/email validation. |
| `repository/CustomerRepository.java` | CRUD methods and duplicate-email queries. |
| `service/CustomerService.java` | Lookup, normalization, business rules and DTO conversion. |
| `controller/CustomerController.java` | Routes HTTP requests and returns success codes. |
| `exception/ResourceNotFoundException.java` | Unknown customer id. |
| `exception/ConflictException.java` | Email already belongs to a customer. |
| `exception/ErrorResponse.java` | Common error body. |
| `exception/GlobalExceptionHandler.java` | Central HTTP error handling. |
| `src/main/resources/application.properties` | Local port, H2 and JPA settings. |
| `src/main/resources/data.sql` | Sara and Karim demo records. |

## Entity and DTO choices

`Customer` is annotated `@Entity`. The database creates its `Long id` using `@GeneratedValue(IDENTITY)`. `name` and `email` cannot be null, and the email column has a uniqueness constraint. JPA needs the empty constructor, then accesses the entity properties while loading and saving data.

`CustomerDTO` is a separate Java record with `id`, `name` and `email`. The controller exchanges DTOs rather than JPA entities, following Sessions 2 and 3. A record keeps the API type compact while supplying accessors and a constructor. `toDTO()` converts saved entities; list conversion applies it to every row.

`@NotBlank` is used on both name and email. It rejects null, empty and whitespace-only strings. `@Email` adds a format check; it does not verify that the mailbox exists or belongs to the person. The controller's `@Valid` runs these checks on create and update. The service ignores a client-provided DTO id during creation; updates use the URL id.

## Email normalization and uniqueness

Before storing data, `copy()` strips surrounding whitespace from the name and email, then lowercases the email with `Locale.ROOT`. This makes storage consistent and avoids case conversion depending on the machine's language settings.

The repository supplies `existsByEmailIgnoreCase` for creation and `existsByEmailIgnoreCaseAndIdNot` for update. A valid-looking email already used by someone else returns 409. On update, the current id is excluded so a customer can keep their own email without triggering a conflict. The database unique constraint is a second protection on the normalized stored email.

For this small application, treating emails case-insensitively is a deliberate, simple customer identity rule. Names are not unique: two people may have the same name.

## Endpoints and request flow

| Method | Gateway path | Success |
|---|---|---|
| GET | `/api/customers` | 200, customer list |
| GET | `/api/customers/{id}` | 200, one customer |
| POST | `/api/customers` | 201, created customer |
| PUT | `/api/customers/{id}` | 200, updated customer |
| DELETE | `/api/customers/{id}` | 204, empty body |

For example, Insomnia sends `POST /api/customers` with `{"name":"Ines","email":"ines@example.com"}` to gateway port 8080. The gateway forwards it to customer-service:8082. The controller validates the DTO; the service checks uniqueness, normalizes the fields and saves a new entity. The repository uses JPA/Hibernate to insert it. The controller returns the converted DTO with status 201.

`findEntity()` loads an id or throws `ResourceNotFoundException`. Reads, updates and deletes reuse this lookup, so an unknown id consistently returns 404. The service receives its repository through constructor injection. The controller handles HTTP, the service handles rules/conversion, and the repository handles storage.

## Errors and the common JSON format

`GlobalExceptionHandler` uses `@RestControllerAdvice` so controllers do not repeat error-handling code. `ResourceNotFoundException` becomes 404 and `ConflictException` becomes 409. DTO validation failures become 400 with a map of the invalid fields. Malformed JSON and incorrectly typed path values also become 400. A database integrity conflict is mapped to 409.

The body follows Session 3:

```json
{"status":404,"message":"Resource not found","errors":{}}
```

`status` agrees with the HTTP status, `message` explains the problem, and `errors` contains field-specific messages for validation failures. A successful creation returns 201; reads and updates return 200; deletion returns 204 with no body.
## H2, configuration and startup data

This service has its own in-memory H2 database. H2 was chosen because the final brief requires it and it matches the database used in class. Spring Data JPA gives the repository its CRUD methods; Hibernate maps the entity to a SQL table and generates the SQL.

`application.properties` specifies the service name, port, H2 URL and JPA settings. `ddl-auto=create-drop` creates the schema for the running application and drops it on normal shutdown. An in-memory database is also lost when the process stops. `spring.jpa.defer-datasource-initialization=true` lets Hibernate create the table before `data.sql` inserts the sample rows; `spring.sql.init.mode=always` enables SQL initialization. Data resets when this service restarts, as in the labs.

The API does not access another service's database. Its own repository is the only database access layer. `spring.jpa.open-in-view=false` keeps database access out of response rendering.

For this module the H2 URL is `jdbc:h2:mem:customerdb`. `data.sql` inserts Sara (`sara@example.com`) and Karim (`karim@example.com`) so the demo can create an order immediately.

## Contract with the order service

The order service calls `GET /api/customers/{id}` and expects JSON containing `id`, `name` and `email`. It keeps its own `CustomerInfo` class for that response. It does not import your model or read customer tables.

A successful call lets an order store `customerId` and a snapshot of `customerName`. A missing customer gives 404 and prevents the order from being saved. If customer-service is unavailable, order creation gives 503. Existing orders still have their stored customer information, so reading them does not need a call to your service. There is no database foreign key from orders to customers and no automatic cross-service delete cascade.

## Build and Docker files in this service

`pom.xml` declares Spring Web MVC, Spring Data JPA, H2 and Validation. The Spring Boot Maven plugin packages an executable jar. The module's Maven wrapper lets a teammate build it without installing a particular Maven version locally; a local build needs JDK 21 or newer.

The service's Dockerfile first builds its jar with Maven and Java 21, then copies only that executable jar into a Java 21 runtime image. This lets `docker compose up --build` build from source, including after a fresh clone with no `target` folder. The Maven cache mount saves downloaded dependencies between Docker builds. `.dockerignore` excludes local build/IDE/Git files from the build context. Wale integrates this Dockerfile through the root Compose file.

## Your Insomnia demonstration

Use **2x2 - Online Shop Tests**, **Main scenario**, with the complete deployment running. Show the seeded customers, create a customer, try the same email again → 409, send an invalid email/empty name → 400, update the customer and show an unknown id → 404. Cleanup requests delete the temporary demo data.

Point out the distinction between validation and a business conflict: an invalid email string gives 400, while a correctly formatted email already assigned to another customer gives 409. Explain that the order service depends on your customer lookup to reject orders for nonexistent customers.

## Questions to be ready for

- **Why both `@NotBlank` and `@Email`?** Presence and email format are separate checks.
- **Why lowercase/strip email?** Consistent storage makes equivalent user input behave predictably.
- **Why not make names unique?** Different people can share a name; this project uses email as its unique customer field.
- **Why no login?** The required service stores customers. Security is an optional extra and was not added.
- **Can the order service read your table?** No. It calls your HTTP API and owns a separate database.

A short opening: “My responsibility is the customer service. It manages customer records, validates and normalizes emails, prevents duplicate emails, and lets the order service verify that a customer exists.”

## Sessions 6 and 7 additions: discovery and notification consumer

You also own Customer's Eureka client configuration and RabbitMQ consumer. config/RabbitConfig declares order.exchange (durable direct exchange), order.created.queue (durable queue), its order.created binding and the Jackson JSON converter. messaging/OrderCreatedEvent is Customer's own matching event record; it does not import Order's Java classes. OrderEventListener uses @RabbitListener to receive messages, logs each received order id, and passes it to NotificationService. That service synchronizes access to an in-memory list and filters notifications by customer id. NotificationController first checks the customer exists and exposes GET /api/customers/{customerId}/notifications through the existing gateway route. Unknown customers get 404. Notifications are asynchronous historical messages, so deleting an order does not delete its notification. Restarting Customer clears the list. Include all this source/configuration in your customer-service commit. Start RabbitMQ and Eureka before testing. Use shop / shop-demo for the classroom broker.
