# MigraineTrackerV3

Spring Boot API for [MigraineTracker](https://github.com/iLovePizzaDC/migrainetracker-gui-v4). MariaDB stores the data.

## Prerequisites

- OpenJDK 21
- A MariaDB database named `migrainetracker`

# Start MariaDB
Windows:
```cmd
Get-Service MariaDB
Start-Service MariaDB
Stop-Service MariaDB
```
Mac:
```zsh
brew services info mariadb
brew services run mariadb
brew services stop mariadb
```

## Environment variables

Create a `.env` file in the project root and load it from the IntelliJ run configuration. `.env` is gitignored.

```properties
SPRING_PROFILES_ACTIVE=dev

DB_URL=jdbc:mariadb://localhost:3306/migrainetracker
DB_USER=<db-user>
DB_PASSWORD=<db-password>

GOOGLE_CLIENT_ID=<google-oauth-client-id>
GOOGLE_CLIENT_SECRET=<google-oauth-client-secret>

GOOGLE_CALENDAR_API_KEY=<google-calendar-api-key>
```

Create the OAuth client and the Calendar API key in the [Google Cloud console](https://console.cloud.google.com/).

## Tests

```bash
./mvnw test
```

## Commit message convention

- `feat: xxx` → Minor version (1.0.0 → 1.1.0)
- `fix: xxx` → Patch version (1.0.0 → 1.0.1)
- `feat!: xxx` → Major version (1.0.0 → 2.0.0)
- `chore: xxx` → no release
