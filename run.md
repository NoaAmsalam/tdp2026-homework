# IssueFlow — Setup, Build & Run Instructions

## Prerequisites

- Java 21 (JDK) — [Download Adoptium Temurin](https://adoptium.net/temurin/releases/?version=21)
- Docker & Docker Compose — [Download Docker Desktop](https://www.docker.com/products/docker-desktop/)
- Maven (bundled with `mvnw` wrapper — no separate install needed)

## 1. Start the Database

```bash
cd issueflow-java
docker compose up -d
```

This starts a PostgreSQL instance on port 5432 with:
- Database: `issueflow`
- Username: `issueflow`
- Password: `issueflow`

## 2. Build the Project

```bash
./mvnw clean package -DskipTests
```

## 3. Run the Application

```bash
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

Alternatively, run the packaged JAR:
```bash
java -jar target/issueflow-0.0.1-SNAPSHOT.jar
```

## 4. Run the Tests

```bash
./mvnw test
```

## 5. Verify the API

Once running, test with:
```bash
curl http://localhost:8080/users
```

Should return `[]` (empty list) on first run.

## Notes

- Hibernate auto-creates all database tables on startup (`ddl-auto: update`)
- No manual SQL migration needed
- The escalation scheduler runs every 60 seconds automatically
- To reset the database: `docker compose down` then `docker compose up -d`
