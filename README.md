# AI Business Docs

An AI-powered document assistant built with Java and Spring Boot.
Upload PDF documents and ask questions in natural language.
The application retrieves relevant passages and generates answers
with references to PDF pages.

## Live Demo

[Open AI Business Docs](https://ai-business-docs.onrender.com)

The hosted demo supports document-based Q&A in read-only mode.
Contact me for demo access.

## Application Preview

![Application Preview](screenshot.png)

## Features

- PDF upload and document management
- Background document processing
- PDF text extraction with Apache PDFBox
- Page-aware text chunking
- OpenAI embeddings
- PostgreSQL with pgvector
- Semantic search using cosine similarity
- Retrieval-Augmented Generation (RAG)
- Answers with PDF page references
- Document processing status tracking
- Web interface with HTML, CSS and JavaScript

## Technology Stack

- Java 25
- Spring Boot
- Spring AI
- Spring Data JPA
- PostgreSQL 17
- pgvector
- Apache PDFBox
- OpenAI API
- Docker Compose
- Maven
- Spring Security
- Render

## Architecture

```text
User
  |
Web Interface
  |
Spring Boot REST API
  |
  +-- PDF Processing
  |     |
  |   Text Extraction
  |     |
  |   Chunking
  |     |
  |   OpenAI Embeddings
  |     |
  |   PostgreSQL / pgvector
  |
  +-- RAG Chat
        |
      Semantic Search
        |
      OpenAI Chat Model
        |
      Answer + PDF Sources
```

### Prerequisites

- Java 25
- Docker Desktop
- OpenAI API key

### 1. Configure environment variables

In PowerShell:

```powershell
$env:DB_USERNAME = "ai_user"
$env:DB_PASSWORD = "ai_password"
```

Set `OPENAI_API_KEY` to your OpenAI API key using your
local environment configuration.

The database credentials above are for local development only.

### 2. Start PostgreSQL

```powershell
docker compose up -d
```

Enable the vector extension

```powershell
docker exec -it ai-business-docs-db psql -U ai_user -d ai_business_docs -c "CREATE EXTENSION IF NOT EXISTS vector;"
```

### 3. Start the application

```powershell
.\mvnw.cmd spring-boot:run
```

### 4. Initialize the vector column

After the application has started and created the tables,
run the following in a second PowerShell window

```powershell
docker exec -it ai-business-docs-db psql -U ai_user -d ai_business_docs -c "ALTER TABLE document_chunks ADD COLUMN IF NOT EXISTS embedding vector(1536);"
```

### 5. Initialize the AI request budget

```powershell
docker exec -it ai-business-docs-db psql -U ai_user -d ai_business_docs -c "CREATE TABLE IF NOT EXISTS ai_usage_budget (id INTEGER PRIMARY KEY, used_requests INTEGER NOT NULL DEFAULT 0 CHECK (used_requests >= 0)); INSERT INTO ai_usage_budget (id, used_requests) VALUES (1, 0) ON CONFLICT (id) DO NOTHING;"
```

### 6. Open the web interface

http://localhost:8080

Upload a PDF, wait until its status is READY, and ask a question.

## REST API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/health | Check application health |
| POST | /api/documents/upload | Upload a PDF |
| GET | /api/documents | List documents |
| GET | /api/documents/{id}/status | Check processing status |
| DELETE | /api/documents/{id} | Delete a document |
| POST | /api/chat/ask | Ask a question |

### Example chat request

```json
{
  "documentId": 5,
  "question": "How can I create a monthly budget?"
}
```

The response includes an answer and retrieved source references
with file names, PDF page numbers, chunk indexes and similarity scores.

## Project Status

The application is deployed on Render.

The hosted demo includes:

- Document-based AI chat
- PDF source references
- Authentication
- Read-only document access
- Persistent AI request limits

PDF upload and document deletion are available locally.

## Author

Anna Petrova Nasuf

Java Backend & AI Developer