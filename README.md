# Backend (Java Spring Boot)

This is the backend service for the AI chat application, built with Java 17+ and Spring Boot.

## Features

- REST API for chat functionality
- SQLite database integration
- OpenRouter API integration for embeddings and chat completions
- Semantic memory retrieval using cosine similarity
- Swagger UI for API documentation

## Prerequisites

- Java 17+
- Maven 3.6+
- SQLite (for local development)

## Configuration

The application can be configured using environment variables:

- `OPENROUTER_API_KEY` - Your OpenRouter API key (required)
- `DB_URL` - Database connection URL (default: `jdbc:sqlite:memory.db`)
- `EMBEDDING_MODEL` - Model for generating embeddings (default: `openai/text-embedding-3-small`)
- `CHAT_MODEL` - Model for chat completions (default: `openrouter/auto`)
- `MEMORY_SCORE_THRESHOLD` - Minimum similarity score for memory retrieval (default: `0.55`)
- `MEMORY_TOP_K` - Number of memories to retrieve (default: `5`)
- `MAX_MEMORY_CHARS` - Maximum characters in memory snippets (default: `1000`)

## Building and Running

### Windows

1. Set environment variables in Windows CMD:
   ```cmd
   set OPENROUTER_API_KEY=sk-xxxx
   set DB_URL=jdbc:sqlite:memory.db
   set EMBEDDING_MODEL=openai/text-embedding-3-small
   set CHAT_MODEL=openrouter/auto
   set MEMORY_SCORE_THRESHOLD=0.55
   set MEMORY_TOP_K=5
   set MAX_MEMORY_CHARS=1000
   ```

2. If `mvn clean` fails to delete `target` due to locks (OneDrive):
   ```cmd
   scripts\clean-win.bat
   ```

3. Run the application:
   ```cmd
   mvn clean package
   mvn org.springframework.boot:spring-boot-maven-plugin:3.3.4:run
   ```

   Or build and run:
   ```cmd
   mvn clean package
   java -jar target/ai-chat-backend-1.0.0.jar
   ```

## API Documentation

Once the application is running, Swagger UI is available at:
http://localhost:8080/swagger-ui.html

## Endpoints

- `POST /chat` - Process a chat message
- `GET /conversations/{userId}` - Get user conversations
- `GET /conversations/{conversationId}/messages` - Get conversation messages
- `GET /memories` - Get memories (paginated)
- `GET /models` - Get available models (optional)

## Testing

Unit tests can be run with:
```bash
mvn test
```