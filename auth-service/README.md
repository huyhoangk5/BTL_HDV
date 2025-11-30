# auth-service
Spring Boot 3.4.11 + Spring Security 6 demo project implementing JWT access token + refresh token.
Run with JDK 21.

## Run
```bash
export JWT_SECRET="a-very-long-secret-at-least-256-bits-change-me"
mvn -q spring-boot:run
```

Default DB: H2 (in-memory). H2 console: http://localhost:8080/h2-console 
JDBC URL (for SQL Workbench or external tools): `jdbc:h2:mem:authdb`

## Endpoints
- POST /api/auth/register
- POST /api/auth/login
- POST /api/auth/refresh-token
- POST /api/auth/logout
- GET  /api/protected (example protected endpoint)

