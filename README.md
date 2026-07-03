# MigraineTrackerV3

MigraineTrackerV3 is a [**Spring Boot**](https://spring.io/projects/spring-boot) backend for tracking and analyzing migraine episodes, using **MariaDB** as database and [**MigraineTracker-GUI**](https://github.com/iLovePizzaDC/migrainetracker-gui-v4) as frontend.

---

## Prerequisites

- Running MariaDB database with `migrainetracker-dump.sql` (explained below)
- OpenJDK 21+

---

## Environment Variables

Create a `.env` file in the project root:

```properties
SPRING_PROFILES_ACTIVE=dev

DB_URL=jdbc:mariadb://localhost:3306/migrainetracker
DB_USER=<be-user>
DB_PASSWORD=<be-pw>

GOOGLE_CLIENT_ID=<your-google-client-id>
GOOGLE_CLIENT_SECRET=<your-google-client-secret>

GOOGLE_CALENDAR_API_KEY=<your-google-calendar-api-key>
```

The `.env` file is loaded after you add it as environment variables to the `Run Configuration` in IntelliJ.

---

## Architecture

The backend follows a classic **MVC layered architecture**:

- **Controller** – handles incoming HTTP requests and maps them to services
- **Service** – contains business logic, split by domain (e.g. auth, events, medicines)
- **DAO** – data access layer for MariaDB
- **Model** – entity classes representing database tables
- **DTO** – data transfer objects for API request/response mapping

Authentication is handled via **Google OAuth**. After login, the refresh token is stored in the database to maintain the user session without re-authentication.

The application is packaged as a **WAR** file and deployed to an external **Tomcat** server running on a Raspberry Pi (Luna).

---

## CI/CD

This project uses GitHub Actions with a self-hosted runner on a Raspberry Pi (Luna).

**On every push and pull request to master/develop:**
- Runs the full test suite (Java 21, Maven)

**On release tag (`v*`):**
- Builds the WAR file
- Deploys to Tomcat on Luna
- Runs a health check against the `/actuator/health` endpoint
- Automatically rolls back on failure

Releases are managed via [release-please](https://github.com/googleapis/release-please-action), Dependabot keeps Maven dependencies up to date, and master is automatically synced to develop after every merge.

---

## Manually deploy new version

Change the environment in `application.properties` to prod:

```properties
spring.profiles.active=prod
```

Run the **clean** then **package** Maven job, rename the generated WAR to `ROOT.war` and move it to Luna at `/home/nicob`, then run:

```bash
sudo systemctl stop tomcat
sudo rm /opt/tomcat/webapps/ROOT.war
sudo rm -rf /opt/tomcat/webapps/ROOT
sudo mv /home/nicob/ROOT.war /opt/tomcat/webapps/
sudo chown github-runner:github-runner /opt/tomcat/webapps/ROOT.war
sudo chmod 640 /opt/tomcat/webapps/ROOT.war
sudo systemctl start tomcat
```

---

## Set up MariaDB database

```bash
sudo apt update
sudo apt install mariadb-server mariadb-client
sudo service mariadb start
sudo mariadb-secure-installation
```

```bash
sudo mariadb -u root -p
CREATE DATABASE migrainetracker;
```

```bash
sudo mariadb -u root -p migrainetracker < migrainetracker-dump.sql
```

```bash
CREATE USER 'tracker'@'localhost' IDENTIFIED BY 'changeme';
GRANT ALL PRIVILEGES ON migrainetracker.* TO 'tracker'@'localhost';
FLUSH PRIVILEGES;
```

---

## Commit message convention

- `feat: xxx` → Minor version (1.0.0 → 1.1.0)
- `fix: xxx` → Patch version (1.0.0 → 1.0.1)
- `feat!: xxx` → Major version (1.0.0 → 2.0.0)
- `chore: xxx` → no release