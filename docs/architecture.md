# Architecture and Design Decisions

## 1. Architecture Overview

The Chubb APAC Claims Management application follows a modular monolith architecture.

The backend is implemented using Java 17 and Spring Boot 3.4.5. The frontend is an Angular 17 standalone application. PostgreSQL is used for persistence, JWT for authentication, and Kafka for claim-related event publication.

A modular monolith was selected because the assessment scope is small enough to run as one backend application while maintaining clear separation of responsibilities.

This approach reduces deployment complexity and avoids unnecessary distributed transactions. Individual modules could be extracted into services if future business or scaling requirements justify it.

## 2. High-Level Components

### Frontend

Angular 17 provides:
- Login and claimant registration.
- Claim submission and tracking.
- Role-aware claimant and officer views.
- Officer assignment and claim assessment.
- Additional-information request and submission.
- Approval, rejection, and settlement actions.
- Dashboard and claim history views.

The frontend communicates with the backend using REST APIs.

### Backend

Spring Boot provides:
- REST controllers.
- Authentication and authorization.
- Claim workflow business logic.
- Data persistence.
- Dashboard calculations.
- Kafka event publication.
- Validation and centralized exception handling.

### Database

PostgreSQL stores user accounts, claims, and claim history.

Spring Data JPA and Hibernate provide object-relational mapping.

### Messaging

Kafka is used to publish claim-related events to the `claims.events` topic.

Event publication is best-effort in this assessment prototype.

## 3. Backend Package Structure

The backend separates responsibilities into packages:

| Package | Responsibility |
|---|---|
| controller | REST API endpoints |
| service | Business logic and workflow validation |
| repository | Database access through Spring Data JPA |
| entity | JPA entities and domain enums |
| dto | API request and response models |
| security | JWT token handling and authentication filter |
| config | Application and security configuration |
| exception | Centralized API exception handling |

This separation improves maintainability and makes business logic easier to test independently.

## 4. Domain Model

The application currently uses three primary entities.

### AppUser

Stores user identity and authentication information.

Important attributes:
- ID
- Full name
- Email
- Password hash
- Role
- Creation timestamp

Roles:
- CLAIMANT
- OFFICER
- ADMIN

### Claim

Stores the insurance claim and its current workflow state.

Important attributes:
- Claim reference number
- Claimant
- Assigned officer
- Claim type
- Incident description and date
- Estimated amount
- Approved amount
- Decision reason
- Additional information
- Current status
- Creation and update timestamps
- Optimistic-lock version

Claim types:
- MOTOR
- PROPERTY

Claim statuses:
- SUBMITTED
- UNDER_REVIEW
- ADDITIONAL_INFO_REQUIRED
- APPROVED
- REJECTED
- SETTLED

### ClaimHistory

Stores workflow history entries.

Each history record references:
- The claim.
- The user who performed the action.
- The resulting status.
- An optional note.
- The timestamp.

This provides a chronological record of claim workflow changes.

## 5. Database Relationships

- One claimant can create multiple claims.
- One officer can be assigned multiple claims.
- A claim can have multiple history records.
- Each history record references the user responsible for the change.

The `claims` table uses a unique claim reference index and a status index.

The Claim entity uses JPA `@Version` for optimistic locking to help prevent concurrent updates from silently overwriting each other.

Hibernate schema update is used for this assessment prototype. Production deployments should use controlled schema migrations through Flyway or Liquibase.

Refer to `database-design.md` for detailed table and relationship information.

## 6. Authentication and Authorization

Spring Security protects application endpoints.

Authentication flow:

1. User submits email and password.
2. Backend validates the credentials.
3. Passwords are verified using BCrypt.
4. Backend issues a JWT token.
5. Frontend sends the token in the Authorization header.
6. JWT authentication filter validates the token for protected requests.

The application supports CLAIMANT, OFFICER, and ADMIN roles.

Authorization rules include:
- Public registration creates CLAIMANT accounts only.
- Claimants can access only their own claims.
- Officers and administrators can access staff claim workflows.
- Only staff can assign claims, request additional information, make decisions, and settle claims.
- Only the original claimant can submit additional information.
- Claimants cannot access the staff dashboard.

