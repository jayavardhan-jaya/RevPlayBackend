# Role 2 (Yasaswini) - Postman A to Z Testing Guide

Base URL:
`http://localhost:8080`

Auth (after Role-1 merge):
`Authorization: Bearer <jwt-token>`

Important:
- `artistId` is derived from JWT/auth context for create APIs.
- Do **not** send `artistId` in create payloads for albums, songs, podcasts.
- Songs/podcast episode uploads use `multipart/form-data`.
- Images are currently used via URL (`/api/v1/files/images/{fileName}`) after placing image file in `uploads/images`.

## 1. Postman Setup (Common for all secured endpoints)
1. Open Postman.
2. Create a collection (optional): `RevPlay Role2 - Yasaswini`.
3. In each secured request, go to `Headers`.
4. Add:
   - `Authorization` : `Bearer <your-jwt-token>`
5. For JSON APIs, set `Content-Type: application/json` (Postman usually auto-adds).

## 2. How to Select Files in Postman (Songs / Podcast Episodes)
Use this for multipart endpoints.

1. Open endpoint (example `POST /api/v1/songs`)
2. Click `Body`
3. Select `form-data`
4. Add row 1:
   - Key: `metadata`
   - Type: `Text`
   - Value: JSON (single line or formatted JSON text)
5. Add row 2:
   - Key: `file`
   - Type: `File`
   - Click `Select Files`
   - Browse your laptop (Downloads / Music / any folder)
   - Select the audio file
6. Click `Send`

Postman will upload from your local storage.
Backend will automatically save into project folder:
- `uploads/songs`
- `uploads/podcasts`

## 3. How to Use Images (Current Flow)
Image upload endpoint is not used in this flow. Use URL string.

1. Download image from Chrome
2. Save/copy image into project folder:
   - `uploads/images`
3. In request JSON, pass image URL:
   - `/api/v1/files/images/your-image-name.jpg`

Example:
- Local file path: `uploads/images/banner1.jpg`
- JSON value: `"/api/v1/files/images/banner1.jpg"`

## 4. Recommended Test Order (A to Z)
1. Create Artist
2. Get Artist
3. Update Artist
4. Artist Summary
5. Add Social Link
6. List Social Links
7. Create Podcast Category
8. List Podcast Categories
9. Create Album
10. Get Album
11. List Artist Albums
12. Create Podcast
13. Get Podcast
14. List Artist Podcasts
15. Upload Song
16. Get Song
17. List Artist Songs
18. Update Song
19. Update Song Visibility
20. Replace Song Audio
21. Add Song to Album
22. Remove Song from Album
23. Assign/Replace Song Genres (requires `genres` data from Role-3)
24. Upload Podcast Episode
25. Get Podcast Episode
26. List Podcast Episodes
27. Update Podcast Episode
28. Replace Podcast Episode Audio
29. Recommended Podcasts
30. Delete Song (soft delete)
31. Delete Album (soft delete)
32. Delete Podcast Episode
33. Delete Podcast (soft delete)

## 5. Exact Endpoints + What to Send

### A. Artist
#### 1) Create Artist
`POST /api/v1/artists`

Body (JSON):
```json
{
  "displayName": "Yasaswini Music",
  "bio": "Independent artist and podcaster",
  "bannerImageUrl": "/api/v1/files/images/yasaswini-banner.jpg",
  "artistType": "BOTH"
}
```

#### 2) Update Artist
`PUT /api/v1/artists/{artistId}`
```json
{
  "displayName": "Yasaswini Official",
  "bio": "Updated artist bio",
  "bannerImageUrl": "/api/v1/files/images/yasaswini-banner-2.jpg",
  "artistType": "BOTH"
}
```

#### 3) Get Artist
`GET /api/v1/artists/{artistId}`

#### 4) Artist Summary
`GET /api/v1/artists/{artistId}/summary`

### B. Social Links
#### 5) Add Social Link
`POST /api/v1/artists/{artistId}/social-links`
```json
{
  "platform": "INSTAGRAM",
  "url": "https://instagram.com/yasaswini"
}
```

#### 6) List Social Links
`GET /api/v1/artists/{artistId}/social-links`

#### 7) Update Social Link
`PUT /api/v1/artists/{artistId}/social-links/{linkId}`
```json
{
  "platform": "YOUTUBE",
  "url": "https://youtube.com/@yasaswini"
}
```

#### 8) Delete Social Link
`DELETE /api/v1/artists/{artistId}/social-links/{linkId}`

### C. Podcast Categories
#### 9) Create Podcast Category
`POST /api/v1/podcast-categories`
```json
{
  "name": "Music Talk",
  "description": "Discussions on music and creativity"
}
```

#### 10) List Podcast Categories
`GET /api/v1/podcast-categories`

### D. Albums
#### 11) Create Album (artistId auto-derived from auth)
`POST /api/v1/albums`
```json
{
  "title": "First Album",
  "description": "My debut album",
  "coverArtUrl": "/api/v1/files/images/album-cover-1.jpg",
  "releaseDate": "2026-02-24"
}
```

#### 12) Update Album
`PUT /api/v1/albums/{albumId}`
```json
{
  "title": "First Album (Updated)",
  "description": "Updated album description",
  "coverArtUrl": "/api/v1/files/images/album-cover-2.jpg",
  "releaseDate": "2026-02-24"
}
```

