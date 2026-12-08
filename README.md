STAMP — Event Booking Backend

A RESTful backend application for an event discovery and ticket booking platform, built using Java and Spring Boot.

STAMP provides secure authentication, role-based access control, event management, and ticket booking functionality.

🚀 Tech Stack

* Language: Java 21
* Backend Framework: Spring Boot
* Database: PostgreSQL
* ORM: Spring Data JPA / Hibernate
* Security: Spring Security, JWT Authentication
* Build Tool: Maven
* API Testing: Postman

✨ Features

Authentication & Authorization

* User registration and login
* JWT-based authentication
* Role-based access control
* CUSTOMER and ORGANIZER roles
* Protected REST endpoints

Event Management

* Create events
* View events
* Update event details
* Delete events
* Manage ticket inventory

Booking Management

* Book event tickets
* Cancel bookings
* View personal bookings
* Retrieve booking details
* Filter bookings by status
* Paginated booking results

Booking Integrity

* Ticket availability validation
* Automatic total price calculation
* Inventory restoration on cancellation
* Transaction management
* Pessimistic locking to help prevent overselling tickets

Backend Validation & Error Handling

* Request validation using Jakarta Bean Validation
* Global exception handling
* Custom resource-not-found exception
* Database constraints for data integrity
* Consistent API response structure

🏗️ Project Structure

src/
└── main/
    ├── java/com/stamp/ticketing/
    │   ├── controller/
    │   ├── dto/
    │   ├── entity/
    │   ├── exception/
    │   ├── repository/
    │   ├── security/
    │   └── service/
    │
    └── resources/
        └── application.properties.example

🔌 Main API Endpoints

Method	Endpoint	Description
POST	/api/v1/auth/register	Register a user
POST	/api/v1/auth/login	Login
POST	/api/v1/bookings	Create a booking
DELETE	/api/v1/bookings/{bookingId}	Cancel a booking
GET	/api/v1/bookings/my-booking	Get personal bookings
GET	/api/v1/bookings/{bookingId}	Get booking details

Event management endpoints are also available.

⚙️ Getting Started

Prerequisites

* Java 21
* Maven
* PostgreSQL

1. Clone the repository

git clone https://github.com/himanshurwt09/STAMP.git
cd STAMP

2. Configure the database

Create a PostgreSQL database named stampDB.

3. Configure application properties

Copy application.properties.example to application.properties inside src/main/resources/.

Update your database username, password, and JWT secret.

Never commit real database credentials or JWT secrets to GitHub.

4. Run the application

On macOS/Linux:

./mvnw spring-boot:run

The backend runs at:

http://localhost:8080

🧪 API Testing

The REST APIs can be tested using Postman.

Authentication endpoints return JWT tokens that are used to access protected endpoints.

📌 Project Status

Backend development includes authentication, event management, booking workflows, validation, and database integrity safeguards.

Frontend development, automated testing, API documentation, and deployment are planned next.

👨‍💻 Author

Himanshu

GitHub: @himanshurwt09

⸻

Built as a full-stack development portfolio project.
