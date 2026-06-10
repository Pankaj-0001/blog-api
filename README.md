# Blog REST API

A full-featured Blog API with JWT authentication, roles, categories, tags, comments, and search. Built with Spring Boot and PostgreSQL.

## Features
- User registration and login with JWT
- Create, publish, draft, and archive posts
- Auto-generated URL slugs
- Categories (admin-only management)
- Tags (auto-created on post save)
- Full-text search across published posts
- Comments on posts (authenticated users)
- Pagination and sorting on all list endpoints
- Public read access, authenticated write access
- ADMIN role for category management

## Tech Stack
- Java 17
- Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Lombok

## Setup

1. Create PostgreSQL database:
```sql
CREATE DATABASE blogapi;
```

2. Update `src/main/resources/application.properties` with your credentials.

3. Run:
```bash
mvn spring-boot:run
```

## API Endpoints

### Auth
| Method | Endpoint | Access |
|--------|----------|--------|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |

### Posts
| Method | Endpoint | Access |
|--------|----------|--------|
| GET | /api/posts | Public |
| GET | /api/posts?search=keyword | Public |
| GET | /api/posts?categoryId=1 | Public |
| GET | /api/posts/{slug} | Public |
| GET | /api/posts/me | Authenticated |
| POST | /api/posts | Authenticated |
| PUT | /api/posts/{id} | Author or Admin |
| DELETE | /api/posts/{id} | Author or Admin |

### Categories
| Method | Endpoint | Access |
|--------|----------|--------|
| GET | /api/categories | Public |
| GET | /api/categories/{slug} | Public |
| POST | /api/categories | Admin only |
| PUT | /api/categories/{id} | Admin only |
| DELETE | /api/categories/{id} | Admin only |

### Comments
| Method | Endpoint | Access |
|--------|----------|--------|
| GET | /api/posts/{postId}/comments | Public |
| POST | /api/posts/{postId}/comments | Authenticated |
| PUT | /api/comments/{id} | Author only |
| DELETE | /api/comments/{id} | Author only |

## Post Status Flow
```
DRAFT → PUBLISHED → ARCHIVED
```

## Example

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"johndoe","email":"john@example.com","password":"secret123"}'

# Create a post
curl -X POST http://localhost:8080/api/posts \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "My First Blog Post",
    "content": "Hello, world! This is my first post.",
    "excerpt": "A short intro",
    "status": "PUBLISHED",
    "categoryId": 1,
    "tags": ["spring", "java", "backend"]
  }'

# Search posts
curl "http://localhost:8080/api/posts?search=spring&page=0&size=5"
```
