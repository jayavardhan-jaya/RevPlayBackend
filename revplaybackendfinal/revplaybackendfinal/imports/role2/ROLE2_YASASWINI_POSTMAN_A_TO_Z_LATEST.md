# RevPlay Role 2 - Final Postman Endpoints (Latest)

Base URL:
`http://localhost:8080`

Auth (after Role-1 JWT integration):
`Authorization: Bearer <jwt-token>`

Notes:
- Create endpoints return `201 Created`
- Album and Podcast delete are soft delete now
- Song delete is soft delete
- File uploads use `multipart/form-data`
- Songs and podcast episodes require valid audio extensions
- `POST /api/v1/songs/{songId}/genres` is additive (adds new genres, keeps existing)
- `PUT /api/v1/songs/{songId}/genres` replaces all genres
- Deletion audit events are published by Role-2 services (Role-5/Role-4 can consume listeners later)

## Recommended Test Order (One By One)
1. `POST /api/v1/artists`
2. `GET /api/v1/artists/{artistId}`
3. `PUT /api/v1/artists/{artistId}`
4. `GET /api/v1/artists/{artistId}/summary`
5. `POST /api/v1/artists/{artistId}/social-links`
6. `GET /api/v1/artists/{artistId}/social-links`
7. `POST /api/v1/podcast-categories`
8. `GET /api/v1/podcast-categories`
9. `POST /api/v1/albums` (artist derived from JWT context)
10. `GET /api/v1/albums/{albumId}`
11. `GET /api/v1/artists/{artistId}/albums?page=0&size=10`
12. `POST /api/v1/podcasts` (artist derived from JWT context)
13. `GET /api/v1/podcasts/{podcastId}`
14. `GET /api/v1/artists/{artistId}/podcasts?page=0&size=10`
15. `POST /api/v1/songs` (multipart, artist derived from JWT context)
16. `GET /api/v1/songs/{songId}`
17. `GET /api/v1/artists/{artistId}/songs?page=0&size=10`
18. `PUT /api/v1/songs/{songId}`
19. `PATCH /api/v1/songs/{songId}/visibility`
20. `PUT /api/v1/songs/{songId}/audio` (multipart)
21. `PUT /api/v1/albums/{albumId}/songs/{songId}`
22. `DELETE /api/v1/albums/{albumId}/songs/{songId}`
23. `POST /api/v1/songs/{songId}/genres` (additive)
24. `PUT /api/v1/songs/{songId}/genres` (replace)
25. `POST /api/v1/podcasts/{podcastId}/episodes` (multipart)
26. `GET /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
27. `GET /api/v1/podcasts/{podcastId}/episodes?page=0&size=10`
28. `PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
29. `PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}/audio` (multipart)
30. `GET /api/v1/podcasts/recommended?page=0&size=10`
31. `DELETE /api/v1/songs/{songId}`
32. `DELETE /api/v1/albums/{albumId}` (soft delete)
33. `DELETE /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
34. `DELETE /api/v1/podcasts/{podcastId}` (soft delete)

## Endpoint List (Final)

### Artists
1. `POST /api/v1/artists`
2. `PUT /api/v1/artists/{artistId}`
3. `GET /api/v1/artists/{artistId}`
4. `PATCH /api/v1/artists/{artistId}/verify`
5. `GET /api/v1/artists/{artistId}/summary`
6. `GET /api/v1/artists/{artistId}/songs?page=0&size=10`
7. `GET /api/v1/artists/{artistId}/albums?page=0&size=10`
8. `GET /api/v1/artists/{artistId}/podcasts?page=0&size=10`

### Artist Social Links
1. `POST /api/v1/artists/{artistId}/social-links`
2. `GET /api/v1/artists/{artistId}/social-links`
3. `PUT /api/v1/artists/{artistId}/social-links/{linkId}`
4. `DELETE /api/v1/artists/{artistId}/social-links/{linkId}`

### Albums
1. `POST /api/v1/albums`
2. `PUT /api/v1/albums/{albumId}`
3. `GET /api/v1/albums/{albumId}`
4. `DELETE /api/v1/albums/{albumId}` (soft delete)
5. `PUT /api/v1/albums/{albumId}/songs/{songId}`
6. `DELETE /api/v1/albums/{albumId}/songs/{songId}`

### Songs
1. `POST /api/v1/songs` (multipart)
2. `PUT /api/v1/songs/{songId}`
3. `GET /api/v1/songs/{songId}`
4. `DELETE /api/v1/songs/{songId}` (soft delete)
5. `PATCH /api/v1/songs/{songId}/visibility`
6. `PUT /api/v1/songs/{songId}/audio` (multipart)
7. `POST /api/v1/songs/{songId}/genres` (additive)
8. `PUT /api/v1/songs/{songId}/genres` (replace)

### Podcast Categories
1. `POST /api/v1/podcast-categories`
2. `GET /api/v1/podcast-categories`

### Podcasts
1. `POST /api/v1/podcasts`
2. `PUT /api/v1/podcasts/{podcastId}`
3. `GET /api/v1/podcasts/{podcastId}`
4. `DELETE /api/v1/podcasts/{podcastId}` (soft delete)
5. `GET /api/v1/podcasts/recommended?page=0&size=10`

### Podcast Episodes
1. `POST /api/v1/podcasts/{podcastId}/episodes` (multipart)
2. `PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
3. `GET /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
4. `DELETE /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
5. `GET /api/v1/podcasts/{podcastId}/episodes?page=0&size=10`
6. `PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}/audio` (multipart)

### Files (Stream / Fetch)
1. `GET /api/v1/files/songs/{fileName}`
2. `GET /api/v1/files/podcasts/{fileName}`
3. `GET /api/v1/files/images/{fileName}`

## Important Validation Notes
- Songs: `.mp3`, `.wav`, `.flac`
- Podcast episodes: `.mp3`, `.aac`
- Images (manual/local URL serving): `.jpg`, `.jpeg`, `.png`
- Duplicate social platform per artist is blocked
- Duplicate active song title in same album is blocked
- Song/episode duration must be positive and within allowed max
- Song `albumId` must belong to same artist
- Episode nested route integrity is validated (`podcastId` must match `episodeId`)

## Create Payload Contract Change (Latest)
- `artistId` is now derived from authenticated user context (JWT principal) for create APIs.
- Do not send `artistId` in create payloads for:
  - `POST /api/v1/albums`
  - `POST /api/v1/podcasts`
  - `POST /api/v1/songs` (`metadata` part)

## Validation Error Response Examples
### 1. Duplicate social platform (`409 Conflict`)
```json
{
  "success": false,
  "message": "Social platform already exists for this artist",
  "errors": [],
  "timestamp": "2026-02-24T13:20:00"
}
```

### 2. Invalid duration / duration limit (`400 Bad Request`)
```json
{
  "success": false,
  "message": "song duration exceeds allowed limit",
  "errors": [],
  "timestamp": "2026-02-24T13:20:00"
}
```

### 3. Duplicate song title in album (`400 Bad Request`)
```json
{
  "success": false,
  "message": "Duplicate song title exists in album",
  "errors": [],
  "timestamp": "2026-02-24T13:20:00"
}
```

### 4. Unsupported file type (`400 Bad Request`)
```json
{
  "success": false,
  "message": "Unsupported file type",
  "errors": [],
  "timestamp": "2026-02-24T13:20:00"
}
```
