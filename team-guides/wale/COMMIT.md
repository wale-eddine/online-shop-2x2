# Wale Eddine Djemel: your commit guide

Team: **2x2**. Your responsibility: **gateway, Docker integration, root build setup, shared documentation and test collections**. Read [EXPLANATION.md](EXPLANATION.md) for your implementation and demo details.

## Current repository status

The repository has been created: **[https://github.com/wale-eddine/online-shop-2x2](https://github.com/wale-eddine/online-shop-2x2)**. Owner: **wale-eddine**. Visibility: **Private**. It was created empty, without a generated README, gitignore, license, template or Copilot code. Do not create another repository.

GitHub access has been confirmed and all three invitations were sent. Yesmine has accepted; Fedy and Zeineb were awaiting acceptance when these notes were prepared. The commit commands below document the setup and your branch workflow; check GitHub before repeating any step already completed.

Collaborator accounts:

| Member | GitHub account |
|---|---|
| Fedy Ammous | [fedyammous11](https://github.com/fedyammous11) |
| Zeineb Smaoui | [zeinebsmaoui](https://github.com/zeinebsmaoui) |
| Yesmine BesBes | [Yesminebesbes04](https://github.com/Yesminebesbes04) |

Each person accepts their invitation before pushing. The remote URLs and your GitHub private commit email are filled in below.

## Stage 1. Shared base: already published

The shared README, ignore rules, commit order, IntelliJ instructions and all personal guides are now published on GitHub main. Do not repeat repository initialization, add origin again, or push the old local main history. The base was published using GitHub's web interface, so its commit history differs from the earlier local preparation.

## Stage 2. Your gateway/Docker branch

Start with a **fresh clone of GitHub main**, using your own GitHub account. Keep the existing complete Online-Shop distribution elsewhere as the source of your assigned files. Do not copy its .git directory or push its previously prepared branches.

```sh
git clone https://github.com/wale-eddine/online-shop-2x2.git online-shop-wale
cd online-shop-wale
git config user.name "Wale Eddine Djemel"
git config user.email "181289622+wale-eddine@users.noreply.github.com"
git switch -c feature/gateway-docker
```

Copy only these paths from the complete distribution into this clone: gateway/, docker-compose.yml, pom.xml, mvnw, mvnw.cmd, hidden .mvn/, hidden .run/, insomnia/, and postman/. Keep the documentation already cloned from main. Do not copy the other three services into your branch; their owners contribute those through their own PRs.

You can prepare/push the three commits below while the others work. Keep your integration PR unmerged until all three service PRs are on main and integration passes. Building the root aggregator needs all four service modules; perform the full build after Stage 4.

### Commit A: gateway

```sh
git add gateway/
git diff --cached --stat
git commit -m "feat: add online shop API gateway" -m "Route product, customer and order requests through port 8080 with configurable backend URLs. Add common JSON responses for missing routes and unavailable backends, with bounded HTTP timeouts."
```

### Commit B: Docker and shared build

```sh
git add docker-compose.yml pom.xml mvnw mvnw.cmd .mvn/ .run/
git diff --cached --stat
git commit -m "build: add Docker Compose and shared Maven setup" -m "Define the four application containers and internal service URLs, publish only gateway port 8080, and add the root Maven aggregator, wrappers and IntelliJ run configurations."
```

Each service owner includes their module's Dockerfile in their own service commit. Your commit connects those images through root Compose.

### Commit C: API test collections

```sh
git add insomnia/ postman/
git diff --cached --stat
git commit -m "test: add online shop API request collections" -m "Add native Insomnia scenarios with response assertions and chained resource IDs, including CRUD, order totals, common errors and the separate 503 demonstration. Retain the Postman export required by the submission brief."
git push -u origin feature/gateway-docker
```

Inspect each staged set before committing. Do not use `git add .`. The product, customer and order folders must remain outside your commits. The complete distribution is not proof that GitHub has those files; check the tracked content in your fresh clone.

## Stage 3. Teammates add their services

After your initial documentation push and accepted invitations, send the confirmed repo link to each member. They use their own clone, account and guide:

| Member | Branch | Main implementation path |
|---|---|---|
| Fedy Ammous | `feature/products` | `product-service/` |
| Zeineb Smaoui | `feature/customers` | `customer-service/` |
| Yesmine BesBes | `feature/orders` | `order-service/` |

They may edit their own explanation as they review their service. Review and merge the three service PRs using **Create a merge commit** to preserve their commits and authors. Their relative merge order does not matter. Your integration PR waits until all three are on `main`.

## Stage 4. Integrate from a fresh clone

Use a fresh clone so the untracked service copies in the original distribution cannot block merging or hide missing tracked files.

```sh
git clone https://github.com/wale-eddine/online-shop-2x2.git online-shop-wale-integration
cd online-shop-wale-integration
git config user.name "Wale Eddine Djemel"
git config user.email "181289622+wale-eddine@users.noreply.github.com"
git fetch origin
git switch --track origin/feature/gateway-docker
git merge origin/main -m "merge: bring team services into gateway integration"
```

Resolve any shared-document conflicts by keeping the current agreed ownership and repo URL. All four application directories must now be tracked in this clone.

With JDK 21+ and Docker Desktop running:

```sh
./mvnw clean package
docker compose up --build
```

On Windows, use `mvnw.cmd clean package`. Stop the older deployment first if it occupies port 8080. Wait for startup, then run **Main scenario** in Insomnia, collection **2x2 - Online Shop Tests**, Base Environment.

In another terminal:

```sh
docker compose ps
docker compose stop product-service
# Run Manual 503 demo in Insomnia.
docker compose start product-service
```

Verify only the gateway is published, order creation returns 503 while product-service is stopped, saved orders remain readable, and product-service recovers. Review and commit any actual fixes using specific messages. If only the integration merge commit was created, push it directly:

```sh
git push origin feature/gateway-docker
```

## Ready-to-copy integration pull request

Open **`feature/gateway-docker` → `main`**.

Title:

```text
Integrate online shop gateway, Docker deployment and API scenarios
```

Description:

```markdown
Add the public API gateway, four-service Docker Compose deployment, shared Maven/IntelliJ setup and API request collections. Route every client scenario through port 8080 and keep business-service ports internal.

Validation:
- [ ] Merged the product, customer and order service changes from main.
- [ ] Built all four modules with JDK 21+.
- [ ] Started all four containers from this fresh clone.
- [ ] Passed the Insomnia Main scenario.
- [ ] Passed the separate 503 demo and restored product-service.
- [ ] Confirmed only gateway port 8080 is published.
- [ ] Reviewed tracked files for generated output or IDE files.
```

Check boxes only after carrying out the checks in this clone. Have a teammate review the PR and use **Create a merge commit** when the complete integration works.

## Stage 5. Final GitHub check

```sh
git switch main
git pull --ff-only
git log --format="%h %an <%ae> %s" --all
git ls-files
git status --short
```

All four members' actual commits should appear. No `target/`, `.idea/`, `*.iml` or `.DS_Store` should be tracked. Stop this deployment, clone the final main into another fresh folder, and repeat `docker compose up --build` and the Insomnia scenario before submitting the GitHub link.
