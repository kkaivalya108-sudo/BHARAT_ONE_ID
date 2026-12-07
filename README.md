# Bharat OneID V1

Bharat OneID is a student flagship project for a privacy-conscious identity and eligibility platform. **V1 is a local learning demo:** it has local sign-in, a user-owned fictional profile, a fictional program catalog, and a practice application and review flow. It does not perform identity proofing or make real eligibility decisions. See the [V1 release scope](docs/v1-release.md) before using or presenting the demo.

## Technology

- Java 21 and Spring Boot 3.5
- PostgreSQL 17
- Flyway SQL migrations
- Spring Data JPA with schema validation (Hibernate does not create or mutate schema)
- Docker Compose for the application; Supabase hosts PostgreSQL
- Spring Security form sign-in with OneID accounts and salted BCrypt password hashes stored in PostgreSQL
- Resilience4j protects an isolated local provider-reliability simulation; no real verification provider is configured

The packaged project version is **1.0.0**. V1 means a complete local student demo, not a production service. Its included features and deliberate limits are listed in the [V1 release document](docs/v1-release.md).

## Run locally

Requirements: JDK 21, Maven 3.9+, Docker Desktop with Compose, and a Supabase PostgreSQL project. No API testing tool is needed to use the browser demo.

1. Copy `.env.example` to `.env` and fill in the Supabase session-pooler values as described in the [deployment guide](docs/vercel-supabase-deployment.md).
2. Start the app with `docker compose up --build -d`.
3. Check startup with `docker compose ps`. Wait until `app` shows `Up (healthy)` before opening the site. The app health check tests the readiness endpoint, so `Up` alone no longer means it is ready for browser requests. View logs with `docker compose logs -f app`.
4. Check `http://localhost:8080/actuator/health` for the application health response or `/actuator/health/readiness` for the readiness probe.
5. Open `http://localhost:8080`. Choose **Set up card and fingerprint**, connect the ESP32, enroll the RFID card first, then the fingerprint. Close Arduino Serial Monitor while the browser is connected. Continue to signup, complete the fictional profile, and create the account. The app shows your generated `BOI-...` OneID number after signup. At sign-in, enter that number and the password you chose.
6. After signing in, the page shows your internal account ID. Choose **Browse demo programs**, open the fictional example, and try **Create demo application**. The app stores a demo submission linked only to your internal account and the program. Choose **My demo applications** to see it.
7. Stop the app with `docker compose down`. This does not stop or delete your Supabase database.

For a beginner explanation of startup and readiness, see the [startup readiness guide](docs/startup-readiness-beginner-guide.md).

Spring Boot records HTTP request counts and response times. Its read-only metrics endpoint requires a signed-in account with the `ONEID_ADMIN` role. See the [beginner observability guide](docs/observability-beginner-guide.md).

Browser errors use a simple page with a support reference ID instead of showing technical details. See the [beginner error-page guide](docs/error-page-beginner-guide.md).

Each response includes an `X-Correlation-ID` request ID. Application log lines show the same ID so a browser error can be matched to its server log. See the [beginner observability guide](docs/observability-beginner-guide.md).

Compose does not start a database. Flyway connects to Supabase using `SPRING_FLYWAY_*`; normal queries and JDBC-backed sessions use the restricted `oneid_app` role through `SPRING_DATASOURCE_*`. Supabase must have that role before the first migration. User accounts and sessions are stored in Supabase; account passwords are saved only as BCrypt hashes.

For IDE development, run `mvn spring-boot:run` with the same completed `.env`; Spring imports it automatically. Never commit `.env` or expose its database credentials.

For Vercel and Supabase Postgres deployment, follow the [Vercel/Supabase guide](docs/vercel-supabase-deployment.md). The Vercel Container Runtime is currently beta.

## Database permissions

Flyway uses the Supabase database owner for schema migrations. `oneid_app` receives only the runtime table privileges required by the app. The V1 `audit_logs` table is explicitly restricted to `SELECT` and `INSERT` for `oneid_app`; that identity has no `UPDATE` or `DELETE` privilege and does not own the table. Database owners and operators remain trusted administrators and can alter the database.

For a permission check after startup, connect as `oneid_app` and run:

```sql
SELECT has_table_privilege(current_user, 'audit_logs', 'SELECT'); -- true
SELECT has_table_privilege(current_user, 'audit_logs', 'INSERT'); -- true
SELECT has_table_privilege(current_user, 'audit_logs', 'UPDATE'); -- false
SELECT has_table_privilege(current_user, 'audit_logs', 'DELETE'); -- false
```

## Project layout

```text
src/main/java/in/bharatoneid/       modular monolith, grouped into identity, program, eligibility, applications, audit, provider, and shared web/security packages
src/main/resources/db/migration/    ordered, versioned Flyway SQL
docs/                                architecture, ERD, threat model, API conventions
hardware/                            ESP32 RC522/fingerprint demo, optional PN532 demo, and wiring guides
```

See [V1 release scope](docs/v1-release.md), [Architecture](docs/architecture.md), [Data model](docs/data-model.md), [Threat model](docs/threat-model.md), and [API conventions](docs/api-conventions.md).

