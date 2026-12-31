# PasheAchi — Ward-Level Aid & Resource Coordination Platform

PasheAchi is a lightweight, hackathon-ready web application built for **SDG 17 — Target 17.17** (*Encourage and promote effective public, public-private and civil society partnerships*). It coordinates ward-level relief needs across local NGOs, corporate CSR donors, university volunteer clubs, and ward coordinators to prevent duplicate shipments and close urgent aid gaps.

## Key Capabilities

- **Live Public Aid Board (`/`)**: Open to all visitors without sign-in. Displays real-time totals (Active Needs, Items Pledged, Items Delivered), ward and urgency filters, and three-stage progress bars.
- **Capped Partial Pledges**: Donors can pledge any positive quantity up to `quantityNeeded - quantityPledged`. Enforced in both HTML form inputs and `@Transactional` service logic. Once fully pledged, the need transitions to `FULLY_PLEDGED` and the pledge form closes automatically.
- **Three-Stage Live Tracking**: Every need displays exact **Needed**, **Pledged**, and **Delivered** counts alongside Amber (Pledged) and Emerald (Delivered) progress bars across the `PLEDGED -> SENT -> DELIVERED` pledge lifecycle.
- **Urgency & Deadline Priority**: Open and partially pledged needs are always prioritized over fully delivered needs, ordered by `CRITICAL > HIGH > NORMAL` and earliest deadline.
- **Same-Ward Duplicate Detection**: When an NGO posts a need, PasheAchi checks for active (`PENDING`, `APPROVED`, or not-yet-delivered) needs in the same ward matching the item name or category (case-insensitive) and flags a clear warning for both the NGO and Coordinator.

## Tech Stack & Dependency Versions

- **Java**: 17
- **Spring Boot**: 3.5.0 (Maven)
  - `spring-boot-starter-web`
  - `spring-boot-starter-data-jpa`
  - `spring-boot-starter-security`
  - `spring-boot-starter-validation`
  - `spring-boot-starter-thymeleaf`
  - `spring-boot-starter-test` & `spring-security-test` (test scope)
- **Database**: MySQL (`mysql-connector-j`) for runtime; H2 in-memory (`com.h2database:h2`, test scope) for JUnit 5 tests
- **Frontend**: HTML5, Thymeleaf, Tailwind CSS v4 via Browser Play CDN (`https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4`), zero custom JavaScript

## Environment Variables

Configure MySQL in `src/main/resources/application.properties` via environment variables (safe local defaults are included):

| Variable | Description | Default |
|---|---|---|
| `DB_URL` | JDBC URL for MySQL | `jdbc:mysql://localhost:3306/pasheachi?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Dhaka` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *(empty)* |
| `PORT` | HTTP server port | `8080` |

## Build & Run Steps

1. Ensure MySQL 8+ is running locally (see [docs/setup.md](docs/setup.md)).
2. Export your MySQL credentials if needed (PowerShell example):
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_mysql_password"
   ```
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. Open `http://localhost:8080` in your browser.
5. Run automated tests (uses H2 in-memory database, no MySQL required):
   ```bash
   mvn test
   ```

## Pre-Seeded Demo Accounts (`/login`)

| Role | Organization | Email | Password |
|---|---|---|---|
| `NGO` | Dhaka Relief Foundation | `ngo@pasheachi.demo` | `demo123` |
| `DONOR` | Apex Textiles CSR | `donor@pasheachi.demo` | `demo123` |
| `DONOR` | SEU Volunteer Club | `club@pasheachi.demo` | `demo123` |
| `COORDINATOR` | Dhaka Ward Coordination Cell | `coordinator@pasheachi.demo` | `demo123` |

## Documentation

- [Project Overview & SDG 17.17 Alignment](docs/overview.md)
- [Setup, Testing & JAR Deployment Guide](docs/setup.md)

## AI and Third-Party Tools Used

- **Spring Boot 3.5.0 & Spring Ecosystem**: Server-side MVC, JPA persistence, Bean Validation, and BCrypt-backed role security.
- **Tailwind CSS v4 (Browser Play CDN)**: Utility-first responsive UI styling with the 60-30-10 warm color palette without a Node.js build step.
- **AI Coding Assistant**: Used to accelerate scaffolding of standard Spring Boot layers, Thymeleaf templates, and JUnit 5 test cases while adhering strictly to project constraints.

## What the Team Built

- Domain model (`User`, `Need`, `Pledge`) and transactional business rule enforcement for capped partial pledges, three-stage fulfillment tracking, priority sorting, and same-ward duplicate alerts.
- Role-based workflows and dashboards for Public Visitors, NGOs, Donors, and Ward Coordinators with zero custom JavaScript.
- Realistic Dhaka ward seed data (`DataInitializer`) demonstrating multi-donor partial pledges, `FULLY_PLEDGED` closure, and pending duplicate coordinator review.
- Repeatable JUnit 5 + SpringBootTest + H2 automated test suite verifying all four core rules and role-based route protection.
