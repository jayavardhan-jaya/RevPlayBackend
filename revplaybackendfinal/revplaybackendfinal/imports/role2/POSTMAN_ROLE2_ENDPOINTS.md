# RevPlay Role 2 - Postman Endpoints

Base URL:
`http://localhost:8080`

Required auth header (after Role-1 JWT integration):
`Authorization: Bearer <jwt-token>`

Role-2 standalone header fallback was removed for security hardening.

Pagination parameters (optional for list endpoints):
`page`, `size`, `sort`

## Recommended Test Order (One By One)
1. Create artist -> `POST /api/v1/artists`
2. Get artist -> `GET /api/v1/artists/{artistId}`
3. Update artist -> `PUT /api/v1/artists/{artistId}`
4. Artist summary -> `GET /api/v1/artists/{artistId}/summary`
5. Add social link -> `POST /api/v1/artists/{artistId}/social-links`
6. List social links -> `GET /api/v1/artists/{artistId}/social-links`
7. Create podcast category -> `POST /api/v1/podcast-categories`
8. List podcast categories -> `GET /api/v1/podcast-categories`
9. Create album -> `POST /api/v1/albums`
10. Get album -> `GET /api/v1/albums/{albumId}`
11. List artist albums -> `GET /api/v1/artists/{artistId}/albums?page=0&size=5`
12. Create podcast -> `POST /api/v1/podcasts`
13. Get podcast -> `GET /api/v1/podcasts/{podcastId}`
14. List artist podcasts -> `GET /api/v1/artists/{artistId}/podcasts?page=0&size=5`
15. Upload song -> `POST /api/v1/songs` (multipart)
16. Get song -> `GET /api/v1/songs/{songId}`
17. List artist songs -> `GET /api/v1/artists/{artistId}/songs?page=0&size=5`
18. Update song -> `PUT /api/v1/songs/{songId}`
19. Update song visibility -> `PATCH /api/v1/songs/{songId}/visibility`
20. Replace song audio -> `PUT /api/v1/songs/{songId}/audio`
21. Add song to album -> `PUT /api/v1/albums/{albumId}/songs/{songId}`
22. Remove song from album -> `DELETE /api/v1/albums/{albumId}/songs/{songId}`
23. Assign song genres -> `PUT /api/v1/songs/{songId}/genres` (requires Role-3 genres data)
24. Upload podcast episode -> `POST /api/v1/podcasts/{podcastId}/episodes` (multipart)
25. Get podcast episode -> `GET /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
26. List podcast episodes -> `GET /api/v1/podcasts/{podcastId}/episodes?page=0&size=5`
27. Update podcast episode -> `PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
28. Replace podcast episode audio -> `PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}/audio`
29. Recommended podcasts -> `GET /api/v1/podcasts/recommended?page=0&size=5`
30. File URLs (stream) -> `GET /api/v1/files/songs/{fileName}`, `GET /api/v1/files/podcasts/{fileName}`, `GET /api/v1/files/images/{fileName}`
31. Soft delete song -> `DELETE /api/v1/songs/{songId}`
32. Delete episode -> `DELETE /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
33. Delete podcast -> `DELETE /api/v1/podcasts/{podcastId}`
34. Delete social link -> `DELETE /api/v1/artists/{artistId}/social-links/{linkId}`
35. Delete album -> `DELETE /api/v1/albums/{albumId}` (only if no songs in album)
36. Admin verify artist (optional admin check) -> `PATCH /api/v1/artists/{artistId}/verify`

## Artist
Note:
`profile_picture_url` is owned by Role-1 (`user_profiles` table). Role-2 artist APIs manage artist metadata + `bannerImageUrl`.

1. `POST /api/v1/artists`
Body:
```json
{
  "displayName": "My Artist",
  "bio": "About me",
  "bannerImageUrl": "/api/v1/files/images/sample-banner.jpg",
  "artistType": "MUSIC"
}
```
2. `PUT /api/v1/artists/{artistId}`
Body:
```json
{
  "displayName": "Updated Artist",
  "bio": "Updated bio",
  "bannerImageUrl": "/api/v1/files/images/sample-banner.jpg",
  "artistType": "MUSIC"
}
```
3. `GET /api/v1/artists/{artistId}`
4. `PATCH /api/v1/artists/{artistId}/verify` (ADMIN only)
Body:
```json
{
  "verified": true
}
```
5. `GET /api/v1/artists/{artistId}/summary`

## Artist Social Links
1. `POST /api/v1/artists/{artistId}/social-links`
Body:
```json
{
  "platform": "INSTAGRAM",
  "url": "https://instagram.com/artist"
}
```
2. `GET /api/v1/artists/{artistId}/social-links`
3. `PUT /api/v1/artists/{artistId}/social-links/{linkId}`
Body:
```json
{
  "platform": "INSTAGRAM",
  "url": "https://instagram.com/artist-updated"
}
```
4. `DELETE /api/v1/artists/{artistId}/social-links/{linkId}`

## Album
1. `POST /api/v1/albums`
Body:
```json
{
  "artistId": 1,
  "title": "My Album",
  "description": "Album description",
  "coverImageUrl": "/api/v1/files/images/album.jpg",
  "releaseDate": "2025-01-01"
}
```
2. `PUT /api/v1/albums/{albumId}`
Body:
```json
{
  "title": "Updated Album",
  "description": "Updated description",
  "coverImageUrl": "/api/v1/files/images/album.jpg",
  "releaseDate": "2025-01-10"
}
```
3. `GET /api/v1/albums/{albumId}`
4. `DELETE /api/v1/albums/{albumId}`
5. `GET /api/v1/artists/{artistId}/albums?page=0&size=10&sort=createdAt,desc`
6. `PUT /api/v1/albums/{albumId}/songs/{songId}`
7. `DELETE /api/v1/albums/{albumId}/songs/{songId}`

## Song
1. `POST /api/v1/songs` (multipart/form-data)
Key `metadata` (type: text, value is JSON)
```json
{
  "artistId": 1,
  "albumId": 1,
  "title": "My Song",
  "durationSeconds": 210,
  "visibility": "PUBLIC",
  "releaseDate": "2025-01-01"
}
```
Key `file` (type: file) -> choose `.mp3` or `.wav`
2. `PUT /api/v1/songs/{songId}`
Body:
```json
{
  "title": "Updated Song",
  "durationSeconds": 220,
  "albumId": 1,
  "releaseDate": "2025-01-05"
}
```
3. `GET /api/v1/songs/{songId}`
4. `DELETE /api/v1/songs/{songId}` (soft delete)
5. `GET /api/v1/artists/{artistId}/songs?page=0&size=10&sort=createdAt,desc`
6. `PATCH /api/v1/songs/{songId}/visibility`
Body:
```json
{
  "visibility": "PUBLIC",
  "isActive": true
}
```
7. `PUT /api/v1/songs/{songId}/audio` (multipart/form-data)
Key `file` (type: file) -> choose `.mp3` or `.wav`

## Song Genres
1. `PUT /api/v1/songs/{songId}/genres`
Body:
```json
{
  "genreIds": [1, 2, 3]
}
```

## Podcast Categories
1. `POST /api/v1/podcast-categories`
Body:
```json
{
  "name": "Business"
}
```
2. `GET /api/v1/podcast-categories`

## Podcast
1. `POST /api/v1/podcasts`
Body:
```json
{
  "artistId": 1,
  "categoryId": 1,
  "title": "My Podcast",
  "description": "Podcast description",
  "coverImageUrl": "/api/v1/files/images/podcast.jpg",
  "visibility": "PUBLIC"
}
```
2. `PUT /api/v1/podcasts/{podcastId}`
Body:
```json
{
  "categoryId": 1,
  "title": "Updated Podcast",
  "description": "Updated description",
  "coverImageUrl": "/api/v1/files/images/podcast.jpg",
  "visibility": "PUBLIC"
}
```
3. `GET /api/v1/podcasts/{podcastId}`
4. `DELETE /api/v1/podcasts/{podcastId}`
5. `GET /api/v1/artists/{artistId}/podcasts?page=0&size=10&sort=createdAt,desc`
6. `GET /api/v1/podcasts/recommended?page=0&size=10`

## Podcast Episodes
1. `POST /api/v1/podcasts/{podcastId}/episodes` (multipart/form-data)
Key `metadata` (type: text, value is JSON)
```json
{
  "title": "Episode 1",
  "durationSeconds": 1800,
  "releaseDate": "2025-01-01"
}
```
Key `file` (type: file) -> choose `.mp3` or `.wav`
2. `PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
Body:
```json
{
  "title": "Updated Episode",
  "durationSeconds": 1900,
  "releaseDate": "2025-01-02"
}
```
3. `GET /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
4. `DELETE /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
5. `GET /api/v1/podcasts/{podcastId}/episodes?page=0&size=10&sort=releaseDate,desc`
6. `PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}/audio` (multipart/form-data)
Key `file` (type: file) -> choose `.mp3` or `.wav`

## Files
1. `GET /api/v1/files/songs/{fileName}`
2. `GET /api/v1/files/podcasts/{fileName}`
3. `GET /api/v1/files/images/{fileName}`
