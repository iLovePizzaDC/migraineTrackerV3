# MigraineTracker-GUI-v4

MigraineTrackerV3 is a [**Spring Boot**](https://spring.io/projects/spring-boot) project, using **MariaDB** as ORM and [**migrainetracker-gui-v3**](https://github.com/iLovePizzaDC/migrainetracker-gui-v4) as storefront.

---

## Prerequisites

- Running MariaDB database with `migrainetracker-dump.sql` (explained below)
- OpenJDK 25.x.x

---

## Environment Variables

Create a `.env` file in the project root

```env
DB_URL=jdbc:mariadb://localhost:3306/migrainetracker
DB_USER=<be-user>
DB_PASSWORD=<be-pw>

GOOGLE_CLIENT_ID=<https://console.cloud.google.com/auth/clients/1007615124667-0tsheebolqutueoas9o5o20t7eh7ip8t.apps.googleusercontent.com>
GOOGLE_CLIENT_SECRET=<https://console.cloud.google.com/auth/clients/1007615124667-0tsheebolqutueoas9o5o20t7eh7ip8t.apps.googleusercontent.com>

GOOGLE_CALENDAR_API_KEY=<https://console.cloud.google.com/apis/api/calendar-json.googleapis.com/credentials>
```

The `.env` file is loaded after you add the file as environment variables to the `Run Configuration` in IntelliJ.

## MariaDB commands

Start the database by running the `mariadb` service

```bash
sudo service mariadb start
```

Stop the database by stopping the `mariadb` service

```bash
sudo service mariadb stop
```

## Set up MariaDB database

After installing MariaDB with

```bash
sudo apt update
sudo apt install mariadb-server mariadb-client
```

check if MariaDB is working.

```bash
sudo service mariadb start
sudo service mariadb status
```

Follow the secure installation

```bash
sudo mariadb-secure-installation
```

and answer with

- Set root password → y
- Unix socket auth → y
- Delete anonymous user → y
- Delete Test-DB → y
- Flush privileges → y

Log into MariaDB,

```bash
sudo mariadb -u root -p
```

create the `migrainetracker` database,

```bash
CREATE DATABASE DB_NAME;
```

and import the dump from the projects root via

```bash
sudo mariadb -u root -p migrainetracker < migrainetracker-dump.sql
```

Now create the user for backend access

````bash
CREATE USER 'tracker'@'localhost' IDENTIFIED BY 'changeme';
GRANT ALL PRIVILEGES ON migrainetracker.* TO 'tracker'@'localhost';
FLUSH PRIVILEGES;
````