# Sign in to Bharat OneID

## What sign-in does

Bharat OneID manages OneID/password accounts in PostgreSQL. At signup, the app generates a OneID number and stores a BCrypt password hash in `oneid_user_credentials`; it never stores the submitted password in plaintext. Successful sign-in creates a server session in PostgreSQL, so requests can be handled by different app container instances.

## Sign in

1. Start the local project with `docker compose up --build -d`.
2. Open `http://localhost:8080` and choose **Sign in**.
3. Enter the OneID number shown after signup and its password.
4. Choose **Sign out** when you want to end the browser session.

New local accounts must complete the hardware demo before signup. Accounts created before this change do not have a local password hash and are not migrated automatically; create a new account to use this login flow. Do not reuse real personal details; this remains a fictional learning demo.

## Beginner terms

- **Authentication** checks the OneID number and submitted password against the stored password hash.
- **Authorization** checks what a signed-in person is allowed to do. Staff pages require the `ONEID_ADMIN` database role.
- **Password hash** is a one-way representation used to verify a password without storing its original value.
- **Browser session** is a temporary sign-in record stored in PostgreSQL and represented to the browser by a secure session cookie.
- **CSRF token** is a per-session value required for browser form submissions that change data.

## Local development details

Database settings are read from `.env`, copied from `.env.example`. The `oneid_app` role stores accounts and sessions; the Supabase database owner runs Flyway migrations. Keep the environment file private.

To stop the app, run `docker compose down`. This stops the app container; Supabase remains online.
