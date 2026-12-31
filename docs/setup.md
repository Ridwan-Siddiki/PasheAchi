# PasheAchi — Setup, Testing & Deployment Guide

## Prerequisites

- **Java 17+** (JDK 17 or newer)
- **Apache Maven 3.9+**
- **MySQL 8.0+** (required for running the application locally; not required for `mvn test`)

## 1. Local MySQL Setup

PasheAchi connects to MySQL using environment variables defined in `src/main/resources/application.properties`. Because the default JDBC URL includes `createDatabaseIfNotExist=true`, MySQL will create the `pasheachi` schema automatically if your database user has create privileges.

To create the database manually in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS pasheachi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Set environment variables before running (replace with your local MySQL credentials):

**Windows PowerShell:**
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/pasheachi?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Dhaka"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_password"
```

**Linux / macOS:**
```bash
export DB_URL="jdbc:mysql://localhost:3306/pasheachi?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Dhaka"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"
```

Start the application in development mode:

```bash
mvn spring-boot:run
```

On first startup against an empty database, `DataInitializer` seeds the 4 demo accounts and 8 Dhaka ward aid scenarios automatically. Visit `http://localhost:8080`.

## 2. Running Automated Tests

Automated tests run against an isolated H2 in-memory database configured in `src/test/resources/application-test.properties` (`@ActiveProfiles("test")`), so no MySQL instance is required.

```bash
mvn test
```

The test suite (`PasheAchiApplicationTests`) verifies:
1. Capped partial pledges summing to the exact cap (`300 + 200 = 500`) and rejecting over-pledges.
2. Three-stage tracking totals (`Needed`, `Pledged`, `Delivered`) across `PLEDGED -> SENT -> DELIVERED`.
3. Urgency and deadline sorting (`open/partially-pledged` before `fully delivered`, `CRITICAL > HIGH > NORMAL`, earliest deadline).
4. Same-ward case-insensitive duplicate detection warnings.
5. Public board rendering, login page demo credentials, and role-based route protection.

## 3. Standard JAR Deployment

Build an executable Spring Boot fat JAR:

```bash
mvn clean package
```

Run the packaged JAR with production environment variables:

```bash
export DB_URL="jdbc:mysql://your-mysql-host:3306/pasheachi?useSSL=true&serverTimezone=Asia/Dhaka"
export DB_USERNAME="pasheachi_app"
export DB_PASSWORD="strong_secret_password"
export PORT="8080"

java -jar target/pasheachi-1.0.0.jar
```

On Windows PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/pasheachi?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Dhaka"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_password"
$env:PORT="8080"

java -jar target\pasheachi-1.0.0.jar
```
