# AI Project Tool - Backend

A comprehensive Spring Boot backend for project and task management with OAuth2 authentication, role-based access control, and real-time project tracking.

## 📋 Overview

This backend service provides a complete project management system with support for organizing work through epics, stories, tasks, and sprints. It includes robust authentication, authorization, caching, and rate limiting to ensure secure and performant API operations.

## ✨ Key Features

- **User Authentication & Authorization**
  - JWT-based authentication
  - OAuth2 support (SSO integration)
  - Role-based access control (RBAC)
  - Email verification with tokens

- **Project Management**
  - Projects with epics, stories, and tasks
  - Sprint planning and management
  - Task priority and status tracking
  - Client and geographic data management

- **Performance & Security**
  - Response caching with Spring Cache
  - Rate limiting to prevent abuse
  - Global exception handling
  - Password validation with Passay

- **API Documentation**
  - OpenAPI/Swagger integration
  - Automated API documentation

- **Database**
  - PostgreSQL with Flyway migrations
  - JPA/Hibernate ORM
  - Automatic schema versioning

## 🔧 Tech Stack

- **Java 17**
- **Spring Boot 3.4.4**
- **Spring Security with OAuth2**
- **Spring Data JPA & Hibernate**
- **PostgreSQL**
- **Flyway** (Database migrations)
- **JWT (jjwt)**
- **Maven**
- **Docker** support

## 📋 Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **PostgreSQL 12+**
- **Git**

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd backend
```

### 2. Configure Database

Create a PostgreSQL database:

```sql
CREATE DATABASE ai_project_tool;
CREATE USER app_user WITH PASSWORD 'your_secure_password';
ALTER ROLE app_user SET client_encoding TO 'utf8';
ALTER ROLE app_user SET default_transaction_isolation TO 'read committed';
ALTER ROLE app_user SET timezone TO 'UTC';
GRANT ALL PRIVILEGES ON DATABASE ai_project_tool TO app_user;
```

### 3. Update Configuration

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/ai_project_tool
spring.datasource.username=app_user
spring.datasource.password=your_secure_password

# JWT Configuration
app.jwtSecret=your_jwt_secret_key_here
app.jwtExpirationInMs=86400000

# OAuth2 Configuration (if using)
spring.security.oauth2.client.registration.google.client-id=your_google_client_id
spring.security.oauth2.client.registration.google.client-secret=your_google_client_secret
```

### 4. Build the Project

```bash
./mvnw clean install
```

On Windows:
```cmd
mvnw.cmd clean install
```

### 5. Run the Application

```bash
./mvnw spring-boot:run
```

On Windows:
```cmd
mvnw.cmd spring-boot:run
```

The application will start on `http://localhost:8080`

## 📚 Project Structure

```
src/
├── main/
│   ├── java/com/example/backend/
│   │   ├── BackendApplication.java          # Main Spring Boot application
│   │   ├── config/                           # Configuration classes
│   │   │   ├── CacheConfig.java
│   │   │   ├── DatabaseInitializer.java
│   │   │   ├── OpenApiConfig.java
│   │   │   ├── RateLimitConfig.java
│   │   │   └── setPermissionEvaluator.java
│   │   ├── controller/                       # REST API endpoints
│   │   │   ├── AuthController.java
│   │   │   ├── ProjectController.java
│   │   │   ├── SprintController.java
│   │   │   ├── StoryController.java
│   │   │   ├── TaskController.java
│   │   │   └── ...
│   │   ├── dto/                              # Data Transfer Objects
│   │   │   ├── request/
│   │   │   └── response/
│   │   ├── exception/                        # Custom exceptions & handlers
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   └── ...
│   │   ├── model/                            # JPA entities
│   │   │   ├── User.java
│   │   │   ├── Project.java
│   │   │   ├── Sprint.java
│   │   │   ├── Task.java
│   │   │   └── ...
│   │   ├── repository/                       # JPA repositories
│   │   ├── security/                         # Security configurations
│   │   ├── service/                          # Business logic
│   │   ├── util/                             # Utility classes
│   │   └── validation/                       # Custom validators
│   └── resources/
│       ├── application.properties            # Application configuration
│       └── db/migration/                     # Flyway migrations
└── test/                                      # Test classes
```

