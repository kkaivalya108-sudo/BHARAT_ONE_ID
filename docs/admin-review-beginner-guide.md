# Staff application review: beginner guide

This guide describes the local, fictional staff review area. It is for learning how a web application can separate applicant and staff actions. It does not connect to a government service and its decisions have no legal effect.

## What staff can do

An account with the `oneid-admin` role can open `/admin` and:

- see aggregate account and demo application counts;
- filter the fictional application queue by status;
- request more information, mark a record approved, or mark it declined;
- view the record's decision history.

The staff page intentionally hides applicant names, email, phone, profile details, and identity-provider IDs. Decisions are limited to fictional application metadata. The application stores each decision as a new history row; it does not edit an earlier decision. A user can confirm that they reviewed a request for information, after which staff can review that demo record again. This confirmation does not upload documents or answers.

## Try it on a local setup

Create a regular account through `/hardware-demo` and `/signup`. After recording its generated OneID number, grant that account staff access using the database migration/admin connection:

```sql
UPDATE oneid_user_credentials
SET role = 'ONEID_ADMIN'
WHERE oneid_number = 'BOI-REPLACE_WITH_ACCOUNT_NUMBER';
```

Sign out and back in so Spring loads the updated role. Open [http://localhost:8080/admin](http://localhost:8080/admin), review the queue, and record a fictional decision. Never grant this role to every signup.

The server checks `ROLE_ONEID_ADMIN` for every `/admin/**` request; hiding the link in navigation is not the security control. On Supabase, run the update in the SQL Editor using an administrative connection.

## What the statuses mean

- **SUBMITTED**: the fictional application was created or the citizen confirmed a requested-information step.
- **NEEDS_INFORMATION**: staff asked the citizen to review a request. This demo does not collect a written reply or documents.
- **APPROVED** / **DECLINED**: a staff member recorded a sample decision. These words do not represent a real benefit or government decision.
- **WITHDRAWN**: the citizen withdrew the demo application. Its earlier history remains visible.

Staff actions and applicant confirmation are recorded in `application_status_events`, an append-only history table. The separate `audit_logs` table also records that staff reviewed the application. The app database role can insert history rows but cannot update or delete them.

## Beginner terms

- **Role**: a named permission group stored with the account. `ONEID_ADMIN` allows access to the staff pages.
- **Session**: the server-side sign-in record that carries the account identity and role between requests.
- **Append-only history**: new events can be added, but existing event rows cannot be edited or deleted by the application account.
- **Aggregate count**: a total such as “12 demo applications,” without revealing the people behind the records.
