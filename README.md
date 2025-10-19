## Student Result Analyzer

Technologies: Spring Boot (Java 17) + Maven + MySQL + TailwindCSS + JS

### Prerequisites
- Java 17+
- MySQL 8+
- Maven (optional for local build; you can run from IDE too)

### Database
1. Start MySQL
2. Create database:
```sql
CREATE DATABASE student_result_analyzer;
```
3. Update `src/main/resources/application.properties` with your MySQL password (key: `spring.datasource.password`). Default user is `root`.

### Run Backend
- Using Maven:
```bash
mvn spring-boot:run
```
- Or in IDE: run `com.studentresultanalyzer.StudentResultAnalyzerApplication`

The backend will run at `http://localhost:8080`.

Seeded users (username/password/role):
- admin / admin / admin
- teacher / teacher / teacher
- student / student / student

### Frontend
Open the following files in a browser (no server needed):
- `frontend/index.html` (Dashboard)
- `frontend/students.html` (Students)
- `frontend/student-details.html?id=1` (Student details)
- `frontend/ranklist.html` (Ranklist)
- `frontend/login.html` (Login)
- `frontend/error.html` (Error page)

The frontend calls the backend at `http://localhost:8080`.

### API Summary
- Auth: `POST /api/auth/login`
- Students: `GET /api/students`, `GET /api/students/{id}`, `POST /api/students`, `PUT /api/students/{id}`, `DELETE /api/students/{id}`, `POST /api/students/bulk-upload`
- Marks: `GET /api/marks/student/{studentId}`, `POST /api/marks`, `PUT /api/marks/{id}`, `DELETE /api/marks/{id}`
- Analytics: `/api/analytics/overall`, `/api/analytics/branch`, `/api/analytics/top`, `/api/analytics/trends`, `/api/analytics/ranklist?branch=...&semester=...`
- Audit: `/api/audit/logs`

### Notes
- CORS is enabled for all origins by default. Configure via `app.cors.allowed-origins` in `application.properties`.
- Bulk upload expects CSV with header: `roll_no,name,branch,cgpa,total_backlogs,cleared_backlogs`.
