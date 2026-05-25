# Code Quality Checker API

[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Spring Boot 3.2.5](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-Build-blue.svg)](https://maven.apache.org/)
[![MySQL 8.x](https://img.shields.io/badge/MySQL-8.x-blue.svg)](https://www.mysql.com/)
[![License MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

An automated REST API system where users submit source code snippets (Java, JavaScript, Python) and receive a detailed quality analysis report. It computes a score out of 100 based on static naming conventions, nesting depth, block length, cyclomatic complexity indicators, and comments documentation. All records are persisted in a MySQL database, secured via JWT, and visualized via an elegant dark-themed web dashboard.

---

## Technical Architecture & Core Rules

1. **Naming Score (25 pts)**: Parses identifier structures. Python requires `snake_case`, while Java/JS require `camelCase`. Deducts 5 points per violation, penalizes single-letter variables (excluding standard loop variables `i`, `j`, `k`), and flags local variables in `ALL_CAPS` (non-constants).
2. **Structure Score (25 pts)**: Evaluates nesting levels and block properties. Methods exceeding 20 lines deduct 5 points. Nesting past 3 levels of indentation deducts 5 points. Signatures with more than 5 parameters deduct 5 points. Active `try-catch` exception handling blocks receive a +5 point reward.
3. **Complexity Score (25 pts)**: Computes cyclomatic complexity indicators (`if`, `else`, `for`, `while`, `switch`, `catch`, `elif`, `except`). Deducts 2 points per control statement. Snippets exceeding a complexity score of 10 are flagged.
4. **Documentation Score (25 pts)**: Computes comment density lines over total lines. Optimal density (10% to 30%) yields full marks. Densities below 5% earn 0 points. Includes a 5-point reward for Javadoc structures (`/** ... */`) and a 5-point reward for tracking annotations (`TODO`, `FIXME`).

---

## Prerequisites

- **Java**: JDK 17
- **Database**: MySQL 8.x
- **Build Tool**: Apache Maven 3.8+
- **Browser**: Modern web browser supporting ES6 JavaScript

---

## Getting Started & Database Configuration

### 1. Database Creation
Create a local MySQL database named `code_quality_db`. The Spring Boot application is configured with `createDatabaseIfNotExist=true` and will auto-generate the required database tables upon connection.
```sql
CREATE DATABASE IF NOT EXISTS code_quality_db;
```

### 2. Configure Database Credentials
Open the `src/main/resources/application.properties` configuration file and adjust the datasource credentials to match your local installation:
```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Run the Application
Open a shell terminal in the project root directory and run the application via Maven:
```bash
mvn clean package
mvn spring-boot:run
```
The application will boot on port `8080` by default.

### 4. Open the Web Dashboard
Open your browser and navigate to the integrated client dashboard:
```
http://localhost:8080/index.html
```
You can register an account, log in, paste code snippets, view live quality reports, review statistics, and view past logs.

---

## REST API Endpoint Reference

### Authentication Endpoints (Unprotected)

#### 1. User Registration
`POST /api/auth/register`
- **Request Body**:
  ```json
  {
      "username": "developer1",
      "email": "dev1@example.com",
      "password": "securePassword123"
  }
  ```
- **Response (201 Created)**:
  ```json
  {
      "success": true,
      "message": "User registered successfully",
      "data": {
          "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJkZXZlbG9wZXIx...",
          "username": "developer1",
          "email": "dev1@example.com"
      }
  }
  ```

#### 2. User Login
`POST /api/auth/login`
- **Request Body**:
  ```json
  {
      "username": "developer1",
      "password": "securePassword123"
  }
  ```
- **Response (200 OK)**:
  ```json
  {
      "success": true,
      "message": "Login successful",
      "data": {
          "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJkZXZlbG9wZXIx...",
          "username": "developer1",
          "email": "dev1@example.com"
      }
  }
  ```

---

### Code Analysis Endpoints (Protected - JWT Required)
Include the HTTP Header: `Authorization: Bearer <jwt_token>` for all subsequent endpoints.

#### 3. Submit Code Analysis
`POST /api/code/check`
- **Request Body**:
  ```json
  {
      "language": "JAVA",
      "codeSnippet": "/**\n * Process orders.\n * TODO: Add database log.\n */\npublic class OrderProcessor {\n    public void save(String item, int qty) {\n        try {\n            int x = qty * 10;\n            System.out.println(item);\n        } catch(Exception e) {} \n    }\n}"
  }
  ```
- **Response (210 Created)**:
  ```json
  {
      "success": true,
      "message": "Code quality analysis complete",
      "data": {
          "id": 1,
          "language": "JAVA",
          "codeSnippet": "/**\n * Process orders.\n * TODO: Add database log.\n */\npublic class OrderProcessor {\n    public void save(String item, int qty) {\n        try {\n            int x = qty * 10;\n            System.out.println(item);\n        } catch(Exception e) {} \n    }\n}",
          "qualityScore": 85,
          "linesOfCode": 10,
          "commentRatio": 30.0,
          "namingScore": 20,
          "structureScore": 25,
          "complexityScore": 25,
          "documentationScore": 15,
          "issuesFound": [
              "Single-letter variable names found (1 occurrences). Avoid variables like 'x', 'y' unless they are loop indices (i, j, k)."
          ],
          "submittedAt": "2026-05-25T19:40:00.123456"
      }
  }
  ```

#### 4. Get User History
`GET /api/code/history`
- **Response (200 OK)**:
  ```json
  {
      "success": true,
      "message": "Submission history retrieved successfully",
      "data": [
          {
              "id": 1,
              "language": "JAVA",
              "qualityScore": 85,
              "linesOfCode": 10,
              "commentRatio": 30.0,
              "namingScore": 20,
              "structureScore": 25,
              "complexityScore": 25,
              "documentationScore": 15,
              "issuesFound": [
                  "Single-letter variable names found (1 occurrences). Avoid variables like 'x', 'y' unless they are loop indices (i, j, k)."
              ],
              "submittedAt": "2026-05-25T19:40:00"
          }
      ]
  }
  ```

#### 5. Get Submission Details
`GET /api/code/history/{id}`
- **Response (200 OK)**:
  ```json
  {
      "success": true,
      "message": "Submission details retrieved successfully",
      "data": {
          "id": 1,
          "language": "JAVA",
          "codeSnippet": "...",
          "qualityScore": 85,
          "linesOfCode": 10,
          "commentRatio": 30.0,
          "namingScore": 20,
          "structureScore": 25,
          "complexityScore": 25,
          "documentationScore": 15,
          "issuesFound": [ ... ],
          "submittedAt": "2026-05-25T19:40:00"
      }
  }
  ```

#### 6. Get Dashboard Stats
`GET /api/code/stats`
- **Response (200 OK)**:
  ```json
  {
      "success": true,
      "message": "Statistics retrieved successfully",
      "data": {
          "totalSubmissions": 1,
          "averageScore": 85.0,
          "bestScore": 85
      }
  }
  ```

#### 7. Delete Submission
`DELETE /api/code/history/{id}`
- **Response (200 OK)**:
  ```json
  {
      "success": true,
      "message": "Submission deleted successfully",
      "data": null
  }
  ```

---

## Web Dashboard Preview
*(A glassmorphic dark-themed workspace dashboard is built directly into static resources and served locally at localhost:8080/index.html)*

![Dashboard Screenshot Preview Placeholders](https://img.shields.io/badge/Preview-Workspace_Dashboard-8b5cf6?style=for-the-badge)

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
