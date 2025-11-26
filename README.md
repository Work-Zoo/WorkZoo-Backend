# Freelancer Portal Backend (MongoDB + Gmail SMTP)

Spring Boot backend for a three-sided freelancer marketplace:

- **Admin**
- **Client**
- **Freelancer**

## Tech stack

- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data MongoDB
- Spring Mail (Gmail SMTP)
- Bean Validation
- RESTful APIs

## Run locally

1. Start MongoDB on `mongodb://localhost:27017` (or change URI in `application.yml`).
2. Set environment variables (or use `.env` pattern):
   - `GMAIL_USERNAME`
   - `GMAIL_APP_PASSWORD`
3. Run:

```bash
mvn clean install
mvn spring-boot:run
```

App: `http://localhost:8080`

Roles: `ADMIN`, `CLIENT`, `FREELANCER`
