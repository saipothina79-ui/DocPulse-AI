# DocPulse

DocPulse is a small, practical “documentation automation” service that turns raw engineering inputs into readable release notes:
- Commit messages / PR summaries (what changed)
- Optional OpenAPI snippet or endpoint list (what surface area changed)

It produces:
- Release notes (human-friendly)
- Breaking-change callouts
- A compact API summary table

The goal is to reduce the time teams spend writing repetitive changelogs and to keep API consumers informed.

DocPulse is designed to be simple to run locally and easy to explain in interviews:
- Java 17, Maven build
- Outputs both an executable dev JAR and a Tomcat-deployable WAR
- Default port 8082 to avoid common 8080 conflicts
- No Lombok / no annotation processors

---

## Real-world scenario

In many engineering orgs, release notes are inconsistent because they depend on manual effort.
That creates problems:
- API consumers miss breaking changes
- Support teams don’t know what changed
- Product partners can’t quickly summarize releases
- Documentation lags behind code

DocPulse automates the first draft so humans can review and publish faster.

---

## What “AI” is used and why (kept intentionally lightweight)

DocPulse uses a lightweight text-processing approach to mimic an “AI-assisted documentation” workflow without introducing heavy dependencies:

- Keyword extraction from commit text (frequency-based, stopword filtered)
- Breaking-change detection using simple patterns (rename/remove/deprecate/contract)
- Endpoint parsing from a plain OpenAPI snippet or a simple `METHOD /path` list
- Template-driven summarization that produces consistent notes

Why this approach:
- Fast enough for real-time usage (low latency)
- Deterministic outputs (easy to trust and debug)
- Easy to extend later (embeddings/LLM can be plugged in without changing the API)

---

## Architecture

Browser UI (built-in static page)
  → Java API (Spring Boot, Maven)
      → Python AI microservice (FastAPI)

The Java service owns:
- API contract
- validation + limits
- resilience when AI service is down
- packaging (dev JAR + WAR)

The Python service owns:
- text parsing + summarization logic (inference)

---

## Repository layout

- `backend/`  Java 17 Spring Boot service (Maven). Produces:
  - `target/docpulse-1.0.0-dev.jar` (executable dev JAR)
  - `target/docpulse-1.0.0.war`     (WAR for external Tomcat 10)
  - Built-in homepage at `/`
- `ai-service/`  Python FastAPI service used for inference
- `ui-ts/`       Optional TypeScript UI source (backend already serves a working UI)
- `docker-compose.yml` Run Java + Python together

---

## Quick start (local)

Prereqs:
- Java 17
- Maven 3.9+
- Python 3.11 (only if you run services without Docker)

### 1) Start the AI service

Option A: local Python
- `cd ai-service`
- `pip install -r requirements.txt`
- `uvicorn app.main:app --host 0.0.0.0 --port 8001`

Check:
- `http://localhost:8001/health`

### 2) Build + run the Java API (dev JAR)

- `cd backend`
- `mvn clean package`
- `java -jar target/docpulse-1.0.0-dev.jar --server.port=8082`

Open the UI:
- `http://localhost:8082/`

---

## Run with Docker (recommended)

From repo root:
- `docker compose up --build`

Open:
- `http://localhost:8082/`

---

## Deploy WAR to external Tomcat

Use:
- Tomcat 10.x (Jakarta)
- Java 17

Steps:
1) `cd backend && mvn clean package`
2) Copy `backend/target/docpulse-1.0.0.war` to `TOMCAT_HOME/webapps/`
3) Start Tomcat
4) Open:
- `http://localhost:8080/docpulse-1.0.0/`

(Context path equals WAR filename.)

---

## API

### POST `/api/generate`

Request fields:
- `serviceName`
- `versionFrom`
- `versionTo`
- `commitMessages`
- `openApiText` (optional)

Response:
- `releaseNotes`
- `breakingChanges`
- `apiSummary` (method/path/note)
- `latencyMs`

---

## ATS-friendly skills demonstrated

Java 17, Spring Boot, REST APIs, Maven, Tomcat (WAR), TypeScript, Python, FastAPI,
text processing / NLP, microservice design, Docker, API validation, reliability patterns,
technical documentation automation, and cloud-ready service boundaries (AWS-friendly).

---

## Suggested next improvements

- Generate OpenAPI markdown output and publish to S3 during CI
- Add “diff awareness” by comparing two OpenAPI files
- Add optional AWS integration (e.g., Bedrock rewrite) behind a feature flag
