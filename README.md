# Simple URL Shortener (Spring Boot)

Backend service that shortens long URLs, stores the mapping in an H2 database, and redirects short codes to their original URL. Includes a minimal HTML/JS frontend.

## Stack
- Java 17, Spring Boot 3.3
- Spring Web (REST API)
- Spring Data JPA + H2 (file-based, persists to `./data/`)

## Endpoints
- `POST /api/shorten` — body: `{ "longUrl": "https://example.com/..." }` → returns `{ shortCode, shortUrl, originalUrl }`
- `GET /{shortCode}` — 302 redirect to the original URL
- `GET /` — simple frontend (in `src/main/resources/static/index.html`)
- `GET /h2-console` — H2 database web console (dev only)

## Run
```
mvn spring-boot:run
```
Then open http://localhost:8080 in a browser, or test the API directly:
```
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"longUrl": "https://www.google.com"}'
```

## Notes
- Short codes are 6-character random alphanumeric strings, checked for uniqueness before saving.
- Shortening the same URL twice returns the existing mapping instead of creating a duplicate.
- `app.base-url` in `application.properties` controls what host/port is used to build the returned `shortUrl` — update it if you deploy somewhere other than localhost:8080.
