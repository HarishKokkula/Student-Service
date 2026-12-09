# Student and Address Microservices

Two independent Spring Boot projects for managing students and their addresses.

```text
E:\Intellij-workspace\05-k8s\
├── student-service\
└── address-service\
```

The services use separate applications and databases and communicate through HTTP. The Student Service stores the returned `addressId` as an application-level reference; a database foreign key cannot span the two service databases.

## Services

| Service | Port | Database |
|---|---:|---|
| Student Service | `8080` | `student_management` |
| Address Service | `8081` | `student_management` |

The Student Service retrieves and saves a student's address from the Address Service using `RestClient`.

## Configuration

Both services use MySQL by default. Create the databases before starting the applications:

```sql
CREATE DATABASE student_management;
```

Optional environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/student_management
DB_USERNAME=root
DB_PASSWORD=root
SERVER_PORT=8080
ADDRESS_SERVICE_URL=http://localhost:8081
```

For the Address Service, set `DB_URL` to `jdbc:mysql://localhost:3306/student_management` and use `SERVER_PORT=8081`.

Run the services:

```bash
cd E:\Intellij-workspace\05-k8s\student-service
.\mvnw.cmd spring-boot:run

cd E:\Intellij-workspace\05-k8s\address-service
.\mvnw.cmd spring-boot:run
```

## Student Service API

Base URL: `http://localhost:8080/api/students`

### Create a student

`POST /api/students`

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

Response: `201 Created`

```json
{
  "id": 1,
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

### Get a student

`GET /api/students/{id}`

Example: `GET /api/students/1`

Response: `200 OK`

```json
{
  "id": 1,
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

### Get all students

`GET /api/students`

Response: `200 OK`

```json
[
  {
    "id": 1,
    "firstName": "Rahul",
    "lastName": "Sharma",
    "email": "rahul@gmail.com",
    "address": null
  }
]
```

### Update a student

`PUT /api/students/{id}`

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

Response: `200 OK` with the updated student object.

### Delete a student

`DELETE /api/students/{id}`

Response: `204 No Content`

## Address Service API

Base URL: `http://localhost:8081/api/addresses`

### Create an address

`POST /api/addresses`

Request:

```json
{
  "studentId": 1,
  "city": "Hyderabad",
  "state": "Telangana",
  "country": "India",
  "pincode": "500081"
}
```

Response: `201 Created`

```json
{
  "id": 1,
  "studentId": 1,
  "city": "Hyderabad",
  "state": "Telangana",
  "country": "India",
  "pincode": "500081"
}
```

### Get an address by ID

`GET /api/addresses/{id}`

Example: `GET /api/addresses/1`

Response: `200 OK` with the address object.

### Get an address by student ID

`GET /api/addresses/student/{studentId}`

Example: `GET /api/addresses/student/1`

Response: `200 OK`

```json
{
  "id": 1,
  "studentId": 1,
  "city": "Hyderabad",
  "state": "Telangana",
  "country": "India",
  "pincode": "500081"
}
```

### Update an address

`PUT /api/addresses/{id}`

Request:

```json
{
  "studentId": 1,
  "city": "Bengaluru",
  "state": "Karnataka",
  "country": "India",
  "pincode": "560001"
}
```

Response: `200 OK` with the updated address object.

### Delete an address

`DELETE /api/addresses/{id}`

Response: `204 No Content`

## Error responses

Requests with invalid data return `400 Bad Request`. Requests for a missing student or address return `404 Not Found`.

Example:

```json
{
  "timestamp": "2026-12-08T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "path": "/api/students/99"
}
```

## Transactions and consistency

Student creation uses a local `@Transactional` transaction for the Student database. The address is saved through a separate HTTP request, so one ACID transaction cannot span both services. Strict cross-service consistency requires an outbox, saga, or distributed transaction coordinator.

## Build and test

```bash
cd E:\Intellij-workspace\05-k8s\student-service
.\mvnw.cmd test

cd E:\Intellij-workspace\05-k8s\address-service
.\mvnw.cmd test
```
