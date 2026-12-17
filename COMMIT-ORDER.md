# Team 2x2 — commit and merge order

Repository: https://github.com/wale-eddine/online-shop-2x2 (private).

## 1. Wale publishes the shared base first

The initial main branch contains the README, ignore rules, run instructions and all team guides. It intentionally has no service implementation. Everyone clones this same repository after accepting their own collaborator invitation.

## 2. Fedy, Zeineb and Yesmine work in parallel

There is no required order between these three people. Each uses their own GitHub account and a separate local clone, makes their assigned branch, copies only their assigned service from their Drive ZIP into that clone, reviews/builds it, commits, and pushes the branch. Follow the linked guide for exact commands and ready commit messages.

| Person | Account | Branch | Files to add | Guide |
|---|---|---|---|---|
| Fedy Ammous | fedyammous11 | feature/products | product-service/ | [Fedy](team-guides/fedy/COMMIT.md) |
| Zeineb Smaoui | zeinebsmaoui | feature/customers | customer-service/ | [Zeineb](team-guides/zeineb/COMMIT.md) |
| Yesmine BesBes | Yesminebesbes04 | feature/orders | order-service/ | [Yesmine](team-guides/yesmine/COMMIT.md) |

Each opens a pull request from their branch to main. Another member reviews it. Merge these service PRs in any order using **Create a merge commit**, preserving each author's commits. A service can build independently before the full application is integrated. Full gateway/Insomnia checks wait for integration.

## 3. Wale finishes the shared integration last

Wale can prepare/push feature/gateway-docker while the others work, but its final integration PR is merged after all three service PRs are on main. That branch adds gateway/, eureka-server/, root Maven/wrappers, .run/ configurations, Docker Compose with RabbitMQ, and Insomnia/submission request collections. Wale merges the latest main into this branch in a fresh clone, builds the complete app, runs the full deployment and Insomnia scenarios, and then opens/completes the integration PR.

## 4. Everyone checks the completed main

After the final integration merge, pull main into a clean clone and run the app using [RUN-IN-INTELLIJ.md](RUN-IN-INTELLIJ.md) or Docker Compose. The initial documentation-only main cannot run the full application. For rehearsal before all PRs are merged, use the full project ZIP in Drive.

Do not upload the full project ZIP to GitHub or commit everyone else's service under one account. The ZIP is a runnable distribution; this repository is assembled from each member's actual reviewed contribution. Do not fake authors or commit dates.

All service commits now include Eureka registration. Yesmine also adds the Order event publisher; Zeineb adds the Customer notification consumer. Wale adds Eureka and RabbitMQ infrastructure. Build/start the registry and broker before the service demo.
