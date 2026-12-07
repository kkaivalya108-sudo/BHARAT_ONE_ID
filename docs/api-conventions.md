# API naming and response conventions

These conventions guide the project's APIs. `GET /api/v1/me`, `/api/v1/me/activity`, `/api/v1/me/export`, `/api/v1/programs`, and `/api/v1/service-applications` are protected API endpoints. Browser pages also provide a demo application flow; the browser and API share the same signed-in session.

- Prefix public routes with `/api/v1`.
- Use plural, lowercase, kebab-case resource nouns: `/api/v1/service-applications`.
- Nest only when it expresses a clear ownership relationship; avoid deeply nested routes.
- Use HTTP methods by intent: GET reads, POST creates/actions, PUT replaces, PATCH partially updates, DELETE only when the domain and retention policy permit deletion.
- Use opaque identifiers in URLs; never put national identifiers, tokens, or personal attributes in paths or query strings.
- Return JSON with `application/json`; return errors as RFC 9457 Problem Details using `application/problem+json`.
- Validate input at the HTTP boundary and translate failures to stable, non-sensitive error codes. Do not return SQL, stack traces, or internal provider details.
- Use ISO 8601 UTC timestamps. Define pagination, sorting, idempotency, and concurrency semantics per endpoint before publishing it.
- The app returns a UUID `X-Correlation-ID` response header for each request, preserving a valid UUID request header or generating one. Include this request-scoped ID in logs/audit events, never personal data.
- Require explicit authorization checks in each use case; do not treat resource identifiers as authorization.
- The application API is described in [openapi-v1.yaml](openapi-v1.yaml). Review backwards compatibility before changing released contracts.

## Current protected example: `GET /api/v1/me`

This endpoint uses the signed-in session to find the caller's private `persons` row. It returns the internal `personId` UUID, local issuer, and that person's fictional OneID profile. It never returns a password or session cookie. The endpoint is for the current caller only.

## Current protected example: `GET /api/v1/programs`

Returns the active program catalog. It contains public program metadata only and requires a signed-in session. The demo catalog entry is fictional and must not be presented as a real program or eligibility decision.

## Protected application API

`/api/v1/service-applications` supports listing the caller's practice records, creating one using fictional answers saved in the person's profile, reading one owned record, and recording a withdrawal. Every route requires a signed-in session and derives the person from the authenticated principal. State-changing requests require the session's CSRF token. The list route uses zero-based `page` and `size` query parameters (defaults: 0 and 20; maximum size: 50), ordered newest first. The submit route requires a UUID `Idempotency-Key`; reuse the same key for a retry of the same action. The application row stores the demo result and ruleset version, not the profile answers.

## Protected account activity API

`GET /api/v1/me/activity` returns a paginated list of safe event descriptions and UTC timestamps for the account identified by the caller's session. It does not accept a person ID, expose raw audit metadata, or return another account's events. `page` is zero-based (default 0) and `size` defaults to 20 with a maximum of 50.

## Protected account data export API

`GET /api/v1/me/export` returns a minimized JSON copy of the authenticated account's local reference, fictional profile, applications, and safe activity descriptions. The caller cannot choose another account ID. The response is marked `Cache-Control: no-store`, and each download appends an activity event. It excludes credentials, access tokens, email, government identifiers, and identity documents.
