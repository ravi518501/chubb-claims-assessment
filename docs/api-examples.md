# API Examples

## 1. Overview

Base URL: `http://localhost:8080`

Protected endpoints require the header:
`Authorization: Bearer <JWT_TOKEN>`

## 2. Authentication

### Register

POST `/api/auth/register`

Request: `{"fullName":"Test Customer","email":"customer@chubb.demo","password":"Customer@123","role":"CLAIMANT"}`

Public registration always creates a CLAIMANT account. The submitted role does not grant elevated privileges.

### Login

POST `/api/auth/login`

Request: `{"email":"customer@chubb.demo","password":"Customer@123"}`

Response contains `token`, `userId`, `fullName`, `email`, and `role`.

## 3. Claimant APIs

### Create claim

POST `/api/claims`

Request: `{"type":"MOTOR","incidentDescription":"Vehicle damaged in a road accident","incidentDate":"2026-12-01","estimatedAmount":50000.00}`

Supported types: `MOTOR`, `PROPERTY`.

### List claims

GET `/api/claims`

Claimants see their own claims. Officers and administrators see all claims.

### Get claim details

GET `/api/claims/{referenceNumber}`

Accessible to the claim owner and staff.

### Get claim history

GET `/api/claims/{referenceNumber}/history`

Returns status history, notes, actor, and timestamps.

### Submit additional information

POST `/api/claims/{referenceNumber}/additional-information`

Request: `{"information":"The repair estimate is 45000. Please review the updated details."}`

Only the original claimant can submit information, and only when the claim is `ADDITIONAL_INFO_REQUIRED`. The claim returns to `UNDER_REVIEW`.

This endpoint accepts text only. Binary document upload is not implemented.

## 4. Officer and Administrator APIs

### List officers

GET `/api/claims/officers`

Returns users with the `OFFICER` role. Staff access only.

### Assign claim

PUT `/api/claims/{referenceNumber}/assign`

Request: `{"officerId":2}`

The selected user must have the `OFFICER` or `ADMIN` role. Claims in `SUBMITTED` or `UNDER_REVIEW` can be assigned.

### Request additional information

PATCH `/api/claims/{referenceNumber}/status`

Request: `{"status":"ADDITIONAL_INFO_REQUIRED","note":"Please provide the repair estimate."}`

The claim must be in `UNDER_REVIEW`.

### Approve claim

POST `/api/claims/{referenceNumber}/decision`

Request: `{"decision":"APPROVED","approvedAmount":45000.00,"reason":"Claim approved after assessment."}`

An approved amount greater than zero is required.

### Reject claim

POST `/api/claims/{referenceNumber}/decision`

Request: `{"decision":"REJECTED","approvedAmount":null,"reason":"Insufficient supporting evidence."}`

A rejected claim must not include an approved amount.

### Settle claim

POST `/api/claims/{referenceNumber}/settle`

No request body is required. Only an `APPROVED` claim can be settled.

## 5. Dashboard

GET `/api/dashboard`

Staff only. Claimants cannot access this endpoint.

Example response (illustrative values):

`{"totalClaims":10,"submitted":2,"underReview":3,"additionalInfoRequired":1,"approved":2,"rejected":1,"outstandingLiability":125000.00}`

Outstanding liability excludes `REJECTED` and `SETTLED` claims. Approved claims contribute their approved amount; other included claims contribute their estimated amount.

## 6. Claim Workflow

1. Claimant registers and logs in.
2. Claimant submits a MOTOR or PROPERTY claim.
3. Claim is created with `SUBMITTED` status.
4. Staff assigns the claim to an officer.
5. Claim moves to `UNDER_REVIEW`.
6. Officer may request additional information.
7. Claimant submits the requested text.
8. Claim returns to `UNDER_REVIEW`.
9. Officer approves or rejects the claim.
10. An approved claim can be settled.

Workflow changes are recorded in claim history.

## 7. Demo Accounts

| Role | Email | Password |
|---|---|---|
| Claimant | customer@chubb.demo | Customer@123 |
| Officer | officer@chubb.demo | Officer@123 |

These credentials are for local assessment use only.

## 8. Security Rules

- JWT bearer authentication protects application APIs.
- Public registration creates CLAIMANT accounts only.
- Claimants can access only their own claims.
- Staff can access the claim-management workflow.
- Only the original claimant can submit additional information.
- Only staff can assign, request information, decide, and settle claims.
- Backend authorization is authoritative; frontend role checks are for user experience.

## 9. Scope and Limitations

Implemented:
- Registration and login.
- Claim creation and retrieval.
- Claim history.
- Officer listing and assignment.
- Additional-information request and text submission.
- Approval, rejection, and settlement.
- Staff dashboard metrics.

Not implemented:
- Binary document upload and storage.
- Email and SMS notifications.
- Payment-provider integration.
- Full policy coverage validation.
- Production-grade OpenAPI/Swagger specification.
