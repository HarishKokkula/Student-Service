# Student Service

A Spring Boot microservice responsible for managing student information. It communicates with the Address Service over REST to create, retrieve, and update student addresses.

## Architecture

The application consists of two independent Spring Boot microservices:

| Service | Port | Responsibility |
|---|---:|---|
| Student Service | 8080 | Student management |
| Address Service | 8081 | Address management |

### Service communication

Student Service communicates with Address Service using Spring `RestClient`.

```text
                Client
                  |
                  v
          Student Service
              :8080
                  |
                  | HTTP / REST
                  v
          Address Service
              :8081
                  |
                  v
                MySQL
        student_management
```

Both services currently connect to the same MySQL database. Each service manages its own application data and tables.

## Technology Stack

- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring RestClient
- MySQL
- Maven
- Git

## Prerequisites

- Java 25
- MySQL
- Git
- Maven (or the included Maven Wrapper)

## Database Configuration

Create the database:

```sql
CREATE DATABASE student_management;
```

Configure the following environment variables:

| Variable | Default Value |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/student_management` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | `root` |
| `SERVER_PORT` | `8080` |
| `ADDRESS_SERVICE_URL` | `http://localhost:8081` |

Set your actual database credentials through environment variables rather than committing passwords.

## Running the Application

Start the Address Service first.

Then start Student Service:

```bash
./mvnw spring-boot:run
```

The application will be available at:

`http://localhost:8080`

## REST API

Base URL:

`http://localhost:8080/api/students`

### 1. Create Student

**POST** `/api/students`

Request:

```json
{
  "firstName": "Rahul",
  "lastName": "Sharma",
  "email": "rahul@gmail.com",
  "address": {
    "city": "Hyderabad",
    "state": "Telangana",
    "country": "India",
    "pincode": "500081"
  }
}
```

The Student Service:
1. Persists the student.
2. Calls Address Service to create the address.
3. Returns the student response with address information.

Expected response: `201 Created`

### 2. Get Student by ID

**GET** `/api/students/{id}`

Example:

`GET /api/students/1`

Expected response: `200 OK`

### 3. Get All Students

**GET** `/api/students`

Expected response: `200 OK`

### 4. Update Student

**PUT** `/api/students/{id}`

Request:

```json
{
  "firstName": "Rahul",
  "lastName": "Kumar",
  "email": "rahul.kumar@gmail.com",
  "address": {
    "city": "Bengaluru",
    "state": "Karnataka",
    "country": "India",
    "pincode": "560001"
  }
}
```

Student Service updates student details and calls Address Service to update the associated address.

Expected response: `200 OK`

### 5. Delete Student

**DELETE** `/api/students/{id}`

Expected response: `204 No Content`

## Error Handling

| HTTP Status | Description |
|---|---|
| 400 | Invalid request data |
| 404 | Student not found |
| 500 | Internal server error |

## Transaction Management

Student Service uses Spring's `@Transactional` annotation to manage its local database operations.

Address creation and updates are performed through HTTP calls to Address Service. These calls do not participate in the Student Service's local database transaction.

For production-grade distributed consistency, patterns such as the Saga pattern or Transactional Outbox can be considered.

## Build and Test

Run tests:

```bash
./mvnw test
```

Build the application:

```bash
./mvnw clean package
```

## Future Enhancements

- Docker containerization
- Docker Compose
- GitHub Actions CI/CD
- Kubernetes deployment using Minikube
- Kubernetes deployment using AWS EKS
- API Gateway integration
- Centralized logging and monitoring

## Related Repository

Address Service: `https://github.com/HarishKokkula/Address-Service`

---

**Project:** Student and Address Microservices  
**Service:** Student Service