## 🔐 Authentication

### JWT Authentication

1. **Login**: Send credentials to `/auth/login` endpoint
2. **Receive**: JWT token in response
3. **Use**: Include token in `Authorization: Bearer <token>` header for subsequent requests

### OAuth2 Authentication

Configure OAuth2 providers (Google, GitHub, etc.) in `application.properties` for SSO support.

## 📖 API Documentation

Once the application is running, access the API documentation at:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

## 🗄️ Database Migrations

Flyway automatically handles database schema migrations. Migration files are located in:
```
src/main/resources/db/migration/
```

Naming convention: `V{number}__{description}.sql`

Example:
```
V1__Initial_schema.sql
V2__Add_user_table.sql
```

## 🔒 Security Features

- **Password Validation**: Strong password requirements enforced via Passay
- **Rate Limiting**: Configurable rate limits to prevent abuse
- **CSRF Protection**: Spring Security CSRF tokens
- **CORS**: Configured for frontend integration
- **Permission Evaluation**: Custom permission evaluator for fine-grained access control

## ⚙️ Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Server
server.port=8080

# Database
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# Cache
spring.cache.type=simple

# JWT
app.jwtSecret=your_secret_key
app.jwtExpirationInMs=86400000

# Mail
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
```

## 🧪 Testing

Run tests with:

```bash
./mvnw test
```

## 🐳 Docker

Build and run with Docker:

```bash
docker build -t ai-project-tool-backend .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/ai_project_tool \
  -e SPRING_DATASOURCE_USERNAME=app_user \
  -e SPRING_DATASOURCE_PASSWORD=your_password \
  ai-project-tool-backend
```

## 🔄 API Endpoints

### Authentication
- `POST /api/auth/signup` - Register new user
- `POST /api/auth/login` - Login and get JWT token
- `POST /api/auth/verify-email` - Verify email with token

### Projects
- `GET /api/projects` - List all projects
- `POST /api/projects` - Create new project
- `GET /api/projects/{id}` - Get project details
- `PUT /api/projects/{id}` - Update project
- `DELETE /api/projects/{id}` - Delete project

### Tasks
- `GET /api/tasks` - List all tasks
- `POST /api/tasks` - Create new task
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task

### Sprints
- `GET /api/sprints` - List all sprints
- `POST /api/sprints` - Create new sprint
- `PUT /api/sprints/{id}` - Update sprint

*(See Swagger UI for complete API documentation)*

## 🛠️ Development

### Code Style

Follow Google Java Style Guide conventions:
- Use 4 spaces for indentation
- Maximum line length: 100 characters
- Use meaningful variable and method names

### Logging

Use SLF4J with Logback for logging:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

private static final Logger logger = LoggerFactory.getLogger(MyClass.class);
logger.info("Message");
```

### Adding New Endpoints

1. Create a DTO in `dto/request/` or `dto/response/`
2. Add a service method in `service/`
3. Create a controller method in `controller/`
4. Document with OpenAPI annotations

## 📝 Troubleshooting

### Database Connection Issues
- Verify PostgreSQL is running
- Check database credentials in `application.properties`
- Ensure database exists

### JWT Token Expired
- Login again to get a new token
- Adjust `app.jwtExpirationInMs` if needed (in milliseconds)

### Rate Limit Exceeded
- Wait for the cooldown period to expire
- Configure rate limits in `RateLimitConfig.java`

## 🤝 Contributing

1. Create a feature branch: `git checkout -b feature/your-feature`
2. Commit changes: `git commit -am 'Add new feature'`
3. Push to branch: `git push origin feature/your-feature`
4. Submit a Pull Request

## 📄 License

This project is licensed under the MIT License - see LICENSE file for details.

## 📞 Support

For issues and questions:
- Create an issue in the GitHub repository
- Check existing documentation in `HELP.md`
- Review the Swagger API documentation

## 🎯 Roadmap

- [ ] Real-time notifications using WebSockets
- [ ] Advanced reporting and analytics
- [ ] File attachment support
- [ ] Team collaboration features
- [ ] Mobile app API optimization

---

**Last Updated**: May 2026  
**Version**: 0.0.1-SNAPSHOT
