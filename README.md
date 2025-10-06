# Spring Boot CRUD: Person + PostgreSQL + Swagger

Requirements:
- Java 21
- Local PostgreSQL at `jdbc:postgresql://localhost:5432/postgres` (user: `admin`, password: `admin`)

## Run

Using Maven Wrapper (recommended):

```bash
./mvnw -q -DskipTests package
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
./mvnw.cmd -q -DskipTests package
./mvnw.cmd spring-boot:run
```

App will start at `http://localhost:8080`.

## API

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Endpoints under `/api/persons`:
- `GET /api/persons`
- `GET /api/persons/{id}`
- `POST /api/persons`
- `PUT /api/persons/{id}`
- `DELETE /api/persons/{id}`

The app expects an existing table:

```sql
CREATE TABLE IF NOT EXISTS person (
  id SERIAL PRIMARY KEY,
  name TEXT NOT NULL
);
```


