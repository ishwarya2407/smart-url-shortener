# Smart URL Shortener with Analytics

A beginner-friendly, runnable MVP built with Java 21, Spring Boot, MySQL, and a lightweight HTML/CSS/JavaScript frontend.

## Features included
- Create short links from long URLs
- Redirect short links to their original destinations
- Persist links in MySQL
- Record click timestamps, referrer, browser, device, and IP address
- View total clicks and recent click events
- Optional link expiry date
- Docker Compose setup for local development
- Dockerfile for deployment to a Docker-compatible hosting service

> This is an MVP foundation, not a production-hardened service. Before public production use, add rate limiting, abuse reporting/blocklists, stronger privacy controls, monitoring, backups, and security review. IP-based location is not included; geolocation requires a trusted IP-geolocation provider and privacy notice.

## Requirements

### Option A: Run with Docker (easiest)
- Docker Desktop installed and running

### Option B: Run without Docker
- JDK 21
- Maven 3.9+
- MySQL 8.4+

## Run locally with Docker

1. Extract this ZIP.
2. Open a terminal in the extracted `smart-url-shortener` folder.
3. Run:

```bash
docker compose up --build
```

4. Open http://localhost:8080

The app and MySQL start together. The database is persisted in a Docker volume.

Stop:

```bash
docker compose down
```

Stop and delete local database data:

```bash
docker compose down -v
```

## Run without Docker

1. Create a MySQL database:

```sql
CREATE DATABASE smart_url_db;
```

2. Set environment variables (PowerShell example):

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/smart_url_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
$env:APP_BASE_URL="http://localhost:8080"
```

3. From the project folder, run:

```bash
mvn spring-boot:run
```

4. Open http://localhost:8080

## API

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/urls` | Create a short link |
| GET | `/api/urls` | List all links |
| GET | `/api/urls/{code}/analytics` | Get analytics for a link |
| GET | `/{code}` | Redirect to original URL |

### Create a short URL

Request:

```http
POST /api/urls
Content-Type: application/json

{
  "originalUrl": "https://www.example.com/article",
  "expiresAt": null
}
```

Response:

```json
{
  "id": 1,
  "originalUrl": "https://www.example.com/article",
  "shortCode": "aB3xYz9Q",
  "shortUrl": "http://localhost:8080/aB3xYz9Q",
  "createdAt": "2026-01-01T10:00:00",
  "expiresAt": null,
  "active": true,
  "clickCount": 0
}
```

## GitHub

Create a new empty GitHub repository, then from this folder:

```bash
git init
git add .
git commit -m "Initial Smart URL Shortener MVP"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
git push -u origin main
```

Do not commit passwords, API keys, or production environment files.

## Live deployment overview

For a public deployment:
1. Push this project to GitHub.
2. Create a managed MySQL database with your hosting provider.
3. Deploy the repository as a Docker service using the included `Dockerfile`.
4. Set these environment variables in the hosting dashboard:
   - `DB_URL` = provider's JDBC MySQL URL, e.g. `jdbc:mysql://HOST:3306/DATABASE?sslMode=REQUIRED`
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `APP_BASE_URL` = your public HTTPS app URL, e.g. `https://your-app.example.com`
   - `PORT` = usually supplied by the hosting provider; app defaults to 8080
5. Make sure the database accepts connections from the app host.
6. Open the public URL and test creating and clicking a short link.

Hosting providers change their dashboard steps and free-tier availability. Check the current provider documentation before choosing a plan.

## Project structure

```text
smart-url-shortener/
├── src/main/java/com/example/urlshortener/
│   ├── UrlShortenerApplication.java
│   ├── controller/UrlController.java
│   ├── dto/CreateUrlRequest.java
│   ├── dto/UrlResponse.java
│   ├── model/ShortUrl.java
│   ├── model/ClickEvent.java
│   ├── repository/ShortUrlRepository.java
│   ├── repository/ClickEventRepository.java
│   └── service/UrlService.java
├── src/main/resources/
│   ├── application.properties
│   └── static/
│       ├── index.html
│       ├── styles.css
│       └── app.js
├── Dockerfile
├── compose.yaml
└── pom.xml
```

## Important notes
- Short codes are generated randomly and protected by a unique database constraint.
- Redirects use HTTP 302.
- Click analytics are recorded synchronously in this MVP. A production-scale design can move analytics writes to a queue.
- User accounts and JWT authentication are not included in this first runnable version.
