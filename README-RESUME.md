# Resume Builder API

Spring Boot backend for the AI Resume Builder (no authentication).

## Prerequisites

- Java 17+
- PostgreSQL running locally
- Database: `resume_builder`

```sql
CREATE DATABASE resume_builder;
```

## Configuration

Edit `src/main/resources/application.yml` or set environment variables:

```powershell
$env:DB_PASSWORD = "your_postgres_password"
$env:GEMINI_API_KEY = "your-key-from-aistudio.google.com"
```

Default connection: `jdbc:postgresql://localhost:5432/resume_builder` (user `postgres`).

### Gemini AI (resume editor)

1. Create a key at [Google AI Studio](https://aistudio.google.com/app/apikey) (Free tier is fine).
2. Configure the key using **one** of these (never commit the key to git):

   **Option A — IntelliJ:** Run → Edit Configurations → *FabhrApplication* → Environment variables →  
   `GEMINI_API_KEY` = your key (no leading/trailing spaces in the name).

   **Option B — local file:** Copy `application-local.yml.example` to `application-local.yml` and set `app.ai.api-key`.

   **Option C — PowerShell:** `$env:GEMINI_API_KEY = "..."` in the same terminal before `mvnw spring-boot:run`.

3. Optional overrides in `application.yml` under `app.ai`: `model` (default `gemini-2.5-flash-lite`), `base-url`.

If the key is missing, section AI actions use placeholders; **Optimize for JD** returns 503 until a key is configured.

## Run

```bash
./mvnw spring-boot:run
```

API base: `http://localhost:8080/api`

### Main endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/resumes` | List resumes (search, status, sort) |
| POST | `/resumes` | Create resume |
| GET | `/resumes/{id}` | Get resume detail |
| PATCH | `/resumes/{id}/autosave` | Auto-save content |
| GET | `/templates` | List templates |
| POST | `/ai/action` | AI placeholder actions |
| POST | `/resumes/{id}/job-descriptions` | Upload JD as JSON text |
| POST | `/resumes/{id}/job-descriptions/upload` | Upload JD file |
| POST | `/resumes/{id}/job-descriptions/from-url` | Import JD from job posting URL |
| POST | `/resumes/{id}/ats/analyze` | ATS score vs JD |

Templates are seeded on first startup.
