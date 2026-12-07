# Vercel and Supabase Deployment

This project is a Spring Boot server-rendered app. Deploy it on Vercel using the Container Runtime, which builds the root `Dockerfile`; this Vercel feature is currently beta. Supabase provides PostgreSQL storage, while Bharat OneID handles its own OneID/password login. The app does not use Supabase Auth.

## Supabase database setup

1. Create a Supabase project in a region close to the Vercel deployment region.
2. In the Supabase SQL Editor, create the runtime role before the first Flyway migration. Replace the password with a strong secret and do not commit it:

   ```sql
   CREATE ROLE oneid_app LOGIN PASSWORD 'replace-with-a-strong-secret';
   GRANT CONNECT ON DATABASE postgres TO oneid_app;
   ```

3. In the Supabase **Connect** dialog, select **Session pooler** and copy its host. Use session mode for both application and Flyway connections: Flyway uses PostgreSQL advisory locks, which require a session-capable connection. The Vercel container can reach Supabase's shared pooler over IPv4.
4. Configure the following Vercel environment variables for Production and Preview as appropriate. Use the actual pooler host and project reference from Supabase; do not include angle brackets in the values.

   | Variable | Value |
   | --- | --- |
   | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://POOLER_HOST:5432/postgres?sslmode=require` |
   | `SPRING_DATASOURCE_USERNAME` | `oneid_app.PROJECT_REF` |
   | `SPRING_DATASOURCE_PASSWORD` | Password assigned to the `oneid_app` role |
   | `SPRING_FLYWAY_URL` | Same session-pooler JDBC URL |
   | `SPRING_FLYWAY_USER` | `postgres.PROJECT_REF` |
   | `SPRING_FLYWAY_PASSWORD` | Supabase database password |
   | `SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE` | `2` |
   | `SESSION_COOKIE_SECURE` | `true` |

The Flyway role must be able to create and alter schema objects. Migrations grant the `oneid_app` role the runtime permissions it needs, including access to database-backed sessions. Keep the Supabase database password and the app-role password in Vercel's encrypted environment settings, not in source files.

## Deploy

1. Import the repository into Vercel and select the Container framework preset if it is not detected automatically.
2. Add the environment variables above before the first deployment. The root Dockerfile builds the Spring Boot jar and the app listens on Vercel's injected `PORT`.
3. Deploy. Flyway applies the schema migrations at application startup. Check the deployment logs and `https://YOUR_DOMAIN/actuator/health/readiness` after startup.
4. Create an account through `/hardware-demo` and `/signup`. The app generates the OneID number used for later sign-in.

To grant admin access, use the Supabase SQL Editor after creating the account and replace the example OneID with the intended account:

```sql
UPDATE oneid_user_credentials
SET role = 'ONEID_ADMIN'
WHERE oneid_number = 'BOI-REPLACE_WITH_ACCOUNT_NUMBER';
```

The role takes effect after that user signs in again. Never grant the admin role to every signup.

## Security notes

- This remains a fictional learning demo. Do not enter real identity details or documents.
- Passwords use BCrypt hashes; password reset and email verification are not implemented.
- Keep Vercel's `SESSION_COOKIE_SECURE=true` and HTTPS enabled. The local Compose profile turns this off only for `localhost` HTTP.
- Vercel container instances can scale down. Sessions are persisted in Supabase Postgres, so signing in does not depend on one instance's memory.
- `.env` is ignored by Git and excluded from the Docker build context. Add secrets only in local `.env` or the deployment provider's environment settings.