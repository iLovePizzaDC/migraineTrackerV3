# MigraineTracker-GUI-v4

MigraineTrackerV3 is a [**Spring Boot**](https://spring.io/projects/spring-boot) project, using **MariaDB** as database and [**migrainetracker-gui-v3**](https://github.com/iLovePizzaDC/migrainetracker-gui-v4) as storefront.

---

## Prerequisites

- Running MariaDB database with `migrainetracker-dump.sql` (explained below)
- OpenJDK 25.x.x

---

## Environment Variables

Create a `.env` file in the project root

```properties
SPRING_PROFILES_ACTIVE=dev

DB_URL=jdbc:mariadb://localhost:3306/migrainetracker
DB_USER=<be-user>
DB_PASSWORD=<be-pw>

GOOGLE_CLIENT_ID=<https://console.cloud.google.com/auth/clients/1007615124667-0tsheebolqutueoas9o5o20t7eh7ip8t.apps.googleusercontent.com>
GOOGLE_CLIENT_SECRET=<https://console.cloud.google.com/auth/clients/1007615124667-0tsheebolqutueoas9o5o20t7eh7ip8t.apps.googleusercontent.com>

GOOGLE_CALENDAR_API_KEY=<https://console.cloud.google.com/apis/api/calendar-json.googleapis.com/credentials>
```

The `.env` file is loaded after you add the file as environment variables to the `Run Configuration` in IntelliJ.

## Deploy new version

**Change the environment manually in `application.properties` to prod**

```properties
spring.profiles.active=prod
```

First run the **clean** maven job. After this run the **package** maven job.

Rename the generated `migraineTrackerV3-x.x.x.war` file in the `target` folder into `ROOT.war`.

Move the **WAR**-File to Luna at `/home/nicob`.

After this run the following commands

```bash
sudo systemctl stop tomcat
```

```bash
sudo rm /opt/tomcat/webapps/ROOT.war
sudo rm -rf /opt/tomcat/webapps/ROOT
```

```bash
sudo mv /home/nicob/ROOT.war /opt/tomcat/webapps/
sudo chown github-runner:github-runner /opt/tomcat/webapps/ROOT.war
sudo chmod 640 /opt/tomcat/webapps/ROOT.war
```

```bash
sudo systemctl start tomcat
```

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
CREATE DATABASE migrainetracker;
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

## Commit message convention

- `feat: xxx`  → Minor version  (1.0.0 → 1.1.0)
- `fix: xxx`   → Patch version  (1.0.0 → 1.0.1)
- `feat!: xxx` → Major version  (1.0.0 → 2.0.0)
- `chore: xxx` → no release