The home page focuses on OneID setup and application progress. Routine sign-in and sign-out events are not displayed. The append-only audit history remains internal for accountability and troubleshooting.

Signed-in users can download a JSON copy of their account reference, profile fields, sample document labels, and practice applications from the Account page. Downloads are marked `no-store`. The export omits image bytes, credentials, access tokens, and email. See the [beginner data export guide](docs/data-export-beginner-guide.md).

The browser pages are a local learning demo. Signup collects the required sample profile fields, hashes the chosen password with BCrypt, and pairs a fingerprint sensor slot plus an RFID card UID digest. Profile editing checks either paired factor for a short session. This hardware check is imitable and card UIDs can be copied; it is not secure identity proofing. The profile editor accepts generated PNG/JPEG sample images (up to 5 MB each, ten per account) and annual household income for eligibility demonstrations. See [privacy and data use](http://localhost:8080/privacy), the [profile guide](docs/oneid-profile-beginner-guide.md), and the [beginner audit guide](docs/audit-events-beginner-guide.md).

The signed-in **Account** page at `/account` explains the local OneID reference and account creation time. Password hashes are stored separately from profile data, and the page does not display credentials. Accounts created before this change are not automatically transferable because their password hashes were never stored in this app. See the [beginner OneID account guide](docs/oneid-account-beginner-guide.md).

The public [`/privacy`](http://localhost:8080/privacy) page explains what the local demo stores and why real personal data is not enabled. Before any real-data pilot, follow the [real-data readiness checklist](docs/real-data-readiness.md) and obtain appropriate legal, security, and provider reviews.

Accounts assigned the database role `ONEID_ADMIN` can use `/admin` to view aggregate demo activity and review fictional applications. The review history is append-only, and the staff page does not reveal applicant identity or profile details. See the [beginner staff review guide](docs/admin-review-beginner-guide.md) for role setup and review steps.

The next-phase plan explores verified claims, secure physical credential access, and assisted registration appointments. Telegram is planned for booking OneID registration appointments, not application-status messages. See [the OneID product vision](docs/identity-v2-and-telegram-plan.md).

## Physical card reader prototype

The hardware folder includes an optional PN532 card-presence test and the ESP32 + RC522 + UART fingerprint + two-LED sketch used by the site. The combined sketch uses USB serial and needs no Wi-Fi. Fingerprint templates remain in the sensor; the site stores only the sensor slot and a digest of the card UID. USB messages can be imitated and RC522 UIDs can be copied. Follow the [beginner parts, wiring, and setup guide](hardware/README.md); never use it as real authentication.

The Telegram appointment bot is disabled by default while the rest of the application is being built. When ready to work on it, set `TELEGRAM_APPOINTMENTS_ENABLED=true`, add a local bot token, and follow the [beginner Telegram appointment guide](docs/telegram-updates-beginner-guide.md). No real appointment center is connected.

Submission forms also carry a random **idempotency key**: a unique request label that lets the app recognize an accidental retry of the same form submission. Replaying that same request returns its original application instead of making another copy. Flyway V6 adds this key to saved applications; see the [beginner retry guide](docs/safe-submission-retries-beginner-guide.md).

The owner of a practice record can also withdraw it from its detail page. Withdrawal is recorded as a new append-only history and audit event; the original submission row is not edited. Flyway V7 ensures a record cannot get duplicate withdrawal events. Flyway V10 adds database guards that reject edits/deletions to audit history and published fictional rules. This is only a local demo lifecycle, with no review or approval decisions. See the [beginner application lifecycle guide](docs/application-lifecycle-beginner-guide.md) and [immutable records guide](docs/immutable-records-beginner-guide.md).

The protected `/api/v1/service-applications` API provides the same list, create, view, and withdraw actions for future web or mobile clients. It uses the signed-in session cookie and requires CSRF protection for state-changing requests. See the [beginner API guide](docs/application-api-beginner-guide.md) and [OpenAPI description](docs/openapi-v1.yaml). The browser demo remains usable without an API client.

The signed-in **Provider demo** page simulates a provider responding normally, failing, or responding too slowly. Resilience4j applies bounded retries, a timeout, a circuit breaker, and a safe `PENDING_VERIFICATION` fallback. It uses no real identity data, saves no verification result, and does not contact an external provider. See the [beginner provider reliability guide](docs/provider-resilience-beginner-guide.md).

API errors use one standard format with a safe explanation and request correlation ID. Invalid fields are listed without echoing the submitted values. See the [beginner API error guide](docs/api-errors-beginner-guide.md).

## Current scope

The core project includes migration ownership, audit-table permissions, local OIDC sign-in, a read-only program catalog, and a practice application flow. The eligibility module evaluates two fictional yes/no conditions using an immutable versioned ruleset. Each new demo application stores the result and exact ruleset version, but never saves the answers. This is not identity proofing or a real eligibility decision.

The fictional catalog now has three examples and can be searched by name or summary in the browser and protected API. See [the beginner program-catalog guide](docs/program-catalog-beginner-guide.md) for how it works.

The **My demo applications** page can filter practice records by their current demo status (`SUBMITTED` or `WITHDRAWN`) and by program. The protected application-list API supports the same optional filters, and its page counts reflect the chosen filters. See the [beginner API guide](docs/application-api-beginner-guide.md).
