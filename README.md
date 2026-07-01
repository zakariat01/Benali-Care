# Benali Care - Clinic Appointment Management

Spring Boot and Thymeleaf appointment management system for a medical clinic. The app includes an admin dashboard, doctor management, appointment scheduling, appointment status updates, and admin-managed secretary accounts.

## Stack

- Spring Boot 3.x
- Spring Web, Spring Data JPA, Thymeleaf
- Spring Security bonus with BCrypt
- MySQL through XAMPP / phpMyAdmin
- Bootstrap-inspired custom CSS
- Maven, Lombok, Postman

## Database Setup

1. Start XAMPP.
2. Start MySQL.
3. Open `http://localhost/phpmyadmin`.
4. Create a database named `benali_clinic`.
5. Use collation `utf8mb4_general_ci`.

The app uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created automatically.

## Run The Application

```powershell
.\mvnw.cmd clean spring-boot:run
```

Open the web app:

```text
http://localhost:8080/login
```

API base URL:

```text
http://localhost:8080/api
```

In Eclipse:

```text
Right click project -> Run As -> Maven build...
Goals: clean spring-boot:run
```

Wait until the console shows `Tomcat started on port 8080`, then open the login URL above.

## Login And Roles

The admin account is created automatically by `UserDataInitializer`:

| Username | Password | Role |
|---|---|---|
| `Noureddine` | `Noure.1424` | `ADMIN` |

Secretary accounts are not seeded as mock data. The admin creates, edits, and deletes secretary credentials from the `Secretaires` page after logging in.

Security rules:

- `/api/**` remains open for Postman tests.
- `/doctors/**` is reserved for `ADMIN`.
- `/secretaries/**` is reserved for `ADMIN`.
- `/appointments/**` is available to `ADMIN` and `SECRETAIRE`.
- Passwords are stored with BCrypt.
- Login page: `/login`.
- The login page has separate visual tabs for `Admin` and `Secretaire`.
- Authenticated users are redirected to the dashboard.

## Main API Endpoints

### Specialties

- `GET /api/specialties`
- `GET /api/specialties/{id}`
- `POST /api/specialties`
- `PUT /api/specialties/{id}`
- `DELETE /api/specialties/{id}`

### Doctors

- `GET /api/doctors`
- `GET /api/doctors/{id}`
- `GET /api/doctors/specialty/{id}`
- `POST /api/doctors`
- `PUT /api/doctors/{id}`
- `DELETE /api/doctors/{id}`

### Appointments

- `GET /api/appointments`
- `GET /api/appointments/{id}`
- `GET /api/appointments/doctor/{id}`
- `GET /api/appointments/date?date=YYYY-MM-DD`
- `GET /api/appointments/status/{status}`
- `GET /api/appointments/search?name=...`
- `POST /api/appointments`
- `PUT /api/appointments/{id}/status`
- `DELETE /api/appointments/{id}`

## Business Rules

- A past appointment cannot be created.
- A doctor cannot have two appointments at the same date and time.
- An appointment already `DONE` or `CANCELLED` cannot be modified.
- A doctor with appointments cannot be deleted.
- A specialty with doctors cannot be deleted.

## Postman

Import:

```text
BenaliClinic.postman_collection.json
```

The collection includes all required requests and tests, including duplicate appointment conflict, past appointment rejection, status update, and delete conflict.

## Class Diagram

```mermaid
classDiagram
    class Specialty {
        Long id
        String name
    }

    class Doctor {
        Long id
        String firstName
        String lastName
        String phone
        Specialty specialty
    }

    class Appointment {
        Long id
        String patientName
        String patientPhone
        LocalDateTime appointmentDate
        AppointmentStatus status
        Doctor doctor
    }

    class AppointmentStatus {
        <<enumeration>>
        SCHEDULED
        DONE
        CANCELLED
    }

    class User {
        Long id
        String username
        String password
        Role role
    }

    class Role {
        <<enumeration>>
        ADMIN
        SECRETAIRE
    }

    Specialty "1" --> "many" Doctor
    Doctor "1" --> "many" Appointment
    Appointment --> AppointmentStatus
    User --> Role
```

## Screenshots

Screenshots are saved in `docs/screenshots/` after running the app:

- `login.png`
- `dashboard.png`
- `doctors.png`
- `appointments.png`
- `secretaries.png`
- `new-secretary.png`
- `new-appointment.png`
- `edit-status.png`

Regenerate them with:

```powershell
& "C:\Users\Dexter\.cache\codex-runtimes\codex-primary-runtime\dependencies\node\bin\node.exe" tools\capture-screenshots.cjs
```

### Login

![Login](docs/screenshots/login.png)

### Dashboard

![Dashboard](docs/screenshots/dashboard.png)

### Doctors

![Doctors](docs/screenshots/doctors.png)

### Appointments

![Appointments](docs/screenshots/appointments.png)

### Secretaries

![Secretaries](docs/screenshots/secretaries.png)

### New Secretary

![New Secretary](docs/screenshots/new-secretary.png)

### New Appointment

![New Appointment](docs/screenshots/new-appointment.png)

### Edit Status

![Edit Status](docs/screenshots/edit-status.png)

## Submission Checklist

- Source code complete.
- MySQL database configured.
- Web app and API work on port `8080`.
- Postman collection exported with assertions.
- README includes setup, admin credentials, endpoints, screenshots, and class diagram.
- Spring Security implemented.
- Secretary accounts are managed by the admin from the web UI.
