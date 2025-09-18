# FlightSearch Application

FlightSearch is a web application for searching and booking (cheap) flight tickets me and my colleague have developed as a college project for Enterprise Architectures course. Its primary audience is regular users seeking an efficient way to browse flight offers, make reservations, and optionally purchase additional services (such as checked baggage). An administration interface is also provided for managing flights and users.

## Features

- **User Interface:** Search for flights, make reservations, and purchase add-ons.
- **Admin Interface:** Add new flights and manage users.
- **Role-Based Security:** Spring Security is integrated with `ROLE_ADMIN` and `ROLE_CUSTOMER` for access control.

## Project Structure

- **JPA Entities:**  
  Contains core entities such as:
  - `User`
  - `Reservation`
  - `Flight`
  - `Payment`
  - `Passenger`  
  Each entity corresponds to a table/object in the database.

- **DAO Layer:**  
  Handles CRUD operations for entities (e.g., `ReservationDao`, `FlightDao`).

- **Service Layer:**  
  Contains business logic for the application (e.g., `ReservationService`, `PaymentService`).

- **REST Controllers:**  
  HTTP endpoints are handled by:
  - `ReservationController`
  - `PaymentController`
  - `AdminController`
  - `FlightController`
  - `UserController`  
  Input validation and service delegation are performed here.

- **DTO Layer:**  
  Contains Data Transfer Objects, such as `FlightSummaryDTO`, to send only essential flight data (id, origin, destination, flightPrice) to clients—especially for last-minute flight searches.

- **Security:**  
  - Managed via Spring Security.
  - Roles: `ROLE_ADMIN`, `ROLE_CUSTOMER`
  - Endpoint access is controlled using annotations (e.g., `@PreAuthorize("hasRole('ADMIN')")`).

- **Database:**  
  - Predefined data is located in `flightSearch.resources.data.sql`.

## Installation and Setup

1. **Clone the repository:**
   ```bash
   git clone <repository-url>
   cd <repository-directory>
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```
   Or run the main class directly:
   ```
   flightSearch.FlightSearchApplication
   ```

3. **Access:**  
   The application will be available at [http://localhost:8080](http://localhost:8080).
