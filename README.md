# Chubb APAC Claims Management

A full-stack claims management application developed as an assessment prototype.

The application supports claimant registration, claim submission, claim tracking, officer assignment, claim assessment, additional-information requests, approval, rejection, and settlement.

## 1. Technology Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.4.5 |
| Frontend | Angular 17, TypeScript |
| Database | PostgreSQL 16 |
| Persistence | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| Messaging | Apache Kafka |
| Build | Maven, npm |
| Infrastructure | Docker Compose |
| Testing | JUnit 5, Mockito |

## 2. Implemented Features

### Authentication and Security
- User registration and login using JWT authentication.
- Public registration creates CLAIMANT accounts only.
- Role-based access for CLAIMANT, OFFICER, and ADMIN.
- Claim ownership validation.
- Password hashing using BCrypt.

### Claim Management
- Submit MOTOR and PROPERTY claims.
- Automatic claim reference generation.
- Claim listing and detail retrieval.
- Claimant-specific claim visibility.
- Claim status history and audit notes.

### Officer Workflow
- View the claims queue.
- Retrieve available officers.
- Assign claims to officers.
- Request additional information from claimants.
- Review additional information submitted by claimants.
- Approve or reject claims with decision reasons.
- Settle approved claims.

### Dashboard
- Total claims.
- Submitted claims.
- Claims under review.
- Additional information required.
- Approved and rejected claims.
- Outstanding liability calculation.

### Backend Engineering
- PostgreSQL persistence.
- Optimistic locking using JPA @Version.
- Bean validation.
- Centralized API exception handling.
- Kafka event publication.
- Service-layer workflow validation.

## 3. Architecture

The application follows a modular monolith architecture.

Backend responsibilities are separated into:
- Controller: REST API endpoints.
- Service: Business logic and workflow rules.
- Repository: Database access.
- Entity: JPA persistence models.
- DTO: API request and response objects.
- Security: JWT authentication and authorization.
- Config: Application configuration.

The Angular frontend communicates with the Spring Boot backend through REST APIs.

Kafka is used for claim-related event publication. Event publication is best-effort in this prototype, so the API remains usable if Kafka is unavailable.

## 4. Prerequisites

Install the following:

- Java 17 or later.
- Maven 3.9 or later.
- Node.js 20 or later.
- npm.
- Docker Desktop or Docker Engine with Docker Compose.

## 5. Quick Start

### Step 1: Start backend infrastructure and API

From the project root, run:

`docker compose up --build`

This starts:
- PostgreSQL on port 5432.
- Zookeeper on port 2181.
- Kafka on port 9092.
- Spring Boot API on port 8080.

### Step 2: Start Angular frontend

Open another terminal:

`cd frontend`

Install dependencies:

`npm install`

Start the frontend:

`npm start`

If using Windows PowerShell, use `npm.cmd` instead of `npm` if script execution is blocked.

### Step 3: Open the application

Frontend: http://localhost:4200

Backend: http://localhost:8080

## 6. Demo Credentials

| Role | Email | Password |
|---|---|---|
| Claimant | customer@chubb.demo | Customer@123 |
| Officer | officer@chubb.demo | Officer@123 |

Demo accounts are seeded by the backend.

Public registration always creates a CLAIMANT account. Officer and administrator accounts must be provisioned separately.

These credentials are for local assessment demonstration only.

## 7. Running Backend Without Docker

Start PostgreSQL first. Kafka can be unavailable for API-only local development.

Navigate to the backend directory:

`cd backend`

Run:

`mvn spring-boot:run`

Default database configuration:

- URL: jdbc:postgresql://localhost:5432/claimsdb
- Username: claims
- Password: claims123

Configuration can be overridden using DB_URL, DB_USERNAME, and DB_PASSWORD.

Use KAFKA_BOOTSTRAP_SERVERS to configure the Kafka connection.

Change JWT_SECRET before any non-local deployment.

## 8. Running Tests

Navigate to the backend directory:

`cd backend`

Run:

`mvn clean test`

Latest verified backend test result:

| Test Class | Tests | Failures | Errors |
|---|---:|---:|---:|
| ClaimServiceTest | 8 | 0 | 0 |
| ClaimStatusTest | 6 | 0 | 0 |
| Total | 14 | 0 | 0 |

Build result: BUILD SUCCESS.

The current automated tests cover service workflow rules and claim status transitions. Full API integration, database integration, Kafka integration, and Angular end-to-end testing are not included.

## 9. Main API Endpoints

Authentication:

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/auth/register | Register claimant |
| POST | /api/auth/login | Login and obtain JWT |

Claim APIs:

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/claims | Create claim |
| GET | /api/claims | List accessible claims |
| GET | /api/claims/{ref} | Get claim details |
| GET | /api/claims/{ref}/history | Get claim history |
| GET | /api/claims/officers | List officers |
| PUT | /api/claims/{ref}/assign | Assign claim |
| PATCH | /api/claims/{ref}/status | Request additional information |
| POST | /api/claims/{ref}/additional-information | Submit additional information |
| POST | /api/claims/{ref}/decision | Approve or reject claim |
| POST | /api/claims/{ref}/settle | Settle approved claim |

Dashboard:

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/dashboard | Staff dashboard metrics |

All protected endpoints require a JWT bearer token.

Refer to docs/api-examples.md for request examples and workflow details.

## 10. Claim Lifecycle

1. Claimant registers and logs in.
2. Claimant submits a claim.
3. Claim is created with SUBMITTED status.
4. Staff assigns the claim to an officer.
5. Claim moves to UNDER_REVIEW.
6. Officer may request additional information.
7. Claimant submits the requested information.
8. Claim returns to UNDER_REVIEW.
9. Officer approves or rejects the claim.
10. An approved claim can be settled.

Claim workflow changes are recorded in claim history.

## 11. Database Design

The application uses PostgreSQL with Spring Data JPA and Hibernate.

Primary entities:
- app_users
- claims
- claim_history

The Claim entity uses optimistic locking through the JPA @Version field.

For this assessment prototype, Hibernate uses schema update configuration. A production deployment should use controlled database migrations such as Flyway or Liquibase.

Refer to docs/database-design.md for the database structure and relationships.

## 12. Assessment Scope and Limitations

This is a time-boxed assessment prototype, not a production insurance platform.

Not implemented:
- Binary document upload and storage.
- Malware scanning.
- Email and SMS notifications.
- Payment-provider or settlement integration.
- Complete policy coverage validation.
- Production-grade API documentation using OpenAPI/Swagger.
- Transactional outbox and guaranteed Kafka event delivery.
- Full API, database, frontend end-to-end, load, and penetration testing.
- Production-grade audit retention and market-level access controls.

Additional information is currently submitted as text. It does not upload supporting files.

## 13. Dashboard Liability Calculation

The dashboard excludes REJECTED and SETTLED claims.

- APPROVED claims contribute their approved amount.
- Other included claims contribute their estimated amount.

This is an indicative assessment metric, not a production actuarial reserve or payment calculation.

## 14. Documentation

Additional project documentation:

- docs/architecture.md - Architecture and design decisions.
- docs/database-design.md - Database schema and relationships.
- docs/api-examples.md - API endpoints and example requests.
- docs/test-report.md - Automated test results and limitations.
- docs/walkthrough.md - Demonstration workflow.
- AI_WORKING_JOURNAL.md - AI assistance and development notes.
