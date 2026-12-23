# College Attendance Management Website

A lightweight Java 17 Maven web application built for a four-person DevOps
classroom demonstration covering Maven, Docker, SonarQube, and Jenkins.

The app uses the JDK's embedded HTTP server and an in-memory store, so it runs
with no external database. Restarting it restores six seeded sample students,
including examples below the 75% attendance threshold.

## Features

- Responsive attendance dashboard
- Add a student
- Mark a student Present or Absent
- Live attendance percentage after every update
- Warning badge for students below 75%
- JSON REST API and health endpoint
- JUnit 5 tests with JaCoCo coverage
- Multi-stage Docker image
- SonarQube configuration
- Declarative Jenkins pipeline

## Architecture

```text
Browser (static/index.html)
        |
        v
AttendanceController  -- JSON REST API + dashboard
        |
        v
AttendanceService     -- in-memory CRUD and low-attendance flagging
        |
        v
Student               -- attendance counts and percentage calculation
```

## Four team roles

| Member | Responsibility | Main files |
| --- | --- | --- |
| Member 1 | Maven Java web application and tests | `pom.xml`, `src/main/**`, `src/test/**` |
| Member 2 | Docker containerization | `Dockerfile`, `.dockerignore` |
| Member 3 | SonarQube code quality | `sonar-project.properties`, `docker-compose.yml` |
| Member 4 | Jenkins CI/CD and documentation | `Jenkinsfile`, `README.md` |

## Run locally with Maven

Requirements: JDK 17 and Maven 3.9+.

```bash
mvn test
mvn clean verify
java -jar target/college-attendance-management-1.0.0.jar
```

Then open <http://localhost:8080>.

Use another port if needed:

```bash
PORT=8082 java -jar target/college-attendance-management-1.0.0.jar
# or
java -jar target/college-attendance-management-1.0.0.jar 8082
```

JaCoCo's HTML and XML reports are generated during `mvn verify` under
`target/site/jacoco/`.

## Run with Docker

```bash
docker build -t college-attendance-management .
docker run --rm -p 8080:8080 college-attendance-management
```

Then open <http://localhost:8080>.

## Run the full demo stack

Docker Compose can start the app, SonarQube, and Jenkins together:

```bash
docker compose up --build
```

- Attendance app: <http://localhost:8080>
- SonarQube: <http://localhost:9000>
- Jenkins: <http://localhost:8081>

On Linux, SonarQube's embedded Elasticsearch may require:

```bash
sudo sysctl -w vm.max_map_count=262144
```

Stop the stack with:

```bash
docker compose down
```

Add `-v` only if you intentionally want to delete the SonarQube and Jenkins
demo data volumes.

## API endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/` | Attendance dashboard |
| `GET` | `/api/health` | Health check |
| `GET` | `/api/students` | List all students |
| `GET` | `/api/students/low-attendance` | List students below 75% |
| `POST` | `/api/students` | Add a student |
| `POST` | `/api/students/{id}/present` | Mark a student present |
| `POST` | `/api/students/{id}/absent` | Mark a student absent |

Example:

```bash
curl http://localhost:8080/api/students

curl -X POST http://localhost:8080/api/students \
  -H 'Content-Type: application/json' \
  -d '{"name":"Demo Student","department":"Computer Science","totalClasses":0,"classesAttended":0}'

curl -X POST http://localhost:8080/api/students/1/present
```

## SonarQube

First generate the JaCoCo report:

```bash
mvn clean verify
```

Then run analysis against your SonarQube server. Keep the token in your shell
environment or Jenkins credentials, never in this repository:

```bash
mvn org.sonarsource.scanner.maven:sonar-maven-plugin:4.0.0.4121:sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token="$SONAR_TOKEN"
```

## Jenkins

The `Jenkinsfile` runs:

1. Checkout
2. Build & Test (`mvn -B clean verify`, JUnit results, JaCoCo artifacts)
3. SonarQube Analysis
4. Docker Build

Before running it, configure in Jenkins:

- A JDK named `JDK 17`
- A Maven installation named `Maven 3.9`
- A SonarQube server named `SonarQube`, with its token stored as a Jenkins
  credential
- Docker access for the Jenkins agent that runs the Docker Build stage

## Project structure

```text
.
├── pom.xml
├── Dockerfile
├── Jenkinsfile
├── docker-compose.yml
├── sonar-project.properties
└── src
    ├── main
    │   ├── java/com/devops/attendance
    │   │   ├── AttendanceApplication.java
    │   │   ├── controller/AttendanceController.java
    │   │   ├── model/Student.java
    │   │   └── service/AttendanceService.java
    │   └── resources/static/index.html
    └── test/java/com/devops/attendance/AttendanceServiceTest.java
```
