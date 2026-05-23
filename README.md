# Gami-1 - Daily Checkin Service

Daily check-in system to receive Lotus+ rewards

## Tech Stack

**Backend**: Java 17, Spring Boot

**Database**: MySQL 8.0

**Cache/Lock**: Redis

**Migration**: Liquibase

**API Docs**: SpringDoc OpenAPI (Swagger UI)

**Build tool**: Maven

## Business Rules

- **Check-in hours:** 9:00 AM–11:00 AM and 7:00 PM–9:00 PM (Vietnam time, UTC+7)

- **Maximum 1 time/day**, maximum **7 times/month**
- **No need for consecutive check-ins** – calculated based on the number of accumulated checks in the month
- Start of new month → reset cycle from the beginning
- Reward points in sequence: **+1, +2, +3, +5, +8, +13, +21** (Fibonacci)

## Installation Requirements

- Java 17+

- Maven 3.6+

- Docker & Docker Compose (run MySQL and Redis)

## Project Structure

```
Wiinvent-Test-NguyenTrungNghia/
├── src/main/java/com/neekon/dailycheckin/
│   ├── common/             ← Common setting for project
│   │   ├── config/         ← Redis, Redisson, Swagger config
│   │   ├── constant/       ← Common Constants, CheckinConstants
│   │   ├── exception/      ← Business Exception, GlobalExceptionHandler
│   │   ├── model/          ← CommonResponse, PaginationReponse, PaginationRequest
│   │   ├── util/           ← TimeUtil (Vietnamese time, check-in time slot)
│   ├── controller/         ← UserController, CheckinController
│   ├── dto/
│   │   ├── request/        ← CreateUserRequest
│   │   └── response/       ← ApiResponse, UserProfileResponse, CheckinStatusResponse...
│   ├── entity/             ← User, CheckinHistory
│   ├── processor/          ← CheckinProcessor (@Transactional, called by CheckinServiceImpl)
│   ├── repository/         ← UserRepository, CheckinHistoryRepository
│   ├── service/
│   │   ├── UserService.java
│   │   ├── CheckinService.java
│   │   └── impl/
│   │       ├── UserServiceImpl.java
│   │       └── CheckinServiceImpl.java  ← Distributed lock logic
├── src/main/resources/
│    ├── application.yml
│    ├── config              ← Profiles
│    ├── sqlMapper           ← MyBatis mapper files
│    └── db/changelog/       ← Liquibase migration files
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── postman_collection.json  ← Postman collection file
├── README.md
```

## Project Run Instructions

### Step 1: Start MySQL and Redis using Docker

```bash
cd Wiinvent-Test-NguyenTrungNghia
docker-compose up -d
```

Check if the container is running:

```bash
docker-compose ps
```

### Step 2: Build the project

```bash
mvn clean package -DskipTests
```

### Step 3: Run project

```bash
mvn spring-boot:run
```

or run by JAR

```bash
java -jar target\daily_checkin-0.0.1-SNAPSHOT.jar
```

Application start at: **http://localhost:8080**

## API Documentation

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

## List of APIs

| #   | Method | Endpoint                                 | Description                     |
| --- | ------ | ---------------------------------------- | ------------------------------- |
| 1   | POST   | `/api/v1/users`                          | Create user                     |
| 2   | GET    | `/api/v1/users/{userId}`                 | Get user profile                |
| 3   | GET    | `/api/v1/users/{userId}/checkin/status`  | Get monthly attendance status   |
| 4   | POST   | `/api/v1/users/{userId}/checkin`         | Do attendance check             |
| 5   | GET    | `/api/v1/users/{userId}/checkin/history` | Attendance history (pagination) |
| 6   | POST   | `/api/v1/users/{userId}/points/deduct`   | Deduct Lotus+ points            |

## Postman - Request Endpoint

### 1. Create user

```
POST http://localhost:8080/api/v1/users
Content-Type: application/json

{
  "username": "john_doe",
  "displayName": "John Doe",
  "avatarUrl": "https://example.com/avatar.jpg"
}
```

### 2. Get user profile

```
GET http://localhost:8080/api/v1/users/1
```

### 3. Get monthly attendance status

```
GET http://localhost:8080/api/v1/users/1/checkin/status
```

### 4. Do attendance check

```
POST http://localhost:8080/api/v1/users/1/checkin
```

### 5. Attendance history (pagination)

```
GET http://localhost:8080/api/v1/users/1/checkin/history?start=0&pageSize=10
```

### 6. Deduct Lotus+ points

```
POST http://localhost:8080/api/v1/users/1/points/deduct
Content-Type: application/json

{
  "points": 5,
  "reason": "Đổi quà trong game"
}
```

## Verify Requirements

| Request                      | Check                                                              |
| ---------------------------- | ------------------------------------------------------------------ |
| Time slots 9am-11am, 7pm-9pm | Calling API 4 outside these hours → receive error                  |
| Once/day                     | Calling API 4 a second time on the same day → receive error        |
| 7 times/month                | Calling API 4 a eighth time in the same month → receive error      |
| Correct point allocation     | Check `pointsEarned` in API 4 response                             |
| Distributed lock             | Calling multiple requests simultaneously → only 1 request succeeds |
| Pagination history           | API 5 with `?start=0&pageSize=5`                                   |
| Point deduction              | API 6 with points greater than total points → error                |
