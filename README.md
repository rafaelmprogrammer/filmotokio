# 🎬 FilmoTokio

[![Build and test](https://github.com/rafaelmprogrammer/filmotokio/actions/workflows/build.yml/badge.svg)](https://github.com/rafaelmprogrammer/filmotokio/actions/workflows/build.yml)
![Java 11](https://img.shields.io/badge/Java-11-orange)
![Spring Boot 2.6](https://img.shields.io/badge/Spring%20Boot-2.6-6DB33F)
![MySQL 8](https://img.shields.io/badge/MySQL-8-4479A1)
[![License: All rights reserved](https://img.shields.io/badge/License-All%20rights%20reserved-lightgrey.svg)](LICENSE)

A film community web app where users discover, rate and review films. Built as the **final project of the Spring Boot specialisation at Tokio School (grade: 20/20)** and improved afterwards for this portfolio.

One Maven project with three parts that share the same domain model:

1. **Web app** (Spring MVC + Thymeleaf): register, log in, add films and people, search, rate and review, with role-based access.
2. **REST API** (JWT): log in and get a token, create reviews, list a user's reviews, with interactive **Swagger** docs.
3. **Batch job** (Spring Batch): a scheduled job that exports new films to a CSV file every night.

## 🎥 Demo

![FilmoTokio demo: sign in, add a film, search, rate, review, safe delete and Swagger](docs/filmotokio-demo.gif)

*A 40-second tour. [Watch it in full quality (MP4)](docs/filmotokio-demo.mp4).*

## 📸 Screenshots

| Film page (score, edit/delete for admins) | Search |
|---|---|
| ![Film page](docs/screenshots/film-page.png) | ![Search results](docs/screenshots/search.png) |
| **Reviews (saved through the REST API)** | **Swagger / OpenAPI documentation** |
| ![Reviews](docs/screenshots/reviews.png) | ![Swagger UI](docs/screenshots/swagger.png) |
| **Manage people (admin)** | **Safe delete: a person used in a film cannot be removed** |
| ![People list](docs/screenshots/persons.png) | ![Delete blocked](docs/screenshots/person-delete-blocked.png) |

## 🚀 Features

* **Accounts and roles:** public sign-up as `USER`; administrators can create other users and choose their role. Passwords are hashed with BCrypt.
* **Films and people:** add films with a poster, director, photographer, actors, screenwriters and musicians.
* **Search** films by title (partial, case-insensitive).
* **Ratings:** each user can rate a film once (1–5); the film page shows the average.
* **Reviews:** one review per user per film, written on the web but **saved through the REST API**, as the assignment required (the web app calls the API with a server-generated JWT).
* **Administration:** admins can edit and delete films, and manage people (a person who is still in a film cannot be deleted).
* **REST API** secured with JWT, stateless, documented with OpenAPI/Swagger.
* **Nightly export** of new films to `batch-output/filmes-migrados.csv`.

## 💻 Tech stack

| Technology | Purpose |
|---|---|
| **Java 11**, **Spring Boot 2.6** | Language and framework |
| **Spring MVC + Thymeleaf** | Server-side web app (Bootstrap 5 for the UI) |
| **Spring Security** | Session login for the web, JWT for the API (two security chains) |
| **Spring Data JPA / Hibernate** | Data access |
| **MySQL 8** | Database (H2 in-memory for tests) |
| **jjwt** | JWT generation and validation |
| **springdoc-openapi** | Swagger UI |
| **Spring Batch** + scheduling | Nightly export job |
| **JUnit 5, Mockito, MockMvc** | Unit and integration tests |
| **Docker Compose**, **GitHub Actions** | Run with one command; build and test on every push |

## 🏗️ Architecture

```
pt.filmotokio
├── core     entities, repositories and services shared by everything else
├── web      Thymeleaf controllers and session-based security
├── api      REST controllers, DTOs, JWT security, Swagger config
└── batch    reader, CSV writer, job and scheduler
```

Two `SecurityFilterChain`s live side by side: `ApiSecurityConfig` (`@Order(1)`, only `/api/**`, stateless JWT) and `WebSecurityConfig` (`@Order(2)`, everything else, form login).

## ▶️ Run it

### Option A: Docker (recommended)

Requires Docker Desktop.

```bash
cp .env.example .env        # then set DB_PASSWORD and JWT_SECRET
docker compose up --build
```

Generate a JWT secret with `openssl rand -base64 64` (Git Bash on Windows works too).

### Option B: locally

Requires Java 11+ and MySQL 8 running on `localhost:3306`.

```bash
cp .env.example .env        # set your MySQL password and a JWT secret
./mvnw spring-boot:run      # mvnw.cmd on Windows
```

The app reads `.env` automatically. The database is created on first run. If you use Eclipse, see the original setup guide in Portuguese: [docs/eclipse-setup-pt.md](docs/eclipse-setup-pt.md).

### Then open

* Web app: http://localhost:8080
* Swagger UI: http://localhost:8080/api/swagger-ui.html
* Demo admin: `tokioschool` / `tokioschool` (change it with `DEMO_ADMIN_PASSWORD`)

## 🔌 REST API

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/api/login` | – | Returns a JWT for valid credentials |
| `POST` | `/api/reviews` | JWT | Creates a review (`409` if the user already reviewed the film, `404` if the film does not exist) |
| `GET` | `/api/users/{id}/reviews` | JWT | Lists a user's reviews |

```bash
curl -X POST http://localhost:8080/api/login \
     -H "Content-Type: application/json" \
     -d '{"username":"tokioschool","password":"tokioschool"}'
```

In Swagger, press **Authorize** and paste the token to try the protected endpoints.

## 🧪 Tests

```bash
./mvnw test
```

The tests use an in-memory H2 database, so no MySQL is needed. They run on every push with GitHub Actions.

* **Unit tests** (Mockito): rating rules and average, person update and safe delete, JWT generation, validation, forged and expired tokens.
* **Integration tests** (Spring Boot + MockMvc): API login, review creation, duplicate review (`409`), unknown film (`404`), missing token (`401`); one rating per user; only admins can edit or delete; deleting a film also deletes its ratings; a person in a film cannot be deleted; start-up data.

## ✨ Improvements after grading

The version delivered to Tokio School was graded 20/20. For the portfolio I then:

1. **Moved secrets out of the code:** the database password and JWT secret now come from environment variables (`.env`, ignored by Git), with an `.env.example` to copy.
2. **Wrote automated tests** and a **GitHub Actions** pipeline (the delivered version only had the default empty test).
3. **Added Docker Compose** to run MySQL and the app with one command.
4. **One rating per user, enforced by the database:** `Score` now stores the user, with a unique `(user_id, film_id)` constraint. Before, following the class diagram in the assignment, it was controlled by the HTTP session, which a new session could bypass.
5. **Edit and delete** for films and people, restricted to administrators.
6. **Start-up data:** roles and a demo admin are created automatically; running `sql/script.sql` by hand is no longer required.
7. **Clearer API errors** (`404` instead of `500` for unknown films or users) and a configurable API base URL instead of a hard-coded `localhost:8080`.

## 🧭 Decisions kept on purpose

* **Java 11 and Spring Boot 2.6** (with `WebSecurityConfigurerAdapter` and `javax.*`) were requirements of the course. After the improvements above I decided to keep them, so the project still matches what was assessed. Upgrading to Spring Boot 3 and Java 17/21 is the first item in the list below.
* **`ddl-auto=update`** lets the app create its tables on an empty database, which keeps setup simple for reviewers. A production version would use migrations (Flyway).
* **Reviews go through the API** even from the web app, as the assignment asked.

## 🔮 Future improvements

1. Upgrade to **Spring Boot 3** and **Java 21** (Jakarta EE, `SecurityFilterChain` beans, jjwt 0.12).
2. **Flyway** migrations instead of `ddl-auto`.
3. Validation messages on every form (Bean Validation) and pagination in search results.
4. Roles inside the JWT, for role-based rules in the API.
5. Store posters in object storage (e.g. S3) instead of the local disk.

## 📄 License

**All rights reserved.** The code is public so it can be read and evaluated (for example, by recruiters), but it may not be copied, modified, reused or submitted as someone else's work without my written permission. See [LICENSE](LICENSE).

## 👤 Author

**Rafael Matos** · [Portfolio](https://rafaelmprogrammer.github.io/rafaelmatosportfolio/) · [LinkedIn](https://www.linkedin.com/in/rafael-matos-8227ab317) · [GitHub](https://github.com/rafaelmprogrammer)

Academic context: final project of the **Spring Boot Framework Specialisation**, Tokio School. Comments in the code are in Portuguese, the language of the course.
