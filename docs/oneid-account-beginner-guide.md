# Your OneID account: beginner guide

The **Account** page at `/account` explains the local identity record used by this student project. It shows a random project reference, the local sign-in method, and when the record was created. It also links to the account activity and data export pages.

## Creating an account and signing in

The user first opens **Set up card and fingerprint** at `/hardware-demo`. The page must receive an RFID tap first and then a successful fingerprint enrollment. The card UID is stored only as a one-way digest in the browser session; the fingerprint template remains inside the sensor and the app keeps its assigned slot. Then `/signup` reuses these staged values and asks for the fictional profile fields and password. The database stores a BCrypt password hash in `oneid_user_credentials`, links the hardware references to the person record, and generates a `BOI-...` number. Save the number. On `/login`, enter it with the password you chose.

## What happens when you sign in

1. Spring Security looks up the OneID number and BCrypt hash in PostgreSQL and verifies the submitted password.
2. The app stores a server-side session in PostgreSQL and associates it with the internal person UUID.
3. The application uses that UUID to associate your practice records and activity with your account.

The app never stores the submitted password in plaintext. The hash is kept separately from profile and application data. Accounts created before this change cannot be migrated automatically because their passwords were never stored in this database.

## Beginner definitions

- **Credential row**: a database record that contains the OneID number and password hash used for sign-in.
- **Session**: server-side sign-in state stored in PostgreSQL and associated with the browser's session cookie.
- **UUID**: a long, randomly generated reference used by software to distinguish one record from another.
- **Local account reference**: the UUID Bharat OneID uses inside this demo. It is not a national identity number and is not accepted by any real public service.

## Files involved

- `identity/web/IdentityAccountPageController.java` finds the signed-in person's existing account row and opens the account page.
- `templates/account.html` displays the safe account details and links to the person's activity and export.
- `identity/application/IdentityAccountService.java` matches the trusted sign-in issuer and subject to the app's internal person record.
- `identity/persistence/Person.java` represents that minimal database row.
- `db/migration/V2__create_private_person_accounts.sql` creates the row structure and its uniqueness rule.
- `identity/web/RegistrationPageController.java` manages the separate hardware demo session, verifies the two scan events, and requires both before signup.
- `identity/application/IdentityRegistrationService.java` creates the local account link, saves the profile, and pairs the RFID digest and sensor slot.
- `security/OneIdUserDetailsService.java` loads the credential row for sign-in.
- `db/migration/V22__add_database_backed_user_accounts_and_sessions.sql` creates credential and session storage.
- `db/migration/V21__add_local_signup_hardware_credentials.sql` creates the table for the hashed card UID and fingerprint slot. It does not store fingerprint data.

The page does not add a profile, collect a government identifier, or connect an external service. Telegram is being used as an optional demo booking channel for OneID registration appointments; the bot does not request identity information.
