# Library Catalog API

A high-performance Java RESTful service for managing a library catalog with millions of books, featuring cursor-based pagination and SQLite.

## Architecture Decisions

### 1. Cursor-based Pagination
Standard offset-based pagination (`OFFSET 1000000 LIMIT 20`) becomes increasingly slow as the dataset grows because the database must scan all previous records. This API uses **cursor-based pagination** (`WHERE id > last_seen_id LIMIT 20`), which remains $O(1)$ regardless of depth by leveraging the primary key index.

### 2. Native JDBC
We transitioned from JPA to native SQL/JDBC to provide:
- **Maximum Performance:** Direct control over SQL execution and row mapping without the overhead of an ORM.
- **Predictability:** No "hidden" queries or lazy-loading issues often found in complex JPA setups.
- **SQLite Optimization:** Tailored queries for SQLite-specific features (e.g., `AUTOINCREMENT`).

## API Documentation

The API is documented using **Swagger/OpenAPI**.

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI Spec:** `http://localhost:8080/v3/api-docs`

### Best Practices for API Consumers
- **Always use the `nextCursor`:** To fetch the next page, pass the `nextCursor` value from the current response into the `cursor` query parameter.
- **Check `hasMore`:** Only attempt to fetch the next page if `hasMore` is `true`.
- **Set sensible limits:** The API defaults to 20 items per page and caps requests at 100 to protect system resources.

## Setup & Running

### Prerequisites
- Java 17+
- Maven

### Build
```bash
mvn clean install
```

### Run
```bash
java -jar target/library-catalog-0.0.1-SNAPSHOT.jar
```

## Testing
The project includes integration tests using **Testcontainers** to verify the API against a real database environment.

```bash
mvn test
```
