<div align="center">

<img src="backend/logo.png" alt="SAKANAK logo" width="120"/>

# SAKANAK

**Bed-level student housing for Egyptian universities**

Students find and book a single bed near campus. Owners publish verified listings and track occupancy.
An AI assistant finds listings from questions in Egyptian Arabic, formal Arabic or English.

![Backend](https://img.shields.io/badge/backend-TypeScript%20%C2%B7%20Express%205-14283F)
![AI](https://img.shields.io/badge/AI-FastAPI%20%C2%B7%20E5%20%C2%B7%20ChromaDB-2B8C87)
![Android](https://img.shields.io/badge/android-Kotlin%20%C2%B7%20Compose-14283F)
![Web](https://img.shields.io/badge/web-React%2018%20%C2%B7%20Vite-2B8C87)

Software Engineering Project · Faculty of Computers & Information, Damanhour University

</div>

---

## Contents

- [What is SAKANAK?](#what-is-sakanak)
- [Features](#features)
- [System architecture](#system-architecture)
- [Repositories](#repositories)
- [Tech stack](#tech-stack)
- [How a booking works](#how-a-booking-works)
- [The AI assistant](#the-ai-assistant)
- [Getting started](#getting-started)
- [API overview](#api-overview)
- [Security](#security)
- [Testing](#testing)
- [Known issues](#known-issues)
- [Roadmap](#roadmap)
- [Documentation](#documentation)
- [Team](#team)

---

## What is SAKANAK?

Shared student housing in Egypt is rented bed by bed, but it is usually advertised flat by flat, through informal channels and without verification. A student cannot see which bed is free, and two students can end up promised the same place.

SAKANAK makes the **bed** the unit of data. A property has rooms, a room has beds, and every bed has its own price, status and tenant. A student requests one bed for a move-in date and a stay of 3, 6, 9 or 12 months. The owner approves one request, the bed is held for that student only, and the address and phone number are revealed to that student only.

Three roles use the system:

| Role | What they do |
|---|---|
| 🎓 **Student** | Explores and filters listings, asks the AI assistant, saves favourites, requests a bed, follows bookings, joins roommate groups |
| 🏠 **Owner** | Builds listings (rooms, beds, photos), submits them for review, answers requests, confirms move-in and move-out, tracks occupancy |
| 🛡️ **Admin** | Reviews listings before they go public, verifies users, manages the FAQ knowledge base, syncs the AI index |

---

## Features

<table>
<tr><td valign="top" width="50%">

**Accounts and sessions**
- Sign-up for students and owners with email OTP verification
- Login by email **or** Egyptian mobile number
- Password reset by OTP (ends every session)
- Token rotation, logout from one device or all devices
- Switch between student and owner roles

**Listings**
- Draft → submit → admin review → active
- Up to 10 rooms, 30 beds and 10 photos per listing
- At least 3 photos and full location data required to submit
- Rejection with a written reason; edit and resubmit
- A listing with live bookings cannot be deleted; one with history is archived

**Discovery**
- Filters: university, areas, price range, bedrooms, capacity, type, amenities
- Recommended (by university) and recent listings
- Favourites

</td><td valign="top" width="50%">

**Bookings and occupancy**
- One request per bed, with gender-policy and duplicate checks
- At most 5 pending requests per student
- Approval holds the bed atomically and rejects rival requests
- Address, exact location and owner phone hidden until approval
- Move-in / move-out confirmation, occupancy per bed, CSV roster export

**Roommate community**
- Groups of 2 to 8 students per university and area
- Join requests accepted or declined by the creator

**Notifications**
- In-app inbox with filters and unread count
- Push notifications to Android devices (Firebase)

**AI assistant**
- Natural-language search in Arabic and English
- Returns real listings, beds and FAQs only, re-checked against the database

</td></tr>
</table>

---

## System architecture

Both clients talk only to the backend. The backend is the only component that reaches the database, Redis, file storage, email, push and the AI service.

```mermaid
flowchart LR
    subgraph Clients
        A["📱 Android app<br/>Kotlin · Compose"]
        W["🌐 Web client<br/>React · Vite"]
    end

    subgraph Backend["SAKANAK Backend · Node.js / Express 5"]
        MW["Middleware<br/>rate limit · auth · roles · Zod"]
        MOD["9 feature modules<br/>services + business rules"]
        REPO["Repositories<br/>MainRepo&lt;T&gt;"]
    end

    subgraph AI["SAKANAK AI · FastAPI"]
        RET["retrieval.py<br/>multilingual-e5-small"]
        CH[("ChromaDB")]
    end

    DB[("MongoDB<br/>8 collections")]
    RD[("Redis<br/>OTP · sessions · FCM")]
    R2["Cloudflare R2<br/>photos"]
    BR["Brevo<br/>email"]
    FCM["Firebase<br/>push"]

    A -- "HTTPS + JWT" --> MW
    W -- "HTTPS + JWT" --> MW
    MW --> MOD --> REPO --> DB
    MOD --> RD
    MOD --> R2
    MOD --> BR
    MOD --> FCM
    MOD -- "X-API-Key" --> RET
    RET --> CH
    FCM -. push .-> A
```

**Inside the backend**, every request follows the same path:

```
request → express.json · cors · rate limit
        → authentication → authorization → Validation(Zod) → [upload]
        → controller → service → repository → MongoDB
        → responseFormatter  (errors → globalError)
```

Every response uses one envelope, so both clients parse success and failure in one place:

```jsonc
// success
{ "message": true,  "status": 200, "data": { }, "extra": "optional" }
// failure
{ "message": false, "status": 409, "err_message": "this bed is no longer available", "cause": null }
```

---

## Repositories

| Component | Repository | Language | Role |
|---|---|---|---|
| **Backend** | `sakanak-backend` | TypeScript | Owns every business rule and all data. 9 modules, 66 endpoints |
| **AI service** | `sakanak_ai` | Python | Semantic retrieval over listings, beds and FAQs. Retrieval only, no text generation |
| **Android app** | `SAKANAK-APP` | Kotlin | Native client for students and owners, with push notifications |
| **Web client** | [`sakanak-client`](https://github.com/Eslam-Alaa-ElDeen/sakanak-client) | TypeScript | SPA for students, owners and admins. The only client with admin screens |

<details>
<summary><b>Folder structure</b></summary>

```
sakanak-backend/
├── src/
│   ├── index.ts, app.bootstrap.ts      # entry point and app setup
│   ├── config/                         # .env.<NODE_ENV> loader (+ .env.example)
│   ├── middleware/                     # authentication, authorization, validation, upload, errors
│   ├── modules/                        # auth · user · property · booking · occupancy
│   │                                   # favorite · community · notification · assistant
│   ├── common/                         # shared services, security, utils, enums, exceptions
│   └── DB/                             # models, repositories, Mongo + Redis connections
└── docs/AI_SYNC_CONTRACT.md

sakanak_ai/
├── app/main.py          # FastAPI endpoints, API key check
├── app/retrieval.py     # encode, search, upsert, delete
├── Data/chroma_db/      # persistent vector index
├── Notebooks/           # data prep → preprocessing → documents → embeddings → DB → retrieval → evaluation
└── Procfile

SAKANAK-APP/app/src/main/java/com/example/sakanak/
├── feature/   # screens + ViewModels per role (auth, student, owner, ...)
├── ui/        # reusable components and theme
├── domain/    # models and repository interfaces
├── data/      # repository implementations, DTOs, mappers
└── core/      # network, navigation, datastore, fcm, di

sakanak-client/src/
├── app/       # router, guards, providers
├── pages/     # thin route pages
├── features/  # admin · assistant · auth · bookings · community · notifications · occupancy · owner · profile · properties
└── services/  # api client (token refresh) + 9 endpoint modules
```

</details>

---

## Tech stack

| Layer | Technologies |
|---|---|
| **Backend** | Node.js 22, TypeScript (strict), Express 5, Mongoose 9, Zod 4, jsonwebtoken, bcrypt, express-rate-limit, Redis, AWS S3 SDK (for R2), multer, file-type, firebase-admin, axios |
| **AI** | Python 3.11, FastAPI, Uvicorn, Sentence Transformers (`intfloat/multilingual-e5-small`, 384 dims), ChromaDB, Jupyter |
| **Android** | Kotlin 2.2, Jetpack Compose, MVVM + StateFlow, Coroutines, Retrofit + OkHttp, Gson, Navigation Compose, DataStore, Coil, Firebase Messaging · minSdk 30 |
| **Web** | React 18, TypeScript, Vite 5, React Router 6, Tailwind CSS, Lucide icons |
| **Data and services** | MongoDB, Redis, Cloudflare R2, Brevo, Firebase Cloud Messaging |
| **Hosting** | Railway (backend and AI service), Vercel config for the web client |

---

## How a booking works

```mermaid
sequenceDiagram
    autonumber
    actor S as Student
    actor O as Owner
    participant B as Backend
    participant DB as MongoDB

    S->>B: POST /booking {bedId, moveInDate, durationMonths}
    B->>DB: bed available? listing active? gender ok? < 5 pending?
    B-->>S: 201 booking (pending)
    B-->>O: notification
    O->>B: PATCH /booking/:id/approve
    B->>DB: findOneAndUpdate(bed: available → pending)
    alt bed still available
        B->>DB: booking pending → approved, reject rival requests
        B-->>O: 200 approved
        B-->>S: notification + owner phone and address unlocked
    else another approval won
        B-->>O: 409 this bed is no longer available
    end
```

The bed is held with **one conditional atomic update**. Two owners clicking "approve" at the same time cannot both match `status: available`, so one bed can never go to two students.

<details>
<summary><b>State machines</b></summary>

**Property**

```mermaid
stateDiagram-v2
    [*] --> draft
    draft --> underReview: submit (complete, 3+ photos)
    underReview --> active: admin approves
    underReview --> rejected: admin rejects with reason
    rejected --> underReview: resubmit
    active --> archived: remove (has booking history)
```

**Booking**

```mermaid
stateDiagram-v2
    [*] --> pending
    pending --> approved: owner approves
    pending --> rejected: owner rejects / rival approved
    pending --> cancelled: student cancels
    approved --> cancelled: student cancels
    approved --> movedIn: owner confirms move-in
    movedIn --> movedOut: owner confirms move-out
```

**Bed**

```mermaid
stateDiagram-v2
    [*] --> available
    available --> pending: booking approved
    pending --> available: booking cancelled
    pending --> occupied: move-in
    occupied --> available: move-out
```

</details>

---

## The AI assistant

The assistant is a **semantic retrieval** system, not a chatbot. It turns text into vectors with a pre-trained multilingual model and returns the stored documents closest in meaning. It never generates text, so it cannot invent a listing.

```mermaid
flowchart LR
    Q["“عايز سرير قريب من جامعة دمنهور”"] --> BE["Backend<br/>auth · 15/min · validate"]
    BE -- "query + filters" --> AI["AI service<br/>'query: ' + E5 encode"]
    AI --> C[("ChromaDB<br/>cosine")]
    C -- "ranked ids" --> BE
    BE --> M[("MongoDB<br/>reload + re-check")]
    M --> R["Cards without address<br/>+ AR/EN message"]
```

**How it stays correct and private**

- Clients never call the AI service. Only the backend does, with an `X-API-Key` header.
- MongoDB stays the source of truth. Every AI result is reloaded and re-checked for status, availability, filters and privacy before it is shown.
- The index holds only active listings, free beds and active FAQs, and never an address, a phone number or coordinates.
- The backend keeps the index in sync after every relevant change (approval, edits, bookings, move-out, FAQs) without slowing the user down. Admins can run a full sync with `POST /assistant/sync`.

**Evaluation** on the notebook sample (12 documents, 6 queries): top-1 accuracy 5/6 (83.3%), MRR 0.889, hit@3 6/6. This shows the pipeline works; it is not yet a measure of quality on live data.

---

## Getting started

### Prerequisites

| Component | Needs |
|---|---|
| Backend | Node.js 22+, MongoDB, Redis, a Cloudflare R2 bucket, a Brevo account, a Firebase service account |
| AI service | Python 3.11 |
| Web client | Node.js 18+ and a running backend |
| Android app | Android Studio, JDK, and a `google-services.json` from your Firebase project |

### 1 · Backend

```bash
cd sakanak-backend
npm install
cp src/config/.env.example src/config/.env.development   # fill in the values
npm run build
npm run start:conc        # dev: tsc --watch + nodemon (NODE_ENV=development)
# production: NODE_ENV=production npm start
```

The API listens on `PORT` (default **7000**). The server stops at start-up if Redis is unreachable.

<details>
<summary><b>Environment variables</b> (<code>src/config/.env.&lt;NODE_ENV&gt;</code>)</summary>

| Group | Variables |
|---|---|
| Server | `PORT`, `PROJECT_NAME`, `ALLOWED_ORIGINS` |
| Data | `DB_URI`, `DB_URI_PROD`, `REDIS_URI` |
| Hashing and encryption | `SALT`, `ENCRYPTION_KEY` (exactly 32 characters), `IVLENGTH` |
| Tokens | `ISSUER`, `ACCESS_TOKEN_SIGNATURE`, `ACCESS_TOKEN_EXPIRES_IN`, `REFRESH_TOKEN_SIGNATURE`, `REFRESH_TOKEN_EXPIRES_IN` |
| OTP | `OTP_TTL`, `OTP_TRAILS_TTL`, `OTP_MAX_TRAILS`, `OTP_MAX_ATTEMPTS` |
| Email | `APP_EMAIL` (verified Brevo sender), `BREVO_API_KEY` |
| Storage (R2) | `AWS_REGION`, `AWS_BUCKET_NAME`, `AWS_ACCESS_KEY`, `AWS_SECRET_ACCESS_KEY`, `R2_ENDPOINT` |
| AI | `SAKANAK_AI_URL`, `SAKANAK_API_KEY` |
| Push | `FIREBASE_SERVICE_ACCOUNT` |

</details>

> **First admin:** sign-up only creates students and owners. Create a normal account, then set its `role` to `admin` directly in MongoDB.

### 2 · AI service

```bash
cd sakanak_ai
python -m venv .venv
source .venv/bin/activate          # Windows: .venv\Scripts\activate
pip install -r requirements.txt
pip install python-dotenv
echo "SAKANAK_API_KEY=your-secret-api-key" > .env    # same key as the backend
uvicorn app.main:app --reload
```

Open `http://localhost:8000/docs` for the interactive API. In production the `Procfile` runs `uvicorn app.main:app --host 0.0.0.0 --port $PORT`. After the backend is connected, sign in as admin and call `POST /assistant/sync` once to load live data into the index.

### 3 · Web client

```bash
cd sakanak-client
npm install
echo "VITE_API_URL=http://localhost:7000" > .env     # no trailing slash
npm run dev            # http://localhost:3000
npm run build          # production build in dist/
```

### 4 · Android app

1. Open `SAKANAK-APP` in Android Studio.
2. Put your Firebase `google-services.json` in `app/`.
3. Set `BASE_URL` in `core/common/Constants.kt` to your backend URL (with a trailing `/`).
4. Run on a device or emulator with Android 11 (API 30) or newer.

```bash
./gradlew assembleDebug    # build
./gradlew test             # unit tests
```

---

## API overview

66 endpoints: 21 `GET`, 17 `POST`, 20 `PATCH`, 8 `DELETE`. Send `Authorization: Bearer <access token>` on protected routes.

| Module | Base path | What it covers |
|---|---|---|
| auth | `/auth` | sign-up, OTP, login, password reset |
| user | `/user` | profile, image, role switch, token rotation, logout, verification |
| property | `/property` | listings, rooms, beds, photos, explore, review queue, dashboard |
| booking | `/booking` | requests, approve, reject, cancel |
| occupancy | `/occupancy` | occupancy view, move-in, move-out, CSV export |
| favorite | `/favorite` | saved listings |
| community | `/community` | roommate groups and join requests |
| notification | `/notification` | inbox, unread count, mark read |
| assistant | `/assistant` | AI search, FAQ management, index sync and health |

<details>
<summary><b>All endpoints</b></summary>

| Method | Path | Access |
|---|---|---|
| `GET` | `/` | public |
| `POST` | `/assistant/search` | student |
| `POST` | `/assistant/sync` | admin |
| `GET` | `/assistant/health` | admin |
| `GET` | `/assistant/faqs` | admin |
| `POST` | `/assistant/faqs` | admin |
| `PATCH` | `/assistant/faqs/:faqId` | admin |
| `DELETE` | `/assistant/faqs/:faqId` | admin |
| `POST` | `/auth/signup` | public |
| `PATCH` | `/auth/confirm_otp` | public |
| `POST` | `/auth/resend_otp` | public |
| `POST` | `/auth/login` | public |
| `POST` | `/auth/forget_password_send_otp` | public |
| `PATCH` | `/auth/update_password` | public |
| `POST` | `/booking` | student |
| `GET` | `/booking/mine` | student |
| `GET` | `/booking/requests` | owner |
| `PATCH` | `/booking/:bookingId/approve` | owner |
| `PATCH` | `/booking/:bookingId/reject` | owner |
| `PATCH` | `/booking/:bookingId/cancel` | student |
| `GET` | `/community` | student |
| `POST` | `/community` | student |
| `GET` | `/community/:groupId` | student |
| `POST` | `/community/:groupId/join` | student |
| `PATCH` | `/community/:groupId/requests/:userId/accept` | student |
| `PATCH` | `/community/:groupId/requests/:userId/decline` | student |
| `DELETE` | `/community/:groupId/membership` | student |
| `DELETE` | `/community/:groupId` | student |
| `GET` | `/favorite` | student |
| `POST` | `/favorite/:propertyId` | student |
| `DELETE` | `/favorite/:propertyId` | student |
| `GET` | `/notification` | student, owner, admin |
| `GET` | `/notification/unread-count` | student, owner, admin |
| `PATCH` | `/notification/read-all` | student, owner, admin |
| `PATCH` | `/notification/:notificationId/read` | student, owner, admin |
| `GET` | `/occupancy/property/:propertyId` | owner |
| `GET` | `/occupancy/property/:propertyId/export` | owner |
| `PATCH` | `/occupancy/beds/:bedId/move-in` | owner |
| `PATCH` | `/occupancy/beds/:bedId/move-out` | owner |
| `GET` | `/property/explore` | student |
| `GET` | `/property/recommended` | student |
| `GET` | `/property/recent` | student |
| `GET` | `/property/mine` | owner |
| `GET` | `/property/dashboard` | owner |
| `GET` | `/property/review-queue` | admin |
| `POST` | `/property` | owner |
| `GET` | `/property/:propertyId` | student, owner, admin |
| `PATCH` | `/property/:propertyId` | owner |
| `DELETE` | `/property/:propertyId` | owner |
| `PATCH` | `/property/:propertyId/submit` | owner |
| `PATCH` | `/property/:propertyId/review` | admin |
| `POST` | `/property/:propertyId/rooms` | owner |
| `DELETE` | `/property/:propertyId/rooms/:roomId` | owner |
| `POST` | `/property/:propertyId/rooms/:roomId/beds` | owner |
| `PATCH` | `/property/:propertyId/beds/:bedId` | owner |
| `DELETE` | `/property/:propertyId/beds/:bedId` | owner |
| `POST` | `/property/:propertyId/photos` | owner |
| `DELETE` | `/property/:propertyId/photos` | owner |
| `GET` | `/user/profile` | student, owner, admin |
| `PATCH` | `/user/profile` | student, owner, admin |
| `PATCH` | `/user/switch-role` | student, owner |
| `POST` | `/user/rotate-token` | refresh token |
| `POST` | `/user/logout` | any signed-in user |
| `PATCH` | `/user/profile-image` | student, owner, admin |
| `GET` | `/user/image/*path` | any signed-in user |
| `PATCH` | `/user/verify/:userId` | admin |

</details>

**Rate limits:** 300 requests / 10 min per IP · 40 / 10 min on `/auth` · 15 AI searches / min per student.

---

## Security

| Area | How |
|---|---|
| Passwords | bcrypt; the hash never leaves the server |
| Sessions | JWT access + refresh tokens sharing one `jti`; revoked sessions stored in Redis; "logout everywhere" and password reset invalidate older tokens |
| Authorization | Role middleware on every route, plus ownership filters inside every query |
| Phone numbers | AES-256-GCM at rest, HMAC-SHA256 hash for lookup |
| Privacy | Address, exact location and owner phone hidden until approval; public location rounded to about 100 m |
| OTP | 6 digits from `crypto.randomInt`, stored hashed with expiry, limits on requests and wrong attempts |
| Input | Strict Zod schemas, 1 MB JSON limit, escaped search text, uploads checked by magic bytes (JPEG, PNG, GIF, WebP, max 5 MB) |
| Account enumeration | Same message for unknown account and wrong password |
| CSV export | Protected against formula injection |
| AI | API key held only by the backend, compared in constant time |

**Not yet done:** apply `ALLOWED_ORIGINS` (CORS is open), security headers, separate encryption and hashing keys, encrypt the emergency contact phone, per-object image access checks, Redis-backed rate limits.

---

## Testing

| Component | Status |
|---|---|
| Backend | Type check (`tsc --noEmit`) passes. No automated tests yet |
| Web | Production build passes. No automated tests yet |
| Android | 55 JUnit tests in 9 files (ViewModels, repositories, JSON contract tests). Run with `./gradlew test` |
| AI | Evaluation notebook (6 labelled queries) and `app/test_indexing.py` |

The Android app declares exactly the same 66 routes as the backend (checked by script).

---

## Known issues

| # | Issue | Where |
|---|---|---|
| 1 | A booking request also sends a push to the student’s own devices | `booking.service.ts` → `create()` |
| 2 | Logging out on one device removes push tokens for all devices | `user.service.ts` → `logout()` |
| 3 | AI “available only” bed filter expects `bed_status`, backend sends `status`, so it returns nothing | `retrieval.py` ↔ `ai-sync.service.ts` |
| 4 | Wrong display names for the Damanhour university codes | Android `UniversityMapper.kt`, `EditProfileBottomSheet.kt` |
| 5 | Property rating always shows 0.0 (backend has no ratings) | Android `Property` model |
| 6 | White text on a white card in the occupancy summary | Web `.card` CSS order |

Web-only for now: admin review, choosing move-in date and duration, cancelling a booking, roster export.

---

## Roadmap

- [ ] Automated tests for concurrent approval, privacy gating, OTP limits and AI re-validation, plus CI on every pull request
- [ ] Fix the known issues above and add a shared backend ↔ AI contract test
- [ ] Close the security gaps listed above
- [ ] MongoDB transactions for approval and occupancy steps
- [ ] Redis rate limits and a persistent volume for the AI index, to run several instances
- [ ] Full Android parity and full Arabic localisation on the web
- [ ] Larger AI evaluation on real queries; Arabic normalisation at query time
- [ ] OpenAPI spec and generated client types
- [ ] Map search, ratings and reviews, owner ↔ student messaging

---

## Documentation

- **Software Engineering documentation (PDF)**: requirements, UML (use case, class, sequence, activity, state, component, deployment, ERD, DFD), architecture, implementation, testing
- `sakanak-backend/README.md`: full backend reference
- `sakanak-backend/docs/AI_SYNC_CONTRACT.md`: backend ↔ AI contract
- `sakanak_ai/README.md`: AI service and notebooks
- `sakanak-client/README.md`: web client
- `SAKANAK-APP/DESIGN_SYSTEM.md`: Android colour and component tokens

---

## Team

<table>
<tr>
<td align="center"><b>Eslam Alaa Eldeen</b></td>
<td align="center"><b>Mohamed Wahed Nada</b></td>
<td align="center"><b>Mohamed Nabil Moharem</b></td>
</tr>
</table>

Faculty of Computers & Information, Damanhour University: Software Engineering Project

<div align="center">
<sub>Made with ☕ by the SAKANAK team</sub>
</div>
