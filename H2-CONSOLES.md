# H2 database inspection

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
