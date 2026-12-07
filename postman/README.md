# Complete Postman guide for Bharat OneID

This guide explains how to import the local collection, sign in through the app's custom OneID/password form, and try protected API requests. It assumes Docker Desktop is installed and the app and PostgreSQL are running.

## Beginner words

- **Postman** is an app for sending requests to APIs and viewing their responses.
- An **API** is a way for one program to ask another program for information or an action.
- A **request** is the method (such as GET) plus the URL and any needed authorization.
- **GET** means “read information.” These two GET requests do not create or change data.
- A **session cookie** is a private value Postman stores after sign-in and sends with later requests.
- A **CSRF token** is a per-session value required by the login form and any request that changes data.
- A **collection** is a saved folder of requests and settings.

## Before opening Postman

1. Start Docker Desktop and wait for it to finish starting.
2. In PowerShell, go to your project folder:

   ```powershell
   cd "$HOME\OneDrive\Desktop\Bharat_one_id"
   ```

3. Start or rebuild the services:

   ```powershell
   docker compose up --build -d
   ```

   Docker Compose starts only the app. PostgreSQL is hosted by Supabase and must be configured in `.env` first.

4. Check the app at [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health). It should show `"status":"UP"`.

## Import the collection

1. Open Postman.
2. Click **Import**.
3. Choose **Files** (or **Upload Files**, depending on your Postman version).
4. Browse to the project folder, open `postman`, and select `Bharat-OneID-Local.postman_collection.json`.
5. Click **Import**. Postman should add **Bharat OneID - Local API** to the Collections sidebar.

Importing creates a new collection. It does not change requests that were already open in Postman.

## Sign in from Postman

1. Select the collection's variables or a private local environment and set `oneIdNumber` and `password` to the values from your local demo account. Do not sync these credentials to a shared workspace.
2. Send **GET Sign-in page**. Its test script reads the CSRF form value into `csrfToken`; Postman also saves the session cookie.
3. Send **POST Sign in**. It submits the OneID, password, and CSRF value. Postman follows the redirect and keeps the resulting `SESSION` cookie in its cookie jar.
4. Send the GET requests. They reuse that cookie. Sign out of the website or clear Postman's cookie jar to end the API session.

Postman does not use OAuth or bearer tokens for this project. Treat the session cookie like a password and do not share it.

## Send the two requests

Both requests are saved in the collection and use the session cookie created by **POST Sign in**. Select each request and click **Send**.

### Request 1: List the demo programs

- Request name: **GET List programs**
- Method: `GET`
- URL: `http://localhost:8080/api/v1/programs`
- Expected result: **200 OK** and a JSON list containing `demo-education-support`.

This is fictional sample catalog data. It is not an official government program and has no real eligibility rules.

### Request 2: Show your internal account reference

- Request name: **GET My OneID account**
- Method: `GET`
- URL: `http://localhost:8080/api/v1/me`
- Expected result: **200 OK** with a `personId` and an `issuer`.

The `personId` is a random internal account reference made by Bharat OneID. The issuer is a fixed local identifier. The response should not contain your password or session cookie.

## Understand common errors

| What you see | What it means | What to do |
|---|---|---|
| `200 OK` | The request worked. | Read the JSON response. |
| `401 Unauthorized` | The request does not have a signed-in session. | Send **GET Sign-in page** and **POST Sign in** again. |
| `403 Forbidden` | The account lacks a required role, or a state-changing request has an invalid CSRF token. | Check the account role or fetch a fresh login form and CSRF value. |
| `404 Not Found` | The URL is not recognized. | Check the URL spelling and confirm the latest app is running. |
| Connection refused / site cannot be reached | The app is not reachable on that port. | Check Docker Desktop, run `docker compose ps`, and check the health link above. |

### Check whether a request is sending a token

Select **GET Sign-in page** before **POST Sign in**. Postman should show a `SESSION` cookie for `localhost` in its cookie manager. No `Authorization` header is required.

If **GET List programs** returns `200 OK` but **GET My OneID account** returns `401`, copy the `/api/v1/me` response body and share it without any token. The response body helps identify the remaining cause.

## Stop the local services

When you are finished, run this from the project folder:

```powershell
docker compose down
```

This stops the app container. Supabase remains online and retains the database.
