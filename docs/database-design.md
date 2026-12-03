# Database Design

## 1. Overview

The Chubb Claims Management application uses PostgreSQL as its relational database. The persistence layer uses Spring Data JPA and Hibernate.

The data model contains three primary entities:

- `app_users` - claimant and staff account information.
- `claims` - insurance claim details and workflow information.
- `claim_history` - claim status history and the user responsible for each recorded change.

Primary keys use database-generated identity values.

## 2. Entity Relationships

- One claimant can create multiple claims.
- Each claim has one required claimant.
- One officer can be assigned multiple claims.
- A claim can have an optional assigned officer.
- One claim can have multiple history entries.
- Each history entry references one claim and the user who performed the action.

The relationships are implemented using JPA `@ManyToOne` mappings.

## 3. Table Definitions

### 3.1 app_users

| Column | Description |
|---|---|
| id | Generated primary key |
| email | Required and unique email address |
| password_hash | Required encoded password |
| full_name | Required user's full name |
| role | Required role stored as a string |
| created_at | Account creation timestamp |

Roles: CLAIMANT, OFFICER, ADMIN.

Passwords are stored as BCrypt hashes rather than plain text.

### 3.2 claims

| Column | Description |
|---|---|
| id | Generated primary key |
| reference_number | Required unique business reference |
| claimant_id | Required reference to claimant |
| assigned_officer_id | Optional reference to assigned officer |
| type | MOTOR or PROPERTY |
| status | Current claim workflow status |
| incident_description | Description of the incident |
| incident_date | Date of the incident |
| estimated_amount | Estimated claim amount, precision 14 and scale 2 |
| approved_amount | Approved amount, precision 14 and scale 2 |
| decision_reason | Reason recorded for the claim decision |
| additional_information | Additional information text, maximum 3000 characters |
| created_at | Claim creation timestamp |
| updated_at | Last update timestamp |
| version | JPA optimistic locking version |

Claim statuses:

- SUBMITTED
- UNDER_REVIEW
- ADDITIONAL_INFO_REQUIRED
- APPROVED
- REJECTED
- SETTLED

The `@Version` field supports optimistic locking to help prevent conflicting concurrent updates.

The `updated_at` value is refreshed through the entity's `@PreUpdate` callback.

### 3.3 claim_history

| Column | Description |
|---|---|
| id | Generated primary key |
| claim_id | Required reference to the associated claim |
| changed_by_id | Required reference to the user performing the action |
| status | Status associated with the history entry |
| note | Optional history note, maximum 1000 characters |
| changed_at | Timestamp when the history entry was created |

History entries provide an audit-style timeline of claim workflow changes.

## 4. Indexes and Constraints

The Claim entity defines:

- `idx_claim_reference`: unique index on `referenceNumber`.
- `idx_claim_status`: index on `status`.

Additional constraints include:

- Unique email address in `app_users`.
- Unique claim reference number in `claims`.
- Required claimant, claim type, status, incident details, and timestamps.
- Required claim and user references in `claim_history`.

## 5. Data Integrity and Security

- Passwords are encoded using BCrypt.
- Application roles are stored as enum strings.
- Claim ownership is checked by the service layer.
- Claimants can access only their own claims.
- Staff users can access the staff claim workflow.
- Optimistic locking is enabled for claim updates.
- Claim status changes are recorded in claim history.

## 6. Schema Management

The current application configuration uses Hibernate:

`spring.jpa.hibernate.ddl-auto: update`

This is convenient for the local assessment environment because Hibernate can update the schema based on entity definitions.

For production, Flyway or Liquibase is recommended. Production schema changes should be version-controlled and reviewed rather than relying on automatic Hibernate schema updates.

## 7. Current Scope and Future Improvements

The current model supports:

- User authentication and roles.
- Motor and property claims.
- Claim assignment.
- Claim decisions.
- Additional-information text submission.
- Claim settlement.
- Claim workflow history.

Potential production enhancements include:

- Dedicated document metadata and storage tables.
- Secure document storage and malware scanning.
- More detailed audit records for changes to claim fields.
- Database migration scripts.
- Additional indexes based on query performance.
- Data retention and archival policies.