The backend is the authoritative security boundary. Frontend role-based visibility is only a user-experience feature.

## 7. Claim Workflow

The primary claim lifecycle is:

1. Claimant submits a claim.
2. Backend creates the claim with SUBMITTED status.
3. Staff assigns the claim to an officer.
4. Claim moves to UNDER_REVIEW.
5. Officer reviews the claim.
6. Officer may request additional information.
7. Claimant submits the requested text information.
8. Claim returns to UNDER_REVIEW.
9. Officer approves or rejects the claim.
10. An approved claim can be settled.

Business rules are enforced in the service layer rather than relying only on frontend controls.

Each workflow change is recorded in ClaimHistory.

## 8. REST API Design

REST is used for synchronous commands and queries.

Examples:
- Authentication and registration.
- Claim creation and retrieval.
- Claim assignment.
- Additional-information requests and submission.
- Approval, rejection, and settlement.
- Dashboard and history retrieval.

DTO records define the request and response structures. Validation annotations are used to validate incoming requests.

OpenAPI/Swagger documentation and generated frontend clients are possible future improvements.

## 9. Kafka Event Publication

Claim-related events are published to the `claims.events` Kafka topic.

The current implementation publishes events for:
- Claim submitted.
- Claim assigned.
- Claim status changed.
- Claim decision made.
- Claim settled.
- Additional information submitted.

The event includes the event type, claim reference number, and status.

Kafka publication is best-effort in this prototype. Publishing failures are handled so that the main claim API remains available.

This does not guarantee that every event will be delivered.

Production improvements should include:
- Transactional outbox pattern.
- Schema registry and event versioning.
- Retry and dead-letter queue strategy.
- Idempotent consumers.
- Monitoring and alerting for failed events.

## 10. Dashboard and Liability Calculation

The staff dashboard provides claim counts and an indicative outstanding liability metric.

The current calculation:
- Excludes REJECTED claims.
- Excludes SETTLED claims.
- Uses approved amount for APPROVED claims.
- Uses estimated amount for other included claims.

This is an assessment-level indicator, not a production insurance reserve calculation.

A production implementation would require currency conversion, policy limits, deductibles, recoveries, approved reserves, and market-specific accounting rules.

## 11. Error Handling and Validation

The backend uses Jakarta Bean Validation for request validation.

Examples include:
- Required fields.
- Valid email format.
- Minimum password length.
- Positive estimated claim amount.
- Maximum description and note lengths.

A centralized API exception handler provides consistent error responses.

Workflow and ownership checks are enforced by the service layer.

## 12. Design Trade-offs

### Modular monolith instead of microservices

A modular monolith reduces infrastructure and deployment overhead for the assessment scope while retaining separation of concerns.

### REST for commands and queries

REST provides immediate responses for user-driven operations and keeps the frontend integration straightforward.

### Kafka for event publication

Kafka provides a foundation for asynchronous integrations without making the current API dependent on downstream consumers.

### PostgreSQL for persistence

PostgreSQL provides relational integrity for users, claims, assignments, and history.

### Optimistic locking

The JPA version field helps detect concurrent claim updates without requiring pessimistic locks for every operation.

## 13. Production Hardening

The following improvements are recommended before production deployment:

- Replace demo credentials and local secrets with secure secret management.
- Use database migrations instead of Hibernate schema update.
- Introduce refresh-token and session-revocation strategies.
- Add API rate limiting and stronger security monitoring.
- Add pagination and filtering for large claim queues.
- Improve audit retention and personally identifiable information protection.
- Implement document metadata, secure object storage, file validation, and malware scanning.
- Add email and SMS notification integrations.
- Integrate policy coverage validation and payment systems.
- Implement transactional outbox and resilient Kafka consumers.
- Add API integration tests, Testcontainers, contract tests, and Angular end-to-end tests.
- Add monitoring, logging, and operational alerting.

## 14. Current Scope Limitations

This assessment prototype does not currently implement:
- Binary document upload or storage.
- Malware scanning.
- Payment-provider integration.
- Email or SMS notifications.
- Full policy coverage validation.
- Guaranteed Kafka event delivery.
- Production-grade API documentation.
- Full end-to-end and performance testing.

Additional information is currently captured as text only.
