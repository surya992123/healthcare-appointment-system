# Healthcare Appointment Management System

A Java-based healthcare appointment management system that helps patients book appointments, doctors manage schedules, and administrators monitor healthcare operations.

## 1. Problem Statement

Managing healthcare appointments manually can lead to scheduling conflicts, inefficient resource allocation, and difficulty tracking appointment records.

This project provides a centralized system to manage patients, doctors, appointment slots, bookings, and reports. It also demonstrates scheduling logic, priority handling, and database-backed appointment management.

## 2. SDG Mapping

| UN Sustainable Development Goal | Project contribution |
|---|---|
| SDG 3 – Good Health and Well-being | Supports organized healthcare appointment scheduling and access to medical services. |
| SDG 10 – Reduced Inequalities | Priority-based appointment handling can help support more equitable access to available appointments. |

## 3. Features

- User authentication and role-based access.
- Separate portals for administrators, doctors, and patients.
- Patient and doctor management.
- Doctor availability and time-slot management.
- Appointment booking and cancellation.
- Priority-based appointment scheduling.
- Appointment reports and statistics.
- Doctor workload and specialty-wise reports.
- SDG Impact dashboard.
- MySQL database integration.

## 4. Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Application development |
| Java Swing | Graphical user interface |
| JDBC | Database connectivity |
| MySQL | Relational database |
| Maven | Dependency and build management |
| JUnit 5 | Unit testing |
| Git and GitHub | Version control and collaboration |

## 5. Class Diagram

The class diagram illustrates the major classes, their responsibilities, and relationships.

**Diagram:** `docs/class-diagram.png`

![Class Diagram](docs/class-diagram.png)

*Create this diagram using draw.io or the IntelliJ diagram plugin. Update it to match the actual project classes and relationships.*

## 6. ER Diagram

The Entity Relationship diagram illustrates the database tables, primary keys, foreign keys, and relationships.

**Diagram:** `docs/er-diagram.png`

![ER Diagram](docs/er-diagram.png)

*Generate this diagram from the actual MySQL database schema.*

## 7. Setup and Installation

### Prerequisites

- Java JDK 17
- Apache Maven
- MySQL Server
- Git (optional)

### Step 1: Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd appointment-system
```

### Step 2: Create the database

Open MySQL Workbench or the MySQL command-line client.

Execute the SQL scripts in this order:

1. `schema.sql` – creates the database and tables.
2. `sample_data.sql` – inserts sample records.

### Step 3: Configure database credentials

Locate `db.properties` and update the database connection details:

```properties
db.url=YOUR_DATABASE_URL
db.username=YOUR_MYSQL_USERNAME
db.password=YOUR_MYSQL_PASSWORD
```

Use the property names and format expected by the project's `DBConnection` class.

**Important:** Never commit your actual database password or private credentials to GitHub.

### Step 4: Build the project

From the project root directory, run:

```bash
mvn package
```

### Step 5: Run the application

```bash
java -jar target/appointment-system-1.0.jar
```

## 8. Screenshots

Add screenshots demonstrating the major application features.

| Feature | Screenshot |
|---|---|
| Login | `screenshots/login.png` |
| Appointment Booking | `screenshots/booking.png` |
| Concurrency Demo Output | `screenshots/concurrency-demo.png` |
| Reports | `screenshots/reports.png` |
| SDG Impact Dashboard | `screenshots/sdg-panel.png` |

## 9. Java Concepts Used

| Java concept | Application |
|---|---|
| Object-Oriented Programming | Classes, objects, encapsulation, and inheritance where applicable |
| Collections Framework | Managing appointment and scheduling data |
| Exception Handling | Handling invalid input and database errors |
| JDBC | Connecting Java application to MySQL |
| Enums | Appointment statuses and doctor specialties |
| PriorityQueue | Priority-based appointment scheduling |
| Java Time API | Managing appointment dates and times |
| Multithreading | Concurrency demonstration |
| Interfaces | Shared contracts such as report generation |
| SwingWorker | Background execution for dashboard data loading |

## 10. Testing

The project uses JUnit 5 for unit testing.

Testing covers relevant application components, including:

- Authentication and validation.
- Appointment management.
- Scheduling logic.
- Date and time validation.
- Report generation.

Run the test suite using:

```bash
mvn test
```

## 11. Future Scope

Potential enhancements include:

- SMS and email appointment notifications.
- Telemedicine and online consultations.
- Secure online payment integration.
- Dedicated Android and iOS mobile applications.
- Improved appointment reminders and patient communication.
