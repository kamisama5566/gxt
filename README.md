# Guangxi Travel

Full-stack Guangxi travel management application.

## Project Structure

- `frontend/` - Vue 3, Vite, and Element Plus client
- `backend/` - Spring Boot and MyBatis API
- `database/` - MySQL schema and supporting SQL
- `docs/` - Design and implementation documentation

Debug screenshots and non-runtime test images are archived under
`docs/screenshots/` and `docs/test-assets/`.

## Start the Frontend

```powershell
cd frontend
npm install
npm run dev
```

## Start the Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend requires Java 17+, MySQL 8, and the local values configured in
`backend/src/main/resources/application.properties`.
