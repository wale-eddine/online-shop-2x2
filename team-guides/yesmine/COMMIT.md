# Yesmine BesBes: your commit guide

Team: **2x2**. Your responsibility: **order-service**. Read [EXPLANATION.md](EXPLANATION.md) before reviewing and explaining your code.

## Repository setup status

The shared **private** repository is [wale-eddine/online-shop-2x2](https://github.com/wale-eddine/online-shop-2x2). Your GitHub account is **[Yesminebesbes04](https://github.com/Yesminebesbes04)**. Do not create another repository.

Wale created the repository and sent all three collaborator invitations. Yesmine has accepted; Fedy and Zeineb were awaiting acceptance when these instructions were prepared. Accept your own invitation if still pending. Before cloning, open `main` and confirm that the README and these guides are present. Application code is added through the individual feature branches described below.

The repository URL below is already correct. Replace only your personal email placeholder with your GitHub commit email. Push while signed in as `Yesminebesbes04`.

## 1. Your assigned files

- Commit `order-service/`: Java sources, resources, `pom.xml`, module wrappers and hidden `.mvn/`, `.dockerignore`, and Dockerfile.
- Your personal guides are in `team-guides/yesmine/`. Wale includes all guides in the first shared documentation commit so everyone can read them immediately. If you revise your own explanation during review, include that change with your service commit.
- Wale owns the root build files, gateway, Compose, shared README and test exports. The other members own their service folders.

Generated `target/`, `.idea/`, `*.iml` and `.DS_Store` files are excluded by the shared `.gitignore`.

## 2. Clone and make your branch

After the setup status above is resolved, use your own computer/clone and GitHub account. The repository owner in the URL is the hosting account, not necessarily your account.

```sh
git clone https://github.com/wale-eddine/online-shop-2x2.git online-shop-yesmine
cd online-shop-yesmine
git config user.name "Yesmine BesBes"
git config user.email "YESMINE_GITHUB_EMAIL"
git switch -c feature/orders
```

Replace your email with one registered with your GitHub account or its GitHub private commit email. These settings affect only this clone. Authenticate as yourself when pushing.

## 3. Copy, review and build your service

Copy only `order-service/` from the supplied complete project into the clone. Include the module's hidden `.mvn/` and `.dockerignore`, and do not copy the outer `.git/` folder. Your guides already came from the initial commit. If your service already exists in the clone, review the current version before applying changes instead of overwriting later work.

```sh
cd order-service
./mvnw clean package
cd ..
```

Use JDK 21+. On Windows run `mvnw.cmd clean package`. On macOS/Linux, if needed, run `chmod +x mvnw` inside the module first.

Your module builds independently. The full Insomnia scenario requires the complete supplied application or the integrated GitHub version; the initial docs-only `main` cannot run the whole app. Use gateway port 8080 for demo requests.

Review and test:

- Order create/list/get/delete works through the gateway and totals use remote prices.
- Invalid items/quantity returns 400; unknown customer/product/order returns 404; repeated product lines return 409.
- With product-service stopped, creation returns 503 while saved orders remain readable. Restart the service afterward.

## 4. Ready-to-use commit message

Run from the clone's root. Stage your service and any actual edits to your own guides only:

```sh
git add order-service/ team-guides/yesmine/
git status --short
git diff --cached --stat
git diff --cached
git commit -m "feat: add orders with customer and product Feign clients" -m "Add orders and order items with validated request and response DTOs. Verify customers and fetch product prices through OpenFeign, calculate totals, preserve price snapshots, and map remote failures to clean HTTP errors."
git push -u origin feature/orders
```

The first `-m` is the commit title; the second is its detailed description. Inspect the staged files before committing. Do not use `git add .` or stage another person's service. Additional fixes should get their own accurate messages.

## 5. Ready-to-copy pull request

On GitHub, open **`feature/orders` → `main`**.

Title:

```text
Add order service and OpenFeign integration
```

Description:

```markdown
Add orders and order items with validated request and response DTOs. Verify customers and fetch product prices through OpenFeign, calculate totals, preserve price snapshots, and map remote failures to clean HTTP errors.

Validation:
- [ ] Built the module with its Maven wrapper and JDK 21+.
- [ ] Order create/list/get/delete works through the gateway and totals use remote prices.
- [ ] Invalid items/quantity returns 400; unknown customer/product/order returns 404; repeated product lines return 409.
- [ ] With product-service stopped, creation returns 503 while saved orders remain readable. Restart the service afterward.
```

Check each validation box only after performing that check. If a full-system check is waiting for Wale's integration, leave it unchecked and state that it is pending. A service can be merged after its standalone build/start checks and review; cross-service checks are completed before the final integration merge.

Have another member review your PR. Use **Create a merge commit** to preserve individual commits and authors. After merging:

```sh
git switch main
git pull --ff-only
git log --format="%h %an <%ae> %s" -6
git status --short
```

Your commit should show your own identity. `git status --short` prints nothing when the working tree is clean. Wale merges the final gateway/Docker integration after all three service PRs are on `main`.

## Sessions 6 and 7 additions: discovery and order publisher

You also own Order's Eureka client and RabbitMQ publisher. The Feign interfaces now use name="customer-service" and name="product-service" without url, so Spring Cloud LoadBalancer asks Eureka for instances. Include discovery and RabbitMQ dependencies/configuration in your service commit. OrderService saves the order and publishes a local Spring OrderCreatedEvent containing orderId, customerId, customerName and total. messaging/OrderEventPublisher uses @TransactionalEventListener (AFTER_COMMIT by default) to send the JSON to order.exchange with order.created. A failed validation, missing remote record, duplicate line or rolled-back transaction emits no successful-order event. RabbitConfig declares the exchange, durable queue/binding and JSON converter, matching Customer's declarations. If the broker is down, AmqpException is logged and the committed order still returns 201; this lab design does not replay lost events. Customer owns the consumer. Start RabbitMQ and Eureka before testing; verify an order id appears in GET /api/customers/{id}/notifications shortly after a successful POST /api/orders.
