# Fedy Ammous: Product service explanation

Team: **2x2**. Assigned contribution: **`product-service/`**. These notes describe the current code you are responsible for reviewing, testing, committing and explaining. Your commands are in [COMMIT.md](COMMIT.md).

## Your service's job

The product service owns the shop catalog: a product has an id, a name and a price. Its internal port is **8081**, its database is **`productdb`**, and clients use **`http://localhost:8080/api/products`** through Wale's gateway. Yesmine's order service calls your product API through OpenFeign to obtain the price of each ordered product.

You own product data, validation, CRUD, persistence, service errors and your module's build/Docker files. Order calculation belongs to the order service, so the product service does not calculate order totals or access order tables.

## Your files and what they do

Java files are under `src/main/java/tn/iit/shop/product/`.

| File | Responsibility |
|---|---|
| `ProductApplication.java` | Starts Spring Boot and component scanning. |
| `model/Product.java` | JPA entity for the local product table. |
| `dto/ProductDTO.java` | API request/response shape and input validation. |
| `repository/ProductRepository.java` | CRUD persistence and duplicate-name queries. |
| `service/ProductService.java` | Business rules, entity lookup and DTO conversion. |
| `controller/ProductController.java` | HTTP mappings and success status codes. |
| `exception/ResourceNotFoundException.java` | Signals an unknown product id. |
| `exception/ConflictException.java` | Signals a duplicate product name. |
| `exception/ErrorResponse.java` | Common `status`, `message`, `errors` body. |
| `exception/GlobalExceptionHandler.java` | Converts exceptions to HTTP responses. |
| `src/main/resources/application.properties` | Port, H2 and JPA configuration. |
| `src/main/resources/data.sql` | Keyboard, Mouse and Monitor sample data. |

## Entity, DTO and validation choices

`Product` has a generated `Long id`, `String name` and `BigDecimal price`. `@Entity` makes it persistent; `@Id` and `@GeneratedValue(IDENTITY)` let the database allocate ids. The name column is non-null and unique, and the price column is non-null. The empty constructor is required for JPA to instantiate entities.

`ProductDTO` is a Java record containing `id`, `name` and `price`. It is a separate type from the entity: the database model stays in the persistence layer, while the controller exchanges DTOs. Records provide accessors and a constructor without repetitive DTO boilerplate. The service converts entities with `toDTO()`; list conversion maps each entity through that method.

The DTO rules are:

- `@NotBlank` rejects a missing, empty or whitespace-only name.
- `@NotNull` requires a price.
- `@DecimalMin("0.01")` requires a strictly positive price of at least 0.01.
- `@Digits(integer=10, fraction=2)` limits the price to ten integer digits and two decimal places.

The controller's `@Valid @RequestBody` triggers these rules before its service method is called. `BigDecimal` is used because prices are decimal money amounts and should not use binary floating-point arithmetic. Clients may send an id in the DTO, but creation constructs a fresh entity and lets the database generate its id; update uses the id from the URL.

## CRUD and business rules

| Method | Gateway path | Success |
|---|---|---|
| GET | `/api/products` | 200, all products |
| GET | `/api/products/{id}` | 200, one product |
| POST | `/api/products` | 201, created product |
| PUT | `/api/products/{id}` | 200, updated product |
| DELETE | `/api/products/{id}` | 204, no response body |

`ProductRepository extends JpaRepository<Product, Long>` inherits `findAll`, `findById`, `save` and `delete`. Its derived queries `existsByNameIgnoreCase` and `existsByNameIgnoreCaseAndIdNot` are generated from their names by Spring Data.

`create()` checks for a duplicate name ignoring case, strips surrounding whitespace, copies name/price into a new entity and saves it. The unique database column also protects the stored name constraint. `update()` first loads the product, then checks whether another id already has the submitted name. Excluding the current id lets a product keep its own name during a price update. `findEntity()` throws a 404 exception for an unknown id, and delete uses this same lookup so deleting a missing id also gives 404.

Constructor injection makes the repository dependency explicit. Controllers choose HTTP behavior, the service owns business decisions, and the repository owns storage operations, matching Sessions 2 and 3.

## Follow one creation request

1. Insomnia sends `POST /api/products` to gateway port 8080 with `{"name":"Headset","price":120.00}`.
2. The gateway routes it to product-service:8081.
3. `ProductController` validates the DTO and calls `ProductService.create()`.
4. The service checks uniqueness and calls the repository.
5. Hibernate inserts the product into this service's H2 database.
6. The saved entity is converted to `ProductDTO`; the client receives 201 and its generated id.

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

For this module the H2 URL is `jdbc:h2:mem:productdb`. The sample prices are Keyboard 80.00, Mouse 35.00 and Monitor 450.00.

## Contract with the order service

The order service calls `GET /api/products/{id}` and receives JSON containing `id`, `name` and `price`. It has its own `ProductInfo` representation of that JSON, rather than importing your entity classes. Unknown ids produce 404; the caller converts that into its own clean 404. If your service is stopped, the caller returns 503.

The order service saves the price at purchase time. A later product update therefore changes future orders, while existing orders keep their saved prices. Deleting a product does not delete old orders or their saved product names/prices; no cross-database cascade exists.

## Build and Docker files in this service

`pom.xml` declares Spring Web MVC, Spring Data JPA, H2 and Validation. The Spring Boot Maven plugin packages an executable jar. The module's Maven wrapper lets a teammate build it without installing a particular Maven version locally; a local build needs JDK 21 or newer.

The service's Dockerfile first builds its jar with Maven and Java 21, then copies only that executable jar into a Java 21 runtime image. This lets `docker compose up --build` build from source, including after a fresh clone with no `target` folder. The Maven cache mount saves downloaded dependencies between Docker builds. `.dockerignore` excludes local build/IDE/Git files from the build context. Wale integrates this Dockerfile through the root Compose file.

## Your Insomnia demonstration

With the full application running, open **2x2 - Online Shop Tests** and run **Main scenario** in order. Focus on list products, create product, duplicate name → 409, invalid price → 400, update product and cleanup deletion. Show an unknown product id → 404. Explain why a valid name cannot make a negative price acceptable, and why 409 is a business conflict rather than a validation error.

For the inter-service example, show an order receiving the product's price. Stop product-service only for the separate **Manual 503 demo**, then restart it. This demonstrates why the order service needs the product API during creation but can list saved orders independently.

## Questions to be ready for

- **Why not return the JPA entity?** A DTO makes the API contract explicit and keeps persistence details out of the controller.
- **Why `BigDecimal`?** Exact decimal arithmetic suits prices.
- **Why a service layer?** The duplicate rule and conversions belong outside HTTP mappings and storage queries.
- **Why `AndIdNot` on update?** The same product keeping its own name is not a duplicate.
- **Does H2 keep products after restart?** No. This is an in-memory class project; sample rows are reloaded.

A short opening for your presentation: “My responsibility is the product catalog service. It validates product data, exposes CRUD endpoints, and owns an H2 database. The order service asks my API for product prices through OpenFeign.”

## Session 6 addition: service discovery

Your product-service now includes the Eureka client and Spring Cloud LoadBalancer dependencies and imports the Spring Cloud BOM. Its application.properties registers PRODUCT-SERVICE with Eureka at EUREKA_URL (localhost:8761 by default), renews its lease, and fetches the registry. There is no hardcoded product URL in the Order Feign client anymore. You still own product CRUD, validation, H2, sample data, Dockerfile, and this discovery configuration. Include all these changes in your own product-service commit. Start Eureka before your standalone service; confirm PRODUCT-SERVICE is UP in its dashboard.
