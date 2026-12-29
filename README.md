# Bootcamp Profile
A Java learning project originally created in 2023, revisited in December 2026 to fix its build and improve the signup, login and profile-management flow.

## Run locally
Requires JDK 21 and Maven 3.9+.
```sh
mvn verify
mvn spring-boot:run
```
Open http://127.0.0.1:8080 and create a disposable demo account. The default in-memory H2 data disappears when the process stops.

## Design
- Spring Boot MVC serves a simple same-origin frontend.
- Spring Security handles login, session fixation protection, logout and CSRF.
- BCrypt hashes passwords; a primary-key constraint enforces unique usernames.
- JDBC parameter binding and session-derived account identity protect individual profile operations.
- The profile API returns only public-to-the-owner fields, never password hashes.
- CI runs the Maven verification lifecycle on Java 21.

For a separate database use DB_URL, DB_USER and DB_PASSWORD environment variables. PostgreSQL is supported by the driver and schema; test it before real deployment. Do not reuse an old database or migrate plaintext passwords automatically. Rotate any credentials ever committed to Git; removing configuration from the current tree does not erase Git history.

## Scope and next steps
Local educational demo, not a production identity provider. Before public exposure, add TLS with secure session cookies, rate limiting, dependency review, recovery and verification flows, persistent database migrations, and operational monitoring. No real user data is required.
