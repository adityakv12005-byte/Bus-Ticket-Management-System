# Bus Travel Booking Management System

A mini-project built to match the assigned specification using **HTML5 + Bootstrap 5 + Vanilla JavaScript**, **Java Spring Boot REST API**, **Spring Data JPA**, and **MySQL**.

## Features
- Create, view, update, and cancel bus tickets (CRUD).
- Search/report by route, travel date, and passenger name.
- Validates passenger and bus details, distinct source/destination, travel date today or later, seat number 1–50, and fare greater than zero.
- Prevents duplicate seat allocation for the same bus number and travel date.
- Responsive Bootstrap UI, form validation, confirmation before cancellation, and clear API errors.
- MySQL persistence; no mock array is used as the final data store.

## Requirements
- Java 17 or later
- Maven 3.8+
- MySQL 8 (or compatible)

## Run in Eclipse / STS / IntelliJ
1. Extract this ZIP.
2. Create the MySQL database/table by running `database/bus_booking_db.sql` in MySQL Workbench, or allow Hibernate to create the table automatically.
3. Open the extracted project as an **Existing Maven Project** and wait for Maven dependencies to download.
4. Configure database credentials in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=${DB_USERNAME:root}
   spring.datasource.password=${DB_PASSWORD:}
   ```
   Replace the empty password default with your MySQL password, or set environment variables `DB_USERNAME` and `DB_PASSWORD`.
5. Run `BusBookingApplication.java` as a Java Application / Spring Boot App.
6. Open `http://localhost:8080` in your browser.

Alternatively, from the project directory run:
```bash
mvn spring-boot:run
```

## API endpoints
Base URL: `/api/v1/bus-bookings`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/bus-bookings` | Create ticket (201) |
| GET | `/api/v1/bus-bookings` | List tickets (200) |
| GET | `/api/v1/bus-bookings/{id}` | Get ticket by ID (200 / 404) |
| PUT | `/api/v1/bus-bookings/{id}` | Update ticket (200 / 404) |
| DELETE | `/api/v1/bus-bookings/{id}` | Cancel ticket (204 / 404) |
| GET | `/api/v1/bus-bookings/reports/route?source=Mangaluru&dest=Bengaluru` | Route report |
| GET | `/api/v1/bus-bookings/reports/date?travelDate=2026-12-15` | Travel date report |
| GET | `/api/v1/bus-bookings/reports/passenger?passengerName=Adi` | Passenger report |

### Sample POST JSON
```json
{
  "passengerName": "Adi",
  "busNumber": "KA-19-1234",
  "source": "Mangaluru",
  "destination": "Bengaluru",
  "travelDate": "2026-12-15",
  "seatNumber": 12,
  "ticketFare": 650.00
}
```

## Project structure
```
src/main/java/com/example/busbooking/
  BusBookingApplication.java
  controller/  (REST endpoints and error handler)
  entity/      (BusBooking JPA entity)
  repository/  (BusRepository)
  service/     (business validation and booking logic)
src/main/resources/
  application.properties
  static/index.html
  static/css/style.css
  static/js/app.js
database/bus_booking_db.sql
```

## Notes
- Frontend is served by Spring Boot from `src/main/resources/static/`; no separate frontend server is required.
- Bootstrap is loaded from its public CDN, so the browser needs internet access for Bootstrap styling. The core form and API still run locally.
- The app returns JSON error messages for invalid input and missing booking IDs.
