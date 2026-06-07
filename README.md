# Gagan's AI Content Strategist

Phase 1 MVP for a personal Instagram content strategist tailored to Gagan: SDE2 at Amazon, restarting content creation for software engineers, students, and young professionals in India.

The app generates 5 Instagram content ideas with a hook, script outline, caption, and CTA for a requested content type, context, and goal.

## Project Structure

```text
.
+-- backend
|   +-- src/main/java/com/gagan/contentstrategist
|   |   +-- application
|   |   |   +-- dto
|   |   |   +-- service
|   |   +-- domain/model
|   |   +-- infrastructure/openai
|   |   +-- interfaces/rest
|   +-- src/test/java/com/gagan/contentstrategist
|   +-- Dockerfile
|   +-- pom.xml
+-- frontend
|   +-- src
|   +-- Dockerfile
|   +-- package.json
+-- docker-compose.yml
```

## Architecture

- `interfaces/rest`: HTTP controllers, CORS, API exception handling.
- `application/dto`: request and response DTOs.
- `application/service`: use-case service, prompt factory, generator port, local fallback generator.
- `domain/model`: core content idea and content type models.
- `infrastructure/openai`: OpenAI Responses API integration.

Phase 1 intentionally does not persist data. Phase 2 should add repositories and DynamoDB adapters without changing the `/content-ideas` API contract.

## API

### `POST /content-ideas`

Request:

```json
{
  "contentType": "reel",
  "context": "Restarting Instagram after a long content break",
  "goal": "Reintroduce myself to Indian software engineers"
}
```

Response:

```json
{
  "ideas": [
    {
      "title": "The restart story",
      "hook": "I had 100k followers. Then I stopped. Here is why I am starting again.",
      "scriptOutline": "1. Open with the restart. 2. Share what changed. 3. Explain the new content direction. 4. Invite the audience to grow with you.",
      "caption": "Restarting my creator journey with clearer intent...",
      "cta": "Comment RESTART if you are rebuilding something too."
    }
  ]
}
```

## AI Provider Integration

The backend supports both **OpenAI** and **Google Gemini** for content idea generation.

**OpenAI**: Uses the Responses API at `POST /v1/responses` with structured JSON output and JSON schema constraints.

**Gemini**: Uses the Generative Language API for structured generation.

If neither `OPENAI_API_KEY` nor `GEMINI_API_KEY` is set, the app uses a deterministic fallback generator so the MVP still runs locally.

## Setup

### Backend

Requirements:

- Java 21
- Maven 3.9+

Run without AI provider (fallback generator):

```bash
cd backend
mvn spring-boot:run
```

Run with OpenAI:

```bash
cd backend
export OPENAI_API_KEY="sk-your-key"
export OPENAI_MODEL="gpt-4o-mini"
mvn spring-boot:run
```

Run with Gemini:

```bash
cd backend
export GEMINI_API_KEY="your-gemini-key"
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`.

### Frontend

Requirements:

- Node.js 20+
- npm

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`.

### Docker

**With OpenAI:**

```bash
export OPENAI_API_KEY="sk-your-key"
docker compose up --build
```

**With Gemini:**

```bash
export GEMINI_API_KEY="your-gemini-key"
docker compose up --build
```

Open the frontend at `http://localhost:3000`.

## Test

```bash
cd backend
mvn test
```

Current tests cover:

- Service fallback generation returns exactly 5 ideas.
- `POST /content-ideas` validates the controller flow and response shape.

## Phase 2 Database Schema

Planned DynamoDB tables:

### `CreatorProfiles`

Partition key: `creatorId`

Attributes:

- `name`
- `role`
- `company`
- `audienceSegments`
- `contentPillars`
- `brandVoice`
- `createdAt`
- `updatedAt`

### `ContentHistory`

Partition key: `creatorId`

Sort key: `postId`

Attributes:

- `contentType`
- `topic`
- `script`
- `caption`
- `postedAt`
- `createdAt`

Global secondary index:

- `creatorId-postedAt-index`

### `PerformanceMetrics`

Partition key: `postId`

Sort key: `capturedAt`

Attributes:

- `views`
- `likes`
- `comments`
- `saves`
- `engagementRate`

## Phase 3 Plan

Add `POST /content-review`.

Request:

```json
{
  "script": "..."
}
```

Response:

```json
{
  "hookStrength": 8,
  "originality": 7,
  "engagementPotential": 8,
  "relatability": 9,
  "improvements": [
    "Make the first line more specific to Indian engineers.",
    "Add a stronger personal example from Amazon life."
  ]
}
```

## Example Curl

```bash
curl -X POST http://localhost:8080/content-ideas \
  -H "Content-Type: application/json" \
  -d '{
    "contentType": "reel",
    "context": "I want to restart after previously having 100k followers",
    "goal": "Build trust and attract Indian software engineers"
  }'
```
