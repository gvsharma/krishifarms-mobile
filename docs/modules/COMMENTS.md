# Universal Comments — Android Integration

Embed org-scoped comments on any entity detail screen. Backend: `GET/POST /api/v1/comments` (platform module).

## Permissions

| Mobile | Backend alias | UI |
|--------|---------------|-----|
| `COMMENT_VIEW` | `comments:read` | Show thread |
| `COMMENT_CREATE` | `comments:create` | Composer |

Declared in `core/security/rbac/Permission.kt`. All field roles (Owner, Manager, Supervisor, Agent, Driver) receive comment permissions per server catalog.

## Package layout

```
feature/comments/
├── data/CommentApi.kt
├── data/repository/CommentRepositoryImpl.kt
├── domain/model/Comment.kt
├── domain/repository/CommentRepository.kt
├── presentation/CommentThread.kt
├── presentation/CommentViewModel.kt
└── di/CommentsModule.kt
```

## Embed on a detail screen

```kotlin
CommentThread(
    entityType = "farmer",   // lowercase — matches backend entity_comments.entity_type
    entityId = farmer.id,
)
```

**First integration:** `FarmerDetailScreen` (`entity_type = "farmer"`).

## Device accountability

`DeviceHeadersInterceptor` sends `X-Device-Id` (DataStore UUID) and `X-Client-Type: mobile` on every API call. Server stores these on new comments.

## API contract

**List:** `GET /comments?entity_type=farmer&entity_id={uuid}&page=1&page_size=50`

**Create:** `POST /comments` body `{ "entity_type", "entity_id", "body" }`

Response envelope: `ApiResponse<T>` (`success`, `data`).

## M2 follow-ups

- Offline comment queue + sync handler
- Tag chips (`TAG_VIEW` / `TAG_MANAGE`) beside thread
- Embed on procurement, expense, work order detail screens
- Telugu `body_te` composer toggle
