# Role-2 File/Image Upload Endpoints

## 1. Upload Image (multipart)
- Method: `POST`
- URL: `http://localhost:8080/api/v1/files/images`
- Body type: `form-data`
- Key: `file` (type: File)
- Allowed extensions: `.jpg`, `.jpeg`, `.png`

### Postman steps
1. Open Postman and create a `POST` request.
2. Enter URL: `http://localhost:8080/api/v1/files/images`
3. Go to `Body` -> `form-data`.
4. Add key `file`, change type to `File`, and choose an image (`.jpg/.jpeg/.png`).
5. Click `Send`.
6. Copy `data.imageUrl` from response.

### Expected success response
```json
{
  "success": true,
  "message": "Image uploaded successfully",
  "data": {
    "fileName": "uuid-value.jpg",
    "imageUrl": "/api/v1/files/images/uuid-value.jpg"
  }
}
```

### Validation error example
- If extension is not allowed (`.gif`, `.webp`, etc.), API returns `BadRequestException`.

## 2. View Uploaded Image
- Method: `GET`
- URL: `http://localhost:8080/api/v1/files/images/{fileName}`
- Example: `http://localhost:8080/api/v1/files/images/uuid-value.jpg`
- Returns image with proper `Content-Type` (`image/jpeg` or `image/png`).

## 3. Where to use uploaded `imageUrl`

Use returned `imageUrl` directly in these request fields:
- Artist: `bannerImageUrl`
- Album: `coverArtUrl`
- Podcast: `coverImageUrl`

Example value:
- `/api/v1/files/images/uuid-value.jpg`

## 4. Swagger UI usage
1. Open Swagger UI: `http://localhost:8080/swagger-ui/index.html`
2. Expand `Files` tag.
3. Select `POST /api/v1/files/images`.
4. Click `Try it out`.
5. Choose file in `file` field and execute.
6. Use returned `imageUrl` in Artist/Album/Podcast create or update APIs.

