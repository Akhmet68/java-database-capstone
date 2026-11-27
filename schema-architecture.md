# Smart Clinic Management System — Architecture

## Section 1: Architecture Design

The Smart Clinic Management System uses a three-tier architecture.

### Presentation Layer

HTML, CSS, JavaScript and Thymeleaf provide interfaces
for administrators, doctors and patients.

### Application Layer

Spring Boot provides REST controllers, MVC controllers,
business services, validation and JWT authentication.

### Data Layer

MySQL stores administrators, doctors, patients,
appointments and doctor availability.

MongoDB stores flexible prescription documents.

Spring Data JPA and Spring Data MongoDB provide
database access through repository interfaces.

### Deployment

Docker containers provide isolated application and
database environments. GitHub Actions automates compilation
and continuous integration.

## Section 2: Technical Flow

1. A user selects a role and accesses the login page.
2. The frontend sends credentials to the backend.
3. The backend validates credentials and generates a JWT.
4. The user sends an authenticated request to a controller.
5. The service layer validates the request and applies business rules.
6. Repositories read or write data in MySQL or MongoDB.
7. The backend returns a structured response and the frontend updates the interface.
