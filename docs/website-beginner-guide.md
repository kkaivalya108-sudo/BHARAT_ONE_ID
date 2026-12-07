# Bharat OneID website: beginner guide

## What changed

The root address `http://localhost:8080` shows the sign-in page. After you sign in, the page links to the browser catalog and your demo applications.

The browser pages now share a small, reusable stylesheet at `src/main/resources/static/css/site.css`. A **stylesheet** controls how HTML looks: spacing, text, colors, buttons, and how the layout adjusts on narrow screens. The stylesheet is public so the signed-out page can load its design too; it contains no account data or application logic.

The page is deliberately a demo. It uses the OneID account created through signup and displays its internal account ID. Never use a real identity number or real personal data here.

## Files and new terms

- `src/main/java/in/bharatoneid/web/HomeController.java` is a **controller**: Java code that receives a browser request and chooses what page to return. It passes the signed-in database principal to the page.
- `src/main/resources/templates/home.html` is a **Thymeleaf template**: an HTML page with small placeholders that Spring fills in, such as the signed-in account name.
- `src/main/resources/static/css/site.css` is the shared **CSS stylesheet** for page colors, spacing, readable text, buttons, and mobile layouts. The templates link to it instead of repeating a separate style block on every page.
- `pom.xml` includes **Thymeleaf** and **Spring Session JDBC**. Thymeleaf renders pages; Spring Session stores sign-in state in PostgreSQL so it survives container changes.
- `security/OneIdUserDetailsService.java` loads a OneID number and BCrypt hash from PostgreSQL during sign-in.
- `security/SecurityConfiguration.java` defines the login, session, CSRF, API, and staff-role rules checked before requests reach controllers.
- `db/migration/V22__add_database_backed_user_accounts_and_sessions.sql` creates the credential and session tables.

## What happens when you sign in

1. Open `http://localhost:8080`.
2. Choose **Sign in** and enter the OneID number generated at signup plus the password you chose.
3. Spring checks the password against its BCrypt hash and starts a server-side **session** in PostgreSQL. The browser receives a session cookie, not the password hash.
4. The home page shows your Bharat OneID **internal account ID**. The app uses that UUID to connect later sign-ins to the same account.
5. Choose **Sign out** to end that browser session.

The password is sent to the app over the local connection and verified using a one-way BCrypt hash. The app does not store it in plaintext and does not require an email address. Use invented details only.

## Start the updated page

In PowerShell, go to the project folder and run:

```powershell
docker compose up --build -d app
```

This builds and restarts the Spring app. It leaves PostgreSQL data in place. JDBC-backed sessions may remain active after a restart.

Wait for the services to start, then open `http://localhost:8080`. The health check is at `http://localhost:8080/actuator/health`.

## Why the page and API have different sign-in behavior

The web page and `/api/v1/me` use the same browser **session**. State-changing API calls also require a CSRF token. You can use the browser website without setting up a separate API tool.

This is a local learning prototype, not a production identity website. Password reset and email verification are not implemented; do not use real identity or profile data.
