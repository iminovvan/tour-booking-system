<<<<<<< HEAD
# Tour Booking System

A server-rendered web application for discovering, managing, and booking tours. Built as a Java capstone project with Spring MVC, JDBC, PostgreSQL, Thymeleaf, and Spring Security.

The application supports three roles: travellers browse and book tours, managers publish tours and process reservations, and administrators moderate tours and manage user access.

## Features by role

| Role | Features |
| --- | --- |
| Visitor | Browse the paginated tour catalogue, register, and sign in |
| `USER` | View tour details, create bookings for approved upcoming tours, and cancel own pending bookings |
| `MANAGER` | Create tours, view own tours, view bookings for own tours, and confirm pending bookings |
| `ADMIN` | Review all tours, approve or reject pending tours, and block or unblock users |

The application also provides English and Russian interface translations, Flyway database migrations, and start-date and seat-availability validation.

## Technology stack

| Area | Technology |
| --- | --- |
| Language | Java 17 |
| Web framework | Spring Framework 6 / Spring MVC |
| Security | Spring Security 6 |
| View layer | Thymeleaf, Bootstrap |
| Persistence | JDBC with PostgreSQL |
| Database migrations | Flyway |
| Build tool | Maven |
| Deployment | Apache Tomcat 10+ (`WAR`) |
| Testing | JUnit 5, Mockito, JaCoCo |

## Architecture

The project follows a layered MVC and DAO design:

```text
Browser
  -> Spring Security
  -> Spring MVC controllers
  -> Service layer (business rules and validation)
  -> DAO layer (JDBC)
  -> PostgreSQL
```

- **Controllers** handle HTTP requests, validation errors, and view selection.
- **Services** enforce business rules and status transitions.
- **DAOs** isolate JDBC queries behind persistence interfaces.
- **Thymeleaf** renders templates from `src/main/webapp/WEB-INF/views`.
- **Flyway** applies versioned SQL migrations from `src/main/resources/db/migration`.

## Prerequisites

- JDK 17
- Maven 3.9+
- PostgreSQL 14+ (or a compatible version)
- Apache Tomcat 10+

## Run locally

### 1. Create the database

```sql
CREATE DATABASE tour_booking_system;
```

### 2. Configure the database connection

Edit [`src/main/resources/application.properties`](src/main/resources/application.properties):

```properties
db.url=jdbc:postgresql://localhost:5432/tour_booking_system
db.username=your_postgres_user
db.password=your_postgres_password
db.pool.size=5
```

The Flyway Maven plugin has separate connection settings in [`pom.xml`](pom.xml). Update them too if your PostgreSQL username differs from the configured local value.

### 3. Apply database migrations

```bash
mvn flyway:migrate
```

### 4. Deploy and run the application

```bash
./redeploy.sh
```

The script:

- builds `target/tour-booking-system.war` without running tests;
- removes previous `tour-booking-system` and `tour-booking-system-1.0-SNAPSHOT` deployments;
- copies the new WAR to Tomcat's `webapps/` directory;
- restarts Tomcat.

`redeploy.sh` is configured for Homebrew Tomcat 11 at `/opt/homebrew/Cellar/tomcat/11.0.22/libexec`. If Tomcat is installed elsewhere, update `CATALINA_HOME` at the top of the script before running it.

After Tomcat starts, open:

```text
http://localhost:8080/tour-booking-system/
```

### Stop the application

```bash
/opt/homebrew/Cellar/tomcat/11.0.22/libexec/bin/catalina.sh stop
```

## Project structure

```text
src/
├── main/
│   ├── java/com/nargiza/tourbooking/
│   │   ├── config/        # MVC, security, and application configuration
│   │   ├── controller/    # HTTP endpoints
│   │   ├── dao/           # JDBC contracts and implementations
│   │   ├── db/            # Connection factory and connection pool
│   │   ├── dto/           # Form and request data-transfer objects
│   │   ├── model/         # Domain models and enums
│   │   ├── security/      # Authentication and password support
│   │   └── service/       # Business logic
│   ├── resources/
│   │   ├── db/migration/  # Flyway SQL migrations
│   │   └── messages*.properties
│   └── webapp/
│       ├── WEB-INF/views/ # Thymeleaf templates
│       └── resources/     # CSS and static assets
└── test/                  # Unit, DAO, and integration tests
```

## Testing

Run the automated test suite and generate the JaCoCo coverage report:

```bash
mvn test
```

The report is generated at:

```text
target/site/jacoco/index.html
```

Database integration tests require PostgreSQL to be running with the configured connection settings.

## Database migrations

Migrations are ordered and tracked by Flyway. Do not edit a migration that has already been applied to a shared database. Add a new migration instead, using this naming pattern:

```text
V<number>__short_description.sql
```

## License

Created for educational purposes.
