# Run the full Online Shop project in IntelliJ IDEA

Team **2x2** — Wale Eddine Djemel, Fedy Ammous, Yesmine BesBes, Zeineb Smaoui.

This package contains all three business services, the gateway, Eureka, RabbitMQ Docker setup, Insomnia requests, and team guides. You can run the complete app directly from IntelliJ. The app is a REST API: the browser displays JSON and Insomnia sends requests. There is no website interface.

## 1. Install what you need

1. Install IntelliJ IDEA with Java/Maven support.
2. Install a JDK: **Java 21** is the project target. A newer compatible JDK also works; this machine was verified with Oracle JDK 25.
3. Install Insomnia for API tests.
4. Have an internet connection for the first Maven dependency download.

For the IntelliJ method below, H2 runs inside each service. Docker Desktop is used to run RabbitMQ; Eureka and the four application services run directly in IntelliJ.

## 2. Extract the project

1. Download `Online-Shop-2x2-full.zip` and this guide.
2. Extract the ZIP into a normal writable folder, for example `Documents/Online-Shop-2x2`. On Windows use **Extract All**; on macOS double-click the ZIP.
3. Find the extracted `Online-Shop/` folder. It must contain the root `pom.xml` alongside `product-service/`, `customer-service/`, `order-service/`, and `gateway/`.
4. Work from the extracted directory, never from inside the ZIP viewer.

The ZIP deliberately excludes `.git/`, `.idea/`, compiled `target/` folders, and machine-specific files. IntelliJ and Maven recreate their own local state. Shared `.run/` configurations and hidden Maven wrapper files are included.

## 3. Open and import in IntelliJ

1. In IntelliJ choose **File → Open** (or **Open** on the welcome screen).
2. Select the extracted root **`Online-Shop/pom.xml`** and choose **Open as Project** if asked. If you open the directory instead, import the root POM as a Maven project.
3. Trust the extracted project when IntelliJ asks, after reviewing its source.
4. Wait for Maven import, dependency downloads, and indexing to finish. Use the **Maven** tool window and **Reload All Maven Projects** if import does not begin.
5. The Maven tool window should show the root project and its five modules. Do not open just one service as the whole project.
6. Open **File → Project Structure → Project**. On macOS the shortcut is **⌘;**. Set **Project SDK** to your installed JDK 21 (or the newer compatible JDK you are using). If none is listed, choose **Add SDK → JDK** and select the JDK installation, or use IntelliJ's **Download JDK** option.
7. Keep the project language level on the SDK default or Java 21. Under **Modules → Dependencies**, let the five modules inherit the project SDK.
8. In **Settings → Build, Execution, Deployment → Build Tools → Maven**, use the **Maven wrapper** if offered. Set Maven Importer/Runner JDK to the project JDK if IntelliJ shows separate JDK selections.
9. Reload Maven again after changing the JDK. Wait until import finishes before running anything.

## 4. Free the application ports

The services need ports **8080, 8081, 8082, 8083, 8761, 5672, 15672**.

1. Stop any earlier IntelliJ runs of this project.
2. If this project is already running in Docker, open IntelliJ's **Terminal** at the project root and run:

```sh
docker compose stop
```

This command requires Docker Desktop to be running. Skip it if you never started the Docker version. Do not run IntelliJ and Docker copies together on gateway port 8080.

For direct IntelliJ runs, use the defaults: EUREKA_URL=http://localhost:8761/eureka/ and RABBIT_HOST=localhost. Do not set fixed PRODUCT_SERVICE_URL/CUSTOMER_SERVICE_URL/ORDER_SERVICE_URL overrides; those are no longer used. The gateway and Feign resolve services through Eureka.

Before starting Java applications, start Docker Desktop and run `docker compose up -d rabbitmq` in IntelliJ Terminal at Online-Shop/. Wait for `docker compose ps rabbitmq` to show healthy. RabbitMQ management: http://localhost:15672, username `shop`, password `shop-demo` (classroom credentials).

## 5. Start Eureka and all four services

The project includes five shared run configurations in `.run/`. Use the run-configuration dropdown in the top toolbar. If IntelliJ groups them under **All Configurations**, expand that group.

Run each configuration separately, keeping the earlier ones running:

| Order | Configuration | Main class | Port | Owner |
|---|---|---|---|---|
| 0 | `0 eureka-server` | `tn.iit.shop.discovery.EurekaServerApplication` | 8761 | Wale |
| 1 | `1 product-service` | `tn.iit.shop.product.ProductApplication` | 8081 | Fedy |
| 2 | `2 customer-service` | `tn.iit.shop.customer.CustomerApplication` | 8082 | Zeineb |
| 3 | `3 order-service` | `tn.iit.shop.order.OrderApplication` | 8083 | Yesmine |
| 4 | `4 gateway` | `tn.iit.shop.gateway.GatewayApplication` | 8080 | Wale |

