# DSA Tracker Backend (Spring Boot)

Java 17 / Spring Boot 3.4 / MySQL / JWT. Includes authentication, ADMIN/USER authorization, topic and question management, personal Java/C++ code, and Boolean completion progress.

## Run locally
1. Install Java 17 and Maven.
2. Install MySQL and create database (or allow createDatabaseIfNotExist): `dsa_tracker`.
3. Set environment variables as needed: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (use a long random secret).
4. Optionally set `JUDGE0_API_URL` and `JUDGE0_API_KEY` if your Judge0 service requires a key. The default URL is `https://ce.judge0.com`.
5. From this folder run `mvn spring-boot:run`.

Default DB URL is `jdbc:mysql://localhost:3306/dsa_tracker?createDatabaseIfNotExist=true`; username `root`; password empty. Change these before running if your MySQL configuration differs.

## Database migrations and initial data

Flyway owns the MySQL schema. On an empty `dsa_tracker` database, startup runs:

1. `V1__create_core_tables.sql` creates the user, topic, question, and user-progress tables and their keys.
2. `V2__seed_topics_and_questions.sql` inserts the 20 A2Z topics and 495 questions, including their Java/C++ method signatures and hidden runners.

The JDBC URL creates the database if needed. For an existing nonempty database that was previously managed by Hibernate, `baseline-on-migrate` baselines it at version 2 so the create/seed scripts are not replayed over existing data. Hibernate is set to `validate` and will check the schema without modifying it. Future changes should be added as `V3__...sql` and later migrations; do not edit a migration after it has run.

The seed data does not create accounts or include an admin password. Register an account first, then promote it as described below.

## Admin bootstrap
Registration intentionally creates USER accounts only. To promote a registered account to ADMIN, run in MySQL:
`UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';`
Log in again to obtain a token with ADMIN role.

## APIs
- POST `/api/auth/register` JSON `{ "name":"...", "email":"...", "password":"..." }`
- POST `/api/auth/verify-email` JSON `{ "email":"...", "code":"123456" }` to verify a new account; successful verification returns a session token.
- POST `/api/auth/login` JSON `{ "email":"...", "password":"..." }`
- POST `/api/auth/email-otp/request` JSON `{ "email":"..." }`, then POST `/api/auth/email-otp/verify` JSON `{ "email":"...", "code":"123456" }` for passwordless sign-in.
- GET `/api/topics`; GET `/api/topics/{id}`
- ADMIN POST/PUT/DELETE `/api/admin/topics[/{id}]`
- GET `/api/topics/{topicId}/questions`; GET `/api/questions/{id}`
- ADMIN POST/PUT/DELETE `/api/admin/questions[/{id}]`
- ADMIN GET `/api/admin/topics/{topicId}/questions` (includes hidden Java/C++ driver source for editing)
- POST `/api/run` JSON `{ "questionId":90, "language":"JAVA|CPP", "code":"method-only solution", "stdin":"test input" }`
- GET `/api/run/{token}` to poll the sandbox result
- GET `/api/progress`; GET `/api/progress/question/{questionId}`
- GET `/api/progress/credits` returns the signed-in user's credits and the shared community milestone progress.
- PUT `/api/progress/question/{questionId}/code` JSON `{ "language":"JAVA|CPP", "code":"..." }`
- PATCH `/api/progress/question/{questionId}/complete` JSON `{ "completed":true }` (set false to uncheck)
- GET `/api/progress/topic/{topicId}`

Use `Authorization: Bearer <token>` on authenticated calls. Admin endpoints require ADMIN role. All other API endpoints require authentication.

## Question creation example
`POST /api/admin/questions`:
`{ "title":"Largest Element", "problemStatement":"Question text...", "videoUrl":"https://youtube.com/...", "sequenceNumber":1, "topicId":1 }`

## Notes
- Database schema changes are managed by Flyway; JPA only validates the schema.
- Authenticator-app MFA is optional per account. Before enabling it, set `MFA_ENCRYPTION_KEY` to a persistent random value of at least 32 characters; keep it private and do not change it after users enroll, or stored MFA keys can no longer be decrypted. In PowerShell, generate one with `$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Fill($b); [Convert]::ToBase64String($b)` and set `$env:MFA_ENCRYPTION_KEY` before starting the backend. The Flyway migration adds the MFA columns automatically.
- Email signup verification and passwordless email-code sign-in need backend SMTP settings: `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, and `MAIL_PASSWORD`. For Gmail, use a Google App Password for `MAIL_PASSWORD`, not the normal account password. Keep SMTP credentials secret. New registrations cannot sign in until their email code is verified; codes expire after 10 minutes and can be resent after 60 seconds. Existing users are marked email-verified by Flyway V6.
- MFA APIs: GET `/api/auth/mfa/status`; POST `/api/auth/mfa/setup` with `{ "password":"..." }`; POST `/api/auth/mfa/enable` with `{ "password":"...", "code":"123456" }`; POST `/api/auth/mfa/disable` with the same body; POST `/api/auth/mfa/verify` with `{ "challengeToken":"...", "code":"123456" }` after password login returns an MFA challenge. Enable returns one-time recovery codes; save them privately.
- The backend stores saved solutions and proxies runs to Judge0; Spring Boot does not execute user code locally.
- Question method signatures are public question metadata. Hidden Java/C++ driver source is returned only by the ADMIN question-list endpoint and is appended by the backend during code execution.
- Java and C++ runners remain configured per question in the admin form. On startup, the backend creates and stores a Python method signature and question-specific hidden driver for every question that already has a Java or C++ runner. Admins can edit the generated Python signature and driver per question.
- Code execution requires backend network access to Judge0. `JUDGE0_API_KEY` is optional and sent as `X-Auth-Token` when configured.
- The completion flag and code are per-user/per-question, not shared across users.
- Learners earn 10 credits on the first completion of each question. Migration V3 credits already-completed questions once; toggling completion later cannot award the same question again.
- The 10,000-credit goal is the sum of credits for all USER accounts. Reaching it marks the upcoming solved-answer library as free for everyone.

## Service Layer (refactored)
Controllers now delegate to service interfaces and implementations:
- `TopicService` / `TopicServiceImpl`: topic CRUD and ordering.
- `QuestionService` / `QuestionServiceImpl`: question CRUD and topic assignment.
- `AuthService` / `AuthServiceImpl`: registration, password hashing and login.
- `ProgressService` / `ProgressServiceImpl`: user-specific code saving and completion tracking.

Repositories handle database access; services handle business logic and mapping; controllers handle HTTP requests.

**Build verification:** Maven compilation was not run in this environment because Maven is unavailable. Run `mvn clean test` locally after configuring MySQL.
