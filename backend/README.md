# Guangxi Travel Backend

Spring Boot and MyBatis API for the Guangxi Travel application.

## Requirements

- Java 17+
- MySQL 8

## Configuration

Local database and external API settings are read from:

```text
src/main/resources/application.properties
```

Do not commit new credentials directly in source files.

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

## Test

```powershell
.\mvnw.cmd test
```

## Source Layout

- `src/main/java/.../controller/` - REST endpoints
- `src/main/java/.../service/` - Business logic
- `src/main/java/.../mapper/` - Annotation-based MyBatis mappers
- `src/main/java/.../entity/` - Database entities
- `src/main/java/.../config/` - Spring configuration
- `src/main/resources/` - Application configuration and classpath resources