For each row:

1. Select the configuration from the dropdown.
2. Press its green **Run** triangle.
3. Wait for its console to say **`Started ProductApplication`**, **`Started CustomerApplication`**, **`Started OrderApplication`**, or **`Started GatewayApplication`**, respectively.
4. Confirm there is no startup failure or port-in-use error. Then select and run the next configuration.

The build before launch may take longer the first time. Five separate Java processes are expected, plus the RabbitMQ container. Open http://localhost:8761 and wait for PRODUCT-SERVICE, CUSTOMER-SERVICE, ORDER-SERVICE and GATEWAY to show UP. Allow registry fetching to settle before sending requests. The Run/Services tool window lets you switch between their consoles.

### If the shared configurations are missing or show a module error

1. Finish importing all Maven modules and reload Maven.
2. Open these files one at a time in the Project tree:
   - `eureka-server/src/main/java/tn/iit/shop/discovery/EurekaServerApplication.java`
   - `product-service/src/main/java/tn/iit/shop/product/ProductApplication.java`
   - `customer-service/src/main/java/tn/iit/shop/customer/CustomerApplication.java`
   - `order-service/src/main/java/tn/iit/shop/order/OrderApplication.java`
   - `gateway/src/main/java/tn/iit/shop/gateway/GatewayApplication.java`
3. Click the green gutter triangle next to each class or its `main` method and choose **Run** in the same sequence as the table.
4. IntelliJ creates an Application configuration with that module's classpath. You can use these generated configurations for later starts.

## 6. Open the presentation browser window

Open a new browser window (**⌘N** on macOS or **Ctrl+N** on Windows), then open these three tabs:

- Products: http://localhost:8080/api/products
- Customers: http://localhost:8080/api/customers
- Orders: http://localhost:8080/api/orders
- Eureka dashboard: http://localhost:8761
- RabbitMQ dashboard: http://localhost:15672 (shop / shop-demo)
- Customer 1 notifications: http://localhost:8080/api/customers/1/notifications

Expected results after fresh service starts:

- Products: Keyboard (80.00), Mouse (35.00), Monitor (450.00).
- Customers: Sara and Karim.
- Orders: `[]` until you create an order.

Use port **8080** for the demo so requests pass through Wale's gateway. Visiting `http://localhost:8080/` may give 404 because no root page is defined; use the full API paths above. Refresh Orders after creating an order in Insomnia.

## 7. Test the full workflow in Insomnia

1. Open Insomnia and choose **Import → File** (the wording may appear under **Import/Export** in some versions).
2. Select `Online-Shop/insomnia/Online-Shop.insomnia.json` from the extracted project.
3. Open the imported **2x2 - Online Shop Tests** collection.
4. Select **Base Environment**. Confirm `gateway` is `http://localhost:8080`.
5. Open **Main scenario**. Run its requests in numbered order from **01** to **23**, using **Send** for each, or select that folder in the Collection Runner and run the full folder in order.
6. Keep that environment selected. The scripts generate unique demo names/emails and save `customerId`, `productId`, and `orderId` for later requests. Do not begin at a later request before its setup requests.
7. Check the test/assertion results after each response. The scenario covers product/customer CRUD, a Feign-backed order, calculated total, and 400/404/409 errors. Expected error responses count as successful tests when their assertions pass.
8. For a presentation, pause after request **12 Read order** or **13 List orders**, then refresh the Orders browser tab to show the created order. Continue afterward; requests **20–23** clean up the demo data.

The main scenario creates a product priced at 89.90 and orders two units, so its order total is **179.80**. The response also includes the saved customer name and item price snapshot.

## 8. Show discovery, messaging and failures from IntelliJ

1. Leave Eureka, RabbitMQ, Customer, Order, and Gateway running.
2. In IntelliJ use the top **Stop** dropdown and choose **only `1 product-service`** (or the generated ProductApplication run). Do not choose Stop All.
3. Wait for that process to stop. Eureka may show its old lease briefly; the registry/client refresh is asynchronous.
4. In Insomnia run the **Manual 503 demo** folder in order. Its first request creates an order using the seeded customer/product ids and must return **503** with the common error JSON. Its second request lists orders and must return **200**.
5. Explain that order creation needs the remote product service, while reading saved orders uses stored snapshots.
6. Select and **Run Product again** in IntelliJ. Wait for `Started ProductApplication`.
7. Refresh the Products browser tab and verify the seeded products return. Restore all four services before continuing the presentation.

