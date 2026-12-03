# AI Working Journal

This journal records where AI assistance was used, which suggestions were accepted or changed, and what was verified manually. AI-generated code and documentation should be reviewed by the project owner before submission.

## AI assistance and engineering decisions

| Step | Prompt / AI assistance | Accepted | Challenged or overridden | Reason / verification |
|---|---|---|---|---|
| 1 | Asked AI to decompose the Chubb claims brief and recommend a technology stack. | Java 17, Spring Boot, Angular, PostgreSQL. | Used a modular monolith instead of starting with multiple microservices. | Appropriate for a time-boxed MVP, with clear package boundaries and lower deployment complexity. |
| 2 | Asked AI to help scaffold backend entities, authentication, claim workflow, and REST APIs. | Initial AppUser, Claim, ClaimHistory model and service/controller structure. | Kept Kafka publication best-effort rather than implementing a transactional outbox. | Simplifies the prototype. Reliable production event delivery still requires an outbox, retries, and dead-letter handling. |
| 3 | Asked AI to help implement a role-aware Angular application. | Shared SPA supporting claimant and officer workflows. | Did not implement binary document upload. | Prioritized the core claim lifecycle. Additional information is currently text-based. Secure document storage and scanning remain future work. |
| 4 | Asked AI to help implement and refine claim workflow operations. | Officer assignment, additional-information request/response, decisions, and settlement actions. | Kept workflow rules in the service layer rather than introducing a separate workflow engine. | Sufficient for the current MVP. More complex workflows may need a dedicated workflow solution. |
| 5 | Asked AI to draft architecture and database documentation. | Modular monolith explanation, entity relationships, security approach, and Kafka trade-offs. | Documented limitations rather than presenting prototype behavior as production-ready. | Keeps the technical documentation aligned with the implemented scope. |
| 6 | Asked AI to prepare API examples, test report, README, and demo walkthrough. | Documentation describing setup, endpoints, workflow, test results, and limitations. | Kept the dashboard exposure figure explicitly indicative. | It is a prototype calculation, not a formal insurance reserve or accounting measure. |

## Verification evidence

### Backend

- Ran the Maven test suite successfully.
- Latest recorded result: 14 tests, 0 failures, 0 errors, 0 skipped.
- Maven reported BUILD SUCCESS.
- Test classes include ClaimServiceTest and ClaimStatusTest.

### Frontend

- Installed frontend dependencies.
- Angular production build completed successfully.
- npm reported 58 dependency vulnerabilities: 4 low, 27 moderate, 24 high, and 3 critical.
- Did not run `npm audit fix --force`, because forced dependency upgrades could introduce breaking changes.

### Manual application checks

- Confirmed the officer assignment dropdown appeared after rebuilding the backend.
- Confirmed the claim approval-to-settlement action worked.
- The full claimant/officer workflow should be rehearsed again before the final assessment demonstration.
- Do not treat successful unit tests as proof of complete API integration, database integration, Kafka delivery, or browser end-to-end coverage.

## Remaining review checklist

- [x] Run backend Maven tests and record the result.
- [x] Install frontend dependencies and complete the Angular build.
- [x] Verify the officer assignment dropdown in the running application.
- [x] Verify the approval-to-settlement action in the running application.
- [ ] Rehearse the complete lifecycle using a fresh claim and both demo accounts.
- [ ] Test role and ownership restrictions through direct API requests.
- [ ] Review the generated and modified classes and be able to explain their behavior.
- [ ] Review the final documentation against the actual implementation.
- [ ] Create meaningful Git commits and inspect the final Git status.
- [ ] Perform a final clean-start check of the application before submission.

## Known limitations and follow-up work

- Binary document upload is not implemented.
- Kafka publication is best-effort; a transactional outbox and retry strategy are future improvements.
- Comprehensive API integration, PostgreSQL integration, Kafka delivery, and Angular end-to-end tests have not been demonstrated by the recorded test results.
- The dashboard liability calculation is indicative and does not represent production reserve or accounting logic.
- Production deployment requires stronger secrets management, database migrations, monitoring, security hardening, and dependency review.

## Demo credentials

- Claimant: `customer@chubb.demo`
- Officer: `officer@chubb.demo`

These are local assessment/demo credentials and must not be reused in production.
