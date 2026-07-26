# Doctor Appointment Booking System — REST API

A real, working Spring Boot backend for booking doctor appointments. Built with Java, Spring Boot, Spring Security (JWT), Spring Data JPA, and H2/MySQL.

## Features
- JWT authentication with roles: ADMIN, DOCTOR, PATIENT
- Doctor search by specialization (paginated)
- Doctors can add available time slots
- Patients can book an available slot — **double-booking is prevented** using a pessimistic database lock, so two people booking the same slot at the same instant can't both succeed
- Cancel appointment (frees the slot back up)
- Mark appointment as completed
- Email confirmation on booking/cancellation
- Swagger/OpenAPI docs for every endpoint
- Global error handling with clean JSON error responses

## How to run it (takes 2 minutes)

**Requirements:** Java 17+ and Maven (or use your IDE's built-in Maven).

```bash

mvn spring-boot:run
```

The app starts on **http://localhost:8085**. It uses an in-memory H2 database by default, so there is **zero database setup needed** to try it out.

- Swagger UI (interactive API docs): http://localhost:8085/swagger-ui.html
- H2 console (view the database): http://localhost:8085/h2-console
  - JDBC URL: `jdbc:h2:mem:appointmentdb`
  - Username: `sa`, Password: (blank)

## Switching to MySQL for real deployment
Open `src/main/resources/application.properties`, comment out the H2 block, and uncomment/fill in the MySQL block with your database credentials.

## Quick test flow (via Swagger UI or Postman)

1. **Register a doctor**
   `POST /api/auth/register`
   ```json
   { "name": "Dr. Priya Nair", "email": "priya@clinic.com", "password": "pass123", "role": "DOCTOR", "specialization": "Dermatology" }
   ```

2. **Register a patient**
   `POST /api/auth/register`
   ```json
   { "name": "Arjun Kumar", "email": "arjun@mail.com", "password": "pass123", "role": "PATIENT" }
   ```

3. **Doctor adds a slot** (use the doctor's id, e.g. 1)
   `POST /api/doctors/1/slots`
   ```json
   { "date": "2026-08-01", "startTime": "10:00:00", "endTime": "10:30:00" }
   ```

4. **Patient books the slot** (use slot id and patient id from previous steps)
   `POST /api/appointments/book`
   ```json
   { "slotId": 1, "patientId": 1 }
   ```

5. **Try booking the same slot again** → you'll get a clean `409 Conflict: "This slot is already booked"` instead of a broken double-booking.

## Project structure
```
src/main/java/com/appointment/api/
├── model/          Entities: Doctor, Patient, Appointment, AvailableSlot, User
├── repository/      Spring Data JPA repositories
├── service/         Business logic (booking conflict prevention lives here)
├── controller/       REST endpoints
├── security/         JWT generation/validation, auth filter
├── config/           Security configuration
├── dto/               Request/response objects
└── exception/         Global error handling
```


