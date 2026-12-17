# Team 2x2: repository and personal guides

Shared repository: **[wale-eddine/online-shop-2x2](https://github.com/wale-eddine/online-shop-2x2)** (**Private**).

The repository has been created empty. All three collaborator invitations have been sent. Yesmine has accepted; Fedy and Zeineb were awaiting acceptance when this guide was prepared. Accept your own invitation if pending, and check that the README and guides are visible on `main` before following your clone steps. The guides now contain the actual remote URL and ready-to-use commit titles, detailed messages and pull request descriptions.

| Member | GitHub | Responsibility | Commit guide | Explanation |
|---|---|---|---|---|
| Fedy Ammous | [fedyammous11](https://github.com/fedyammous11) | Product | [Commit steps](team-guides/fedy/COMMIT.md) | [Implementation](team-guides/fedy/EXPLANATION.md) |
| Zeineb Smaoui | [zeinebsmaoui](https://github.com/zeinebsmaoui) | Customer | [Commit steps](team-guides/zeineb/COMMIT.md) | [Implementation](team-guides/zeineb/EXPLANATION.md) |
| Yesmine BesBes | [Yesminebesbes04](https://github.com/Yesminebesbes04) | Order | [Commit steps](team-guides/yesmine/COMMIT.md) | [Implementation](team-guides/yesmine/EXPLANATION.md) |
| Wale Eddine Djemel | [wale-eddine](https://github.com/wale-eddine) | Gateway and Docker | [Commit steps](team-guides/wale/COMMIT.md) | [Implementation](team-guides/wale/EXPLANATION.md) |

## Order of work

1. Wale has confirmed access and sent the invitations. His first shared documentation commit contains: `.gitignore`, `README.md`, this index and **all `team-guides/`**. No application code goes into that first documentation commit.
2. Each teammate accepts their invitation, clones this one repository, creates their own feature branch, and adds only their assigned service. Everyone's guides are already available from the initial documentation commit; each person may revise their own explanation during review.
3. Wale can push `feature/gateway-docker` while teammates work. His guide separates gateway, Docker/shared build, and API test collections into three commits with ready-to-use descriptions. This PR remains unmerged until the three service PRs are merged.
4. Review and merge the product, customer and order service PRs into `main`. Their relative order does not matter. Each service is independently buildable; complete API checks require the full application.
5. Wale clones the repository into a fresh integration directory, checks out his remote branch and merges `origin/main`. This verifies that the three service folders really came from GitHub rather than untracked local copies.
6. Build all modules, start Docker and run the Insomnia Main scenario and separate 503 demo. Review and merge the completed integration PR only after these checks pass.
7. Verify the final `main` in a fresh clone, rehearse and submit the GitHub link.

Each service owner commits their module's POM, wrappers, Dockerfile, configuration and Java sources. Wale commits root Compose/build/run files, gateway, shared documentation and test exports. Personal guides are supplied in the initial shared documentation commit; later personal edits stay with their owner's changes.

Use each member's own Git identity and account in separate clones. Check staged paths before committing; do not use `git add .`. The shared ignore rules exclude generated `target/`, `.idea/`, `*.iml` and `.DS_Store` files. Retain individual commits with **Create a merge commit**. Commit subjects/descriptions are prewritten; PR validation checkboxes must be checked only after those checks are performed.

The current project includes Session 6 Eureka discovery and Session 7 RabbitMQ messaging. See the additions at the end of each member's guide. Wale owns eureka-server and broker infrastructure; Yesmine owns publishing; Zeineb owns consuming; Fedy owns Product registration.
