# DSA Tracker Backend (Spring Boot)

Java 17 / Spring Boot 3.4 / MySQL / JWT. Includes authentication, ADMIN/USER authorization, topic and question management, personal Java/C++ code, and Boolean completion progress.

## Run locally
1. Install Java 17 and Maven.
2. Install MySQL and create database (or allow createDatabaseIfNotExist): `dsa_tracker`.
3. Set environment variables as needed: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (use a long random secret).
4. Optionally set `JUDGE0_API_URL` and `JUDGE0_API_KEY` if your Judge0 service requires a key. The default URL is `https://ce.judge0.com`.
5. From this folder run `mvn spring-boot:run`.

Default DB URL is `jdbc:mysql://localhost:3306/dsa_tracker?createDatabaseIfNotExist=true`; username `root`; password empty. Change these before running if your MySQL configuration differs.

## Admin bootstrap
Registration intentionally creates USER accounts only. To promote a registered account to ADMIN, run in MySQL:
`UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';`
Log in again to obtain a token with ADMIN role.

## APIs
- POST `/api/auth/register` JSON `{ "name":"...", "email":"...", "password":"..." }`
- POST `/api/auth/login` JSON `{ "email":"...", "password":"..." }`
- GET `/api/topics`; GET `/api/topics/{id}`
- ADMIN POST/PUT/DELETE `/api/admin/topics[/{id}]`
- GET `/api/topics/{topicId}/questions`; GET `/api/questions/{id}`
- ADMIN POST/PUT/DELETE `/api/admin/questions[/{id}]`
- ADMIN GET `/api/admin/topics/{topicId}/questions` (includes hidden Java/C++ driver source for editing)
- POST `/api/run` JSON `{ "questionId":90, "language":"JAVA|CPP", "code":"method-only solution", "stdin":"test input" }`
- GET `/api/run/{token}` to poll the sandbox result
- GET `/api/progress`; GET `/api/progress/question/{questionId}`
- PUT `/api/progress/question/{questionId}/code` JSON `{ "language":"JAVA|CPP", "code":"..." }`
- PATCH `/api/progress/question/{questionId}/complete` JSON `{ "completed":true }` (set false to uncheck)
- GET `/api/progress/topic/{topicId}`

Use `Authorization: Bearer <token>` on authenticated calls. Admin endpoints require ADMIN role. All other API endpoints require authentication.

## Question creation example
`POST /api/admin/questions`:
`{ "title":"Largest Element", "problemStatement":"Question text...", "videoUrl":"https://youtube.com/...", "sequenceNumber":1, "topicId":1 }`

## Notes
- This is a starter implementation. It uses JPA `ddl-auto=update` for development; use migrations and stricter configuration for production.
- The backend stores saved solutions and proxies runs to Judge0; Spring Boot does not execute user code locally.
- Question method signatures are public question metadata. Hidden Java/C++ driver source is returned only by the ADMIN question-list endpoint and is appended by the backend during code execution.
- Existing questions are not automatically assigned method signatures or drivers. Configure both languages for each question in the admin form before learners can run or submit it.
- Code execution requires backend network access to Judge0. `JUDGE0_API_KEY` is optional and sent as `X-Auth-Token` when configured.
- The completion flag and code are per-user/per-question, not shared across users.

## Service Layer (refactored)
Controllers now delegate to service interfaces and implementations:
- `TopicService` / `TopicServiceImpl`: topic CRUD and ordering.
- `QuestionService` / `QuestionServiceImpl`: question CRUD and topic assignment.
- `AuthService` / `AuthServiceImpl`: registration, password hashing and login.
- `ProgressService` / `ProgressServiceImpl`: user-specific code saving and completion tracking.

Repositories handle database access; services handle business logic and mapping; controllers handle HTTP requests.

**Build verification:** Maven compilation was not run in this environment because Maven is unavailable. Run `mvn clean test` locally after configuring MySQL.
