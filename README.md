# Meridian
Make Time. Move Forward.

Meridian is a time management and goal setting tool built with Java Servlets, JSP and MySQL. Users set personal goals, log the time they spend on them and watch their progress. Admins configure goal types, manage user accounts and monitor how the tool is used.

## Features

**Admin**
- Configure goal types and tracking metrics (hours, sessions, percent)
- Manage user accounts: add, activate, deactivate and delete
- Usage overview with statistics and graphs

**User**
- Register, log in and log out
- Set personal goals with a target and a deadline
- Track time with a focus timer or manual entries, with overlap checking
- Progress dashboard with completion status, day streak and weekly hours chart
- Goals are marked completed automatically and marked overdue by a background thread
- **Deadline risk forecast:** each goal compares your pace over the last 7 days with the pace it still needs, predicts the finish date and shows On track, At risk or Behind before the deadline is missed
- **Best focus hours:** Meridian studies when your logged time happens and tells you the two-hour window of the day in which you focus best

## Technologies
- Java 17
- Servlets, JSP, JSTL
- MySQL 8 with JDBC
- Apache Tomcat 10.1
- Maven, JUnit 5
- Chart.js, BCrypt

## Project structure
```
sql/schema.sql                      database schema
src/main/java/com/meridian/
    model/                          User, Admin, RegularUser, Goal, TimeEntry, GoalType,
                                    PaceForecast, FocusInsight
    dao/                            JDBC data access classes
    service/                        validation and business logic
    servlet/                        request handling
    filter/                         authentication and role filter
    listener/, task/                startup setup and deadline checker thread
    exception/, util/               custom exceptions and helpers
src/main/webapp/                    JSP views, CSS and images
src/test/java/com/meridian/         unit tests
docs/                               design diagrams and screenshots
```

## Requirements
| Software | Version |
|----------|---------|
| JDK | 17 or newer |
| Apache Maven | 3.8 or newer |
| MySQL Server | 8.0 |
| Apache Tomcat | 10.1 (Jakarta Servlet 6.0) |

Maven downloads the other libraries (MySQL Connector/J, JSTL, jBCrypt, JUnit) automatically. Chart.js is loaded from a CDN by the JSP pages.

## Setup and run

**1. Get the code**
```bash
git clone https://github.com/Ashiishanand/meridian.git
cd meridian
```

**2. Create the database**

Start MySQL, then run the schema script. It creates the `meridian` database, all tables and a few default goal types.
```bash
mysql -u root -p < sql/schema.sql
```

**3. Set the database password**

`src/main/resources/db.properties` holds the connection settings. The password is read from the `MERIDIAN_PASSWORD` environment variable so it is never committed. Change `db.url` or `db.user` there if your MySQL setup is different.
```bash
# Windows (PowerShell)
$env:MERIDIAN_PASSWORD="your_mysql_password"

# Linux / macOS
export MERIDIAN_PASSWORD=your_mysql_password
```
Set the variable in the same environment that starts Tomcat (for example in `bin/setenv.bat` or `bin/setenv.sh`, or in your IDE's Tomcat run configuration).

**4. Build and test**
```bash
mvn clean package
```
This compiles the code, runs the unit tests and creates `target/meridian.war`.

**5. Deploy to Tomcat**

Copy `target/meridian.war` into Tomcat's `webapps` folder and start Tomcat (`bin/startup.bat` on Windows, `bin/startup.sh` on Linux / macOS). You can also run it from Eclipse or IntelliJ with a Tomcat 10.1 server configuration.

**6. Open the app**

Go to http://localhost:8080/meridian/ and log in with the admin account below, or register a new user. The default admin account is created automatically the first time the app starts.

## Running the tests
```bash
mvn test
```
The JUnit 5 tests in `src/test/java` cover the models, services and utility classes (input validation, password hashing, goal progress, time entry rules, the deadline risk forecast and best focus hours). They do not need a database.

## Login
| Role | Email | Password |
|------|-------|----------|
| Admin | admin@meridian.com | Admin@123 |
| User | Register from the login page | |

## Screenshots

| | |
|---|---|
| ![Login](docs/screenshots/login.png) | ![Register](docs/screenshots/register.png) |

**Admin**

![Usage overview](docs/screenshots/admin-usage.png)
![Goal parameters](docs/screenshots/admin-goal-types.png)
![User accounts](docs/screenshots/admin-users.png)

**User**

![Progress](docs/screenshots/user-progress.png)
![Goals](docs/screenshots/user-goals.png)
![Time logs](docs/screenshots/time-logs.png)
![Overlap error](docs/screenshots/overlap-error.png)

The architecture, use case and database diagrams are in [docs/DESIGN.md](docs/DESIGN.md).

## Team
| Name | Admission No. | Role |
|------|---------------|------|
| Ashish Anand | 25SCSE1011359 | Team Leader |
| Divyanshu Raj | 25SCSE1011398 | Member |
| Raj Kumar | 25SCSE1011351 | Member |
| Aman Raz | 25SCSE1011372 | Member |
