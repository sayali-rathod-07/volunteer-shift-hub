# Volunteer Shift Hub

A REST API built with Spring Boot and MySQL to manage organizer profiles and volunteer shift listings.

## Technologies
- Java 21
- Spring Boot 4.2.0
- Spring Data JPA and Hibernate
- MySQL 9.6
- Maven

## Features
- Organizer profile creation, retrieval, replacement, patching and tag search.
- Volunteer shift creation, retrieval, replacement, patching and tag search.
- Find volunteer shifts by organizer ID.
- Each shift belongs to an existing organizer profile.

## Database Setup

Create the database:

    CREATE DATABASE volunteer_shift_hub;

Set your MySQL password:

    export DB_PASSWORD='your_mysql_password'

## Run Application

    ./mvnw spring-boot:run

Application URL: http://localhost:8080

## API Endpoints

### Organizer Profiles

| Method | Endpoint |
|---|---|
| POST | /api/profiles |
| GET | /api/profiles |
| GET | /api/profiles/{id} |
| PUT | /api/profiles/{id} |
| PATCH | /api/profiles/{id} |
| GET | /api/profiles/search?tag=environment |

### Volunteer Shifts

| Method | Endpoint |
|---|---|
| POST | /api/listings |
| GET | /api/listings |
| GET | /api/listings/{id} |
| PUT | /api/listings/{id} |
| PATCH | /api/listings/{id} |
| GET | /api/listings/search?tag=cleanup |
| GET | /api/listings/owner/{ownerId} |

## Update Behavior
- PUT replaces all editable fields.
- PATCH changes only supplied non-null fields.
- Omitted or explicitly null PATCH fields remain unchanged.
- Null tags in PUT result in an empty tag collection.
- Tag searches match complete tags without case sensitivity.

## HTTP Status Codes
- 201 Created: Resource created.
- 200 OK: Resource retrieved or updated.
- 400 Bad Request: Invalid request.
- 404 Not Found: Resource or owner not found.
- 409 Conflict: Duplicate organizer email.

## Run Tests

    ./mvnw clean test

## Verification
The application was tested locally using Maven and HTTP requests.

Latest Maven result:
- Tests run: 1
- Failures: 0
- Errors: 0
- Build: SUCCESS
