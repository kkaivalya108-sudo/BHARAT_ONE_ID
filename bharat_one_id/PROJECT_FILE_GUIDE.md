# Bharat OneID V1: beginner project and file guide

## What this project does

Bharat OneID V1 is a local student demo. You can sign in with a fictional account, explore fictional programs, make practice applications using imaginary answers, review or withdraw those practice records, see your account activity, download a small data export, and try a simulated provider reliability page.

The project does **not** verify real identity, process real benefits, or make real eligibility decisions. Never enter Aadhaar/PAN numbers, identity documents, real financial details, passwords, or other private information into the demo.

## The main folders

```text
Bharat_one_id/
├── .env                         local passwords; private and ignored by Git
├── .env.example                 sample names/values used to create a local .env
├── compose.yaml                 starts the app; Supabase hosts PostgreSQL
├── Dockerfile                   instructions for packaging the Spring app
├── pom.xml                      Maven project, Java version, libraries, version 1.0.0
├── README.md                    main project introduction and quick start
├── docs/                         architecture, API, security, and beginner guides
└── src/main/
    ├── java/in/bharatoneid/      Java code, organized by project capability
    └── resources/                 settings, SQL migrations, HTML templates, and CSS
```

`target/` contains generated build files. `.m2/` contains downloaded Java libraries. They are created by build tools; you do not edit them by hand.

## What the file types mean

- **Java (`.java`)** contains instructions the app runs. A **class** groups related instructions and data.
- **YAML (`.yaml`)** is a readable settings file. `application.yaml` configures Spring Boot; `compose.yaml` configures Docker services.
- **SQL (`.sql`)** contains database instructions. A numbered Flyway migration updates the database in order.
- **HTML (`.html`)** describes a web page. The Thymeleaf template engine fills in information supplied by Java controllers.
- **CSS (`.css`)** controls page colors, spacing, and layout.
- **Markdown (`.md`)** is formatted plain text for project documentation.
- **XML (`pom.xml`)** is Maven's project configuration format. Maven downloads libraries, compiles Java, and packages the app.
- **Dockerfile** is a recipe for building the app's Docker image. **Docker Compose** starts related containers together.

## Java packages, in beginner language

The project is a **modular monolith**: one Spring Boot app is split into capability folders. The app has one deployable program, while each folder owns a kind of work.

- `identity/` manages local account records, profile data, and the data export.
- `program/` reads the fictional program catalog.
- `eligibility/` compares imaginary answers with the selected version of the fictional rules.
- `applications/` creates, lists, views, paginates, filters, and withdraws practice records.
- `audit/` writes and reads safe account activity entries.
- `provider/` contains the in-app provider simulator and Resilience4j reliability demo.
- `security/` verifies database-backed passwords and controls sessions, CSRF, admin roles, and API access.
- `common/web/` contains shared web behavior such as request IDs, safe error pages, and UTC date formatting.
- `web/` contains the signed-in home page controller.

Inside a capability, common file roles are:

- A **controller** receives a browser or API request and chooses a response.
- A **service** coordinates steps such as looking up records, applying rules, and recording activity.
- A **repository** reads or writes database rows.
- An **entity** is a Java description of a database row.
- A **DTO** (data transfer object) is a small shape of data sent to or from an API, separate from database details.
- A **domain** class describes a concept or rule that belongs to the project, such as an eligibility outcome.

## Important configuration and database files

- `src/main/resources/application.yaml` contains app settings such as the database connection, health endpoints, and Resilience4j demo time limits/retries.
- `docs/vercel-supabase-deployment.md` explains Supabase role setup and the required environment variables.
- `src/main/resources/db/migration/V1__...sql` through `V10__...sql` are numbered database changes. Flyway remembers which ran; normally you do not edit an already-applied migration or reset the database to add a new one.
- `src/main/resources/templates/` contains the browser pages.
- `src/main/resources/static/css/site.css` contains the shared page styles.
- `docs/openapi-v1.yaml` describes the protected JSON API for other programs.

### What each migration adds

| Migration | Beginner summary |
|---|---|
| V1 | Creates append-only audit history and grants the app role read/insert only. |
| V2 | Adds a minimal internal account mapping. |
| V3 | Adds a small fictional program catalog. |
| V4 | Adds practice applications and their event history. |
| V5 | Adds versioned fictional eligibility rules and saves the rules version/result, not answers. |
| V6 | Adds a unique retry key so the same form submission is not duplicated. |
| V7 | Prevents duplicate withdrawal events. |
| V8 | Adds two more fictional program examples and their first rule versions. |
| V9 | Adds a second version of the community-skills demo rules. |
| V10 | Adds database triggers rejecting edits/deletions to audit history and published rules. |

## Useful terms

- **Spring Boot** is the Java framework that starts the web app and connects its features.
- **PostgreSQL** is the database that saves accounts, programs, applications, and activity.
- **BCrypt** is a password-hashing algorithm used to verify a password without storing its original value.
- **Session** is server-side sign-in state stored in PostgreSQL and represented by a browser cookie.
- **Flyway** applies numbered SQL migrations in order.
- **Append-only** means the normal application database login can add a history entry but cannot rewrite or delete old ones.
- **UUID** is a randomly generated identifier, not a name or national ID.
- **Resilience4j** is a library that limits waiting/retries and uses a safe pending result in the provider simulation.
- **Actuator** provides health and metrics endpoints for checking the app.

## Start V1

1. Open a terminal in the project folder.
2. Copy `.env.example` to `.env` for local development. Do not share the local password file.
3. Run `docker compose up --build -d`.
4. Wait for `app` to show `Up (healthy)` in `docker compose ps`.
5. Open `http://localhost:8080` and sign in using the fictional local account listed in the README.
6. Try the demo path described in [the V1 release guide](../docs/v1-release.md).

`docker compose down` stops the app container only. Supabase remains online and retains its data.

## V1 boundaries

V1 is for local learning only. It has no real identity proofing, public-service integration, staff review roles, notifications, consent/Redis system, biometric/RFID hardware integration, or validated high-scale production deployment. See [the full V1 scope and deferred decisions](../docs/v1-release.md).
