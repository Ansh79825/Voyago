# Voyago — Full-Stack Travel & Booking Platform

[![Live Demo](https://img.shields.io/badge/Live%20Demo-GitHub%20Pages-0D1B3E?style=for-the-badge&logo=githubpages&logoColor=white)](https://ansh79825.github.io/Voyago/)
[![Download APK](https://img.shields.io/badge/Download-Android%20APK-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Ansh79825/Voyago/releases/latest/download/Voyago-debug.apk)
[![Android CI](https://github.com/Ansh79825/Voyago/actions/workflows/android-build.yml/badge.svg)](https://github.com/Ansh79825/Voyago/actions/workflows/android-build.yml)
[![Full Stack](https://img.shields.io/badge/Stack-Kotlin%20%7C%20Express%20%7C%20SQLite%20%7C%20JWT-059669?style=for-the-badge)](#architecture)

An original, clean-room **full-stack travel & booking platform** featuring a native **Android app (Kotlin + Jetpack Compose)**, a **Node.js + Express + SQLite + JWT backend API (`/backend`)**, Docker deployment files, **AI Trip Planning**, and an interactive **GitHub Pages Live Demo**.

## Live Demo & Downloads
- **🌐 Live Interactive Demo:** [https://ansh79825.github.io/Voyago/](https://ansh79825.github.io/Voyago/)
- **📦 Direct Android APK Download:** [Voyago-debug.apk (Latest Release)](https://github.com/Ansh79825/Voyago/releases/latest/download/Voyago-debug.apk)
- **⚙️ Releases & CI:** [GitHub Releases](https://github.com/Ansh79825/Voyago/releases) · [GitHub Actions](https://github.com/Ansh79825/Voyago/actions)

## Architecture
- **Android Frontend (`app/`):** Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM, Hilt DI (`2.59.2` + KSP `2.3.6`), Room Database (`2.8.4` offline cache), Retrofit 2 + OkHttp 4 (JWT Bearer Interceptor), DataStore Session Store
- **Backend API (`backend/`):** Node.js 22, Express 4, SQLite (`sql.js` — pure JS, zero native build errors!), `bcryptjs` password hashing, `jsonwebtoken` (JWT Auth), rate limiting, server-authoritative booking pricing/promo calculation & optional **Gemini (`gemini-4-hydrogen`)** AI Trip Planner proxy
- **Web Demo (`docs/`):** Interactive browser preview deployed via GitHub Pages

## Backend REST API Endpoints
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/health` | Public | Server, DB & AI status |
| `POST` | `/api/v1/auth/register` | Public | Create account (returns JWT + user) |
| `POST` | `/api/v1/auth/login` | Public | Sign in (returns JWT + points/tier) |
| `GET` | `/api/v1/auth/me` | JWT | Current profile & loyalty tier |
| `GET` | `/api/v1/listings` | Public | Search/filter/sort Stays, Flights, Cars, Packages, Activities |
| `GET` | `/api/v1/listings/:id` | Public | Details, room/fare options & reviews |
| `POST` | `/api/v1/listings/:id/reviews` | JWT | Add review & auto-recalculate rating |
| `GET` | `/api/v1/bookings` | JWT | Fetch user's booked trips |
| `POST` | `/api/v1/bookings` | JWT | Create booking (server-side price, promo `VOYAGO15`, 12% tax & PNR) |
| `PATCH` | `/api/v1/bookings/:pnr/cancel` | JWT | Cancel upcoming booking |
| `GET/POST/DELETE` | `/api/v1/wishlist/:listingId` | JWT | Sync saved wishlist |
| `POST` | `/api/v1/ai/plan-trip` | Public | Generate 3-day itinerary (Gemini or smart fallback) |

## Running the Backend Locally
```bash
cd backend
cp .env.example .env
# Optional: set GEMINI_API_KEY and a strong JWT_SECRET in .env
npm install
npm start
# Server runs at http://localhost:8080
```
Or with **Docker**:
```bash
cd backend
docker compose up --build
```
Then deploy behind HTTPS (Railway / Render / Cloud Run), open **Voyago Android App → Rewards → Full-Stack Account & Backend API**, paste your HTTPS URL, and register or sign in!

> *Clean-room original project (`Voyago`) built for educational & portfolio use. No third-party app APKs, proprietary assets, or trademarks were extracted or reused.*
