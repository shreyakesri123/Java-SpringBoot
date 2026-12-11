# Spring Boot JWT Authentication with MySQL

Spring Boot 3.4 + Spring Security + JWT (JJWT 0.12.6) + Spring Data JPA + MySQL, Java 17, Maven.

## Setup

1. Create the database:

   ```sql
   CREATE DATABASE jwt_demo;
   ```

2. No JWT secret is needed: a random signing key is generated at startup
   (tokens issued before a restart become invalid).

3. Edit `src/main/resources/application.properties`:
   - `spring.datasource.password` -> your MySQL password

4. Run:

   ```bash
   mvn spring-boot:run
   ```

## Import into an IDE

- IntelliJ IDEA: File > Open > select `pom.xml` > Open as Project.
- Eclipse/STS: File > Import > Existing Maven Projects.

## API

| Method | Endpoint             | Security     |
| ------ | -------------------- | ------------ |
| POST   | `/api/auth/register` | Public       |
| POST   | `/api/auth/login`    | Public       |
| GET    | `/api/users/me`      | JWT required |
| GET    | `/api/users/welcome` | JWT required |

## Testing

Import `postman_collection.json` into Postman. Register or Login stores the token in the
`token` collection variable, which the secured requests use as a Bearer token.

Calling a secured endpoint without a token is rejected (401/403 depending on Spring Security
version/config).

## For production

Add role-based authorization, stronger password policies, token refresh/revocation, and
externalized secrets (environment variables or a secrets manager).
