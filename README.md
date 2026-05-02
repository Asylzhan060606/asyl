# Labka Microservice

Spring Boot REST microservice with JSON API, Postman collection, and Docker/VPS deploy flow.

## Lab 11 (Business Logic + MVP)
Report: `docs/Lab11_BusinessLogic_MVP.md`

## Lab 10 (Email Notifications)
Report: `docs/Lab10_Email_Notifications.md`

### Email setup

Email is optional by default. If SMTP is not configured, registration still works and the account is auto-activated.

To enable real email sending in PowerShell:

```powershell
$env:APP_MAIL_ENABLED="true"
$env:MAIL_USERNAME="your_email@gmail.com"
$env:MAIL_PASSWORD="your_gmail_app_password"
$env:MAIL_FROM="your_email@gmail.com"
```

Or copy `.env.labka.ps1.example` to `.env.labka.ps1`, fill in your values, and start with:

```powershell
.\run-labka.ps1
```

Optional strict mode:

```powershell
$env:APP_MAIL_FAIL_FAST="true"
```

Check current mail status:

```text
GET /email/status
```

Expected status when everything is ready:
- `mailEnabled=true`
- `deliveryStatus=ready`
- `usernameConfigured=true`
- `passwordConfigured=true`
- `fromConfigured=true`

## Added Integration: `controller` + `dto` (without breaking existing structure)

New packages:
- `com.example.labka.controller`
- `com.example.labka.dto`

Added files:
- `src/main/java/com/example/labka/controller/MainController.java`
- `src/main/java/com/example/labka/dto/StudentDto.java`

### MainController endpoints
- `GET /api/main` -> `Hello World`
- `GET /api/main/specific` -> `StudentDto` as JSON
- `POST /api/main/special?name=...` -> request param example
- `GET /api/main/specific/manual` -> manual JSON serialization with `ObjectMapper`

### DTO with Lombok
`StudentDto` uses:
- `@Data`
- `@Builder`
- `@NoArgsConstructor`
- `@AllArgsConstructor`

## 1. Maven Build

```bash
./mvnw -DskipTests clean package
```

Windows:

```powershell
.\mvnw.cmd -DskipTests clean package
```

Output artifact: `target/labka-1.0.0.jar`

## 2. Run Spring Boot REST API

```bash
java -jar target/labka-1.0.0.jar
```

Base URL: `http://localhost:8080`

Health: `GET /actuator/health`

## 3. JSON Serialization

Spring Boot uses Jackson automatically.

Manual serialization example also added in `MainController`:
- endpoint: `GET /api/main/specific/manual`
- code uses `objectMapper.writeValueAsString(student)`

Main endpoints:
- `GET/POST/PUT/DELETE /api/rooms`
- `GET/POST/PUT/DELETE /api/guests`
- `GET/POST/PUT/DELETE /api/bookings`

Booking payload uses automatic date calculation by payment:
- `paidAmount / room.pricePerDay = numberOfDays`
- `checkOut = checkIn + numberOfDays`

Example:
- Standard = `15000`
- `paidAmount = 30000`
- `checkIn = 2026-02-14`
- automatic `checkOut = 2026-02-16`

## 4. Postman Testing

Import collection:
- `postman/labka.postman_collection.json`

Collection includes:
- health check
- main hello world
- main specific student
- main specific manual json
- main special with request param
- create room
- create guest
- create booking with auto checkOut
- list bookings

Quick manual tests:
1. `GET http://localhost:8080/api/main`
2. `GET http://localhost:8080/api/main/specific`
3. `POST http://localhost:8080/api/main/special?name=Asyl`
4. `GET http://localhost:8080/api/main/specific/manual`

## 5. Docker Deploy

Build image:

```bash
docker build -t labka:1.0.0 .
```

Run container:

```bash
docker run -d --name labka -p 8080:8080 labka:1.0.0
```

Or compose:

```bash
docker compose up -d --build
```

## 6. VPS Deploy (Docker)

On VPS:

```bash
git clone <your-repo-url>
cd labka
docker compose up -d --build
```

Open firewall for 8080 or put Nginx reverse proxy in front.

Quick check:

```bash
curl http://<vps-ip>:8080/actuator/health
```

## Dependencies (pom.xml)

Core dependencies used:
- `org.springframework.boot:spring-boot-starter-web`
- `org.springframework.boot:spring-boot-starter-actuator`
- `org.springframework.boot:spring-boot-starter-validation`
- `org.projectlombok:lombok`

## PostgreSQL configuration

Current config:

```properties
spring.application.name=labka
server.port=8080
management.endpoints.web.exposure.include=health,info
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/labka}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:labka}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:labka123}
spring.datasource.driver-class-name=org.postgresql.Driver
```

## Run with PostgreSQL (Docker)

```bash
docker compose up -d --build
```

This starts:
- `labka-postgres` on `localhost:5432`
- `labka-service` on `localhost:8080`
