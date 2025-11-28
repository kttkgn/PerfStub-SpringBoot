# Tested Project Documentation

## Project Overview
Tested is a microservice project based on Spring Boot, providing functionalities such as user management, Redis cache operations, and RocketMQ message queue handling. This project is primarily designed for performance testing, including database read/write performance, cache performance, and message queue processing capability tests.

## Core Features
- **User Service**: Provides CRUD operations for users with support for pagination.
- **Redis Cache**: Integrates Redis for cache management to enhance query performance.
- **RocketMQ Message Queue**: Supports asynchronous processing of user events, with features for delayed and ordered messages.
- **Global Exception Handling**: Uniformly handles system exceptions and returns standardized error responses.

## Technology Stack
- Spring Boot
- MyBatis Plus
- Redis
- RocketMQ
- Swagger2
- Maven

## Installation and Configuration
1. **Dependencies**
   - JDK 1.8+
   - Maven 3.5+
   - Redis 3.0+
   - RocketMQ 4.0+

2. **Project Configuration**
   - Update `application.yml` to configure connection details for Redis and RocketMQ.
   - Configure database connection information (e.g., MySQL).

3. **Build the Project**
   ```bash
   mvn clean package
   ```

4. **Run the Project**
   ```bash
   java -jar tested.jar
   ```

## API Documentation
The project integrates Swagger2. Access the following URL to view the API documentation:
```
http://localhost:8080/swagger-ui.html
```

## Usage Examples
### User Operations
- **Create User**
  ```http
  POST /user/add
  Content-Type: application/json

  {
    "username": "testuser",
    "password": "123456",
    "age": 25
  }
  ```

- **Query User by ID**
  ```http
  GET /user/1001
  ```

- **Paginated User Query**
  ```http
  POST /user/page
  Content-Type: application/json

  {
    "pageNum": 1,
    "pageSize": 10
  }
  ```

- **Delete User**
  ```http
  DELETE /user/1001
  ```

### Redis Operations
- **Set Cache**
  ```http
  GET /redis/set?key=mykey&value=myvalue
  ```

- **Get Cache**
  ```http
  GET /redis/get?key=mykey
  ```

- **Delete Cache**
  ```http
  GET /redis/delete?key=mykey
  ```

## Exception Handling
The project employs a unified exception handling mechanism. All exceptions return a standardized JSON format:
```json
{
  "code": 500,
  "msg": "System exception",
  "data": null
}
```

## Message Queue
- **User Event Listener**: `UserEventConsumer` listens for user events and processes them asynchronously.
- **Message Sending**: `RocketMqProducer` supports multiple message sending methods, including ordinary, delayed, and ordered messages.

## Database Design
ORM mapping is handled via MyBatis Plus. The structure of the user table `sys_user` is as follows:
- `id`: User ID
- `username`: Username
- `password`: Password
- `age`: Age
- `deleted`: Logical delete flag
- `version`: Version number (used for optimistic locking)

## Extensions and Contributions
Contributions are welcome! Please submit a PR to the Gitee repository:
[https://gitee.com/lyggo/tested](https://gitee.com/lyggo/tested)

## License
This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.