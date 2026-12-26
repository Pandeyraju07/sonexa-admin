# Sonexa Web

Web client for the Sonexa music platform, built with React and TypeScript. It has home, search, library, live events and profile pages, playlists, a queue and a full-screen player.

It uses the REST API in [sonexa-backend](https://github.com/Pandeyraju07/sonexa-backend).

## Tech stack

React 19, TypeScript, Vite, Tailwind CSS, TanStack Query, React Router, Axios

## Run locally

```bash
npm install
npm run dev
```

The app calls `http://localhost:8080/api/v1` by default. To use another API, create `.env.local`:

```properties
VITE_API_BASE_URL=https://your-api.example.com/api/v1
```

## Scripts

| Command | Purpose |
| --- | --- |
| `npm run dev` | Start the development server |
| `npm run build` | Type-check and build for production |
| `npm run lint` | Run the linter |
