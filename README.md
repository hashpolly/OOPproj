# Fleet Management System

## Project Description

Fleet Management System is a web application for viewing and managing a vehicle fleet and its maintenance requests.

Users can browse vehicles, search by VIN, filter by vehicle type and maximum price, compare sorted results, and submit a maintenance request. The administrator can add, edit, and delete vehicles, assign equipment, run diagnostics, and process maintenance requests.

The project was developed with Java and Spring Boot as a final project for an Object-Oriented Programming course.

## Technologies

- Java 17
- Spring Boot 4.2.0
- Spring MVC
- Spring JDBC (`JdbcTemplate`)
- PostgreSQL
- React (local browser scripts)
- HTML
- CSS
- JavaScript
- Maven

## Main Features

### User

- View all vehicles.
- Search for a vehicle by VIN.
- Filter vehicles by type and maximum price.
- Sort vehicles by VIN, price, year, or fuel efficiency.
- View vehicle specifications and assigned equipment.
- Submit a maintenance request.

### Administrator

- Log in and log out.
- View fleet statistics.
- Add, edit, and delete vehicles.
- Assign equipment to vehicles.
- Add and delete equipment catalogue entries.
- Run vehicle diagnostics.
- View, filter, complete, and delete maintenance requests.

## Vehicle Types

- Car
- Truck

## Project Structure

The project uses a layered architecture.

- `model` — represents vehicles, equipment, engines, and maintenance requests.
- `controller` — handles HTTP requests and returns JSON responses.
- `service` — contains business logic and validation.
- `repository` — defines data access interfaces.
- `repository.jdbc` — implements database operations with `JdbcTemplate`.
- `dto` — defines request and response data formats.
- `config` — configures Spring beans and role-based access checks.
- `exception` — contains custom application exceptions.
- `src/main/resources/static` — contains the web interface and browser assets.

The application uses constructor injection, custom exceptions, and Java interfaces.

## Database

The application uses PostgreSQL. The database schema and sample data are initialized when the application starts.

The database contains the following tables:

| Table | Description |
| --- | --- |
| `vehicles` | Stores cars and trucks |
| `equipment` | Stores equipment catalogue entries |
| `vehicle_equipment` | Connects vehicles and equipment |
| `maintenance_requests` | Stores customer maintenance requests and their status |
| `user_accounts` | Stores account names, password hashes, and roles |

### Database Relationships

- One-to-Many: One vehicle can have many maintenance requests.
- Many-to-Many: One vehicle can have many equipment items, and an equipment item can be assigned to many vehicles.

The `schema.sql` file creates the tables, constraints, and indexes. The `data.sql` file adds sample vehicles, equipment, and maintenance requests. The sample inserts are safe to run again.

## How to Run the Project

### Requirements

- JDK 17 or newer
- Maven
- PostgreSQL

Create a PostgreSQL database named `fleet_db` before starting the application:

```sql
CREATE DATABASE fleet_db;
```

The default connection settings are:

- URL: `jdbc:postgresql://localhost:5432/fleet_db`
- Username: `postgres`
- Password: `postgres`

Override these settings with the `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables if needed.

### Step 1. Open the project folder

```bash
cd OOPproj
```

### Step 2. Build the project

```bash
mvn clean package
```

On Windows, you can use the Maven Wrapper:

```powershell
.\mvnw.cmd clean package
```

### Step 3. Run the application

```bash
mvn spring-boot:run
```

On Windows, you can also use:

```powershell
.\mvnw.cmd spring-boot:run
```

### Step 4. Open the website

Open the following address in your browser:

http://localhost:8080

The server port can be changed with the `SERVER_PORT` environment variable.

## User and Administrator Access

The application creates two starter accounts when it starts for the first time:

| Role | Username | Password |
| --- | --- | --- |
| User | `user` | `user12345` |
| Administrator | `admin` | `admin12345` |

The login page has a profile switcher for these two accounts. Change the credentials with `USER_USERNAME`, `USER_PASSWORD`, `ADMIN_USERNAME`, and `ADMIN_PASSWORD` environment variables before the accounts are first created.

Users can submit maintenance requests. Only administrators can manage vehicles and equipment or access the maintenance queue. The role is checked by the server for protected API operations.

Passwords are stored as PBKDF2 hashes with individual salts. This project uses a simple session-based role check for coursework purposes.

## Web Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/` | Open the web interface |
| GET | `/api/auth/me` | Get the current signed-in account, or `null` |
| POST | `/api/auth/login` | Log in |
| POST | `/api/auth/logout` | Log out |

## REST API Endpoints

### Vehicles

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/vehicles` | Get vehicles; optional filters: `type`, `maxPrice`, `sort` |
| GET | `/api/vehicles/{vin}` | Get a vehicle by VIN |
| GET | `/api/vehicles/stats` | Get fleet and maintenance statistics |
| POST | `/api/vehicles` | Create a vehicle (administrator only) |
| PUT | `/api/vehicles/{vin}` | Update a vehicle (administrator only) |
| DELETE | `/api/vehicles/{vin}` | Delete a vehicle (administrator only) |
| PUT | `/api/vehicles/{vin}/equipment` | Replace the vehicle's equipment assignments (administrator only) |
| POST | `/api/vehicles/{vin}/diagnostics` | Run diagnostics (administrator only) |

Example filters:

```text
GET /api/vehicles?type=Car&maxPrice=30000&sort=year
```

### Equipment

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/equipment` | Get the equipment catalogue |
| POST | `/api/equipment` | Add an equipment item (administrator only) |
| DELETE | `/api/equipment/{id}` | Delete an equipment item (administrator only) |

### Maintenance Requests

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/maintenance` | Get requests; optional filters: `status`, `vin` (administrator only) |
| POST | `/api/maintenance` | Submit a request (signed-in user or administrator) |
| POST | `/api/maintenance/process-next` | Process the oldest pending request (administrator only) |
| POST | `/api/maintenance/{id}/complete` | Complete a request (administrator only) |
| DELETE | `/api/maintenance/{id}` | Delete a request (administrator only) |

API request and response bodies use JSON. Login uses `{"username":"user","password":"user12345"}`. The browser receives a session cookie after successful login.

## Validation

The application checks that:

- Vehicle VIN, brand, and model are provided.
- Vehicle year, price, horsepower, and type are valid.
- Cars have between 1 and 9 seats.
- Trucks have a positive payload capacity.
- Equipment IDs referenced by a vehicle exist.
- Maintenance requests include a vehicle VIN, client name, and issue description.
- Only signed-in users can submit maintenance requests.
- Only administrators can perform management operations.

Custom exceptions and a global exception handler return consistent JSON error responses.

## Author

OOP course project
