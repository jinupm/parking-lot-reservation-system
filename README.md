# Smart Parking Lot Reservation System

## Overview

The **Smart Parking Lot Reservation System** is a Spring Boot application that allows users to reserve parking slots, view availability, and manage vehicle types and reservations. It includes REST APIs, Swagger documentation, and JaCoCo test coverage.

---

## Features

* Manage vehicle types (two-wheeler, four-wheeler, etc.)
* View available slots by time range and vehicle type
* Reserve and cancel parking slots
* Integrated **Swagger UI** for API exploration
* In-memory **H2 Database** for development/testing
* Optional **MySQL configuration** for production
* Code coverage reports with **JaCoCo**

---

## Project Setup

### 1. Clone Repository

```bash
git clone https://github.com/your-username/parking-lot-reservation-system.git
cd parking-lot-reservation-system
```

### 2. Configure Database

The project supports **H2 (default)** and **MySQL**.

#### H2 (Default)

* Already configured in `application.yml`.
* No installation required.
* Access H2 console at: `http://localhost:8080/h2-console`

#### MySQL (Optional)

To use MySQL instead of H2:

1. Update `application-mysql.yml` with your DB credentials.
2. Run the app with:

   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

### 3. Build & Run

```bash
mvn clean install
mvn spring-boot:run
```

### 4. Access Application

* Swagger UI: `http://localhost:8080/swagger-ui.html`
* API Docs (OpenAPI): `http://localhost:8080/v3/api-docs`

---

## API Examples

### Get Vehicle Types

```http
GET /vehicle-types
```

Response:

```json
[
  {
    "id": 1,
    "name": "FOUR_WHEELER",
    "ratePerHour": 40.0
  },
  {
    "id": 2,
    "name": "TWO_WHEELER",
    "ratePerHour": 20.0
  }
]
```

### Check Slot Availability

```http
GET /availability?startTime=2025-08-17T09:00:00&endTime=2025-08-17T11:00:00&vehicleTypeName=TWO_WHEELER
```

Response:

```json
{
  "content": [
    {
      "slotId": 3,
      "slotNumber": "F1",
      "floorName": "First Floor",
      "vehicleType": {
        "id": 2,
        "name": "TWO_WHEELER",
        "ratePerHour": 20.0
      }
    }
  ]
}
```

---

## Testing & Coverage

Run tests with:

```bash
mvn test
```

Generate JaCoCo report:

```bash
mvn jacoco:report
```

Report will be available at:

```
target/site/jacoco/index.html
```

---

## Screenshots

(Add screenshots inside `/docs` folder and reference them here)

* Swagger UI
  ![Swagger UI](docs/swagger-ui.png)

* JaCoCo Coverage Report
  ![Coverage Report](docs/jacoco-report.png)

---

## Tech Stack

* **Java 17**
* **Spring Boot 3**
* **Spring Data JPA**
* **H2 / MySQL**
* **Swagger / OpenAPI 3.1**
* **Maven**
* **JaCoCo** for test coverage

---