H2 data is in memory. Restarting Product resets products, restarting Customer resets customers, and restarting Order resets orders. After restarting a service, run the main scenario from request 01 again to create consistent demo data.

### RabbitMQ notification demo

After creating an order, call `GET /api/customers/{customerId}/notifications` through gateway 8080, using the same customer id as that order. Retry briefly because delivery is asynchronous; check that the created order id appears. In RabbitMQ management, open **Queues and Streams → order.created.queue** and inspect its binding/consumer and message rates. Order publishes, Customer consumes. In Eureka, the gateway and all three business services must be UP.

For a queued message demo, stop Customer after it has declared the queue. New orders cannot be created while Customer is down because OpenFeign validates the customer. Instead, use **Exchanges → order.exchange → Publish message**, routing key `order.created`, content type `application/json`, payload `{"orderId":999,"customerId":1,"customerName":"Sara","total":195}`. This is an explicitly injected demo event, not a saved order. The queue's Ready count increases. Restart Customer, wait for its startup/registration, and confirm the queue drains and GET /api/customers/1/notifications includes order 999.

For the broker-down demo, stop RabbitMQ (`docker compose stop rabbitmq`) while all Java services keep running. Create an order for valid customer/product ids: it still returns 201 and Order logs a warning; the notification is lost, matching the Session 7 example. Restart RabbitMQ (`docker compose start rabbitmq`) and wait for it to become healthy before further tests. This lab implementation has no replay/outbox.

## 9. Stop and restart later

1. In IntelliJ use **Stop → Stop All** for the five project processes, or stop each from its Run tab.
2. To start later, repeat the registry/four-service sequence in section 5.
3. Do not assume the previous H2 data survived a restart. The product/customer seed rows are loaded again and orders restart empty.

## 10. Common setup problems

| Problem | Fix |
|---|---|
| No JDK / invalid SDK / release 21 not supported | Set Project SDK and Maven runner/importer to JDK 21 or a compatible newer JDK, then reload Maven. |
| Red Spring imports / missing dependencies | Finish Maven import, check internet access, and reload the root Maven project. Check Maven's actual error before changing versions. |
| Only one module visible | Open/import the root `pom.xml`, which lists all five Maven modules. |
| Port already in use | Stop the earlier project process or this project's Docker containers, then rerun the affected service. |
| Gateway answers 503 while a service should work | Check that the target IntelliJ process reached its Started message, its port is correct, and no Docker hostname environment override is set. |
| Connection refused on 8080 | Start Gateway and inspect its console for startup errors. |
| Browser root path returns 404 | Use `/api/products`, `/api/customers`, or `/api/orders`. |
| Insomnia URL variables are unresolved / ids are zero | Choose Base Environment and run the main folder from 01 in order. |
| Wrapper permission denied on macOS/Linux | In the project Terminal run `chmod +x mvnw`; inside a module do the same for that module's wrapper if needed. |

## 11. Optional: build or run Docker from IntelliJ's Terminal

To build all five Maven modules without starting them, open Terminal at `Online-Shop/`:

macOS/Linux:

```sh
./mvnw clean package
```

Windows:

```powershell
.\mvnw.cmd clean package
```

For the exam's Docker demonstration:

1. Stop all five IntelliJ processes first.
2. Start Docker Desktop and wait for its engine.
3. In IntelliJ Terminal at `Online-Shop/`, run:

```sh
docker compose up --build
```

4. Wait until Eureka and all four applications have started and registered. Use the same browser URLs and Insomnia collection through port 8080.
5. Open another terminal tab for `docker compose ps` or the Docker 503 demonstration (`docker compose stop product-service`, then `docker compose start product-service`).
6. Stop the Docker deployment with `docker compose down` before switching back to direct IntelliJ runs.

## Current version

This version includes Eureka discovery (Session 6) and Order → RabbitMQ → Customer notifications (Session 7), in addition to the existing CRUD/OpenFeign/gateway/Docker workflow. The ZIP is a source distribution without Git history. Follow personal commit guides and use a fresh clone for GitHub contributions.

## Verified updated deployment

Eureka/RabbitMQ version verified on 17 December 2026: all five Maven modules build; all six Docker containers start; four clients register UP in Eureka; 38 existing API request checks pass; queued-event delivery and broker-down order persistence pass. The updated Insomnia Main scenario passes 38 assertions across 24 requests, and its separate RabbitMQ notification demo passes 4 assertions across 3 requests. After the broker restarts, allow reconnection and Docker DNS cache refresh before expecting new notifications.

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
