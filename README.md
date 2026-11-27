# BODYNEX Backend (Phase 1 - Auth + Health Profile)

Spring Boot REST API for the BODYNEX Smart Health Monitoring System.
Covers Login, Register, and UserInfoSetup (health profile). Splash and
Onboarding are app-only screens and need no backend.

## Prerequisites
- JDK 17+
- XAMPP (MySQL running) with `bodynex_db` already created from bodynex_schema.sql
- IntelliJ IDEA (Community is fine) OR VS Code + "Extension Pack for Java"

## Run
1. Start XAMPP -> Apache + MySQL.
2. Open this folder in your IDE. Let it import the Maven project (it downloads
   dependencies automatically the first time).
3. Run `BodynexApplication.java` (green Run arrow), or from a terminal:
   - Windows:  mvnw.cmd spring-boot:run   (if no wrapper, use:  mvn spring-boot:run)
4. Watch for: "Tomcat started on port 8080" and "Started BodynexApplication".

## Endpoints
| Method | Path                  | Auth        | Purpose                         |
|--------|-----------------------|-------------|---------------------------------|
| POST   | /api/auth/register    | Public      | Create account, returns JWT     |
| POST   | /api/auth/login       | Public      | Login, returns JWT              |
| POST   | /api/profile          | Bearer JWT  | Save/update health profile      |
| GET    | /api/profile          | Bearer JWT  | Fetch health profile            |

## Test in Postman (Body -> raw -> JSON)
1. POST http://localhost:8080/api/auth/register
   { "fullName":"John Doe", "email":"john@gmail.com", "password":"secret123" }
   -> 201, copy data.token

2. POST http://localhost:8080/api/auth/login
   { "email":"john@gmail.com", "password":"secret123" }
   -> 200, profileComplete:false

3. POST http://localhost:8080/api/profile
   Authorization tab -> Bearer Token -> paste token
   { "heightCm":175, "weightKg":68, "age":25, "gender":"MALE",
     "bloodGroup":"O+", "existingDiseases":"None" }
   -> 200, row appears in health_profiles

4. GET http://localhost:8080/api/profile  (with Bearer token) -> 200
