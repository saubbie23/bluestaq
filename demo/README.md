# Notes REST Service

A Spring Boot REST service for creating, reading, searching, updating, and deleting notes. Every note belongs to a user, and all requests are scoped to a user identifier in the URL. Notes are stored through Spring Data JPA in an in-memory H2 database.

> **Important:**
> - **No authentication or authorization is performed.** Any caller can reach any user's notes. The `userId` in the URL scopes notes but is **not a security control**.
> - **The default database is in-memory. All notes are lost when the service stops or restarts.**

## Prerequisites

- Java 17 (JDK)
- No separate Gradle install is needed. Use the included Gradle wrapper (`gradlew` / `gradlew.bat`).
- `curl` for the examples below.

## Build, test, and run

Run these from the `demo` folder.

| Task | Linux / macOS | Windows (PowerShell / cmd) |
| --- | --- | --- |
| Build (compile and run tests) | `./gradlew build` | `.\gradlew.bat build` |
| Run tests only | `./gradlew test` | `.\gradlew.bat test` |
| Run the service | `./gradlew bootRun` | `.\gradlew.bat bootRun` |

The service listens on port **8080** (`server.port` in `src/main/resources/application.yaml`).

## Data model

A note in responses:

```json
{
  "id": 1,
  "userId": "alpha",
  "title": "Standup",
  "content": "Discuss release",
  "tags": ["meeting", "weekly"],
  "createdAt": "2025-01-01T12:00:00.123456Z",
  "lastModifiedAt": "2025-01-01T12:00:00.123456Z"
}
```

Timestamps are UTC (ISO-8601).

Request body for create and update:

| Field | Type | Rules |
| --- | --- | --- |
| `title` | string | Required, not blank, at most 200 characters |
| `content` | string | Optional, at most 10000 characters |
| `tags` | array of strings | Optional, at most 10 tags, each 1 to 30 characters and not blank |

Path rule: `userId` must be non-blank and at most 64 characters.

## Endpoints

All endpoints are under `/api/users/{userId}/notes`.

### Create a note

`POST /api/users/{userId}/notes`

- Path parameters: `userId`
- Body: JSON as described above
- Responses:
  - `201 Created`: the stored note, with a `Location` header pointing to the new note
  - `400 Bad Request`: invalid `userId`, invalid fields (the error lists them in `invalidFields`), or malformed JSON

```bash
curl -i -X POST http://localhost:8080/api/users/alpha/notes \
  -H "Content-Type: application/json" \
  -d '{"title":"Standup","content":"Discuss release","tags":["meeting","weekly"]}'
```

### Get a note

`GET /api/users/{userId}/notes/{id}`

- Path parameters: `userId`, `id` (numeric)
- Responses:
  - `200 OK`: the note
  - `400 Bad Request`: invalid `userId` or non-numeric `id`
  - `404 Not Found`: no note with this id exists for this user (including notes that belong to another user)

```bash
curl -i http://localhost:8080/api/users/alpha/notes/1
```

### List and search notes

`GET /api/users/{userId}/notes`

- Path parameters: `userId`
- Query parameters (all optional):

  | Name | Default | Description |
  | --- | --- | --- |
  | `q` | none | Return only notes whose title or content contains this text, ignoring case |
  | `tag` | none | Return only notes that carry exactly this tag |
  | `page` | `0` | Zero-based page number, must be 0 or greater |
  | `size` | `20` | Page size, from 1 to 100 |

- Results are ordered by last-modified time, newest first. The response is a Spring Data page: the notes are in `content`, and `totalElements`, `totalPages`, `number`, and `size` describe the paging.
- Responses:
  - `200 OK`: a page of notes (an empty page when nothing matches)
  - `400 Bad Request`: invalid `userId`, `size` outside 1 to 100, `page` below 0, or a non-numeric value

```bash
curl -i "http://localhost:8080/api/users/alpha/notes"
curl -i "http://localhost:8080/api/users/alpha/notes?q=release&tag=meeting&page=0&size=10"
```

### Update a note

`PUT /api/users/{userId}/notes/{id}`

Replaces the title, content, and tags. `createdAt` is unchanged and `lastModifiedAt` is set to the current time.

- Path parameters: `userId`, `id` (numeric)
- Body: JSON as described above
- Responses:
  - `200 OK`: the updated note
  - `400 Bad Request`: invalid `userId`, non-numeric `id`, invalid fields, or malformed JSON. The stored note is unchanged.
  - `404 Not Found`: no note with this id exists for this user
  - `409 Conflict`: the note was modified concurrently. Retry the request.

```bash
curl -i -X PUT http://localhost:8080/api/users/alpha/notes/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Standup (updated)","content":"Release moved","tags":["meeting"]}'
```

### Delete a note

`DELETE /api/users/{userId}/notes/{id}`

- Path parameters: `userId`, `id` (numeric)
- Responses:
  - `204 No Content`: the note was deleted. A later `GET` returns 404.
  - `400 Bad Request`: invalid `userId` or non-numeric `id`
  - `404 Not Found`: no note with this id exists for this user

```bash
curl -i -X DELETE http://localhost:8080/api/users/alpha/notes/1
```

## Error responses

Errors use a JSON body. `invalidFields` appears only for validation failures.

```json
{
  "status": 400,
  "message": "Validation failed",
  "invalidFields": ["title"],
  "timestamp": "2025-01-01T12:00:00.123456Z"
}
```

| Status | Cause |
| --- | --- |
| 400 | Validation failure, malformed JSON, or a parameter of the wrong type |
| 404 | Note not found for this user |
| 405 | HTTP method not supported for the path |
| 409 | Concurrent update conflict |
| 500 | Unexpected server error. The message is generic and contains no stack trace or internal class names. |

Each failed request is logged with its path and status code.

## User scoping

Every read, update, and delete is restricted to the `userId` in the URL. Requesting a note id that belongs to a different user returns `404`, the same as a missing note, so the response does not reveal that the note exists. Listing returns only the notes of the given user.

Because there is no authentication, anyone can use any `userId`. Treat it as a namespace, not as access control.

## Database

By default the service uses an in-memory H2 database (`jdbc:h2:mem:notesdb`). The schema is created at startup (`spring.jpa.hibernate.ddl-auto: create-drop`) and dropped on shutdown. No database files are written to disk, and **all notes are lost when the service stops or restarts**.

### Using a different database

Supply datasource settings through Spring configuration or environment variables. The service then uses that database instead of H2. Add the matching JDBC driver as a `runtimeOnly` dependency in `build.gradle`.

Environment variables (PowerShell):

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/notes"
$env:SPRING_DATASOURCE_USERNAME = "notes"
$env:SPRING_DATASOURCE_PASSWORD = "secret"
$env:SPRING_DATASOURCE_DRIVER_CLASS_NAME = "org.postgresql.Driver"
.\gradlew.bat bootRun
```

Or as command-line arguments:

```bash
./gradlew bootRun --args="--spring.datasource.url=jdbc:postgresql://localhost:5432/notes --spring.datasource.username=notes --spring.datasource.password=secret --spring.datasource.driver-class-name=org.postgresql.Driver"
```

The default `application.yaml` sets `spring.jpa.hibernate.ddl-auto` to `create-drop`, which drops the schema on shutdown. For a persistent database, override it, for example with `SPRING_JPA_HIBERNATE_DDL_AUTO=update`.
