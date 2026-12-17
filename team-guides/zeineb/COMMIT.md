# Zeineb Smaoui: your commit guide

Team: **2x2**. Your responsibility: **customer-service**. Read [EXPLANATION.md](EXPLANATION.md) before reviewing and explaining your code.

## Repository setup status

The shared **private** repository is [wale-eddine/online-shop-2x2](https://github.com/wale-eddine/online-shop-2x2). Your GitHub account is **[zeinebsmaoui](https://github.com/zeinebsmaoui)**. Do not create another repository.

Wale created the repository and sent all three collaborator invitations. Yesmine has accepted; Fedy and Zeineb were awaiting acceptance when these instructions were prepared. Accept your own invitation if still pending. Before cloning, open `main` and confirm that the README and these guides are present. Application code is added through the individual feature branches described below.

The repository URL below is already correct. Replace only your personal email placeholder with your GitHub commit email. Push while signed in as `zeinebsmaoui`.

## 1. Your assigned files

- Commit `customer-service/`: Java sources, resources, `pom.xml`, module wrappers and hidden `.mvn/`, `.dockerignore`, and Dockerfile.
- Your personal guides are in `team-guides/zeineb/`. Wale includes all guides in the first shared documentation commit so everyone can read them immediately. If you revise your own explanation during review, include that change with your service commit.
- Wale owns the root build files, gateway, Compose, shared README and test exports. The other members own their service folders.

Generated `target/`, `.idea/`, `*.iml` and `.DS_Store` files are excluded by the shared `.gitignore`.

## 2. Clone and make your branch

After the setup status above is resolved, use your own computer/clone and GitHub account. The repository owner in the URL is the hosting account, not necessarily your account.

```sh
git clone https://github.com/wale-eddine/online-shop-2x2.git online-shop-zeineb
cd online-shop-zeineb
git config user.name "Zeineb Smaoui"
git config user.email "ZEINEB_GITHUB_EMAIL"
git switch -c feature/customers
```

Replace your email with one registered with your GitHub account or its GitHub private commit email. These settings affect only this clone. Authenticate as yourself when pushing.

## 3. Copy, review and build your service

Copy only `customer-service/` from the supplied complete project into the clone. Include the module's hidden `.mvn/` and `.dockerignore`, and do not copy the outer `.git/` folder. Your guides already came from the initial commit. If your service already exists in the clone, review the current version before applying changes instead of overwriting later work.

```sh
cd customer-service
./mvnw clean package
cd ..
```

Use JDK 21+. On Windows run `mvnw.cmd clean package`. On macOS/Linux, if needed, run `chmod +x mvnw` inside the module first.

Your module builds independently. The full Insomnia scenario requires the complete supplied application or the integrated GitHub version; the initial docs-only `main` cannot run the whole app. Use gateway port 8080 for demo requests.

Review and test:

- Customer create/list/get/update/delete works through the gateway.
- Invalid name/email returns 400; unknown id returns 404; duplicate email returns 409.
- An update can keep the current email; the order service can verify a customer.

## 4. Ready-to-use commit message

Run from the clone's root. Stage your service and any actual edits to your own guides only:

```sh
git add customer-service/ team-guides/zeineb/
git status --short
git diff --cached --stat
git diff --cached
git commit -m "feat: add customer service with Eureka and RabbitMQ notifications" -m "Add the customer entity, DTO, repository, service and controller. Validate and normalize emails, reject duplicate emails, return common JSON errors, and include sample data and the service Dockerfile."
git push -u origin feature/customers
```

The first `-m` is the commit title; the second is its detailed description. Inspect the staged files before committing. Do not use `git add .` or stage another person's service. Additional fixes should get their own accurate messages.

## 5. Ready-to-copy pull request

On GitHub, open **`feature/customers` → `main`**.

Title:

```text
Add customer service
```

Description:

```markdown
Add the customer entity, DTO, repository, service and controller. Validate and normalize emails, reject duplicate emails, return common JSON errors, and include sample data and the service Dockerfile.

Validation:
- [ ] Built the module with its Maven wrapper and JDK 21+.
- [ ] Customer create/list/get/update/delete works through the gateway.
- [ ] Invalid name/email returns 400; unknown id returns 404; duplicate email returns 409.
- [ ] An update can keep the current email; the order service can verify a customer.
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

## Sessions 6 and 7 additions: discovery and notification consumer

You also own Customer's Eureka client configuration and RabbitMQ consumer. config/RabbitConfig declares order.exchange (durable direct exchange), order.created.queue (durable queue), its order.created binding and the Jackson JSON converter. messaging/OrderCreatedEvent is Customer's own matching event record; it does not import Order's Java classes. OrderEventListener uses @RabbitListener to receive messages, logs each received order id, and passes it to NotificationService. That service synchronizes access to an in-memory list and filters notifications by customer id. NotificationController first checks the customer exists and exposes GET /api/customers/{customerId}/notifications through the existing gateway route. Unknown customers get 404. Notifications are asynchronous historical messages, so deleting an order does not delete its notification. Restarting Customer clears the list. Include all this source/configuration in your customer-service commit. Start RabbitMQ and Eureka before testing. Use shop / shop-demo for the classroom broker.
