# AI Business Docs

An AI-powered document assistant built with Java and Spring Boot.
Upload PDF documents and ask questions in natural language.
The application retrieves relevant passages and generates answers
with references to PDF pages.

## Application Preview

![screenshot.png](screenshot.png)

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

## Getting Started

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

### 5. Open the web interface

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

Local MVP. Document upload, background processing, vector search
and RAG chat have been tested locally.

Before public deployment, authentication, document access controls,
API usage limits and durable background job processing are needed.

## Author

Anna Petrova Nasuf

Java Backend & AI Developer