#### 13) Get Album
`GET /api/v1/albums/{albumId}`

#### 14) List Artist Albums
`GET /api/v1/artists/{artistId}/albums?page=0&size=10`

#### 15) Delete Album (soft delete)
`DELETE /api/v1/albums/{albumId}`

### E. Songs (Multipart Upload)
#### 16) Create Song (artistId auto-derived from auth)
`POST /api/v1/songs`

Body -> `form-data`
- `metadata` (Text):
```json
{
  "albumId": null,
  "title": "My First Song",
  "durationSeconds": 240,
  "visibility": "PUBLIC",
  "releaseDate": "2026-02-24"
}
```
- `file` (File): select `.mp3` / `.wav` / `.flac`

#### 17) Get Song
`GET /api/v1/songs/{songId}`

#### 18) List Artist Songs
`GET /api/v1/artists/{artistId}/songs?page=0&size=10`

#### 19) Update Song
`PUT /api/v1/songs/{songId}`
```json
{
  "title": "My First Song (Updated)",
  "durationSeconds": 245,
  "albumId": 1,
  "releaseDate": "2026-02-24"
}
```

#### 20) Update Song Visibility
`PATCH /api/v1/songs/{songId}/visibility`
```json
{
  "visibility": "UNLISTED",
  "isActive": true
}
```

#### 21) Replace Song Audio
`PUT /api/v1/songs/{songId}/audio`

Body -> `form-data`
- `file` (File): select replacement audio file

#### 22) Delete Song (soft delete)
`DELETE /api/v1/songs/{songId}`

### F. Album <-> Song Mapping
#### 23) Add Song to Album
`PUT /api/v1/albums/{albumId}/songs/{songId}`

#### 24) Remove Song from Album
`DELETE /api/v1/albums/{albumId}/songs/{songId}`

### G. Song Genres (Role-3 genres data required)
#### 25) Replace Song Genres
`PUT /api/v1/songs/{songId}/genres`
```json
{
  "genreIds": [1, 2]
}
```

### H. Podcasts
#### 26) Create Podcast (artistId auto-derived from auth)
`POST /api/v1/podcasts`
```json
{
  "categoryId": 1,
  "title": "Yasaswini Podcast",
  "description": "Conversations and stories",
  "coverImageUrl": "/api/v1/files/images/podcast-cover-1.jpg",
  "visibility": "PUBLIC"
}
```

#### 27) Update Podcast
`PUT /api/v1/podcasts/{podcastId}`
```json
{
  "categoryId": 1,
  "title": "Yasaswini Podcast Updated",
  "description": "Updated description",
  "coverImageUrl": "/api/v1/files/images/podcast-cover-2.jpg",
  "visibility": "PUBLIC"
}
```

#### 28) Get Podcast
`GET /api/v1/podcasts/{podcastId}`

#### 29) List Artist Podcasts
`GET /api/v1/artists/{artistId}/podcasts?page=0&size=10`

#### 30) Recommended Podcasts
`GET /api/v1/podcasts/recommended?page=0&size=10`

#### 31) Delete Podcast (soft delete)
`DELETE /api/v1/podcasts/{podcastId}`

### I. Podcast Episodes (Multipart Upload)
#### 32) Create Podcast Episode
`POST /api/v1/podcasts/{podcastId}/episodes`

Body -> `form-data`
- `metadata` (Text):
```json
{
  "title": "Episode 1",
  "durationSeconds": 1800,
  "releaseDate": "2026-02-24"
}
```
- `file` (File): select `.mp3` / `.aac`

#### 33) Get Podcast Episode
`GET /api/v1/podcasts/{podcastId}/episodes/{episodeId}`

#### 34) List Podcast Episodes
`GET /api/v1/podcasts/{podcastId}/episodes?page=0&size=10`

#### 35) Update Podcast Episode
`PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}`
```json
{
  "title": "Episode 1 Updated",
  "durationSeconds": 1850,
  "releaseDate": "2026-02-24"
}
```

#### 36) Replace Podcast Episode Audio
`PUT /api/v1/podcasts/{podcastId}/episodes/{episodeId}/audio`

Body -> `form-data`
- `file` (File): select replacement `.mp3` / `.aac`

#### 37) Delete Podcast Episode
`DELETE /api/v1/podcasts/{podcastId}/episodes/{episodeId}`

### J. File Streaming / Playback URLs
1. `GET /api/v1/files/songs/{fileName}`
2. `GET /api/v1/files/podcasts/{fileName}`
3. `GET /api/v1/files/images/{fileName}`

These URLs are what frontend/audio player will use.

## 6. Common Errors (What they mean)
1. `401 Unauthorized`
- Missing/invalid JWT token

2. `404 Artist profile not found`
- Logged-in user does not have artist profile yet

3. `400 Unsupported file type`
- Wrong extension for song/episode/image

4. `400 Duplicate song title exists in album`
- Same active title already exists in that album

5. `409 Social platform already exists for this artist`
- Tried to add duplicate Instagram/Twitter/etc.

6. `400 ... duration exceeds allowed limit`
- Duration too high

## 7. Quick File Selection Reminder (Postman)
For songs/episodes:
- `Body` -> `form-data`
- `metadata` = Text (JSON)
- `file` = File -> `Select Files` -> choose local file from your laptop

You do **not** type file path manually in JSON for song/episode uploads.
