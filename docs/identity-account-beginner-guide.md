# The private Bharat OneID account record: beginner guide

## What this step adds

At signup, Bharat OneID creates a person row and a separate credential row in PostgreSQL. A random internal UUID connects the account to its profile, applications, and activity.

It stores only:

- **Internal ID:** a random UUID created by Bharat OneID.
- **Identity issuer and subject:** fixed local identity labels used to connect the sign-in principal with its person row.
- **Created time:** when the local account row was first made.

The `persons` table does not store the password or profile. A separate `oneid_user_credentials` row stores the generated OneID number and a BCrypt password hash. Profile fields live in their own table. No email is required for this local demo.

## New terms

- **Person/account row:** one saved entry in a database table that represents a Bharat OneID account.
- **UUID:** a long, randomly generated ID used internally to connect a person's records.
- **Password hash:** a one-way BCrypt value used to verify a password without storing the original password.
- **Migration:** a numbered SQL change that Flyway applies once. V2 adds the new `persons` table without editing the earlier V1 migration.
- **Repository:** Java code that reads and writes a particular database table.
- **Service:** Java code that performs an application task. Here, the identity account service finds an existing mapping or creates it on first sign-in.
- **Login success handler:** code Spring runs after a valid password check and before returning the browser to the home page.

## Files involved

- `src/main/resources/db/migration/V2__create_private_person_accounts.sql` creates the table and gives the app role only read/insert permission.
- `src/main/java/in/bharatoneid/identity/persistence/Person.java` describes one database row in Java.
- `PersonRepository.java` contains the database lookup used to find a row by issuer and subject.
- `IdentityAccountService.java` finds the person's row after local authentication.
- `security/OneIdUserDetailsService.java` loads the OneID number, password hash, and role for sign-in.
- `db/migration/V22__add_database_backed_user_accounts_and_sessions.sql` creates the credential and shared-session tables.
- `HomeController.java` reads the account's internal ID and passes it to the page.
- `src/main/resources/templates/home.html` displays the internal account ID after sign-in.

## What you should see

After the code is rebuilt and you sign in, the page displays a **Bharat OneID account ID**. If you sign out and sign in again as the same demo user, the ID should stay the same. The database's unique rule on issuer plus subject prevents duplicate account rows for that user.

This is not identity proofing: the app has not verified a real-world person's identity. It only knows that the submitted password matched the stored local hash.
