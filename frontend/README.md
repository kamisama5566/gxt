# Guangxi Travel Frontend

Vue 3 client for the Guangxi Travel application.

## Requirements

- Node.js 20+
- npm
- Backend API running at `http://localhost:8080`

## Development

```powershell
npm install
npm run dev
```

Vite proxies `/api` requests to the local backend.

## Production Build

```powershell
npm run build
```

Generated files are written to `dist/` and are not committed.

## Source Layout

- `src/admin/` - Administration views and layout
- `src/components/` - Shared user-facing components
- `src/views/` - Route-level pages
- `src/router/` - Vue Router configuration
- `src/utils/` - Authentication and cache helpers
- `src/GuangxiMap/` - Guangxi geographic data
- `public/` - Static images, icons, and videos
