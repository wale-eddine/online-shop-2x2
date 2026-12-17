# Fedy Ammous: your commit guide

Team: **2x2**. Your responsibility: **product-service**. Read [EXPLANATION.md](EXPLANATION.md) before reviewing and explaining your code.

## Repository setup status

The shared **private** repository is [wale-eddine/online-shop-2x2](https://github.com/wale-eddine/online-shop-2x2). Your GitHub account is **[fedyammous11](https://github.com/fedyammous11)**. Do not create another repository.

Wale created the repository and sent all three collaborator invitations. Yesmine has accepted; Fedy and Zeineb were awaiting acceptance when these instructions were prepared. Accept your own invitation if still pending. Before cloning, open `main` and confirm that the README and these guides are present. Application code is added through the individual feature branches described below.

The repository URL below is already correct. Replace only your personal email placeholder with your GitHub commit email. Push while signed in as `fedyammous11`.

## 1. Your assigned files

- Commit `product-service/`: Java sources, resources, `pom.xml`, module wrappers and hidden `.mvn/`, `.dockerignore`, and Dockerfile.
- Your personal guides are in `team-guides/fedy/`. Wale includes all guides in the first shared documentation commit so everyone can read them immediately. If you revise your own explanation during review, include that change with your service commit.
- Wale owns the root build files, gateway, Compose, shared README and test exports. The other members own their service folders.

Generated `target/`, `.idea/`, `*.iml` and `.DS_Store` files are excluded by the shared `.gitignore`.

## 2. Clone and make your branch

After the setup status above is resolved, use your own computer/clone and GitHub account. The repository owner in the URL is the hosting account, not necessarily your account.

```sh
git clone https://github.com/wale-eddine/online-shop-2x2.git online-shop-fedy
cd online-shop-fedy
git config user.name "Fedy Ammous"
git config user.email "FEDY_GITHUB_EMAIL"
git switch -c feature/products
```

Replace your email with one registered with your GitHub account or its GitHub private commit email. These settings affect only this clone. Authenticate as yourself when pushing.

## 3. Copy, review and build your service

Copy only `product-service/` from the supplied complete project into the clone. Include the module's hidden `.mvn/` and `.dockerignore`, and do not copy the outer `.git/` folder. Your guides already came from the initial commit. If your service already exists in the clone, review the current version before applying changes instead of overwriting later work.

```sh
cd product-service
./mvnw clean package
cd ..
```

Use JDK 21+. On Windows run `mvnw.cmd clean package`. On macOS/Linux, if needed, run `chmod +x mvnw` inside the module first.

Your module builds independently. The full Insomnia scenario requires the complete supplied application or the integrated GitHub version; the initial docs-only `main` cannot run the whole app. Use gateway port 8080 for demo requests.

Review and test:

- Product create/list/get/update/delete works through the gateway.
- Invalid name/price returns 400; unknown id returns 404; duplicate name returns 409.
- An update can keep the current product name; existing order prices remain snapshots.

## 4. Ready-to-use commit message

Run from the clone's root. Stage your service and any actual edits to your own guides only:

```sh
git add product-service/ team-guides/fedy/
git status --short
git diff --cached --stat
git diff --cached
git commit -m "feat: add product CRUD service with H2 and Eureka discovery" -m "Add the product entity, DTO, repository, service and controller. Enforce valid prices and unique product names, return common JSON errors, and include sample data and the service Dockerfile."
git push -u origin feature/products
```

The first `-m` is the commit title; the second is its detailed description. Inspect the staged files before committing. Do not use `git add .` or stage another person's service. Additional fixes should get their own accurate messages.

## 5. Ready-to-copy pull request

On GitHub, open **`feature/products` → `main`**.

Title:

```text
Add product service
```

Description:

```markdown
Add the product entity, DTO, repository, service and controller. Enforce valid prices and unique product names, return common JSON errors, and include sample data and the service Dockerfile.

Validation:
- [ ] Built the module with its Maven wrapper and JDK 21+.
- [ ] Product create/list/get/update/delete works through the gateway.
- [ ] Invalid name/price returns 400; unknown id returns 404; duplicate name returns 409.
- [ ] An update can keep the current product name; existing order prices remain snapshots.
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

## Session 6 addition: service discovery

Your product-service now includes the Eureka client and Spring Cloud LoadBalancer dependencies and imports the Spring Cloud BOM. Its application.properties registers PRODUCT-SERVICE with Eureka at EUREKA_URL (localhost:8761 by default), renews its lease, and fetches the registry. There is no hardcoded product URL in the Order Feign client anymore. You still own product CRUD, validation, H2, sample data, Dockerfile, and this discovery configuration. Include all these changes in your own product-service commit. Start Eureka before your standalone service; confirm PRODUCT-SERVICE is UP in its dashboard.
