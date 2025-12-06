# 🚀 RideShare Backend – Submission README
Reference Document for the Mini In-Class Project

------------------------------------------------------------

1️⃣ PROJECT OVERVIEW

This backend implements a mini Ride Sharing service using:
- Spring Boot
- MongoDB
- JWT Authentication
- Input Validation
- Global Exception Handling

Concepts Used:
✔ Mongo Repository
✔ DTOs and Validation
✔ JWT login + authorization
✔ Clean architecture (Controller → Service → Repository)
✔ Role-based access (ROLE_USER / ROLE_DRIVER)

------------------------------------------------------------

2️⃣ ENTITIES & RELATIONSHIPS

Entity: User
User
 ├─ id : String
 ├─ username : String
 ├─ password : String
 ├─ role : String   → ROLE_USER / ROLE_DRIVER

Entity: Ride
Ride
 ├─ id : String
 ├─ userId : String         → Passenger (FK)
 ├─ driverId : String?      → Driver (FK)
 ├─ pickupLocation : String
 ├─ dropLocation : String
 ├─ status : String         → REQUESTED / ACCEPTED / COMPLETED
 ├─ createdAt : Date

Relationship Diagram

 USER (ROLE_USER)       DRIVER (ROLE_DRIVER)
        │                         │
        │ requests                │ accepts
        ▼                         ▼
    ┌────────────────────────────────┐
    │              RIDE              │
    ├────────────────────────────────┤
    │ userId     → USER.id           │
    │ driverId   → DRIVER.id         │
    │ status     → REQUESTED/ACCEPT  │
    └────────────────────────────────┘

------------------------------------------------------------

3️⃣ FOLDER STRUCTURE

src/
 ├── main/
 │   ├── java/
 │   │    └── org/example/rideshare/
 │   │          ├── model/
 │   │          ├── repository/
 │   │          ├── service/
 │   │          ├── controller/
 │   │          ├── config/
 │   │          ├── dto/
 │   │          ├── exception/
 │   │          └── util/
 │   └── resources/
 │        └── application.yaml

------------------------------------------------------------

4️⃣ FEATURE REQUIREMENTS IMPLEMENTED

User Registration + Login (JWT)
Endpoints:
POST /api/auth/register
POST /api/auth/login

Rules:
- Password stored using BCrypt
- Returns JWT token on login
- Role must be ROLE_USER or ROLE_DRIVER


Request a Ride (USER)
POST /api/v1/rides
Body:
{
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar"
}
Rules:
Must be logged in as USER
Status = REQUESTED
userId = logged in user


Driver View Pending Ride Requests
GET /api/v1/driver/rides/requests


Driver Accepts Ride
POST /api/v1/driver/rides/{id}/accept
Rules:
Must have ROLE_DRIVER
Ride must be REQUESTED
driverId = logged in driver id
status = ACCEPTED


Complete Ride (USER or DRIVER)
POST /api/v1/rides/{id}/complete
Rules:
Ride status must be ACCEPTED
Status → COMPLETED


User View Own Rides
GET /api/v1/user/rides

------------------------------------------------------------

5️⃣ INPUT VALIDATION

@NotBlank
@Size(min = 3)
@Valid

Example:
CreateRideRequest
 pickupLocation : String @NotBlank(message = "Pickup is required")
 dropLocation   : String @NotBlank(message = "Drop is required")

------------------------------------------------------------

6️⃣ GLOBAL EXCEPTION HANDLING

exception/
 GlobalExceptionHandler.java
 NotFoundException.java
 BadRequestException.java

Example response:
{
  "error": "VALIDATION_ERROR",
  "message": "Pickup is required",
  "timestamp": "2025-01-20T12:00:00Z"
}

------------------------------------------------------------

7️⃣ JWT INFORMATION

Header:
Authorization: Bearer <token>

Token contains:
username
role
issuedAt
expiry

Flow:
LOGIN → JWT TOKEN → STORE → SEND ON EVERY REQUEST

------------------------------------------------------------

8️⃣ API SUMMARY TABLE

Role            Endpoint                                 Action
PUBLIC          /api/auth/register                       Register user
PUBLIC          /api/auth/login                          Return JWT
USER            /api/v1/rides                            Create ride
USER            /api/v1/user/rides                       View own rides
DRIVER          /api/v1/driver/rides/requests            View pending ride requests
DRIVER          /api/v1/driver/rides/{id}/accept         Accept ride
USER/DRIVER     /api/v1/rides/{id}/complete              Complete ride

------------------------------------------------------------

9️⃣ CURL TESTING COMMANDS

Register USER
curl -X POST http://localhost:8081/api/auth/register -H "Content-Type: application/json" -d '{"username":"john","password":"1234","role":"ROLE_USER"}'

Register DRIVER
curl -X POST http://localhost:8081/api/auth/register -H "Content-Type: application/json" -d '{"username":"driver1","password":"abcd","role":"ROLE_DRIVER"}'

Login
curl -X POST http://localhost:8081/api/auth/login -H "Content-Type: application/json" -d '{"username":"john","password":"1234"}'

Create Ride
curl -X POST http://localhost:8081/api/v1/rides -H "Authorization: Bearer <token>" -H "Content-Type: application/json" -d '{"pickupLocation":"A","dropLocation":"B"}'

------------------------------------------------------------

🔟 STUDENT SUBMISSION REQUIREMENTS

✔ Complete functioning API
✔ Proper folder structure
✔ DTOs + validation
✔ Exception handling
✔ JWT Authentication
✔ Postman collection (optional)
✔ README explaining endpoints

