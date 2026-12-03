# Suggested 10–15 Minute Assessment Walkthrough

## 1. Problem and scope (1 minute)

The application is a claims management MVP for two main user roles:

- Claimant: registers, submits claims, tracks claim status, and provides additional information when requested.
- Claims officer: reviews claims, assigns ownership, requests information, makes decisions, and settles approved claims.

The goal is to demonstrate the core claims lifecycle in one application.

## 2. Architecture overview (2 minutes)

Explain the main components:

- Angular 17: frontend single-page application.
- Java 17 and Spring Boot 3.4.5: REST API and business logic.
- Spring Data JPA and Hibernate: persistence.
- PostgreSQL: relational database.
- Spring Security and JWT: authentication and role-based access.
- Kafka: best-effort publication of claim events.

The backend uses a modular monolith. This keeps deployment and development straightforward for an assessment-sized application while maintaining separation between controllers, services, repositories, entities, and security components.

## 3. Live demonstration (6–8 minutes)

### Step 1: Sign in as a claimant

Use the demo claimant account:

- Email: customer@chubb.demo
- Password: Customer@123

Show the claimant interface and existing claims, if available.

### Step 2: Submit a new claim

Create a fresh Motor or Property claim.

Enter the incident description, incident date, and estimated amount.

Explain that the application generates a claim reference and starts the claim in SUBMITTED status.

### Step 3: Sign in as a claims officer

Sign out and use the demo officer account:

- Email: officer@chubb.demo
- Password: Officer@123

Show the staff claims queue and dashboard.

Open the newly submitted claim. Demonstrate assigning an officer if the claim is eligible for assignment.

### Step 4: Request additional information

For a claim in UNDER_REVIEW status, request additional information and provide a note explaining what is needed.

Explain that the claim moves to ADDITIONAL_INFO_REQUIRED.

### Step 5: Respond as the claimant

Sign out and sign back in as the claimant.

Open the claim and submit the requested additional information as text.

Explain that the claim returns to UNDER_REVIEW for staff review.

Note: The current MVP supports text-based additional information. Binary document upload is not implemented.

### Step 6: Make a decision

Sign in again as the officer.

Open the claim and demonstrate the decision workflow:

- Approve the claim with an approved amount; or
- Reject the claim with a reason.

Explain that the decision is restricted to claims in UNDER_REVIEW.

### Step 7: Settle an approved claim

For an approved claim, demonstrate the Settle action.

Explain that settlement is only allowed after approval and moves the claim to SETTLED.

### Step 8: Show claim history and dashboard

Show the claim history/timeline where available.

Return to the staff dashboard and explain the displayed claim counts and outstanding liability calculation.

The dashboard is a prototype-level operational indicator, not a production accounting or reserve calculation.

## 4. Backend design (2 minutes)

Discuss the main entities:

- AppUser: claimant and staff account information.
- Claim: claim details, assignment, status, and decision information.
- ClaimHistory: records status changes and the user responsible.

Explain the important backend controls:

- JWT-based authentication.
- Role checks for claimant and staff operations.
- Claim ownership checks for claimant details and history.
- Validation of incoming requests.
- Status transition rules in the service layer.
- Optimistic locking to reduce conflicting updates.
- Kafka event publication for downstream processing.

## 5. Trade-offs and future improvements (1–2 minutes)

The MVP intentionally keeps the scope focused. Important next steps for a production system include:

- Secure document upload, metadata storage, and malware scanning.
- Policy coverage and eligibility validation.
- Transactional outbox, retries, and dead-letter handling for reliable event delivery.
- Database migrations using Flyway or Liquibase.
- More integration tests and Angular end-to-end tests.
- Pagination, filtering, and search for claims.
- Stronger audit, monitoring, and deployment controls.
- Production secrets management and security hardening.

## Demo preparation

Before the walkthrough:

1. Start PostgreSQL, Kafka, Zookeeper, and the backend using Docker Compose.
2. Start the Angular frontend locally.
3. Confirm the frontend is available at http://localhost:4200 and the backend at http://localhost:8080.
4. Confirm both demo accounts can sign in.
5. Use a fresh claim to demonstrate the full lifecycle. An already settled claim cannot be used to demonstrate the earlier workflow transitions.
6. Keep a backup claim available in case a live step fails.

## Likely panel questions

### Why use a modular monolith instead of microservices?

The assessment is time-boxed and the domain boundaries are still being validated. A modular monolith reduces deployment and operational overhead while retaining clear package boundaries for future extraction.

### Why use both REST and Kafka?

REST handles synchronous operations that need immediate responses. Kafka provides an event channel for downstream consumers such as notifications and analytics.

### How do you prevent a claimant from viewing another claimant's claim?

The service checks ownership when claimants request claim details or history. Staff operations are protected by role checks.

### How would you improve Kafka reliability?

The current publisher is best-effort. A production implementation should use a transactional outbox, retries, idempotent consumers, and dead-letter handling.

### How is outstanding liability calculated?

The current dashboard is an indicative prototype calculation. It excludes rejected and settled claims, uses approved amounts for approved claims, and estimated amounts for other included claims. Production exposure requires formal reserve, policy, currency, deductible, recovery, and accounting rules.

### What are the main limitations?

Binary document upload, policy coverage validation, production-grade event delivery, comprehensive integration testing, and end-to-end testing are not implemented.

### What would you do next?

I would prioritize secure document handling, policy validation, reliable event publication, database migrations, integration and end-to-end testing, observability, and production deployment controls.
