<div align="center">

# Student Management REST API

**A secured Spring Boot REST API for managing students and departments, with CSV import, pagination, Swagger docs and unit tests.**

![Java](https://img.shields.io/badge/Java_17-2F4A63?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4-2F4A63?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-2F4A63?style=for-the-badge&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-2F4A63?style=for-the-badge&logo=postgresql&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-2F4A63?style=for-the-badge&logo=swagger&logoColor=white)
![Tests](https://img.shields.io/badge/tests-58_JUnit_%2B_Mockito-5B91A3?style=for-the-badge&logo=junit5&logoColor=white)

</div>

---

## Features

- **Students:** create, update and delete students, list them **with pagination**, and **search by name** (case-insensitive)
- **Departments:** full CRUD, **assign** a student to a department or **remove** them, and list a department's students (one-to-many relationship)
- **CSV import:** upload a file to add many students at once
  - accepts **`,` or `;`** as separator, so files saved from Excel in French settings work too
  - handles the BOM that Excel adds to UTF-8 files
  - checks the header and every line, and **imports nothing if any line is invalid**, returning the line numbers in error
- **Clean error responses:** a global exception handler returns consistent JSON (`timestamp`, `status`, `error`, `message`) for 400, 404 and 413 errors
- **DTOs** so the student list doesn't expose internal relations
- **Security:** every endpoint requires HTTP Basic authentication
- **Interactive API docs** with Swagger UI (springdoc-openapi)
- **58 unit tests:** service tests with Mockito, controller tests with MockMvc
- **No secrets in the code:** passwords are read from environment variables

## Architecture

```
HTTP request ──► Controller ──► Service ──► Repository ──► PostgreSQL
                 (REST, DTOs)   (rules,     (Spring Data
                                CSV import)  JPA)
                      │
                      └── GlobalExceptionHandler ──► JSON error responses
```

```
src/main/java/com/alaa/hmidi/TP_FM_BE/
├── Config/        SecurityConfig: HTTP Basic, all routes protected
├── Controller/    StudentController, DepartmentController
├── DTO/           StudentDTO
├── Entity/        Student ⟷ Department (many-to-one)
├── Exceptions/    custom exceptions + GlobalExceptionHandler
├── Repository/    Spring Data JPA repositories
└── Service/       business logic and CSV import
src/test/java/...  58 tests: Service (Mockito) and Controller (MockMvc)
```

## API endpoints

Base URL: `http://localhost:8081` · All endpoints require Basic Auth.

### Students

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/students?page=0&size=10` | List students (paginated) |
| `GET` | `/students/search?name=ali&page=0&size=10` | Search by name |
| `POST` | `/students` | Create a student |
| `PUT` | `/students/{id}` | Update a student |
| `DELETE` | `/students/{id}` | Delete a student |
| `POST` | `/students/import` | Import students from a CSV file (form-data, key `file`) |

### Departments

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/departments` | List departments |
| `GET` | `/api/departments/{id}` | Get one department |
| `POST` | `/api/departments` | Create a department |
| `PUT` | `/api/departments/{id}` | Update a department |
| `DELETE` | `/api/departments/{id}` | Delete a department |
| `PUT` | `/api/departments/{departmentId}/students/{studentId}` | Assign a student to a department |
| `DELETE` | `/api/departments/students/{studentId}` | Remove a student from their department |
| `GET` | `/api/departments/{departmentId}/students` | List a department's students |

### CSV format

```csv
name,level
Alaa Hmidi,L3
Sarra Ben Ali,L2
```

A sample file is in [`docs/students-sample.csv`](docs/students-sample.csv).

```bash
curl -u admin:<your-api-password> -F "file=@docs/students-sample.csv" http://localhost:8081/students/import
# {"message":"Import réussi","imported":3}
```

## Run locally

**Requirements:** Java 17+ and PostgreSQL.

1. Create the database:
   ```sql
   CREATE DATABASE studentdb;
   ```
2. Set the environment variables:

   | Variable | Required | Default |
   |---|---|---|
   | `DB_PASSWORD` | ✅ | – |
   | `API_PASSWORD` | ✅ | – |
   | `DB_URL` | | `jdbc:postgresql://localhost:5432/studentdb` |
   | `DB_USERNAME` | | `postgres` |
   | `API_USER` | | `admin` |

   ```powershell
   # Windows PowerShell
   $env:DB_PASSWORD="your-db-password"
   $env:API_PASSWORD="choose-an-api-password"
   ```
   In IntelliJ you can set them under **Run → Edit Configurations → Environment variables**.

3. Start the app:
   ```bash
   ./mvnw spring-boot:run      # Windows: mvnw spring-boot:run
   ```

4. Open the API docs at **http://localhost:8081/swagger-ui.html** and log in with `API_USER` / `API_PASSWORD`.

Run the tests:

```bash
./mvnw test
```

## What I practised

- Designing a layered REST API with Spring Boot and Spring Data JPA
- Modelling a one-to-many relationship (departments and students)
- Pagination and search with Spring Data
- Robust file upload and validation (CSV parsing with Apache Commons CSV)
- Centralized error handling with `@RestControllerAdvice`
- Unit testing with JUnit 5, Mockito and MockMvc
- Securing endpoints with Spring Security and keeping credentials out of the code

## Author

**Alaa Hmidi** · [GitHub](https://github.com/alaahmidi154) · [LinkedIn](https://www.linkedin.com/in/alaa-hmidi/)
