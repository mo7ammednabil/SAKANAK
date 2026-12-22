# SAKANAK Backend — Android (Kotlin) Integration Guide

> **Audience:** Android developer (Kotlin, Retrofit, OkHttp, Coroutines, DataStore, Compose).
> **Source of truth:** the backend repository `sakanak` (Node.js / Express 5 / TypeScript / MongoDB / Redis). Every contract in this document was read from the source code. Nothing here is taken from a running server, so values that depend on deployment (base URL, token lifetimes, etc.) are marked **[UNKNOWN – ask backend developer]**.
> **Conventions used in this document**
> - ✅ **Verified** = read directly from the backend source.
> - 💡 **Recommendation** = suggested Android implementation, *not* a backend requirement.
> - ⚠️ **Warning** = behaviour that commonly breaks mobile clients.
> - `<PLACEHOLDER>` = value that must be supplied by the backend team.

---

## Table of Contents

1. [System Overview](#1-system-overview)
2. [Backend Architecture](#2-backend-architecture)
3. [Project Structure](#3-project-structure)
4. [API Communication Fundamentals](#4-api-communication-fundamentals)
5. [Response Structure](#5-response-structure)
6. [Request Validation Reference](#6-request-validation-reference)
7. [Authentication System](#7-authentication-system)
8. [Android Token Management](#8-android-token-management)
9. [Authorization and User Roles](#9-authorization-and-user-roles)
10. [Complete API Endpoint Reference](#10-complete-api-endpoint-reference)
11. [Database Models and Data Contracts](#11-database-models-and-data-contracts)
12. [Business Logic and Workflows](#12-business-logic-and-workflows)
13. [File Upload and Media Handling](#13-file-upload-and-media-handling)
14. [Notifications](#14-notifications)
15. [Real-Time Communication](#15-real-time-communication)
16. [Pagination, Search, Filtering and Sorting](#16-pagination-search-filtering-and-sorting)
17. [Error Handling](#17-error-handling)
18. [Rate Limiting](#18-rate-limiting)
19. [External Services](#19-external-services)
20. [Android Integration Guide (Setup)](#20-android-integration-guide-setup)
21. [Kotlin Data Models (DTOs)](#21-kotlin-data-models-dtos)
22. [Retrofit API Interfaces](#22-retrofit-api-interfaces)
23. [End-to-End User Flows](#23-end-to-end-user-flows)
24. [State Management Implications](#24-state-management-implications)
25. [Environment and Deployment](#25-environment-and-deployment)
26. [API Testing Reference](#26-api-testing-reference)
27. [Edge Cases and Important Warnings](#27-edge-cases-and-important-warnings)
28. [Complete Endpoint Checklist](#28-complete-endpoint-checklist)
29. [Open Questions and Unverified Items](#29-open-questions-and-unverified-items)

---

## 1. System Overview

### 1.1 What SAKANAK is

SAKANAK ("my home") is a **student-housing marketplace for Egypt**. Property owners list apartments or shared rooms made of *rooms* and individual *beds*. University students search for a bed, send a booking request, and — once the owner approves — see the owner's contact details and the exact address. Students can also form **roommate groups** and use an **AI assistant** (semantic search) to find listings and answers to FAQs.

### 1.2 User types (roles)

| Role (`role` value) | Who | How the account is created |
|---|---|---|
| `student` | Searches and books beds, saves favourites, joins roommate groups, uses the AI assistant | Self sign-up (`role: "student"`) |
| `owner` | Lists properties, manages rooms/beds, approves/rejects booking requests, confirms move-in/move-out | Self sign-up (`role: "owner"`) |
| `admin` | Reviews/approves listings, verifies users, manages assistant FAQs | **Cannot** self sign-up (the sign-up schema only accepts `student` or `owner`). Created outside the API **[UNKNOWN – how]** |

A student can switch to owner mode and back with `PATCH /user/switch-role` (same account, `role` field is changed). Admins cannot switch.

### 1.3 Main modules

| Module | URL prefix | Purpose |
|---|---|---|
| auth | `/auth` | Sign-up, email OTP confirmation, login, password reset |
| user | `/user` | Profile, role switch, token rotation, logout, profile image, image streaming, admin user verification |
| property | `/property` | Listing wizard (owner), rooms/beds/photos, admin review, student explore/recommended/recent, owner dashboard |
| favorite | `/favorite` | Student saved listings |
| booking | `/booking` | Booking requests (student create/cancel; owner approve/reject) |
| occupancy | `/occupancy` | Owner occupancy board, move-in / move-out confirmation, CSV roster export |
| notification | `/notification` | In-app notification inbox (database stored) |
| assistant | `/assistant` | AI semantic search (student) + FAQ & index administration (admin) |
| community | `/community` | Roommate groups |

### 1.4 Main business entities

`User`, `Property` (with embedded `rooms[]`), `Bed`, `Booking`, `Favorite`, `Notification`, `Group` (roommate group), `Faq`. See [§11](#11-database-models-and-data-contracts).

### 1.5 Important workflows

1. **Registration:** sign-up → email OTP → confirm → login.
2. **Owner listing:** create draft → fill details → add rooms/beds → upload ≥3 photos → submit → admin approves → listing becomes `active`.
3. **Student booking:** explore → details → create booking request → owner approves (bed held) → owner confirms move-in (bed occupied) → move-out (bed available again).
4. **Roommate groups:** create / request to join / creator accepts or declines.
5. **AI assistant:** student text query → backend asks the AI service → backend re-validates and returns real cards.

### 1.6 External integrations (all verified in code)

| Service | Used for |
|---|---|
| MongoDB (via Mongoose) | Primary database |
| Redis | OTP storage, OTP rate counters, access/refresh token revocation list |
| Brevo (transactional e-mail HTTP API) | OTP e-mails |
| Cloudflare R2 (S3-compatible, via `@aws-sdk/client-s3`) | Property photos and profile images |
| SAKANAK AI service (separate HTTP service, `X-API-Key`) | Semantic search index and search queries (server-to-server only) |

**Not present (verified by searching the source):** Firebase / FCM push notifications, WebSockets, Socket.IO, Server-Sent Events, Google sign-in, payment gateways, Swagger/OpenAPI files, Postman collections, automated tests.

### 1.7 Responsibilities

| Backend | Android client |
|---|---|
| Authenticates (JWT), authorizes by role, validates every request with Zod | Stores tokens securely, attaches `Authorization: Bearer …`, refreshes tokens |
| Enforces all business rules (gender policy, bed availability, ownership, limits) | Pre-validates input for UX only; **never** relies on client checks |
| Hides private data (exact address/phone until booking approved) | Shows what the API returns; never tries to derive hidden data |
| Stores notifications in the database | Fetches/polls them (no push exists) |
| Stores media in R2 and streams it through an authenticated endpoint | Uploads multipart images; loads images with the auth header |

### 1.8 System architecture diagram

```mermaid
flowchart LR
    subgraph Client
        A[Android App<br/>Kotlin / Retrofit / OkHttp]
    end

    subgraph Backend["SAKANAK Backend (Express 5, Node.js)"]
        API[REST API<br/>/auth /user /property /favorite<br/>/booking /occupancy /notification<br/>/assistant /community]
    end

    subgraph Data
        M[(MongoDB)]
        R[(Redis<br/>OTP + revoked tokens)]
    end

    subgraph External
        BR[Brevo<br/>Transactional e-mail]
        R2[Cloudflare R2<br/>S3-compatible storage]
        AI[SAKANAK AI service<br/>semantic search]
    end

    A -- "HTTPS JSON / multipart<br/>Bearer JWT" --> API
    API --> M
    API --> R
    API -- "OTP e-mails" --> BR
    API -- "upload / stream images" --> R2
    API -- "X-API-Key (server to server)" --> AI
    API -. "no push, no sockets" .- A
```

---

## 2. Backend Architecture

### 2.1 Entry point and server initialisation ✅

1. `src/index.ts` calls `bootstrap()` from `src/app.bootstrap.ts`.
2. `bootstrap()`:
   1. Registers global middleware **in this order**: `express.json({limit: "1mb"})` → `cors({origin: "*"})` → global rate limiter (300 req / 10 min / IP).
   2. Connects to MongoDB (`connectionDB()`), then Redis (`RedisInstance.connect()`).
   3. Registers `GET /` (welcome JSON).
   4. Mounts the module routers (the `/auth` router also gets its own stricter rate limiter).
   5. Registers the catch-all 404 handler (`"the url is wrong"`).
   6. Registers the global error handler.
   7. `app.listen(PORT)` (`PORT` env, default `7000`).
3. `app.set("trust proxy", 1)` — the server expects to run behind one reverse proxy and uses `X-Forwarded-For` for the client IP (this is what the rate limiter keys on).

> The server speaks **plain HTTP**. TLS (HTTPS) must be terminated by a proxy/platform in front of it **[UNKNOWN – deployment platform not in the repo]**.

### 2.2 Request pipeline

Every protected route is built from the same chain (✅ verified in each `*.controller.ts`):

```
express.json → cors → globalLimiter → [authLimiter for /auth]
   → authentication(access|refresh)      (JWT + user lookup + Redis revocation + changeCredentialTime)
   → authorization([roles])              (role allow-list on req.user.role)
   → Validation({body|params|query})     (Zod, replaces req.* with parsed values)
   → [uploadMiddleware]                  (multer memory storage + magic-byte type check)
   → responseFormatter(handler)          (wraps the service result in the envelope)
   → globalError                         (any thrown error)
```

⚠️ **Order matters for the status code you receive:** authentication (401) is evaluated *before* authorization (403), which is evaluated *before* validation (400). A request with a bad token and a bad body returns **401**, not 400.

```mermaid
flowchart TD
    REQ[Incoming HTTP request] --> J[express.json 1 MB limit]
    J --> C[CORS origin *]
    C --> GL{Global limiter<br/>300 / 10 min / IP}
    GL -- exceeded --> E429[429 JSON]
    GL --> AUTHL{path starts with /auth?}
    AUTHL -- yes --> AL{Auth limiter<br/>40 / 10 min / IP}
    AL -- exceeded --> E429
    AL --> RT
    AUTHL -- no --> RT[Router for module]
    RT --> AN[authentication middleware<br/>JWT verify, user lookup,<br/>Redis revoke check,<br/>changeCredentialTime check]
    AN -- fail --> ERR[globalError]
    AN --> AZ[authorization middleware<br/>role allow-list]
    AZ -- fail --> ERR
    AZ --> V[Validation Zod<br/>body / params / query]
    V -- fail 400 --> ERR
    V --> U[multer upload + file-type check<br/>only upload routes]
    U --> H[Controller handler]
    H --> S[Service layer<br/>business rules]
    S --> REPO[Repository layer<br/>Mongoose models]
    REPO --> DB[(MongoDB)]
    S --> X[(Redis / R2 / Brevo / AI)]
    H --> RF[responseFormatter<br/>message,status,data,extra]
    RF --> OUT[JSON response]
    S -- throws AppException --> ERR
    ERR --> OUT2[message=false, status, err_message, cause]
```

### 2.3 Layers

| Layer | Location | Responsibility |
|---|---|---|
| Routers / controllers | `src/modules/*/*.controller.ts` | Declare routes, chain middleware, call the service, return `{status, message, data, extra}` |
| Validation schemas | `src/modules/*/*.validation.ts` | Zod schemas for `body` / `params` / `query` |
| Services | `src/modules/*/*.service.ts` | Business rules, orchestration, response shaping (this is where DTO-like shaping happens) |
| Repositories | `src/DB/repositories/*.repo.ts` | Thin Mongoose wrappers (`MainRepo`: create, find, paginate, update…) |
| Models | `src/DB/models/*.model.ts` | Mongoose schemas, indexes, hooks |
| Shared services | `src/common/service/*` | `token.service` (JWT), `s3.service` (R2), `ai.service` / `ai-sync.service` (AI) |
| Security helpers | `src/common/security/*` | bcrypt hash/compare, AES-256-GCM encrypt/decrypt (phone numbers), HMAC-SHA256 lookup hash |
| Utilities | `src/common/utils/*` | Enums, Zod `generalRules`, phone normalisation, OTP helpers, e-mail template/sender, multer config |
| Config | `src/config/config.service.ts` | Reads env file `src/config/.env.<NODE_ENV>` |

```mermaid
flowchart LR
    subgraph Presentation
        CT[Controllers + Zod validation]
        MW[Middleware<br/>auth / authz / upload / errors]
    end
    subgraph Domain
        SV[Services<br/>business rules]
        NT[NotificationService.notify]
    end
    subgraph Data
        RP[Repositories MainRepo]
        MD[Mongoose Models]
    end
    subgraph Infra
        TK[TokenService JWT]
        CL[CloudService R2]
        AIS[AiService + AiSyncService]
        RD[RedisService]
        EM[sendEmail Brevo]
    end
    CT --> MW --> SV
    SV --> RP --> MD
    SV --> NT --> RP
    SV --> TK
    SV --> CL
    SV --> AIS
    SV --> RD
    SV --> EM
```

### 2.4 Notable architectural decisions (verified)

- **Envelope via `responseFormatter`**: handlers return `{status, message, data, extra}`; errors are thrown as `AppException` subclasses and serialized by one global handler.
- **Privacy by shaping**: services build explicit response objects (cards, details). Exceptions: several write endpoints return the **raw Mongoose document** (see [§5.4](#54-raw-documents-vs-shaped-responses)).
- **Atomic bed/booking state changes** use `findOneAndUpdate` with status guards to avoid double booking.
- **MongoDB is the source of truth**; the AI service only returns ids and ranking, and the backend re-checks everything against MongoDB.
- **Notifications are best-effort**: `notify()` swallows errors, so a failed notification never fails the main action.
- **AI index sync is fire-and-forget** (`void aiSyncService…`), so failures are only logged.

---

## 3. Project Structure

Generated from the actual repository (excluding `node_modules`, `dist`, lock file).

```
sakanak/
├── package.json                  # scripts: build (tsc), start (node dist/index.js), start:conc (dev)
├── tsconfig.json                 # TypeScript config (rootDir src, outDir dist)
├── sakanak_logo.png              # logo asset
├── docs/
│   └── AI_SYNC_CONTRACT.md       # contract with the AI service (index sync)
└── src/
    ├── index.ts                  # process entry; calls bootstrap()
    ├── app.bootstrap.ts          # express app, global middleware, router mounting, 404, error handler, listen
    ├── config/
    │   ├── config.service.ts     # loads .env.<NODE_ENV>, exports typed config constants
    │   └── .env.example          # template of required environment variables
    ├── types/
    │   └── express.d.ts          # augments Request with user / payload
    ├── middleware/
    │   ├── authentication.middleware.ts   # Bearer JWT (access or refresh) + revocation checks
    │   ├── authorization.middleware.ts    # role allow-list
    │   ├── validation.middleware.ts       # Zod body/params/query validation
    │   ├── multer.middleware.ts           # upload wrapper (required file + type check)
    │   ├── response.middleware.ts         # success envelope
    │   └── error.middleware.ts            # global error envelope
    ├── modules/
    │   ├── index.ts                       # exports all routers
    │   ├── auth/         (controller, service, validation, index)
    │   ├── user/         (controller, service, validation, index)
    │   ├── property/     (controller, service, validation, index)
    │   ├── favorite/     (controller, service, validation, index)
    │   ├── booking/      (controller, service, validation, index)
    │   ├── occupancy/    (controller, service, validation, index)
    │   ├── notification/ (controller, service, validation, index)
    │   ├── assistant/    (controller, service, validation, index)
    │   └── community/    (controller, service, validation, index)
    ├── DB/
    │   ├── connection.db.ts      # mongoose.connect(DB_URI_PROD)
    │   ├── redis.connection.ts   # RedisService wrapper (set/get/ttl/incr/expire/del)
    │   ├── models/               # user, property (+ embedded room), bed, booking, favorite,
    │   │                         # notification, group, faq
    │   └── repositories/         # main.repo (generic) + one repo per model
    └── common/
        ├── exception/app.exception.ts   # AppException + Bad/NotFound/Unauthorized/Forbidden/Conflict/
        │                                # InternalServer/TooManyRequests/ServiceUnavailable
        ├── interface/                   # TypeScript interfaces of the models, response, multer…
        ├── security/                    # hash.security (bcrypt, HMAC), encryption.security (AES-256-GCM)
        ├── service/
        │   ├── token.service.ts         # JWT create/verify/revoke
        │   ├── s3.service.ts            # R2 upload/get/delete
        │   ├── ai.service.ts            # HTTP client of the AI service
        │   └── ai-sync.service.ts       # keeps the AI index in line with MongoDB
        └── utils/
            ├── enum/                    # all enums (roles, statuses, universities, amenities…)
            ├── email/                   # OTP generation/keys, HTML template, Brevo sender
            ├── multer/local.multer.ts   # multer memory storage + magic-byte validation
            ├── generalRules.ts          # shared Zod rules (email, password, phone, id, page, limit…)
            ├── phone.ts                 # Egyptian phone validation / normalisation
            ├── regex.ts, sort.ts        # helpers
```

Secrets are **not** in the repo: `.env.development` / `.env.production` are git-ignored. Only `src/config/.env.example` (placeholders) is committed.

---

## 4. API Communication Fundamentals

### 4.1 Base URL and environments

| Environment | Base URL |
|---|---|
| Local development | `http://<DEV_HOST>:7000` (port is `PORT`, default `7000`, from `.env.example`) |
| Staging | **[UNKNOWN – not in repo]** |
| Production | `<PRODUCTION_BASE_URL>` **[UNKNOWN – ask backend developer]** |

There is **no global prefix** (`/api`, `/v1`) and **no API versioning**. Paths in this document are relative to the base URL, e.g. `POST {BASE_URL}/auth/login`.

💡 Keep the base URL in `BuildConfig` per build type and make sure it ends with `/` (Retrofit requirement); declare Retrofit paths **without** a leading slash.

### 4.2 Protocol, methods and content types

| Item | Value (✅ verified) |
|---|---|
| Protocol | HTTP/1.1 JSON REST. HTTPS is expected in production (terminated by a proxy; `trust proxy = 1`). |
| Methods used | `GET`, `POST`, `PATCH`, `DELETE` (no `PUT`) |
| Request content type | `application/json` for all body endpoints; `multipart/form-data` for the two upload endpoints. JSON body limit: **1 MB**. |
| Response content type | `application/json` for every endpoint **except**: `GET /user/image/*path` (binary image, content type from storage) and `GET /occupancy/property/:propertyId/export` (`text/csv; charset=utf-8`) |
| Encoding | UTF-8 (Arabic text is supported in titles, names, FAQ answers, etc.) |
| Compression | Not configured by the app |

### 4.3 Headers

| Header | When | Value |
|---|---|---|
| `Authorization` | All protected endpoints | `Bearer <access_token>` — or `Bearer <refresh_token>` for `POST /user/rotate-token` only. Scheme match is case-insensitive; a single space separates scheme and token. |
| `Content-Type` | Requests with a JSON body | `application/json` |
| `Content-Type` | Upload endpoints | `multipart/form-data; boundary=…` (OkHttp sets it for you) |
| `Accept` | Optional | `application/json` |

Tokens are carried **only in the `Authorization` header** — the backend never reads or sets cookies. ✅

### 4.4 CORS

`cors({ origin: "*" })` is applied globally. CORS only matters for browsers — a native Android app is unaffected. (`ALLOWED_ORIGINS` exists in config and `.env.example` but is imported and **not used** by the CORS setup.)

### 4.5 Data formats

| Concept | Format |
|---|---|
| Identifiers | MongoDB ObjectId as a **24-character lowercase hex string** (e.g. `"665f1c2e8a1b2c3d4e5f6a7b"`). Field name is `_id` (note the underscore). Path params are validated with `Types.ObjectId.isValid` (any 12-char string is also technically "valid"; always send 24-hex ids). |
| Timestamps | ISO-8601 UTC strings produced by `JSON.stringify(Date)`, e.g. `"2026-12-10T02:30:00.000Z"` |
| `moveInDate` (request) | Anything `new Date()` can parse; send ISO-8601 (`"2026-12-20"` or `"2026-12-20T00:00:00.000Z"`) |
| `quietHoursFrom` | String `HH:mm` (24h) |
| Money | Integer EGP per month. `price` / `rentPerPerson` / `pricePerMonth` are plain numbers |
| Phone numbers | Egyptian mobile only. Input accepted: `01012345678`, `1012345678`, `+201012345678` (spaces/dashes ignored; operator prefix `10`, `11`, `12`, `15`). Always **stored and returned** as `+20XXXXXXXXXX` |
| Timezone | Server stores UTC. The only timezone-dependent rule is `moveInDate` "not in the past", computed with the **server's local midnight** **[UNKNOWN – server TZ]**. 💡 Send a date at least one day ahead of "today" when in doubt. |
| Language | `language` field: `en` or `ar` (stored on the user). API error messages are English only. |

### 4.6 Standard Android HTTP client configuration

💡 See [§20](#20-android-integration-guide-setup) for complete code. Summary:

- OkHttp timeouts: ≥ 30 s read for upload endpoints; the AI search can take several seconds (backend → AI timeout is 20 s).
- Add logging interceptor **only in debug** and redact the `Authorization` header.
- Serialization: `kotlinx.serialization` with `ignoreUnknownKeys = true`, `explicitNulls = false`, `encodeDefaults = false`.
- **Do not** set `Content-Type` manually on multipart requests.
- Accept both `message: Boolean` envelopes and non-envelope responses (see [§5](#5-response-structure)).

---

## 5. Response Structure

### 5.1 Success envelope ✅

Produced by `responseFormatter` for almost every endpoint:

```json
{
  "message": true,
  "status": 200,
  "data": { },
  "extra": "optional human readable note"
}
```

| Field | Type | Notes |
|---|---|---|
| `message` | **boolean** (`true`) | ⚠️ Despite its name it is a **Boolean**, not a text message |
| `status` | integer | Mirrors the HTTP status (200 / 201) |
| `data` | any \| **omitted** | Omitted (key absent) when the endpoint returns no payload (e.g. `confirm_otp`, deletes). Never `null`. |
| `extra` | string \| **omitted** | Human readable note for some endpoints (e.g. `"property saved as draft"`). Informational only — don't parse it. |

### 5.2 Error envelope ✅

Produced by `globalError` **and** by both rate limiters:

```json
{
  "message": false,
  "status": 400,
  "err_message": "Validation Error",
  "cause": [ { "code": "too_small", "path": ["fullName"], "message": "Full name must be at least 3 characters long." } ],
  "stack": "Error: ... (only when NODE_ENV != production)"
}
```

| Field | Type | Notes |
|---|---|---|
| `message` | boolean `false` | |
| `status` | integer | Same as HTTP status |
| `err_message` | string | Human readable English message (the field you display / branch on) |
| `cause` | any \| omitted | `Validation Error` → array of Zod issues. Listing submit → array of missing-field names. Otherwise usually absent. Hidden for 5xx in production. |
| `stack` | string \| omitted | Debug only (non-production). **Ignore it in the app.** |

Rate-limit (429) responses contain only `message`, `status`, `err_message`.

### 5.3 Exceptions to the envelope ⚠️

| Endpoint | Response |
|---|---|
| `GET /` | `{"message": "welcome to <PROJECT_NAME> server"}` — here `message` is a **string** and there is no `status` |
| `GET /user/image/*path` | Raw image bytes (`Content-Type` from storage, `Cache-Control: private, max-age=3600`). On failure → normal JSON error envelope (usually 404 `"file not found"`). |
| `GET /occupancy/property/:propertyId/export` | CSV text (UTF-8 with BOM), `Content-Disposition: attachment; filename="roster-<propertyId>.csv"` |
| Framework-level errors (malformed JSON, body > 1 MB) | Same error envelope, `status` taken from the framework error (e.g. 400 / 413) |

### 5.4 Raw documents vs shaped responses

Most read endpoints return **shaped** objects (explicit field lists, `null` for missing values). The following write endpoints return the **raw Mongoose document**, which therefore:
- contains `__v` (ignore it),
- **omits** optional fields that were never set (instead of `null`),
- contains internal fields such as `folderId`, `owner`/`studentId` ids.

| Endpoint | Returns raw document of |
|---|---|
| `POST /property` | Property |
| `PATCH /property/:propertyId` | Property |
| `PATCH /property/:propertyId/submit` | Property |
| `POST /property/:propertyId/rooms` | `{ room, beds[] }` (room sub-document + raw Beds) |
| `POST /property/:propertyId/rooms/:roomId/beds` | Bed |
| `PATCH /property/:propertyId/beds/:bedId` | Bed |
| `PATCH /occupancy/beds/:bedId/move-in` & `/move-out` | Bed |
| `POST /booking` | Booking |
| `PATCH /booking/:bookingId/approve` & `/reject` | Booking |
| `PATCH /notification/:notificationId/read` | Notification |
| `GET /notification` (items) | Notification |
| `POST/PATCH /assistant/faqs…` and `GET /assistant/faqs` | Faq |
| `GET /property/review-queue` (items) | Property with populated `owner` |

The `User` model is the only model with a JSON transform that strips `password`, `phoneHash` and `__v`, but **no endpoint returns a raw user** — profile/login responses are shaped.

### 5.5 Nullability rules for Kotlin DTOs

- Shaped responses use `?? null`: the key is **present with `null`** (e.g. `image`, `gender`, `university`, `cover`, `area`, `address`, `phone`, `rejectReason`).
- Raw documents **omit** unset optional keys → every optional DTO property needs a default (`= null`).
- `data` and `extra` may be absent → both must be nullable with default `null`.
- Booleans such as `isFavorite`, `isVerified`, `isNew` are always present in the responses that define them.
- Empty lists are returned as `[]` (never `null`): `photos`, `amenities`, `houseRules`, `rooms`, `data`, `results`.
- Use `ignoreUnknownKeys = true`: the backend may add fields, and raw documents include `__v`.

---

## 6. Request Validation Reference

Validation is done by **Zod 4** (`Validation({ body, params, query })`) *after* authentication/authorization. On failure the response is **400** `err_message: "Validation Error"` and `cause` holds the Zod issues (all failing keys of body, params and query together).

### 6.1 Global rules that surprise mobile developers ⚠️

1. **Most schemas are `.strict()`** → **unknown keys are rejected with 400** (`"Unrecognized key"`). This applies to request bodies *and* to query strings (e.g. `GET /property/explore?foo=1` → 400). Send **only** documented fields. With kotlinx.serialization keep `encodeDefaults = false` (or omit default-valued fields) so extra keys are not sent.
2. **Query parameters are strings** in the URL; the backend converts them. `page`/`limit`/prices must be digits only (no `-`, no decimals). Retrofit `Int` params are fine.
3. **Arrays in query strings are comma-separated** (`areas=Nubaria,Smouha`, `amenities=wifi,ac`) — **not** repeated keys. Max 10 items. Use a single `String` param.
4. **Enums are case-sensitive** and use the exact strings listed in this document (e.g. `underReview`, `sharedRoom`, `priceAsc`, `movedIn`).
5. **Phone / e-mail / strings are normalised**: e-mail trimmed + lower-cased; phone converted to `+20…`; strings trimmed. Don't compare input and response strings literally.
6. Optional fields: **omit** them; do not send `null` (Zod `.optional()` rejects `null`).
7. Updating endpoints (`PATCH /user/profile`, `PATCH /property/:id`, FAQ update) require **at least one** field.
8. Send an empty JSON object `{}` (not an empty body) for `POST /user/logout` when you have nothing to add — its body schema is a required object.

### 6.2 Shared rules (`generalRules`)

| Rule | Constraint |
|---|---|
| `email` | trimmed, lower-cased, max 254, valid e-mail |
| `password` | 8–128 chars, must contain upper-case, lower-case, digit **and** special character (non-alphanumeric). Message: `Password must contain uppercase, lowercase, number, and special character` |
| `phone` | Egyptian mobile (regex `^(?:\+?20|0)?(1[0125]\d{8})$` after removing spaces/dashes); output normalised to `+20XXXXXXXXXX`. Message: `Enter a valid Egyptian phone number.` |
| `fullName` | trimmed, 3–80 chars |
| `id` | non-empty string accepted by `Types.ObjectId.isValid` → `Enter a valid ID.` |
| `otp` | exactly 6 digits (`^\d{6}$`) |
| `page` | digits only, ≥ 1 (query string) |
| `limit` | digits only, 1–50 (query string) |
| `gender` | `male` \| `female` |

### 6.3 Enumerations (exact values)

| Enum | Values |
|---|---|
| `RoleEnum` | `student`, `owner`, `admin` |
| `GenderEnum` | `male`, `female` |
| `LanguageEnum` | `en`, `ar` |
| `UniversityEnum` | `du_nuba`, `du_coll`, `du_nati`, `cairo_univ`, `ain_shams`, `alex_univ`, `mansoura_univ`, `tanta_univ`, `zagazig_univ`, `assiut_univ`, `menoufia_univ`, `benha_univ`, `helwan_univ`, `suez_canal`, `minia_univ`, `fayoum_univ`, `beni_suef`, `sohag_univ`, `aswan_univ`, `port_said`, `suez_univ`, `damietta_univ`, `kafr_el_sheikh`, `sadat_city`, `matrouh_univ`, `new_valley`, `luxor_univ`, `south_valley`, `arish_univ`, `other` |
| `PropertyTypeEnum` | `apartment`, `sharedRoom` |
| `PropertyStatusEnum` | `draft`, `underReview`, `active`, `rejected`, `archived` |
| `GenderPolicyEnum` | `male`, `female`, `any` |
| `AmenityEnum` | `wifi`, `ac`, `washingMachine`, `desk`, `kitchen`, `heater` |
| `HouseRuleEnum` | `noSmoking`, `quietHours`, `universityId`, `noPets` |
| `BedStatusEnum` | `available`, `pending`, `occupied` |
| `PropertySortEnum` | `recommended`, `priceAsc`, `priceDesc`, `newest` |
| `BookingStatusEnum` | `pending`, `approved`, `rejected`, `cancelled`, `movedIn`, `movedOut` |
| `BookingFilterEnum` | `pending`, `approved`, `rejected`, `cancelled` (see grouping in [§12.3](#123-booking-and-occupancy-lifecycle)) |
| `NotificationTypeEnum` | `booking`, `roommate`, `message`, `property`, `system` (`message` is defined but **never produced** by the backend) |
| `NotificationFilterEnum` | `all`, `unread`, `booking`, `roommate` |
| `AssistantDocumentTypeEnum` | `apartment`, `bed`, `faq` |
| `LogoutTypeEnum` | **numbers**: `0` = log out everywhere (ALL), `1` = this session only (ONE) |
| `TOKEN_TYPE` | `access`, `refresh` (internal) |

### 6.4 Per-endpoint validation

Each endpoint in [§10](#10-complete-api-endpoint-reference) lists its own body/query/path constraints. The most error-prone ones:

| Area | Constraint |
|---|---|
| Listing `price` / bed `price` | **integer** 100–200000 |
| Listing `title` | 5–100 chars |
| `description` | ≤ 2000 |
| `distanceMinutes` | integer 0–120 |
| `bathrooms` | integer 0–10 |
| `location` (property update) | object `{ "lat": -90..90, "lng": -180..180 }` — **lat/lng object**, not GeoJSON |
| `amenities` / `houseRules` | array of enum values, max 10, duplicates removed |
| Room `name` | 1–40; Bed `label` | 1–10 |
| Room creation `beds` | 1–6 beds per room |
| Booking `durationMonths` | exactly one of `3, 6, 9, 12` (JSON **number**) |
| Booking `moveInDate` | not before today, not more than 365 days ahead |
| Group `maxMembers` | integer 2–8; `rentPerPerson` integer 300–100000 |
| Assistant `query` | 2–300 chars; `limit` 1–10 (default 5); `maxPrice` integer 100–200000 |
| Images | JPEG/PNG/GIF/WebP only (checked by file signature), ≤ 5 MB each |

### 6.5 Typical validation mistakes

| Mistake | Result |
|---|---|
| Sending `null` for an optional field | 400 |
| Sending extra/unknown keys (e.g. `id`, `userId`, `lat` at the top level) | 400 `Unrecognized key` |
| Sending prices as `1500.5` or `"1500"` | 400 (must be integer number) |
| Sending `durationMonths` as `"6"` | 400 (must be number literal) |
| `amenities=wifi&amenities=ac` (repeated keys) | 400 — use `amenities=wifi,ac` |
| `limit=100` | 400 (max 50) |
| `page=0` | 400 (min 1) |
| Sending `logout` without a JSON body | 400 — send `{}` |
| Phone with a non-Egyptian prefix (e.g. `+14155550123`) | 400 |
| Using `_id` vs `id` in your DTO | JSON key is **`_id`** |

---

## 7. Authentication System

### 7.1 Mechanisms present ✅

| Mechanism | Present? | Details |
|---|---|---|
| E-mail + password registration | ✅ | `POST /auth/signup` (student or owner) |
| E-mail OTP verification | ✅ | 6-digit OTP via Brevo; must confirm before login |
| Login with e-mail **or** phone + password | ✅ | `identifier` accepts either |
| JWT access + refresh tokens (Bearer header) | ✅ | Two separate secrets, two lifetimes |
| Token rotation | ✅ | `POST /user/rotate-token` (with the refresh token) |
| Token revocation | ✅ | Redis blacklist keyed by `sub` + `jti`; plus "logout everywhere" timestamp |
| Password reset | ✅ | OTP flow: `forget_password_send_otp` → `update_password` |
| Cookies / sessions | ❌ | Not used |
| Google / social login | ❌ | Not implemented (`WEB_CLIENT_ID` env constant exists but is unused) |
| Role-based authorization | ✅ | `student`, `owner`, `admin` |

### 7.2 Password and phone storage

- Passwords: bcrypt (`SALT` rounds from env) via a Mongoose `pre("save")` hook.
- Phone: stored **AES-256-GCM encrypted**; a deterministic HMAC-SHA256 (`phoneHash`) is stored for uniqueness and for login-by-phone lookup. The API always returns the decrypted `+20…` value where it is allowed to.
- OTPs: stored in Redis as a **bcrypt hash**, never in plain text.

### 7.3 Tokens

| Property | Access token | Refresh token |
|---|---|---|
| Format | JWT (jsonwebtoken, default signing algorithm) | JWT |
| Secret | `ACCESS_TOKEN_SIGNATURE` | `REFRESH_TOKEN_SIGNATURE` (different) |
| Lifetime | `ACCESS_TOKEN_EXPIRES_IN` **seconds** — example `.env`: `3600` (1 h) **[production value UNKNOWN]** | `REFRESH_TOKEN_EXPIRES_IN` **seconds** — example `.env`: `31536000` (365 days) **[production value UNKNOWN]** |
| Claims | `sub` (user `_id`), `jti` (UUID), `iss`, `iat`, `exp` | same — **and the `jti` is identical to the access token issued with it** |
| Role in token? | **No.** Role is read from the database on every request, so a role switch takes effect immediately |
| Where returned | JSON body: `data.access_token`, `data.refresh_token` (login and rotate) | |
| How sent | `Authorization: Bearer <token>` | Only to `POST /user/rotate-token` |

💡 Read the real lifetime from the token itself: decode the JWT payload (Base64URL, no verification needed on the client) and use `exp` / `iat`.

### 7.4 What the authentication middleware checks (in order) ✅

1. `Authorization` header present, form `Bearer <token>` → else **401** `UnAuthorized account`.
2. JWT signature + issuer + expiry valid with the secret for the expected token type; payload has `sub`, `jti`, `iat` → else **401** `invalid or expired token` / `invalid token payload`.
3. User with id `sub` exists → else **401** `invalid account`.
4. Redis key `User::<sub>::Revoke_Token::<jti>` does **not** exist → else **401** `you are logged out pls login again`.
5. `user.changeCredentialTime` is absent or **not later than** the token's `iat` → else **401** `you are logged out pls login again`.

> Because access and refresh tokens share one `jti`, **revoking either revokes both** (logout, rotation).
> Redis down ⇒ step 4 throws ⇒ **500**.

### 7.5 Flows

#### Registration + e-mail confirmation

1. `POST /auth/signup` → creates the user (unconfirmed), generates a 6-digit OTP, stores its bcrypt hash in Redis (TTL `OTP_TTL`, example 300 s) and e-mails it. If the e-mail cannot be sent, the just-created user is **deleted** and a 500 is returned (so the same e-mail can sign up again).
2. `PATCH /auth/confirm_otp` with `{email, otp}` → sets `confirmEmail`.
3. `POST /auth/login` is refused with **403 `please confirm your email first`** until step 2 is done.
4. Lost OTP → `POST /auth/resend_otp`.

OTP safety limits (from env; example values in parentheses):

| Limit | Behaviour |
|---|---|
| An unexpired OTP exists (TTL > 1 s) | Resend refused: **409** `the old OTP is active to use ,you can resend a new OTP after N seconds` (N = remaining seconds) |
| Max OTP requests per e-mail+purpose per window (`OTP_MAX_TRAILS`=3 per `OTP_TRAILS_TTL`=1800 s) | **429** `You have made too many requests ,try again later` |
| Max wrong attempts per OTP (`OTP_MAX_ATTEMPTS`=5) | **429** `too many wrong attempts, request a new OTP` and the OTP is deleted |
| Wrong/expired OTP | **400** `OTP is wrong or expired` |

#### Login

`POST /auth/login` with `{identifier, password}`:
- `identifier` containing `@` → looked up by e-mail (lower-cased); otherwise treated as a phone number (normalised to `+20…`, looked up by HMAC hash).
- Wrong credentials (or unknown user) → **401** `email, phone or password not valid` (same message for both).
- Correct credentials but unconfirmed e-mail → **403** `please confirm your email first`.
- Success → `data: { access_token, refresh_token, user }`.

#### Token refresh (rotation)

`POST /user/rotate-token` with `Authorization: Bearer <refresh_token>`:
- Allowed **only when the access token issued with this refresh token is expired or has ≤ 5 minutes left** (computed on the server from `iat` + `ACCESS_TOKEN_EXPIRES_IN`). Otherwise **409** `sorry we cannot create new login credentials while current access token still within valid time range`.
- On success the server issues a **new pair** (new `jti`) and **revokes the old `jti`** (i.e. old access *and* old refresh become invalid immediately). The refresh token lifetime is **not extended** beyond a fresh full lifetime — a new refresh token with a full new lifetime is issued each time (sliding window).
- Expired / invalid / revoked refresh token → **401**. The user must log in again.

#### Logout

`POST /user/logout` with the **access** token:
- `{"actions": 1}` or `{}` (default) → revokes this session's `jti` in Redis (TTL = remaining refresh lifetime) → both tokens of this session die.
- `{"actions": 0}` → sets `changeCredentialTime = now` on the user → **every token issued before now** (all devices) is rejected.

#### Password reset

1. `POST /auth/forget_password_send_otp` `{email}` → always answers 200 `if the email is registered, an otp was sent` (even for unknown e-mails) — *except* that if an OTP is still active it answers **409** (which reveals the account exists), and 429/500 can occur.
2. `PATCH /auth/update_password` `{email, otp, newPassword}` → verifies the OTP, saves the new password and sets `changeCredentialTime = now` ⇒ **all existing sessions on all devices are logged out**. Show the login screen afterwards.

### 7.6 Authentication lifecycle diagram

```mermaid
stateDiagram-v2
    [*] --> Anonymous
    Anonymous --> Unconfirmed: POST /auth/signup (201)
    Unconfirmed --> Unconfirmed: POST /auth/resend_otp
    Unconfirmed --> Confirmed: PATCH /auth/confirm_otp (200)
    Unconfirmed --> Anonymous: login attempt 403<br/>"please confirm your email first"
    Confirmed --> Authenticated: POST /auth/login (200)<br/>access_token + refresh_token
    Authenticated --> Authenticated: any API call<br/>Bearer access_token
    Authenticated --> AccessExpired: access token expires (401)
    AccessExpired --> Authenticated: POST /user/rotate-token<br/>Bearer refresh_token (200)
    AccessExpired --> Anonymous: rotate fails 401<br/>(refresh expired / revoked)
    Authenticated --> Anonymous: POST /user/logout (actions 0 or 1)
    Authenticated --> Anonymous: PATCH /auth/update_password<br/>(all sessions revoked)
```

### 7.7 Detailed login + protected call sequence

```mermaid
sequenceDiagram
    autonumber
    participant App as Android App
    participant API as Backend
    participant DB as MongoDB
    participant RD as Redis

    App->>API: POST /auth/login {identifier, password}
    API->>DB: find user by email or phoneHash
    API->>API: bcrypt compare, check confirmEmail
    API-->>App: 200 {access_token, refresh_token, user}
    App->>App: store tokens (encrypted DataStore)
    App->>API: GET /user/profile  Authorization: Bearer access
    API->>API: verify JWT (secret, issuer, exp)
    API->>DB: find user by sub
    API->>RD: GET User::sub::Revoke_Token::jti
    RD-->>API: nil
    API->>API: compare user.changeCredentialTime with iat
    API-->>App: 200 {profile}
```

---

## 8. Android Token Management

### 8.1 Backend facts (✅ verified) vs. Android suggestions (💡)

| Topic | Backend fact |
|---|---|
| Where tokens are returned | JSON body of `POST /auth/login` and `POST /user/rotate-token`: `data.access_token`, `data.refresh_token` |
| Transport | `Authorization: Bearer <token>` header only (no cookies) |
| Access token expiry | Lifetime from env **[production value UNKNOWN]**; expired/invalid ⇒ **401** (`invalid or expired token`) |
| Refresh token expiry | Lifetime from env **[UNKNOWN]**; expired ⇒ **401** on rotate ⇒ force login |
| Refresh endpoint | `POST /user/rotate-token`, header `Authorization: Bearer <refresh_token>`, **no body** |
| Refresh window | Only when access token is expired or ≤ 5 min from expiry; otherwise **409** |
| After refresh | New access **and** new refresh token; old pair is revoked |
| Logout | `POST /user/logout` (access token) — server-side revocation; the client must also wipe local tokens |
| Revocation | Redis blacklist by `jti`, plus `changeCredentialTime` for "all devices" and after password reset |

### 8.2 401 messages you may see (all HTTP 401)

| `err_message` | Meaning | Client action |
|---|---|---|
| `UnAuthorized account` | Missing/ malformed `Authorization` header | Bug in client; if no session → go to login |
| `invalid or expired token` | Bad signature or **expired** | Try rotate (access) / go to login (refresh) |
| `invalid token payload` | Token lacks required claims | Go to login |
| `invalid account` | User no longer exists | Wipe session → login |
| `you are logged out pls login again` | Token revoked (logout / rotation / password change / logout-all) | Wipe session → login (rotation will fail too) |

⚠️ Do **not** string-match `err_message` for control flow beyond what is necessary; use the HTTP status and treat "401 after a failed rotation" as "session over".

### 8.3 Recommended architecture 💡

```mermaid
flowchart LR
    UI[UI / ViewModel] --> REPO[Repositories]
    REPO --> API[Retrofit ApiService]
    API --> OK[OkHttpClient]
    OK --> I1[AuthInterceptor<br/>adds Bearer access]
    OK --> I2[TokenAuthenticator<br/>on 401 -> rotate once]
    I2 --> TS[(TokenStore<br/>encrypted DataStore)]
    I1 --> TS
    I2 --> RAPI[Separate Retrofit client<br/>no interceptors<br/>POST user/rotate-token]
    I2 -- rotate failed --> SM[SessionManager<br/>emit LoggedOut]
    SM --> UI
```

Key design points:
1. **Two OkHttp clients.** The main client has the interceptor + authenticator. A second, *bare* client is used only for `rotate-token`, so the authenticator can never recurse.
2. **Authenticator (not interceptor) performs refresh** — it is invoked by OkHttp on 401, on a background thread, and can retry the original request.
3. **Single-flight refresh.** Wrap the refresh in a `synchronized`/`Mutex` block and, after acquiring it, compare the token used by the failed request with the stored one; if they differ another request already refreshed → just retry with the new token. This matters because **rotation revokes the old pair**: a second parallel refresh with the old refresh token would get **401** and would log the user out by mistake.
4. **Stop conditions.** If rotate returns 401 → clear tokens, emit `LoggedOut`. If it returns 409 (should not happen after a 401 on an expired token) → do not loop; retry the original request once with the stored token, else treat as an error.
5. **Never refresh on 401 from `/auth/*`** (login errors are also 401).
6. **Optional proactive refresh:** decode `exp`; if `exp - now ≤ 5 min` rotation is allowed (it will be rejected earlier). Reactive refresh via the Authenticator is sufficient and simpler.
7. **Secure storage:** DataStore (Preferences/Proto) holding values encrypted with an Android Keystore AES-GCM key (e.g. Tink `AeadSerializer` / `EncryptedFile`). Never log tokens.
8. **Logout cleanup:** call `POST /user/logout` (best-effort; ignore network failure), then wipe the DataStore, in-memory caches, Room data and cancel in-flight work. For "log out of all devices" send `{"actions":0}`.
9. **Password change elsewhere / password reset:** the next call returns 401 and rotation fails → you land in the same "session over" path.

### 8.4 Token lifecycle sequence (rotation)

```mermaid
sequenceDiagram
    autonumber
    participant UI as App
    participant OK as OkHttp (Authenticator)
    participant API as Backend
    participant RD as Redis

    UI->>OK: GET /booking/mine (Bearer access)
    OK->>API: request
    API-->>OK: 401 invalid or expired token
    OK->>OK: lock, compare stored vs used token
    OK->>API: POST /user/rotate-token (Bearer refresh, bare client)
    API->>API: verify refresh, check Redis + changeCredentialTime
    API->>API: access exp - now <= 5 min? yes (expired)
    API->>API: create new access+refresh (new jti)
    API->>RD: SET User::sub::Revoke_Token::oldJti (TTL)
    API-->>OK: 200 {access_token, refresh_token}
    OK->>OK: save new tokens, unlock
    OK->>API: retry GET /booking/mine (Bearer new access)
    API-->>OK: 200
    OK-->>UI: response
    Note over OK,API: If rotate returns 401 -> clear tokens -> LoggedOut
```

---

## 9. Authorization and User Roles

### 9.1 How it works ✅

`authorization([roles])` compares `req.user.role` (from the database, loaded by `authentication`) with an allow-list. Failure → **403** `forbidden account`. Ownership checks are done in services and are reported as **404** (so the existence of other people's resources is not revealed) or **403/409** as noted per endpoint.

### 9.2 Permissions matrix

Legend: ✔ allowed · ✖ 403 · 🔓 public (no token)

| Endpoint | Public | Student | Owner | Admin |
|---|:--:|:--:|:--:|:--:|
| `GET /` | 🔓 | | | |
| `POST /auth/signup`, `confirm_otp`, `resend_otp`, `login`, `forget_password_send_otp`, `update_password` | 🔓 | | | |
| `GET/PATCH /user/profile` | ✖ | ✔ | ✔ | ✔ |
| `PATCH /user/switch-role` | ✖ | ✔ | ✔ | ✖ |
| `POST /user/rotate-token` (refresh token) | ✖ | ✔ | ✔ | ✔ |
| `POST /user/logout` (access token) | ✖ | ✔ | ✔ | ✔ |
| `PATCH /user/profile-image`, `GET /user/image/*path` | ✖ | ✔ | ✔ | ✔ (image: any authenticated role) |
| `PATCH /user/verify/:userId` | ✖ | ✖ | ✖ | ✔ |
| `GET /property/explore`, `/recommended`, `/recent` | ✖ | ✔ | ✖ | ✖ |
| `GET /property/mine`, `/dashboard` | ✖ | ✖ | ✔ | ✖ |
| `GET /property/review-queue`, `PATCH /property/:id/review` | ✖ | ✖ | ✖ | ✔ |
| `POST /property`, `PATCH/DELETE /property/:id`, `/submit`, rooms, beds, photos | ✖ | ✖ | ✔ (own) | ✖ |
| `GET /property/:propertyId` | ✖ | ✔ | ✔ | ✔ |
| `GET/POST/DELETE /favorite…` | ✖ | ✔ | ✖ | ✖ |
| `POST /booking`, `GET /booking/mine`, `PATCH /booking/:id/cancel` | ✖ | ✔ | ✖ | ✖ |
| `GET /booking/requests`, `PATCH /booking/:id/approve|reject` | ✖ | ✖ | ✔ (own) | ✖ |
| `GET /occupancy/…`, `PATCH /occupancy/beds/…` | ✖ | ✖ | ✔ (own) | ✖ |
| `GET/PATCH /notification…` | ✖ | ✔ | ✔ | ✔ (own) |
| `POST /assistant/search` | ✖ | ✔ | ✖ | ✖ |
| `POST /assistant/sync`, `GET /assistant/health`, `/assistant/faqs` CRUD | ✖ | ✖ | ✖ | ✔ |
| `/community/*` (all 8) | ✖ | ✔ | ✖ | ✖ |

⚠️ Consequences for the app:
- A user in **owner** mode gets **403** on student screens (explore, favorites, booking, community, assistant). The app must show role-specific navigation based on `role` from the profile/login response, and re-fetch the profile after `switch-role`.
- Admin endpoints are listed for completeness; a student/owner mobile app normally does not call them.

### 9.3 Ownership / resource restrictions

| Resource | Rule |
|---|---|
| Property (edit/rooms/beds/photos/submit/delete) | Must be the owner and not `archived` → else **404** `Invalid Property Id or Not Authorized` |
| Property details | Visible to anyone authenticated **only if `active`**; owner and admin can also see non-active; `archived` → 404 for everyone |
| Address / exact location | Only owner, admin, or a student with an `approved`/`movedIn` booking for that property; others get `address: null` and a rounded (~100 m) location |
| Owner phone | Only returned to the student with an `approved`/`movedIn` booking (details endpoint and own bookings list) |
| Booking approve/reject | Owner of that booking only → else **404** |
| Booking cancel | Student who created it only → else **404** |
| Occupancy | Owner of the property only |
| Notifications | Only your own (`markRead` on someone else's id → **404**) |
| Group requests (accept/decline) | Only the group creator → else **404** |
| Images (`/user/image/*path`) | Any authenticated user may fetch **property photos** and **profile images** (key prefix whitelist) — nothing else |

---

## 10. Complete API Endpoint Reference

### 10.0 How to read this section

- **Base URL** is prepended to every path (see [§4.1](#41-base-url-and-environments)).
- **Auth** column values: `None`, `Bearer (access)`, `Bearer (refresh)`.
- Every endpoint that needs a token uses the header `Authorization: Bearer <token>`; JSON bodies additionally need `Content-Type: application/json`. These two headers are not repeated in every table; only endpoint-specific headers are.
- Success bodies are shown **inside the envelope** `{ "message": true, "status": N, "data": …, "extra": … }`. `extra` is informational.
- **Common errors** apply to the endpoints that list them in the *Common* row:

| Code | HTTP | `err_message` (examples) | Applies when |
|---|---|---|---|
| **CE-VAL** | 400 | `Validation Error` (+ `cause` = Zod issues) | Endpoint has a schema and input is wrong/unknown |
| **CE-401** | 401 | see [§8.2](#82-401-messages-you-may-see-all-http-401) | Any endpoint with Bearer auth |
| **CE-403** | 403 | `forbidden account` | Role not in the endpoint's allow-list |
| **CE-429** | 429 | `too many requests` | IP rate limits ([§18](#18-rate-limiting)) |
| **CE-500** | 500 | `Internal server error` (production) | Unexpected failure (DB, Redis, R2 …) |

- Examples use realistic but fictional ids (`665f…`).

---

### 10.1 Auth module (`/auth`) — 6 endpoints

All `/auth/*` routes are **public** and additionally limited to 40 requests / 10 min / IP (CE-429).

---

#### 10.1.1 Sign up

**Method:** POST  **Path:** `/auth/signup`  **Auth:** None

**Description:** Creates an *unconfirmed* account and e-mails a 6-digit OTP.

**Request Body:**

| Field | Type | Required | Constraints |
|---|---|---|---|
| `role` | string enum | ✔ | `"student"` or `"owner"` only |
| `fullName` | string | ✔ | 3–80 chars (trimmed) |
| `email` | string | ✔ | valid e-mail, ≤ 254, lower-cased |
| `phone` | string | ✔ | Egyptian mobile (see §6.2) → stored as `+20…` |
| `password` | string | ✔ | 8–128, upper+lower+digit+special |

```json
{
  "role": "student",
  "fullName": "Ahmed Hassan",
  "email": "ahmed@example.com",
  "phone": "01012345678",
  "password": "Str0ng!Pass"
}
```

**Success (201):**

```json
{
  "message": true,
  "status": 201,
  "data": {
    "_id": "665f1c2e8a1b2c3d4e5f6a7b",
    "fullName": "Ahmed Hassan",
    "email": "ahmed@example.com",
    "role": "student",
    "image": null
  },
  "extra": "user signup successfully, check your email for the OTP"
}
```

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 400 | Invalid input / extra keys / `role: "admin"` | `Validation Error` |
| 409 | E-mail already registered (even if not yet confirmed) | `email already exist go to login` |
| 409 | Phone already registered | `phone already exist go to login` |
| 500 | OTP e-mail could not be sent (the user is deleted again) | `failed to send the email, try again later` |
| Common | CE-429, CE-500 | |

**Business Logic:** checks e-mail then phone uniqueness; creates the user (password hashed, phone encrypted); generates OTP (Redis, TTL `OTP_TTL`); sends e-mail via Brevo. On e-mail failure the user row is removed.

**Android Notes:** Navigate to an OTP screen on 201. If the user comes back later with the same e-mail they get 409 → send them to "confirm e-mail" (`resend_otp`) instead of sign-up. Display `cause` messages per field for 400.

---

#### 10.1.2 Confirm e-mail OTP

**Method:** PATCH  **Path:** `/auth/confirm_otp`  **Auth:** None

**Description:** Verifies the OTP and marks the e-mail as confirmed.

**Request Body:** `{ "email": string, "otp": string(6 digits) }` (both required)

```json
{ "email": "ahmed@example.com", "otp": "483920" }
```

**Success (200):** *(no `data`)*

```json
{ "message": true, "status": 200, "extra": "email confirmed successfully" }
```

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 400 | Unknown e-mail **or** already confirmed | `the user not exists or already confirmed` |
| 400 | Wrong / expired OTP | `OTP is wrong or expired` |
| 429 | ≥ `OTP_MAX_ATTEMPTS` wrong attempts | `too many wrong attempts, request a new OTP` |
| Common | CE-VAL, CE-429, CE-500 | |

**Android Notes:** `otp` must be a **string** (leading zeros are impossible – OTP is 100000–999999 – but still send a string). After 200 go to login (no tokens are issued here). After 429 force "resend".

---

#### 10.1.3 Resend OTP

**Method:** POST  **Path:** `/auth/resend_otp`  **Auth:** None

**Description:** Sends a new confirmation OTP for an unconfirmed account.

**Request Body:** `{ "email": string }`

**Success (200):** `{ "message": true, "status": 200, "extra": "otp sent successfully" }`

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 400 | Unknown or already confirmed | `the user not exists or already confirmed` |
| 409 | Previous OTP still valid | `the old OTP is active to use ,you can resend a new OTP after N seconds` |
| 429 | Too many OTP requests (3 / 30 min in the example config) | `You have made too many requests ,try again later` |
| 500 | E-mail send failed | `failed to send the email, try again later` |
| Common | CE-VAL, CE-429 | |

**Android Notes:** Parse the remaining seconds from the 409 message only as a *hint* (regex `after (\d+) seconds`); otherwise use a fixed cooldown timer (e.g. 60 s) in the UI.

---

#### 10.1.4 Login

**Method:** POST  **Path:** `/auth/login`  **Auth:** None

**Description:** Authenticates with e-mail **or** phone and returns the token pair.

**Request Body:**

| Field | Type | Required | Constraints |
|---|---|---|---|
| `identifier` | string | ✔ | 3–254; contains `@` ⇒ e-mail, otherwise phone (any accepted Egyptian format) |
| `password` | string | ✔ | 1–128 (no complexity check on login) |

```json
{ "identifier": "ahmed@example.com", "password": "Str0ng!Pass" }
```

**Success (200):**

```json
{
  "message": true,
  "status": 200,
  "data": {
    "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "_id": "665f1c2e8a1b2c3d4e5f6a7b",
      "fullName": "Ahmed Hassan",
      "email": "ahmed@example.com",
      "role": "student",
      "image": null
    }
  },
  "extra": "user logged in successfully"
}
```

⚠️ Token field names are **snake_case** (`access_token`, `refresh_token`).

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 401 | Unknown user or wrong password | `email, phone or password not valid` |
| 403 | Credentials right, e-mail not confirmed | `please confirm your email first` |
| Common | CE-VAL, CE-429, CE-500 | |

**Android Notes:** On 403 route to the OTP screen (and call `resend_otp` if desired). Persist both tokens, then fetch `GET /user/profile` for full user data (`user.image` here is an R2 *key*, see §13).

---

#### 10.1.5 Forgot password – send OTP

**Method:** POST  **Path:** `/auth/forget_password_send_otp`  **Auth:** None

**Request Body:** `{ "email": string }`

**Success (200):** `{ "message": true, "status": 200, "extra": "if the email is registered, an otp was sent" }` (same answer whether or not the e-mail exists).

**Possible Errors:**

| HTTP | Condition |
|---|---|
| 409 | An OTP for password reset is still active (`the old OTP is active to use ,you can resend a new OTP after N seconds`) |
| 429 | Too many OTP requests (`You have made too many requests ,try again later`) |
| 500 | E-mail send failed (`failed to send the email, try again later`) |
| Common | CE-VAL, CE-429 | 

**Business Logic:** Only **confirmed** accounts get an OTP (action key `ForgotPassword`, separate from the confirmation OTP).

**Android Notes:** Always show a neutral "if the e-mail exists, we sent a code" message; keep a cooldown timer.

---

#### 10.1.6 Reset password with OTP

**Method:** PATCH  **Path:** `/auth/update_password`  **Auth:** None

**Request Body:**

| Field | Type | Required | Constraints |
|---|---|---|---|
| `email` | string | ✔ | e-mail |
| `otp` | string | ✔ | 6 digits |
| `newPassword` | string | ✔ | same rules as sign-up password |

**Success (200):** `{ "message": true, "status": 200, "extra": "password updated successfully" }`

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 400 | Unknown/unconfirmed e-mail, wrong or expired OTP | `OTP is wrong or expired` |
| 429 | Too many wrong attempts | `too many wrong attempts, request a new OTP` |
| Common | CE-VAL, CE-429 | |

**Side effects:** `changeCredentialTime = now` ⇒ every existing access/refresh token of the user is invalid.

**Android Notes:** Clear any stored session, navigate to Login.

---

### 10.2 User module (`/user`) — 8 endpoints

#### 10.2.1 Get profile

**Method:** GET  **Path:** `/user/profile`  **Auth:** Bearer (access)  **Roles:** student, owner, admin

**Success (200) – student (and admin):**

```json
{
  "message": true,
  "status": 200,
  "data": {
    "_id": "665f1c2e8a1b2c3d4e5f6a7b",
    "fullName": "Ahmed Hassan",
    "email": "ahmed@example.com",
    "phone": "+201012345678",
    "role": "student",
    "gender": "male",
    "language": "en",
    "image": "sakanak/User/665f1c2e8a1b2c3d4e5f6a7b/profile/0c1e…__me.jpg",
    "university": "du_nuba",
    "faculty": "Computer Science",
    "studentId": "20201234",
    "emergencyContact": { "name": "Hassan Ali", "relation": "Father", "phone": "+201112223334" },
    "isVerified": false,
    "createdAt": "2026-12-01T10:00:00.000Z",
    "stats": { "bookings": 2, "saved": 5 }
  }
}
```

**Owner variant:** `stats` is `{ "properties": 3, "responseRate": 80, "hostingYears": 0 }` (`responseRate` is an integer percentage or `null` when the owner has no requests yet; `properties` excludes archived).

| Field | Type | Nullable | Notes |
|---|---|---|---|
| `phone` | string | ✔ | Decrypted `+20…` |
| `gender`, `image`, `university`, `faculty`, `studentId`, `emergencyContact` | | ✔ | `null` when unset |
| `image` | string | ✔ | **Storage key**, not a URL — load through `GET /user/image/<key>` |
| `isVerified` | boolean | | `true` after admin verification |
| `stats` | object | | Shape depends on role (see above) → model every stat as nullable |

**Possible Errors:** CE-401, CE-403, CE-500.

**Android Notes:** Use `role` to decide navigation. Cache but refresh after profile edits, role switch or when an admin verifies the user (a `system` notification is created, see §14).

---

#### 10.2.2 Update profile

**Method:** PATCH  **Path:** `/user/profile`  **Auth:** Bearer (access)  **Roles:** student, owner, admin

**Request Body** (strict; **at least one** field):

| Field | Type | Constraints |
|---|---|---|
| `fullName` | string | 3–80 |
| `phone` | string | Egyptian mobile |
| `gender` | `male` \| `female` | |
| `language` | `en` \| `ar` | |
| `university` | `UniversityEnum` | |
| `faculty` | string | 2–80 |
| `studentId` | string | 3–40 |
| `emergencyContact` | object `{name: 2–80, relation: 2–40, phone: Egyptian mobile}` | all three required inside the object |

```json
{ "gender": "male", "university": "du_nuba", "faculty": "Engineering", "studentId": "20201234" }
```

**Success (200):** same shape as `GET /user/profile`, `extra: "Profile updated successfully"`.

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 409 | Phone belongs to another user | `phone already exist` |
| Common | CE-VAL, CE-401, CE-403, CE-500 | |

**Business Logic:** Changing `university` or `studentId` **clears the verification** (`isVerified` becomes `false`) until an admin verifies again. Fields cannot be cleared (omit = unchanged; there is no way to set `null`). `gender` is **required for booking gender-restricted properties**.

**Android Notes:** Send only the changed fields.

---

#### 10.2.3 Switch role

**Method:** PATCH  **Path:** `/user/switch-role`  **Auth:** Bearer (access)  **Roles:** student, owner

**Request Body:** `{ "role": "student" | "owner" }` (strict)

**Success (200):** `{ "message": true, "status": 200, "data": { "role": "owner" }, "extra": "switched to owner mode" }`

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 409 | Already in that mode | `you are already in owner mode` |
| 403 | Admin | `forbidden account` |
| Common | CE-VAL, CE-401, CE-500 | |

**Android Notes:** Tokens stay valid (role is not in the token). Re-fetch the profile and rebuild navigation.

---

#### 10.2.4 Rotate tokens (refresh)

**Method:** POST  **Path:** `/user/rotate-token`  **Auth:** **Bearer (refresh)**

**Headers:** `Authorization: Bearer <refresh_token>`  **Body:** none

**Success (200):**

```json
{
  "message": true,
  "status": 200,
  "data": { "access_token": "eyJ…", "refresh_token": "eyJ…" },
  "extra": "token rotated successfully"
}
```

(No `user` object here, unlike login.)

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 401 | Refresh token invalid/expired/revoked, user gone, or credentials changed | see §8.2 |
| 409 | Access token of this pair still has **> 5 minutes** of life | `sorry we cannot create new login credentials while current access token still within valid time range` |
| Common | CE-429 (global), CE-500 | |

**Side effects:** old `jti` revoked in Redis (old access + refresh die instantly).

**Android Notes:** See §8. Call from the Authenticator only, with a client that has no interceptors.

---

#### 10.2.5 Logout

**Method:** POST  **Path:** `/user/logout`  **Auth:** Bearer (**access**)  **Roles:** any authenticated

**Request Body** (strict object, required):

| Field | Type | Default | Meaning |
|---|---|---|---|
| `actions` | number `0` \| `1` | `1` | `1` = this session; `0` = all devices |

```json
{}
```
```json
{ "actions": 0 }
```

**Success (200):** `{ "message": true, "status": 200, "extra": "user logged out successfully" }` — for `actions: 0` the text is `"users logged out successfully"`.

**Possible Errors:** CE-VAL (e.g. `{"actions":"ALL"}` or a missing body), CE-401, CE-500.

**Side effects:** `actions=1`: Redis revocation of the session's `jti`. `actions=0`: `changeCredentialTime = now`.

**Android Notes:** Wipe local data regardless of the response. Use `{}` for the default.

---

#### 10.2.6 Upload profile image

**Method:** PATCH  **Path:** `/user/profile-image`  **Auth:** Bearer (access)  **Roles:** student, owner, admin

**Content-Type:** `multipart/form-data`

| Part name | Type | Required | Constraints |
|---|---|---|---|
| `attachment` | file | ✔ | exactly one file; JPEG / PNG / GIF / WebP (by file signature); ≤ 5 MB |

**Success (200):**

```json
{ "message": true, "status": 200, "data": "sakanak/User/665f1c2e8a1b2c3d4e5f6a7b/profile/5d2c…__avatar.jpg" }
```

`data` is a **plain string** (the storage key), not an object.

**Possible Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 400 | No file | `file is required` |
| 400 | Larger than 5 MB | `File too large` (multer text) |
| 400 | Wrong part name / more than one file | `Unexpected field` |
| 400 | Not an allowed image type | `Invalid file format` |
| Common | CE-401, CE-403, CE-500 | |

**Side effects:** uploads new image, saves key on the user, **deletes the previous image** from storage.

**Android Notes:** See §13 for the Retrofit part and for displaying images.

---

#### 10.2.7 Stream an image (profile image / property photo)

**Method:** GET  **Path:** `/user/image/{key}`  **Auth:** Bearer (access) — **any** role

**Path:** the *whole storage key including slashes*, e.g. `/user/image/sakanak/Property/9f3c…/1a2b…__living.jpg`.

**Success (200):** raw image bytes. Headers: `Content-Type` (from storage), `Cache-Control: private, max-age=3600`, `Cross-Origin-Resource-Policy: cross-origin`.

**Possible Errors:** 404 `file not found` (key outside the two allowed prefixes, contains `..`, or object missing); CE-401; CE-VAL (empty path).

**Only these keys are served:** `sakanak/Property/…` and `sakanak/User/<24-hex user id>/profile/…`.

**Android Notes:** Images are **private** — `ImageView`/Coil/Glide requests must carry the `Authorization` header (see §13.4). Build the URL as `BASE_URL + "user/image/" + key` (do not URL-encode the slashes; key characters are limited to `[A-Za-z0-9._-]` and `/`).

---

#### 10.2.8 Verify a user (admin)

**Method:** PATCH  **Path:** `/user/verify/{userId}`  **Auth:** Bearer (access)  **Roles:** admin

**Path:** `userId` (24-hex). **Body:** `{ "verified": boolean }` (strict, required)

**Success (200):** `{ "message": true, "status": 200, "data": { "_id": "…", "isVerified": true } }`

**Errors:** 404 `User not found`; CE-VAL/401/403/500.

**Side effects:** `verifiedAt` set/cleared; when verifying, a `system` notification is created for that user (`"Student ID Verified"` / `"Owner verified"`).

**Android Notes:** Admin-only; not needed in the student/owner app.

---

### 10.3 Property module (`/property`) — 19 endpoints

**Route-order warning:** fixed paths (`explore`, `recommended`, `recent`, `mine`, `dashboard`, `review-queue`) are matched before `/:propertyId`. Never call `GET /property/<one of those words>` expecting an id.

**Property lifecycle:** `draft → underReview → active` (or `rejected → (edit) → submit again`); owner delete → `archived` (if it has booking history) or physically removed.

#### Card object (used by explore, recommended, recent, mine, favorites, assistant)

```json
{
  "_id": "665f2a…",
  "title": "Sunny shared apartment near campus",
  "type": "apartment",
  "price": 1800,
  "status": "active",
  "university": "du_nuba",
  "area": "Nubaria",
  "city": "Beheira",
  "distanceMinutes": 10,
  "bedrooms": 2,
  "bedsTotal": 4,
  "bedsAvailable": 3,
  "amenities": ["wifi", "ac"],
  "cover": "sakanak/Property/9f3c…/1a2b…__living.jpg",
  "isVerified": true,
  "isNew": false,
  "isFavorite": false,
  "approxLocation": { "lat": 30.123, "lng": 30.456 }
}
```

| Field | Type | Nullable |
|---|---|---|
| `university`, `area`, `city`, `distanceMinutes`, `cover`, `approxLocation` | | ✔ (`null`) |
| `cover` | string key of the first photo | ✔ |
| `isNew` | `true` if created within the last 7 days | |
| `isVerified` | `true` if an admin approved it | |
| `approxLocation` | `{lat, lng}` rounded to 3 decimals (~100 m) | ✔ |

---

#### 10.3.1 Explore (search/filter/sort)

**Method:** GET  **Path:** `/property/explore`  **Auth:** Bearer (access)  **Roles:** student

**Query Parameters** (all optional; unknown keys → 400):

| Parameter | Type | Constraints / behaviour |
|---|---|---|
| `search` | string | ≤ 100. Case-insensitive match on `title`, `area`, `city`, or on the English name of a university (e.g. `Cairo`) |
| `areas` | string (CSV) | up to 10 area names, e.g. `Nubaria,Smouha`; exact (case-insensitive) match on `area` |
| `university` | `UniversityEnum` | exact |
| `minPrice`, `maxPrice` | integer ≥ 0 (digits) | `minPrice ≤ maxPrice` else 400 on `minPrice`; filters `price` |
| `bedrooms` | integer | `bedrooms ≥ value` |
| `capacity` | integer | `bedsTotal ≥ value` |
| `type` | `apartment` \| `sharedRoom` | |
| `amenities` | string (CSV of `AmenityEnum`) | **all** listed amenities required |
| `sort` | `recommended` \| `priceAsc` \| `priceDesc` \| `newest` | default `recommended` (verified first, then newest) |
| `page` | integer ≥ 1 | default 1 |
| `limit` | integer 1–50 | default 10 |

Only `status = active` listings are returned.

**Request example:** `GET /property/explore?university=du_nuba&maxPrice=2500&amenities=wifi,ac&sort=priceAsc&page=1&limit=10`

**Success (200):**

```json
{
  "message": true,
  "status": 200,
  "data": {
    "dataInfo": { "count": 23, "totalPages": 3, "page": 1, "limit": 10 },
    "data": [ { "…card…": "see Card object" } ]
  }
}
```

⚠️ Note the double nesting: envelope `data` → object with `dataInfo` and **another** `data` array.

**Errors:** CE-VAL (bad enum, CSV item invalid, `minPrice > maxPrice`, unknown param), CE-401, CE-403 (owner/admin), CE-500.

**Android Notes:** Debounce `search`. Join selected amenities/areas with `,`. Use `dataInfo.totalPages` for paging ([§16](#16-pagination-search-filtering-and-sorting)).

---

#### 10.3.2 Recommended

**Method:** GET  **Path:** `/property/recommended`  **Auth:** access  **Roles:** student

**Query:** `limit` (1–50, default 6). *(no `page`; any other key → 400)*

**Success (200):** `data` is a **flat array of cards** (no `dataInfo`):

```json
{ "message": true, "status": 200, "data": [ { "…card…": "…" } ] }
```

**Business Logic:** active listings at the student's `university` (newest verified first); if the student has no university or none match, falls back to the latest active listings.

**Errors:** CE-VAL, CE-401, CE-403, CE-500.

---

#### 10.3.3 Recent

**Method:** GET  **Path:** `/property/recent`  **Auth:** access  **Roles:** student

**Query:** `limit` (1–50, default 6). **Success:** flat array of cards ordered by `createdAt` desc. **Errors:** as above.

---

#### 10.3.4 My listings (owner)

**Method:** GET  **Path:** `/property/mine`  **Auth:** access  **Roles:** owner

**Query:**

| Parameter | Type | Notes |
|---|---|---|
| `status` | `draft` \| `underReview` \| `active` \| `rejected` | optional (archived is never listed) |
| `page` | int ≥ 1 | default 1 |
| `limit` | int 1–50 | default 10 |

**Success (200):**

```json
{
  "message": true,
  "status": 200,
  "data": {
    "summary": { "totalListings": 3, "bedsTotal": 12, "bedsAvailable": 7, "estMonthlyRevenue": 9600 },
    "counts": { "all": 3, "active": 2, "underReview": 0, "draft": 1, "rejected": 0 },
    "dataInfo": { "count": 3, "totalPages": 1, "page": 1, "limit": 10 },
    "data": [ { "…card…": "status may be draft/underReview/rejected" } ]
  }
}
```

`summary` and `counts` always cover **all** non-archived listings regardless of the `status`/page filter. `estMonthlyRevenue` = sum of `price` of occupied beds.

**Errors:** CE-VAL, CE-401, CE-403, CE-500.

---

#### 10.3.5 Owner dashboard

**Method:** GET  **Path:** `/property/dashboard`  **Auth:** access  **Roles:** owner  **Params:** none

**Success (200):**

```json
{
  "message": true,
  "status": 200,
  "data": {
    "properties": { "total": 3, "active": 2 },
    "beds": { "total": 8, "available": 4, "pending": 1, "occupied": 3 },
    "pendingRequests": 2,
    "occupancyRate": 37.5,
    "occupancyTarget": 85,
    "recentActivity": [
      { "type": "booking", "bookingId": "665f…", "status": "pending",
        "message": "Sara requested Bed A in Sunny shared apartment", "createdAt": "2026-12-09T18:00:00.000Z" },
      { "type": "property", "propertyId": "665f…", "message": "Sunny shared apartment was verified",
        "createdAt": "2026-12-05T09:00:00.000Z" }
    ]
  }
}
```

- `beds` counts only beds of **active** properties. `occupancyRate` is a percentage with 1 decimal. `recentActivity` has ≤ 5 items; items of `type: "booking"` carry `bookingId`+`status`, items of `type: "property"` carry `propertyId` (no `status`) → model the item as a class with nullable fields.

**Errors:** CE-401, CE-403, CE-500.

---

#### 10.3.6 Review queue (admin)

**Method:** GET  **Path:** `/property/review-queue`  **Auth:** access  **Roles:** admin

**Query:** `page` (default 1), `limit` (default 10). **Success:** `{ dataInfo, data: [raw Property documents with owner: {_id, fullName, email, image, verifiedAt}] }`, oldest first. **Errors:** CE-VAL/401/403/500.

---

#### 10.3.7 Create listing (draft)

**Method:** POST  **Path:** `/property`  **Auth:** access  **Roles:** owner

**Request Body** (strict):

| Field | Type | Required | Constraints |
|---|---|---|---|
| `title` | string | ✔ | 5–100 |
| `type` | `apartment` \| `sharedRoom` | ✔ | |
| `price` | integer | ✔ | 100–200000 (EGP/month) |

**Success (201):** raw Property document, `extra: "property saved as draft"`:

```json
{
  "message": true,
  "status": 201,
  "data": {
    "_id": "665f2a…",
    "owner": "665f1c…",
    "folderId": "9f3c1e52-…",
    "title": "Sunny shared apartment near campus",
    "type": "apartment",
    "price": 1800,
    "genderPolicy": "any",
    "bathrooms": 1,
    "amenities": [],
    "houseRules": [],
    "photos": [],
    "rooms": [],
    "bedrooms": 0,
    "bedsTotal": 0,
    "status": "draft",
    "createdAt": "2026-12-10T02:30:00.000Z",
    "updatedAt": "2026-12-10T02:30:00.000Z",
    "__v": 0
  },
  "extra": "property saved as draft"
}
```

Keep only `_id` and the fields you need; unset optional fields are absent. (`location` may be absent or an object with empty `coordinates` — treat "no coordinates" as no location. **[unverified detail]**)

**Errors:** CE-VAL, CE-401, CE-403, CE-500.

---

#### 10.3.8 Property details

**Method:** GET  **Path:** `/property/{propertyId}`  **Auth:** access  **Roles:** student, owner, admin

**Success (200):**

```json
{
  "message": true,
  "status": 200,
  "data": {
    "_id": "665f2a…",
    "title": "Sunny shared apartment near campus",
    "description": "Two bedrooms…",
    "type": "apartment",
    "price": 1800,
    "status": "active",
    "rejectReason": null,
    "university": "du_nuba",
    "area": "Nubaria",
    "city": "Beheira",
    "distanceMinutes": 10,
    "genderPolicy": "any",
    "bathrooms": 1,
    "bedrooms": 2,
    "bedsTotal": 4,
    "bedsAvailable": 3,
    "amenities": ["wifi", "ac"],
    "houseRules": ["noSmoking", "quietHours"],
    "quietHoursFrom": "22:00",
    "photos": ["sakanak/Property/9f3c…/1a2b…__living.jpg"],
    "isVerified": true,
    "isFavorite": false,
    "rooms": [
      { "_id": "665f2b…", "name": "Room 1", "label": null,
        "beds": [ { "_id": "665f2c…", "label": "A", "price": 1800, "isAvailable": true } ] }
    ],
    "address": null,
    "location": { "lat": 30.123, "lng": 30.456 },
    "owner": {
      "_id": "665f1c…", "fullName": "Mona Owner", "image": null,
      "isVerified": true, "responseRate": 80, "phone": null
    }
  }
}
```

**Privacy rules ✅:**
- `address` and exact `location` are returned only to the owner, an admin, or a student whose booking for this property is `approved` or `movedIn`. Everyone else gets `address: null` and a **rounded** `location`.
- `owner.phone` is returned **only** to a student with an `approved`/`movedIn` booking (not even to the owner themself) — otherwise `null`.
- `rejectReason` is only filled for the property's owner.
- `location` can be `null` if no coordinates were saved.

**Errors:** 404 `Property not found` (missing id, archived, or not active and caller is neither owner nor admin); CE-VAL, CE-401, CE-403, CE-500.

**Android Notes:** `rooms[].beds[]` gives the `bedId` needed for `POST /booking`. `isAvailable=false` beds must be disabled. After a booking is approved re-fetch this endpoint to receive the address/phone.

---

#### 10.3.9 Update listing

**Method:** PATCH  **Path:** `/property/{propertyId}`  **Auth:** access  **Roles:** owner (own)

**Request Body** (strict, **at least one** field, all optional):

| Field | Type | Constraints |
|---|---|---|
| `title` | string | 5–100 |
| `type` | enum | `apartment` \| `sharedRoom` |
| `price` | integer | 100–200000 |
| `description` | string | ≤ 2000 |
| `university` | `UniversityEnum` | |
| `area` | string | 2–60 |
| `city` | string | 2–60 |
| `distanceMinutes` | integer | 0–120 |
| `address` | string | 5–200 |
| `location` | `{ "lat": number, "lng": number }` | lat −90..90, lng −180..180 |
| `genderPolicy` | `male` \| `female` \| `any` | |
| `bathrooms` | integer | 0–10 |
| `amenities` | `AmenityEnum[]` | ≤ 10, de-duplicated |
| `houseRules` | `HouseRuleEnum[]` | ≤ 10, de-duplicated |
| `quietHoursFrom` | string | `HH:mm` (00:00–23:59) |

```json
{
  "description": "Bright apartment, 10 minutes from campus.",
  "university": "du_nuba", "area": "Nubaria", "city": "Beheira",
  "distanceMinutes": 10, "address": "12 Example St.",
  "location": { "lat": 30.12345, "lng": 30.45678 },
  "genderPolicy": "any", "amenities": ["wifi", "ac"], "houseRules": ["noSmoking"]
}
```

**Success (200):** raw updated Property document, `extra: "property updated successfully"`. (Arrays are replaced, not merged; coordinates are stored GeoJSON `[lng, lat]` but you never send GeoJSON.)

**Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 404 | Not found / not yours / archived | `Invalid Property Id or Not Authorized` |
| 409 | Listing is `underReview` | `the property is under review and cannot be edited now` |
| 409 | Status changed meanwhile | `the property cannot be edited now` |
| Common | CE-VAL, CE-401, CE-403, CE-500 | |

**Business logic:** allowed in `draft`, `rejected`, `active`. Editing an **active** listing keeps it active (no re-review) and re-syncs the AI index.

---

#### 10.3.10 Delete listing

**Method:** DELETE  **Path:** `/property/{propertyId}`  **Auth:** access  **Roles:** owner (own)

**Success (200):** `{ "message": true, "status": 200, "extra": "property deleted successfully" }` (no `data`)

**Errors:** 404 `Invalid Property Id or Not Authorized`; 409 `the property has pending, approved or active bookings`; CE-VAL/401/403/500.

**Business logic:** refused while any booking is `pending`/`approved`/`movedIn`. If the property has any booking history it becomes `archived` (hidden everywhere); otherwise beds, document and R2 photos are deleted. In both cases all favourites of it are removed and it leaves the AI index.

---

#### 10.3.11 Submit for review

**Method:** PATCH  **Path:** `/property/{propertyId}/submit`  **Auth:** access  **Roles:** owner (own)  **Body:** none

**Success (200):** raw Property with `status: "underReview"`, `extra: "property submitted for review"`.

**Errors:**

| HTTP | Condition | `err_message` / `cause` |
|---|---|---|
| 400 | Incomplete listing | `Listing is incomplete: university, area, …` and `cause: ["university","area",…]` (array of missing items; the possible items are `university`, `area`, `city`, `address`, `location`, `at least one room with one bed`, `at least 3 photos`) |
| 409 | Not `draft`/`rejected` | `only a draft or a rejected property can be submitted` |
| 404 | not yours | `Invalid Property Id or Not Authorized` |
| Common | CE-VAL/401/403/500 | |

**Android Notes:** Use `cause` to highlight the missing wizard steps. The owner cannot edit while under review. A rejected listing shows `rejectReason` in details; fix and submit again.

---

#### 10.3.12 Review listing (admin)

**Method:** PATCH  **Path:** `/property/{propertyId}/review`  **Auth:** access  **Roles:** admin

**Body:** `{ "decision": "approve" | "reject", "reason": string(5–500)? }` — `reason` **required** when rejecting.

**Success (200):** `{ "data": { "_id": "…", "status": "active" | "rejected" } }`.

**Errors:** 404 `Property not found or not under review`; CE-VAL (`A reason is required when rejecting.`), CE-401/403/500.

**Side effects:** `property` notification to the owner (`Listing verified` / `Listing rejected`, `data: {propertyId}`); approval sets `verifiedAt` and indexes the listing in the AI service.

---

#### 10.3.13 Add room (with beds)

**Method:** POST  **Path:** `/property/{propertyId}/rooms`  **Auth:** access  **Roles:** owner (own)

**Body** (strict):

| Field | Type | Required | Constraints |
|---|---|---|---|
| `name` | string | ✔ | 1–40 |
| `label` | string | | 1–40 |
| `beds` | array | ✔ | **1–6** items `{ price: int 100–200000 (required), label?: string 1–10 }` |

```json
{ "name": "Room 1", "beds": [ { "price": 1800 }, { "price": 1800 } ] }
```

**Success (201):**

```json
{
  "message": true,
  "status": 201,
  "data": {
    "room": { "_id": "665f2b…", "name": "Room 1" },
    "beds": [
      { "_id": "665f2c…", "propertyId": "665f2a…", "roomId": "665f2b…", "label": "A", "price": 1800,
        "status": "available", "createdAt": "…", "updatedAt": "…", "__v": 0 }
    ]
  }
}
```

Bed labels are auto-generated `A, B, C…` (first unused in the property) unless you provide `label`.

**Errors:** 400 `a property cannot have more than 10 rooms` / `…more than 30 beds`; 404; 409 (`under review`, `cannot be edited now`); CE-VAL/401/403/500.

Side effects: `bedsTotal` and `bedrooms` (= number of rooms) are recomputed.

---

#### 10.3.14 Delete room

**Method:** DELETE  **Path:** `/property/{propertyId}/rooms/{roomId}`  **Auth:** access  **Roles:** owner (own)

**Success (200):** `{ "message": true, "status": 200, "extra": "room deleted successfully" }`

**Errors:** 404 `Room not found`; 409 `a bed in this room is reserved or occupied`; 409 `an active property needs at least one bed`; 409 `a bed in this room was just reserved, try again`; 409 under review; CE-VAL/401/403/500.

Deletes the room and all its (available) beds.

---

#### 10.3.15 Add bed to a room

**Method:** POST  **Path:** `/property/{propertyId}/rooms/{roomId}/beds`  **Auth:** access  **Roles:** owner (own)

**Body** (strict): `{ "price": int 100–200000 (required), "label": string 1–10 (optional) }`

**Success (201):** raw Bed document (fields: `_id, propertyId, roomId, label, price, status:"available", createdAt, updatedAt, __v`).

**Errors:** 404 `Room not found`; 400 `a property cannot have more than 30 beds`; 409 under review; CE-VAL/401/403/500.

---

#### 10.3.16 Update bed price

**Method:** PATCH  **Path:** `/property/{propertyId}/beds/{bedId}`  **Auth:** access  **Roles:** owner (own)

**Body** (strict): `{ "price": int 100–200000 }` (the only editable bed field)

**Success (200):** raw updated Bed.

**Errors:** 409 `bed not found or it is reserved / occupied` (also when the id doesn't belong to the property); 404 property; CE-VAL/401/403/500.

Existing bookings keep their own `pricePerMonth` snapshot.

---

#### 10.3.17 Delete bed

**Method:** DELETE  **Path:** `/property/{propertyId}/beds/{bedId}`  **Auth:** access  **Roles:** owner (own)

**Success (200):** `extra: "bed deleted successfully"` (no data).

**Errors:** 409 `an active property needs at least one bed`; 409 `bed not found or it is reserved / occupied`; 409 under review; 404 property; CE-VAL/401/403/500.

---

#### 10.3.18 Upload property photos

**Method:** POST  **Path:** `/property/{propertyId}/photos`  **Auth:** access  **Roles:** owner (own)

**Content-Type:** `multipart/form-data`

| Part name | Type | Required | Constraints |
|---|---|---|---|
| `attachment` | file (repeat the part for each file) | ✔ | 1–10 files per request; each JPEG/PNG/GIF/WebP, ≤ 5 MB; **max 10 photos per property in total** |

**Success (201):** `data` is the **complete updated list of photo keys** (strings):

```json
{ "message": true, "status": 201,
  "data": [ "sakanak/Property/9f3c…/1a2b…__living.jpg", "sakanak/Property/9f3c…/7c8d…__kitchen.jpg" ] }
```

**Errors:** 400 `file is required` / `photos are required` / `a property can have 10 photos at most` / `Invalid file format` / `File too large` / `Unexpected field`; 404; 409 under review; CE-401/403/500.

The first key in the array is the **cover** photo. If saving to the DB fails, the just-uploaded objects are removed.

---

#### 10.3.19 Delete property photos

**Method:** DELETE  **Path:** `/property/{propertyId}/photos`  **Auth:** access  **Roles:** owner (own)

⚠️ This DELETE has a **JSON body**.

**Body** (strict): `{ "keys": string[] }` — 1–10 keys exactly as returned in `photos`.

**Success (200):** `data` = remaining photo keys (array).

**Errors:** 400 `none of the keys belongs to this property`; 409 `an active property needs at least 3 photos`; 409 under review; 404; CE-VAL/401/403/500.

**Android Notes:** Retrofit needs `@HTTP(method = "DELETE", path = "property/{id}/photos", hasBody = true)` (see §22).

---

### 10.4 Favorite module (`/favorite`) — 3 endpoints

All: `Auth: Bearer (access)`, **Roles: student**.

#### 10.4.1 List saved properties

**Method:** GET  **Path:** `/favorite`

**Query:** `page` (default 1), `limit` (1–50, default 10); unknown keys → 400.

**Success (200):** `data: { dataInfo, data: [Card] }` (cards have `isFavorite: true`).

⚠️ Archived/inactive listings are **filtered out after pagination**, so a page can contain fewer items than `limit` while `dataInfo.count` still includes them. Page using `page < dataInfo.totalPages`, not `items.size == limit`.

**Errors:** CE-VAL/401/403/500.

#### 10.4.2 Save a property

**Method:** POST  **Path:** `/favorite/{propertyId}`  **Body:** none

**Success (200):** `{ "data": { "propertyId": "665f2a…", "isFavorite": true } }` — idempotent (saving twice is fine).

**Errors:** 404 `Property not found` (must be `active`); CE-VAL/401/403/500.

#### 10.4.3 Remove from saved

**Method:** DELETE  **Path:** `/favorite/{propertyId}`

**Success (200):** `{ "data": { "propertyId": "665f2a…", "isFavorite": false } }` — also 200 if it was not saved.

**Errors:** CE-VAL/401/403/500.

**Android Notes:** Update the heart icon optimistically and reconcile with the response; `isFavorite` is also present on every card/detail.

---

### 10.5 Booking module (`/booking`) — 6 endpoints

#### Booking item shapes

*Student list item* (`GET /booking/mine`):

```json
{
  "_id": "665f3a…", "code": "SK-483920", "status": "approved",
  "moveInDate": "2026-12-20T00:00:00.000Z", "durationMonths": 6, "pricePerMonth": 1800,
  "rejectReason": null, "createdAt": "2026-12-10T02:30:00.000Z",
  "property": { "_id": "665f2a…", "title": "…", "type": "apartment", "cover": "sakanak/Property/…jpg", "area": "Nubaria", "city": "Beheira" },
  "bed": { "_id": "665f2c…", "label": "A", "roomName": "Room 1" },
  "owner": { "_id": "665f1c…", "fullName": "Mona Owner", "image": null, "phone": "+201112223334" }
}
```
`property`, `bed`, `owner` can be `null` if the referenced document no longer exists; `owner.phone` is non-null **only** when `status` is `approved` or `movedIn`; `roomName` can be `null`.

*Owner list item* (`GET /booking/requests`):

```json
{
  "_id": "665f3a…", "code": "SK-483920", "status": "pending",
  "moveInDate": "2026-12-20T00:00:00.000Z", "durationMonths": 6, "pricePerMonth": 1800,
  "rejectReason": null, "createdAt": "2026-12-10T02:30:00.000Z",
  "student": { "_id": "665f1c…", "fullName": "Ahmed Hassan", "image": null, "university": "du_nuba", "faculty": "CS", "isVerified": false },
  "property": { "_id": "665f2a…", "title": "…" },
  "bed": { "_id": "665f2c…", "label": "A" }
}
```
(The owner never receives the student's phone/e-mail here.)

*Raw Booking document* (returned by create / approve / reject):

```json
{ "_id": "665f3a…", "code": "SK-483920", "studentId": "665f1c…", "ownerId": "665f1d…", "propertyId": "665f2a…",
  "bedId": "665f2c…", "moveInDate": "2026-12-20T00:00:00.000Z", "durationMonths": 6, "pricePerMonth": 1800,
  "status": "pending", "createdAt": "…", "updatedAt": "…", "__v": 0 }
```
Optional keys (`rejectReason`, `approvedAt`, `movedInAt`, `movedOutAt`) appear only when set.

#### 10.5.1 Create booking request

**Method:** POST  **Path:** `/booking`  **Auth:** access  **Roles:** student

**Body** (strict, all required):

| Field | Type | Constraints |
|---|---|---|
| `bedId` | string | 24-hex id of a bed (from property details) |
| `moveInDate` | string (date) | ≥ today (00:00 server time), ≤ today + 365 days |
| `durationMonths` | number | exactly `3`, `6`, `9` or `12` |

```json
{ "bedId": "665f2c…", "moveInDate": "2026-12-20", "durationMonths": 6 }
```

**Success (201):** raw Booking (status `pending`, `code` like `SK-483920`), `extra: "booking request sent to the owner"`.

**Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 404 | Bed missing | `Bed not found` |
| 404 | Property of the bed not `active` | `Property not found` |
| 409 | Bed not `available` | `this bed is not available` |
| 400 | Property restricts gender and the profile has none | `add your gender to your profile before booking this property` |
| 403 | Gender mismatch | `this property accepts male students only` / `female` |
| 409 | Student already has a live request (pending/approved/movedIn) for this bed | `you already have a request for this bed` |
| 409 | 5 pending requests already | `you can have 5 pending requests at most` |
| Common | CE-VAL, CE-401, CE-403, CE-500 | |

**Side effects:** `booking` notification to the owner ("New booking request", `data: {bookingId, propertyId}`). Creating a request does **not** hold the bed; several students can request the same bed.

**Android Notes:** On 400 about gender → send the user to edit profile (`PATCH /user/profile` with `gender`) then retry.

#### 10.5.2 My bookings (student)

**Method:** GET  **Path:** `/booking/mine`  **Auth:** access  **Roles:** student

**Query:** `status` (`pending`|`approved`|`rejected`|`cancelled`, optional), `page` (1), `limit` (10, ≤ 50).

Status filter groups: `approved` ⇒ DB statuses `approved`, `movedIn`, `movedOut`. Items carry the **real** status (`approved`, `movedIn`, `movedOut`, …).

**Success (200):**

```json
{
  "message": true, "status": 200,
  "data": {
    "counts": { "all": 4, "pending": 1, "approved": 2, "rejected": 0, "cancelled": 1 },
    "dataInfo": { "count": 4, "totalPages": 1, "page": 1, "limit": 10 },
    "data": [ { "…student list item…": "" } ]
  }
}
```
`counts` ignore the current filter (use them for tab badges).

**Errors:** CE-VAL/401/403/500.

#### 10.5.3 Incoming requests (owner)

**Method:** GET  **Path:** `/booking/requests`  **Auth:** access  **Roles:** owner

**Query:** `status` (`pending`|`approved`|`rejected` only — `cancelled` → 400), `page`, `limit`.

Without `status`, all non-cancelled requests are returned.

**Success (200):** `data: { counts: { all, pending, approved, rejected }, dataInfo, data: [owner list item] }` — **`counts.cancelled` is absent** (not `null`).

**Errors:** CE-VAL/401/403/500.

#### 10.5.4 Approve request

**Method:** PATCH  **Path:** `/booking/{bookingId}/approve`  **Auth:** access  **Roles:** owner  **Body:** none

**Success (200):** raw Booking with `status: "approved"`, `approvedAt`; `extra: "booking approved, confirm the move-in from the occupancy page"`.

**Errors:** 404 `Booking request not found or already handled`; 409 `this bed is no longer available`; 409 `the request was changed, try again`; CE-VAL/401/403/500.

**Side effects:** bed becomes `pending` (held for this student: `tenantId`, `bookingId`); **all other pending requests for the same bed are auto-rejected** (`rejectReason: "The bed was allocated to another request"`) and those students are notified; the approved student gets a `booking` notification; AI index updated (bed removed).

#### 10.5.5 Reject request

**Method:** PATCH  **Path:** `/booking/{bookingId}/reject`  **Auth:** access  **Roles:** owner

**Body** (strict, optional): `{ "reason": string (3–300)? }` — send `{}` or no body when no reason.

**Success (200):** raw Booking (`status: "rejected"`, `rejectReason` if given).

**Errors:** 404 `Booking request not found or already handled`; CE-VAL/401/403/500. **Side effects:** student notification "Booking rejected".

#### 10.5.6 Cancel request (student)

**Method:** PATCH  **Path:** `/booking/{bookingId}/cancel`  **Auth:** access  **Roles:** student  **Body:** none

**Success (200):** `data: { "_id": "…", "status": "cancelled" }`, `extra: "booking cancelled"`.

**Errors:** 404 `Booking not found or it cannot be cancelled` (not yours, or status is not `pending`/`approved` — a `movedIn` stay cannot be cancelled by the student); CE-VAL/401/403/500.

**Side effects:** an **approved** booking releases its held bed (`pending → available`); owner notified ("Booking cancelled").

---

### 10.6 Occupancy module (`/occupancy`) — 4 endpoints (owner only)

All: `Auth: Bearer (access)`, **Roles: owner** (own properties; archived properties are not accessible).

#### 10.6.1 Occupancy board

**Method:** GET  **Path:** `/occupancy/property/{propertyId}`

**Success (200):**

```json
{
  "message": true, "status": 200,
  "data": {
    "property": { "_id": "665f2a…", "title": "…", "address": "12 Example St.", "status": "active" },
    "summary": { "total": 4, "occupied": 1, "pending": 1, "available": 2, "occupancyRate": 25 },
    "rooms": [
      {
        "_id": "665f2b…", "name": "Room 1", "label": null,
        "summary": { "total": 2, "occupied": 1 },
        "beds": [
          { "_id": "665f2c…", "label": "A", "price": 1800, "status": "pending",
            "tenant": { "_id": "665f1c…", "fullName": "Ahmed Hassan", "image": null },
            "booking": { "_id": "665f3a…", "code": "SK-483920", "moveInDate": "2026-12-20T00:00:00.000Z", "durationMonths": 6 } },
          { "_id": "665f2d…", "label": "B", "price": 1800, "status": "available", "tenant": null, "booking": null }
        ]
      }
    ]
  }
}
```

`property.address` can be `null`. Bed `status`: `available` | `pending` (approved, waiting for move-in) | `occupied`.

**Errors:** 404 `Invalid Property Id or Not Authorized`; CE-VAL/401/403/500.

#### 10.6.2 Export roster (CSV)

**Method:** GET  **Path:** `/occupancy/property/{propertyId}/export`

**Success (200):** `text/csv; charset=utf-8` with a UTF-8 BOM, header: `Property,Room,Bed,Status,Tenant,Email,Phone,Booking code,Move-in date,Duration (months),Price per month`; one row per bed; every cell quoted; cells starting with `= + - @` are prefixed with `'` (anti-formula injection). `Content-Disposition: attachment; filename="roster-<propertyId>.csv"`.

**Errors:** same as above (JSON error envelope).

**Android Notes:** Download with `ResponseBody` (`@Streaming`) and save through `MediaStore`/SAF, or share via an intent. Contains tenant phone/e-mail — treat as sensitive.

#### 10.6.3 Confirm move-in

**Method:** PATCH  **Path:** `/occupancy/beds/{bedId}/move-in`  **Body:** none

**Success (200):** raw Bed (`status: "occupied"`, `tenantId`, `bookingId`), `extra: "move-in confirmed"`.

**Errors:** 404 `Bed not found` / `Invalid Property Id or Not Authorized`; 409 `the bed has no approved booking waiting for move-in`; 409 `the booking is not approved anymore`; 409 `the bed changed, try again`; CE-VAL/401/403/500.

**Side effects:** booking `approved → movedIn` (`movedInAt`), bed `pending → occupied`, student notified ("Move-in confirmed").

#### 10.6.4 Confirm move-out

**Method:** PATCH  **Path:** `/occupancy/beds/{bedId}/move-out`  **Body:** none

**Success (200):** raw Bed (`status: "available"`, `tenantId`/`bookingId` removed), `extra: "move-out confirmed"`.

**Errors:** 409 `the bed is not occupied`; 409 `the booking is not active anymore`; 404; CE-VAL/401/403/500.

**Side effects:** booking `movedIn → movedOut` (`movedOutAt`), bed available again and re-indexed in AI, student notified ("Move-out confirmed").

---

### 10.7 Notification module (`/notification`) — 4 endpoints

All: `Auth: Bearer (access)`, **Roles: student, owner, admin** (always the caller's own notifications). See [§14](#14-notifications) for types and payloads.

**Notification object** (raw document):

```json
{
  "_id": "665f4a…",
  "userId": "665f1c…",
  "type": "booking",
  "title": "Booking approved",
  "body": "Your request SK-483920 was approved. You can now see the owner's contact details.",
  "data": { "bookingId": "665f3a…" },
  "isRead": false,
  "createdAt": "2026-12-10T03:00:00.000Z",
  "__v": 0
}
```
`data` is an optional **string→string map** (absent when not set). There is **no `updatedAt`**.

#### 10.7.1 List notifications

**Method:** GET  **Path:** `/notification`

**Query:**

| Parameter | Type | Default | Notes |
|---|---|---|---|
| `filter` | `all` \| `unread` \| `booking` \| `roommate` | `all` | `booking`/`roommate` filter by `type` |
| `page` | int ≥ 1 | 1 | |
| `limit` | int 1–50 | **20** | |

**Success (200):**

```json
{
  "message": true, "status": 200,
  "data": {
    "dataInfo": { "count": 12, "totalPages": 1, "page": 1, "limit": 20 },
    "unreadCount": 3,
    "data": [ { "…notification…": "" } ]
  }
}
```
Newest first. `unreadCount` is the total unread for the user (independent of `filter`). `property`/`system` notifications are only visible under `all`/`unread`.

**Errors:** CE-VAL/401/403/500.

#### 10.7.2 Unread count

**Method:** GET  **Path:** `/notification/unread-count`

**Success (200):** `{ "data": { "unreadCount": 3 } }`

Use it for the badge and for polling (see §14/§15).

#### 10.7.3 Mark all as read

**Method:** PATCH  **Path:** `/notification/read-all`  **Body:** none

**Success (200):** `{ "data": { "updated": 3 }, "extra": "all notifications marked as read" }` (`updated` = number actually modified).

#### 10.7.4 Mark one as read

**Method:** PATCH  **Path:** `/notification/{notificationId}/read`  **Body:** none

**Success (200):** `data` = the updated Notification object (`isRead: true`).

**Errors:** 404 `Notification not found` (unknown id or someone else's); CE-VAL/401/403/500.

There is **no endpoint to delete notifications** and none to mark as unread.

---

### 10.8 Assistant module (`/assistant`) — 7 endpoints

#### 10.8.1 AI search (student)

**Method:** POST  **Path:** `/assistant/search`  **Auth:** access  **Roles:** student

Additional limit: **15 searches / minute / student** (per user id) → 429 `too many searches, wait a minute and try again`.

**Body** (strict):

| Field | Type | Required | Constraints |
|---|---|---|---|
| `query` | string | ✔ | 2–300 chars (Arabic or English) |
| `type` | `apartment` \| `bed` \| `faq` | | restrict result kinds |
| `university` | `UniversityEnum` | | |
| `maxPrice` | integer | | 100–200000 |
| `genderPolicy` | `male` \| `female` \| `any` | | |
| `availableOnly` | boolean | | |
| `limit` | integer | default **5** | 1–10 |

```json
{ "query": "cheap bed near Damanhour university for girls", "genderPolicy": "female", "maxPrice": 2000, "limit": 5 }
```

**Success (200):**

```json
{
  "message": true, "status": 200,
  "data": {
    "query": "cheap bed near Damanhour university for girls",
    "language": "en",
    "message": "I found 2 matching results",
    "total": 2,
    "results": [
      { "type": "apartment", "property": { "…Card…": "" } },
      { "type": "bed",
        "bed": { "_id": "665f2c…", "label": "A", "price": 1500, "roomName": "Room 1" },
        "property": { "…Card…": "" } },
      { "type": "faq", "faq": { "_id": "665f5a…", "question": "How do I book?", "answer": "…" } }
    ]
  }
}
```

⚠️ `data.message` here is a **human-readable string** (inside `data`, unrelated to the envelope's boolean `message`). `language` is `"ar"` when the query contains Arabic letters, else `"en"`; the sentence is localised accordingly. `results[]` is a **polymorphic list** discriminated by `type` — exactly one of `property`/`bed`+`property`/`faq` is present.

`total` = number of results actually returned (can be less than `limit` or 0). Results are already re-validated against MongoDB (only active properties, available beds, active FAQs, user filters re-applied, address/phone never included).

**Errors:**

| HTTP | Condition | `err_message` |
|---|---|---|
| 400 | AI rejected the request | `invalid search request` |
| 429 | per-user limit | `too many searches, wait a minute and try again` |
| 500 | AI service not configured correctly (its 401/503) | `the assistant is not configured correctly` |
| 503 | AI service unreachable / timed out (20 s) | `the assistant is not available right now, try again later` |
| Common | CE-VAL/401/403/500 | |

**Android Notes:** Use a polymorphic DTO (see §21). Show a friendly retry state on 503. There is no conversation memory — each call is a single search.

#### 10.8.2 Index sync (admin)

**Method:** POST  **Path:** `/assistant/sync`  **Roles:** admin  **Body:** none

Uploads every active property, its available beds and active FAQs to the AI index. Response `data`: `{ apartments, beds, faqs, total, uploaded, failed: [{document_type, document_id, error}] }`.

#### 10.8.3 AI health (admin)

**Method:** GET  **Path:** `/assistant/health`  **Roles:** admin → `data: { "ai": "healthy" | "unreachable" }`

#### 10.8.4 List FAQs (admin)

**Method:** GET  **Path:** `/assistant/faqs`  **Roles:** admin  **Query:** `page` (1), `limit` (10, ≤ 50)

`data: { dataInfo, data: [Faq] }` where Faq = `{ _id, question, answer, language, isActive, createdAt, updatedAt, __v }`.

#### 10.8.5 Create FAQ (admin)

**Method:** POST  **Path:** `/assistant/faqs`  **Roles:** admin

**Body** (strict): `question` (5–300, required), `answer` (5–2000, required), `language` (`en`|`ar`, default `ar`), `isActive` (boolean, default `true`). **201** raw Faq.

#### 10.8.6 Update FAQ (admin)

**Method:** PATCH  **Path:** `/assistant/faqs/{faqId}`  **Roles:** admin

**Body** (strict, ≥ 1 field): `question`, `answer`, `language`, `isActive`. **200** raw Faq; 404 `FAQ not found`.

#### 10.8.7 Delete FAQ (admin)

**Method:** DELETE  **Path:** `/assistant/faqs/{faqId}`  **Roles:** admin → `data: { "_id": "…" }`; 404 `FAQ not found`.

> The six admin endpoints (10.8.2–10.8.7) follow the common errors CE-VAL/401/403/500 and are not intended for the student/owner app.

---

### 10.9 Community module (`/community`) — 8 endpoints (students only)

All: `Auth: Bearer (access)`, **Roles: student**.

**Group object** (every endpoint below returns it, or a list of it):

```json
{
  "_id": "665f6a…",
  "name": "Girls near Nubaria campus",
  "university": "du_nuba",
  "area": "Nubaria",
  "description": "Looking for 2 roommates",
  "rentPerPerson": 1500,
  "maxMembers": 4,
  "creatorId": "665f1c…",
  "members": [ { "_id": "665f1c…", "fullName": "Sara", "image": null } ],
  "isFull": false,
  "membership": "creator",
  "requests": [ { "_id": "665f1d…", "fullName": "Mona", "image": null } ],
  "createdAt": "2026-12-10T03:00:00.000Z"
}
```

| Field | Notes |
|---|---|
| `members[]` | Includes the creator. Each person: `{_id, fullName, image}` (`image` nullable; it is a storage key) |
| `membership` | The **caller's** relation: `creator`, `member`, `requested` (pending request), `full` (not related but group full), `none` |
| `requests` | **Only present when the caller is the creator** (key absent otherwise) |
| `description` | `""` when not set (never null) |

#### 10.9.1 List groups

**Method:** GET  **Path:** `/community`  **Query:** `search` (≤ 100; matches name, area, description), `university`, `page` (1), `limit` (10, ≤ 50)

**Success (200):** `data: { dataInfo, data: [Group] }`, newest first.

#### 10.9.2 Create group

**Method:** POST  **Path:** `/community`

**Body** (strict):

| Field | Type | Required | Constraints |
|---|---|---|---|
| `name` | string | ✔ | 4–80 |
| `university` | `UniversityEnum` | ✔ | |
| `area` | string | ✔ | 2–60 |
| `description` | string | | ≤ 500 |
| `rentPerPerson` | integer | ✔ | 300–100000 |
| `maxMembers` | integer | ✔ | 2–8 |

**Success (201):** Group (`membership: "creator"`), `extra: "group created"`. **Errors:** 409 `you can create 3 groups at most`; CE-VAL/401/403/500.

#### 10.9.3 Get group

**Method:** GET  **Path:** `/community/{groupId}` → Group. **404** `Group not found`.

#### 10.9.4 Request to join

**Method:** POST  **Path:** `/community/{groupId}/join`  **Body:** none

**Success (200):** Group (`membership: "requested"`), `extra: "request sent to the group creator"`.

**Errors:** 404 `Group not found`; 409 `you are already a member`; 409 `you already asked to join this group`; 409 `this group is full or cannot take more requests` (also when the group has 30 pending requests). **Side effects:** `roommate` notification to the creator (`data: {groupId}`).

#### 10.9.5 Accept request (creator)

**Method:** PATCH  **Path:** `/community/{groupId}/requests/{userId}/accept`

**Success (200):** Group, `extra: "member accepted"`. **Errors:** 404 `Group not found` (not creator); 404 `Join request not found`; 409 `the group is full`. **Side effects:** notification "Request accepted" to the student.

#### 10.9.6 Decline request (creator)

**Method:** PATCH  **Path:** `/community/{groupId}/requests/{userId}/decline`

**Success (200):** Group, `extra: "request declined"`. **Errors:** 404 `Join request not found`. **Side effects:** notification "Request declined".

#### 10.9.7 Leave group / cancel own request

**Method:** DELETE  **Path:** `/community/{groupId}/membership`

**Success (200):** Group (membership `none`/`full`). **Errors:** 404 `Group not found`; **403** `the creator cannot leave, delete the group instead`. (Also used to withdraw a pending join request; idempotent.)

#### 10.9.8 Delete group (creator)

**Method:** DELETE  **Path:** `/community/{groupId}`

**Success (200):** `data: { "_id": "…" }`. **Errors:** 404 `Group not found` (not found or not creator).

All Community endpoints: plus CE-VAL (invalid ids / query), CE-401, CE-403, CE-500.

---

### 10.10 Root

#### 10.10.1 Welcome / health ping

**Method:** GET  **Path:** `/`  **Auth:** None

**Success (200):** `{ "message": "welcome to SAKANAK server" }` — **not** the standard envelope (`message` is a string, no `status`). Handy as a connectivity probe (it still counts toward the global rate limit).

#### 10.10.2 Unknown routes

Any unmatched method+path → **404** `{ "message": false, "status": 404, "err_message": "the url is wrong" }`.

---

## 11. Database Models and Data Contracts

MongoDB via Mongoose. All models use `timestamps` and `strict: true`. IDs are ObjectIds (serialised as 24-hex strings).

> **Models ≠ API responses.** Android should depend on the response shapes in §10 and §21, never on the persistence schema below. Fields marked 🚫 are never sent to clients.

### 11.1 User

| Field | Type | Req | Notes / exposure |
|---|---|:--:|---|
| `fullName` | string 3–80 | ✔ | exposed |
| `email` | string, **unique**, lower-case | ✔ | exposed (own profile / login) |
| `password` | string (bcrypt) | ✔ | 🚫 |
| `role` | `student`\|`owner`\|`admin` | | default `student` |
| `phone` | string (AES-GCM encrypted `iv:tag:cipher`) | | decrypted for owner/own profile/approved bookings only |
| `phoneHash` | string, unique+sparse | | 🚫 HMAC lookup |
| `gender` | `male`\|`female` | | |
| `language` | `en`\|`ar` | | default `en` |
| `confirmEmail` | Date | | set when OTP confirmed (login gate) 🚫 |
| `changeCredentialTime` | Date | | token cut-off 🚫 |
| `image` | string (R2 key) | | |
| `university` | `UniversityEnum` | | |
| `faculty`, `studentId` | string | | |
| `emergencyContact` | `{name, relation, phone}` | | phone stored as given (normalised `+20…`) |
| `verifiedAt` | Date | | exposed only as `isVerified` boolean |

### 11.2 Property (+ embedded Room)

| Field | Type | Notes |
|---|---|---|
| `owner` | ObjectId → User | indexed |
| `folderId` | string (UUID) | R2 folder; internal |
| `title` (5–100), `description` (≤2000) | string | |
| `type` | `apartment`\|`sharedRoom` | |
| `price` | number ≥ 0 | |
| `university`, `area`, `city`, `distanceMinutes`, `address` (≤200) | | optional |
| `location` | GeoJSON Point `{type, coordinates:[lng,lat]}` | 2dsphere index; **API uses `{lat,lng}`** |
| `genderPolicy` | `male`\|`female`\|`any` | default `any` |
| `bathrooms` | number | default 1 |
| `amenities` / `houseRules` | string[] | default `[]` |
| `quietHoursFrom` | string `HH:mm` | |
| `photos` | string[] of R2 keys | default `[]` (first = cover) |
| `rooms` | `[{_id, name (≤40), label (≤40)?}]` | embedded sub-documents |
| `bedrooms` | number | = number of rooms (maintained by server) |
| `bedsTotal` | number | = number of beds (maintained by server) |
| `status` | `draft`\|`underReview`\|`active`\|`rejected`\|`archived` | default `draft` |
| `rejectReason` | string | |
| `verifiedAt` | Date | |

Indexes: `{status, university, area, price}`, `location` 2dsphere (sparse), `owner`.

### 11.3 Bed

`propertyId` → Property, `roomId` (id of the embedded room), `label` (≤10), `price` (≥0), `status` (`available`|`pending`|`occupied`, default `available`), `tenantId` → User?, `bookingId` → Booking?. Index `{propertyId, status}`.

### 11.4 Booking

`code` (unique, `SK-######`), `studentId`, `ownerId`, `propertyId`, `bedId`, `moveInDate`, `durationMonths`, `pricePerMonth` (snapshot of bed price), `status` (default `pending`), `rejectReason?`, `approvedAt?`, `movedInAt?`, `movedOutAt?`. **Unique partial index** `{studentId, bedId}` while status ∈ {pending, approved, movedIn} (one live request per student per bed). Indexes by student/owner/status/date.

### 11.5 Favorite

`userId`, `propertyId`, `createdAt`; unique `{userId, propertyId}`.

### 11.6 Notification

`userId`, `type`, `title`, `body`, `data` (free map), `isRead` (default false), `createdAt` (no `updatedAt`). Indexes `{userId, createdAt:-1}`, `{userId, isRead}`.

### 11.7 Group

`name` (4–80), `university`, `area` (2–60), `description` (≤500), `rentPerPerson` (≥0), `maxMembers` (2–8), `creatorId`, `members[]` (creator first), `requests[]` (pending users).

### 11.8 Faq

`question` (5–300), `answer` (5–2000), `language` (default `ar`), `isActive` (default true).

### 11.9 ER diagram

```mermaid
erDiagram
    USER ||--o{ PROPERTY : "owns (owner)"
    PROPERTY ||--o{ BED : "has"
    PROPERTY ||--o{ ROOM : "embeds"
    ROOM ||--o{ BED : "roomId"
    USER ||--o{ BOOKING : "studentId"
    USER ||--o{ BOOKING : "ownerId"
    PROPERTY ||--o{ BOOKING : "propertyId"
    BED ||--o{ BOOKING : "bedId"
    BED }o--|| USER : "tenantId (when held/occupied)"
    BED }o--|| BOOKING : "bookingId (when held/occupied)"
    USER ||--o{ FAVORITE : "userId"
    PROPERTY ||--o{ FAVORITE : "propertyId"
    USER ||--o{ NOTIFICATION : "userId"
    USER ||--o{ GROUP : "creatorId"
    GROUP }o--o{ USER : "members / requests"

    USER {
        ObjectId _id
        string email UK
        string role
        string phoneHash UK
        date confirmEmail
        date changeCredentialTime
        date verifiedAt
    }
    PROPERTY {
        ObjectId _id
        ObjectId owner
        string status
        number price
        number bedsTotal
        string[] photos
    }
    ROOM {
        ObjectId _id
        string name
    }
    BED {
        ObjectId _id
        ObjectId propertyId
        ObjectId roomId
        string status
        number price
    }
    BOOKING {
        ObjectId _id
        string code UK
        string status
        number pricePerMonth
        date moveInDate
    }
    FAVORITE {
        ObjectId userId
        ObjectId propertyId
    }
    NOTIFICATION {
        ObjectId userId
        string type
        boolean isRead
    }
    GROUP {
        ObjectId _id
        ObjectId creatorId
        number maxMembers
    }
    FAQ {
        ObjectId _id
        string language
        boolean isActive
    }
```

`FAQ` is standalone (no relationships).

### 11.10 Redis keys (internal; useful to understand behaviour)

| Key | Purpose |
|---|---|
| `User::<email>::<ConfirmEmail\|ForgotPassword>::OTP` | OTP hash (TTL `OTP_TTL`) |
| `User::<email>::<action>::trails::OTP` | counts OTP requests (window `OTP_TRAILS_TTL`) |
| `User::<email>::<action>::attempts::OTP` | counts wrong attempts |
| `User::<userId>::Revoke_Token::<jti>` | revoked session (TTL = remaining refresh lifetime) |

---

## 12. Business Logic and Workflows

### 12.1 Listing lifecycle (owner ↔ admin)

```mermaid
stateDiagram-v2
    [*] --> draft: POST /property
    draft --> draft: PATCH property, add rooms/beds, upload photos
    draft --> underReview: PATCH /:id/submit (all requirements met)
    underReview --> active: admin review approve
    underReview --> rejected: admin review reject (reason)
    rejected --> rejected: edit
    rejected --> underReview: PATCH /:id/submit again
    active --> active: PATCH (edits allowed, no re-review)
    draft --> [*]: DELETE (no bookings history)
    active --> archived: DELETE (has booking history)
    active --> [*]: DELETE (no history)
    note right of underReview: Owner cannot edit rooms, beds (except price), photos or fields
```

Submit requirements (all must hold): `university`, `area`, `city`, `address`, `location`, ≥ 1 room with ≥ 1 bed, ≥ 3 photos. An **active** listing must keep ≥ 1 bed and ≥ 3 photos.

Limits: ≤ 10 rooms, ≤ 30 beds, ≤ 10 photos per property; ≤ 6 beds per "add room" call.

### 12.2 Gender policy and privacy

- `genderPolicy` `male`/`female` ⇒ only students whose profile `gender` matches may *request* a bed (400 if gender missing, 403 if mismatch). Browsing is unrestricted.
- Exact address/location and owner phone are hidden until the student's booking is `approved`.

### 12.3 Booking and occupancy lifecycle

Booking statuses: `pending → approved → movedIn → movedOut`; side exits `rejected` (owner or auto), `cancelled` (student; only from `pending`/`approved`).

Bed statuses: `available → pending` (owner approves) `→ occupied` (owner confirms move-in) `→ available` (move-out or student cancels an approved booking).

```mermaid
stateDiagram-v2
    state "Booking" as B {
        [*] --> pending: student POST /booking
        pending --> approved: owner approve
        pending --> rejected: owner reject / auto-reject (bed given to another)
        pending --> cancelled: student cancel
        approved --> cancelled: student cancel (bed released)
        approved --> movedIn: owner move-in
        movedIn --> movedOut: owner move-out
    }
    state "Bed" as D {
        [*] --> available
        available --> bed_pending: booking approved
        bed_pending --> occupied: move-in
        bed_pending --> available: approved booking cancelled
        occupied --> available: move-out
    }
```

(`bed_pending` is the bed status `pending`.)

**Approve algorithm** (atomic guards): (1) atomically flip bed `available → pending` (set `tenantId`, `bookingId`) — only one concurrent request can win (others get 409 `this bed is no longer available`); (2) set booking `approved`; (3) auto-reject all other `pending` requests on that bed and notify their students; (4) notify the approved student.

**Student list tabs** (`BookingFilterEnum`): `pending` = {pending}; `approved` = {approved, movedIn, movedOut}; `rejected` = {rejected}; `cancelled` = {cancelled}.

```mermaid
sequenceDiagram
    autonumber
    participant S as Student App
    participant API as Backend
    participant O as Owner App
    S->>API: POST /booking {bedId, moveInDate, durationMonths}
    API-->>S: 201 Booking(pending)
    API->>API: notify owner (booking)
    O->>API: GET /booking/requests?status=pending
    API-->>O: list
    O->>API: PATCH /booking/:id/approve
    API->>API: bed available→pending, booking→approved, others→rejected
    API-->>O: 200 Booking(approved)
    API->>API: notify student (+ rejected students)
    S->>API: GET /booking/mine
    API-->>S: status approved, owner.phone revealed
    S->>API: GET /property/:id
    API-->>S: address + exact location revealed
    O->>API: PATCH /occupancy/beds/:bedId/move-in
    API-->>O: Bed(occupied)
    API->>API: booking→movedIn, notify student
    O->>API: PATCH /occupancy/beds/:bedId/move-out
    API-->>O: Bed(available)
    API->>API: booking→movedOut, notify student
```

### 12.4 Favorites

Only active listings can be saved; saving twice is harmless; when a property is deleted/archived its favourites are removed; inactive ones are hidden from the saved list.

### 12.5 Community (roommate groups)

- A student may create ≤ 3 groups; the creator is the first member.
- Join = add to `requests` (atomic: only if not member, not already requested, group not full, < 30 pending requests).
- Creator accepts (moves to `members` only if not full) or declines; either notifies the student.
- A non-creator can leave (also cancels a pending request). The creator can only delete the group.
- There is **no chat** and no edit-group endpoint.

### 12.6 AI assistant search

```mermaid
sequenceDiagram
    autonumber
    participant App as Student App
    participant API as Backend
    participant AI as SAKANAK AI service
    participant DB as MongoDB
    App->>API: POST /assistant/search {query, filters, limit}
    API->>AI: POST /search (X-API-Key) n_results = min(10, limit*2)
    AI-->>API: ordered ids (apartment / bed / faq)
    API->>DB: load active properties, available beds, active FAQs
    API->>API: re-apply filters, drop stale/invalid ids, keep AI order, cut to limit
    API-->>App: 200 {query, language, message, total, results[]}
    Note over API,AI: AI down or timeout → 503, AI auth or config error → 500
```

### 12.7 Owner response rate

`responseRate` = round(100 × handled / total) where *total* = owner's bookings not `cancelled`, *handled* = those not `pending` and not `cancelled`; `null` when total is 0.

### 12.8 Operations that need several API calls

| Operation | Calls |
|---|---|
| Register | `signup` → `confirm_otp` → `login` → `GET /user/profile` |
| Create a complete listing | `POST /property` → `PATCH /property/:id` → `POST …/rooms` (one or more) → `POST …/photos` (≥3) → `PATCH …/submit` |
| Book a bed | `GET /property/:id` (bed ids) → (maybe `PATCH /user/profile` for gender) → `POST /booking` |
| See owner contact | after approval: `GET /booking/mine` (phone) and/or `GET /property/:id` (address, phone) |
| Switch to owner mode | `PATCH /user/switch-role` → `GET /user/profile` |
| Password reset | `forget_password_send_otp` → `update_password` → `login` |

---

## 13. File Upload and Media Handling

### 13.1 Upload endpoints (the only two)

| Endpoint | Part name | Files | Notes |
|---|---|---|---|
| `PATCH /user/profile-image` | **`attachment`** | exactly 1 | replaces & deletes the previous image |
| `POST /property/{propertyId}/photos` | **`attachment`** (repeated) | 1–10 per request, ≤ 10 per property total | appended to `photos` |

### 13.2 Rules ✅

| Item | Value |
|---|---|
| Parsing | `multer`, **memory storage** (no temp files on the server) |
| Max size | **5 MB per file** |
| Allowed types | JPEG, PNG, GIF, WebP — checked from the **file's magic bytes** (`file-type`), not the filename or the part's `Content-Type`. HEIC/HEIF, BMP, SVG, PDF are rejected (`Invalid file format`) |
| Storage | Cloudflare R2 (S3 API), object ACL `private`. Key format: `sakanak/User/<userId>/profile/<uuid>__<sanitizedName>` and `sakanak/Property/<folderId>/<uuid>__<sanitizedName>` (name characters outside `[A-Za-z0-9._-]` become `_`) |
| What the API returns | **Storage keys** (strings), never URLs |
| Deletion | Profile image replaced → old deleted. Photos deleted via `DELETE /property/:id/photos` or when the property is deleted |
| Other uploads | None (no documents, videos, or ID uploads) |

JSON body limit (1 MB) does not apply to multipart bodies; the practical limit is 5 MB × 10 files.

### 13.3 Upload sequence

```mermaid
sequenceDiagram
    autonumber
    participant App as Android App
    participant API as Backend
    participant R2 as Cloudflare R2
    participant DB as MongoDB
    App->>API: POST /property/:id/photos (multipart, parts "attachment" × N)
    API->>API: auth, role owner, Zod params
    API->>API: multer (memory, 5MB each), file-type check
    API->>DB: load property (owner, not under review, photos+N ≤ 10)
    API->>R2: PutObject for each file (cleanup all if one fails)
    API->>DB: $push photos keys
    API-->>App: 201 data = all photo keys
    App->>API: GET /user/image/<key> (Authorization: Bearer)
    API->>R2: GetObject
    R2-->>API: stream
    API-->>App: image bytes (Cache-Control private, max-age=3600)
```

### 13.4 Android implementation 💡

**Retrofit (single image):**

```kotlin
@Multipart
@PATCH("user/profile-image")
suspend fun uploadProfileImage(
    @Part attachment: MultipartBody.Part          // part name MUST be "attachment"
): ApiResponse<String>                            // data = storage key (a JSON string)

fun Context.imagePart(uri: Uri): MultipartBody.Part {
    val bytes = contentResolver.openInputStream(uri)!!.use { it.readBytes() }
    val mime = contentResolver.getType(uri) ?: "image/jpeg"
    val body = bytes.toRequestBody(mime.toMediaType())
    return MultipartBody.Part.createFormData("attachment", "photo.jpg", body)
}
```

**Retrofit (several photos):**

```kotlin
@Multipart
@POST("property/{propertyId}/photos")
suspend fun uploadPhotos(
    @Path("propertyId") propertyId: String,
    @Part photos: List<MultipartBody.Part>        // each created with the name "attachment"
): ApiResponse<List<String>>
```

Equivalent raw request:

```http
POST /property/665f2a.../photos HTTP/1.1
Authorization: Bearer <access_token>
Content-Type: multipart/form-data; boundary=----X

------X
Content-Disposition: form-data; name="attachment"; filename="living.jpg"
Content-Type: image/jpeg

<binary>
------X
Content-Disposition: form-data; name="attachment"; filename="kitchen.jpg"
Content-Type: image/jpeg

<binary>
------X--
```

**Practical advice**
- Compress/resize before upload (target well below 5 MB, e.g. 1600 px longest side, JPEG quality ~80). Convert HEIC to JPEG on the device.
- Upload photo batches sequentially or in groups; the request fails as a whole if any file is invalid or the property would exceed 10 photos. Count `photos.size` from the details response first.
- Use a longer OkHttp `writeTimeout`/`callTimeout` (e.g. 60 s) for uploads.
- Handle 400 messages (`File too large`, `Invalid file format`, `Unexpected field`) with user-friendly text.

**Displaying images (they are private!)**

Build the URL: `"${BASE_URL}user/image/$key"` and let your image loader use the authenticated OkHttp client:

```kotlin
val imageLoader = ImageLoader.Builder(context)          // Coil 2.x/3.x
    .okHttpClient(authenticatedOkHttpClient)             // has AuthInterceptor + Authenticator
    .build()

AsyncImage(model = "${BuildConfig.BASE_URL}user/image/${property.cover}", imageLoader = imageLoader, contentDescription = null)
```

Responses are cacheable for 1 h (`Cache-Control: private, max-age=3600`); let the image loader's disk cache handle it. Use the **key** as the cache key so token refreshes don't invalidate cached images.

---

## 14. Notifications

### 14.1 What exists ✅

Notifications are **database records only** (inbox style). There is **no push**: no Firebase/FCM, no device-token registration/removal endpoints, no WebSocket. Therefore:

| Requirement from the brief | Status |
|---|---|
| FCM integration | ❌ none |
| Device token register/remove | ❌ none |
| Push delivery | ❌ none |
| Persistence | ✅ MongoDB collection `notifications` |
| Retrieval, unread count, mark read / mark all read | ✅ (§10.7) |
| Deletion | ❌ none |
| Deep-link data | ✅ only the `data` map (ids), no URLs / routes |

> If push notifications are required in the Android app, the backend must be extended (device-token endpoint + FCM sender). This is **not implemented**.

### 14.2 Notification catalogue (all triggers in the code)

| `type` | `title` | Recipient | Trigger | `data` keys |
|---|---|---|---|---|
| `booking` | New booking request | Owner | Student creates a booking | `bookingId`, `propertyId` |
| `booking` | Booking approved | Student | Owner approves | `bookingId` |
| `booking` | Request not accepted | Other students with pending requests on that bed | Owner approves another request | `bookingId` |
| `booking` | Booking rejected | Student | Owner rejects | `bookingId` |
| `booking` | Booking cancelled | Owner | Student cancels | `bookingId` |
| `booking` | Move-in confirmed | Student | Owner confirms move-in | `bookingId` |
| `booking` | Move-out confirmed | Student | Owner confirms move-out | `bookingId` |
| `property` | Listing verified / Listing rejected | Owner | Admin review | `propertyId` |
| `roommate` | New join request | Group creator | Student requests to join | `groupId` |
| `roommate` | Request accepted / Request declined | Student | Creator accepts/declines | `groupId` |
| `system` | Student ID Verified / Owner verified | The verified user | Admin verifies a user | *(none)* |
| `message` | — | — | **never produced** (reserved) | — |

Text is English only (`title`, `body`); localise by mapping `type` + `title` or by deriving your own text from `type`/`data` if needed.

### 14.3 Android responsibilities 💡

- Treat `/notification/unread-count` as the source for the badge; refresh it on app start/foreground, after notification-producing actions, and on a modest interval while the app is visible (e.g. 30–60 s) — remember the 300 req / 10 min / IP global limit.
- Optional background polling with WorkManager (15-min minimum) to raise a **local** notification from the `unread-count` delta.
- Deep links: map `type` + `data` → screens, e.g. `booking` + `bookingId` → booking details (owner: requests tab; student: my bookings), `property` + `propertyId` → property details, `roommate` + `groupId` → group details. The mapping is yours to define.

```mermaid
flowchart LR
    ACT[User action or admin action] --> SVC[Service]
    SVC --> NS[NotificationService.notify]
    NS --> DB[(notifications collection)]
    APP[Android app] -- "poll GET /notification/unread-count<br/>GET /notification" --> DB
    DB -. "no FCM / push" .-> APP
```

---

## 15. Real-Time Communication

**No verified real-time mechanism was found.** Searched the whole source for WebSocket, Socket.IO, Server-Sent Events and push libraries: none exist, and `package.json` has no such dependency. All data is fetched with request/response HTTP.

💡 Use polling where freshness matters: notification badge, booking status screens (pull-to-refresh), owner request list. Re-fetch on screen resume.

---

## 16. Pagination, Search, Filtering and Sorting

### 16.1 Pagination style: page + limit (offset) ✅

| Aspect | Value |
|---|---|
| Parameters | `page` (≥ 1), `limit` (1–50) — query strings of digits only |
| Defaults | `page=1`; `limit=10` (explore, mine, review-queue, favorites, bookings, requests, FAQs, community), **`limit=20`** (notifications), **`limit=6`** (recommended, recent; no `page`) |
| Hard cap | 50 (validation rejects larger with 400 — it does not clamp) |
| Metadata | `dataInfo: { count, totalPages, page, limit }` inside `data` |
| Beyond the last page | 200 with an empty `data` array (and the same `totalPages`) |
| Cursor pagination | Not implemented |
| Endpoints **without** `dataInfo` | `/property/recommended`, `/property/recent`, and the AI search |

`count` = total matching documents (before the page cut), `totalPages = ceil(count / limit)` (0 when empty).

### 16.2 Search / filters / sorting by endpoint

| Endpoint | Search | Filters | Sort |
|---|---|---|---|
| `GET /property/explore` | `search` | `areas`, `university`, `minPrice`, `maxPrice`, `bedrooms`, `capacity`, `type`, `amenities` | `sort` enum (default `recommended`) |
| `GET /property/mine` | — | `status` | fixed: `updatedAt` desc |
| `GET /booking/mine`, `/booking/requests` | — | `status` | fixed: `createdAt` desc |
| `GET /notification` | — | `filter` | fixed: newest first |
| `GET /community` | `search` | `university` | fixed: newest first |
| `GET /favorite` | — | — | fixed: newest saved first |
| `GET /assistant/faqs`, `/property/review-queue` | — | — | newest / oldest-updated |

Sort values for explore: `recommended` = verified first then newest; `newest`; `priceAsc`; `priceDesc`.

### 16.3 Examples

```
GET /property/explore?search=nubaria&areas=Nubaria,Smouha&maxPrice=2500&amenities=wifi,ac&sort=priceAsc&page=2&limit=10
GET /booking/mine?status=approved&page=1&limit=20
GET /notification?filter=unread&page=1
GET /community?university=du_nuba&search=girls&page=1&limit=10
```

### 16.4 Android implementation 💡

- Use Paging 3 with a `PagingSource<Int, PropertyCard>`; `nextKey = if (page < totalPages) page + 1 else null` (use `totalPages`, not "list size == limit": favourites can return short pages).
- Reset to page 1 when any filter changes; keep `limit` constant for the whole session.
- Include `counts` (bookings) and `unreadCount` (notifications) from the first page response for tab badges; refresh them after mutations.
- Never send unknown query keys (400). Don't send empty strings for optional filters — omit them (an empty `search=` is accepted by the schema but pointless; `areas=` with empty items is fine only because empty CSV items are dropped).

---

## 17. Error Handling

### 17.1 How errors are produced ✅

All errors are thrown as `AppException` subclasses (`BadRequest 400`, `Unauthorized 401`, `Forbidden 403`, `NotFound 404`, `Conflict 409`, `TooManyRequests 429`, `InternalServerError 500`, `ServiceUnavailable 503`) and serialized by one handler into the envelope of [§5.2](#52-error-envelope-). Special handling:

| Source | Resulting response |
|---|---|
| Zod validation failure | 400 `Validation Error`, `cause` = Zod issues |
| Mongoose `CastError` | 400 `Invalid id` |
| MongoDB duplicate key (`code 11000`) | 409 `Duplicate value` |
| Multer error (file too large / unexpected field) | 400 with multer's text |
| Unmatched route | 404 `the url is wrong` |
| Any unexpected exception | 500 (`Internal server error` in production, the real message otherwise) |
| Rate limiters | 429 envelope without `cause` |
| Malformed JSON / body > 1 MB | framework status (400 / 413) with the same envelope |

### 17.2 Examples

**Validation (400)** — `cause` is an array of Zod 4 issues. Each has at least `code`, `path` (array of strings/numbers) and `message`; other keys (`minimum`, `origin`, `keys`, `values`…) depend on `code`.

```json
{
  "message": false,
  "status": 400,
  "err_message": "Validation Error",
  "cause": [
    { "origin": "string", "code": "too_small", "minimum": 3, "inclusive": true,
      "path": ["fullName"], "message": "Full name must be at least 3 characters long." },
    { "code": "unrecognized_keys", "keys": ["foo"], "path": [], "message": "Unrecognized key: \"foo\"" }
  ]
}
```
(In non-production builds a `stack` string is also present.) *Illustrative issue shapes follow Zod 4; rely only on `path` and `message`.*

**Auth (401)**

```json
{ "message": false, "status": 401, "err_message": "invalid or expired token" }
```

**Forbidden (403)** `{"message":false,"status":403,"err_message":"forbidden account"}`

**Not found (404)** `{"message":false,"status":404,"err_message":"Property not found"}`

**Conflict (409)** `{"message":false,"status":409,"err_message":"this bed is not available"}`

**Rate limit (429)** `{"message":false,"status":429,"err_message":"too many requests"}`

**Server (500)** `{"message":false,"status":500,"err_message":"Internal server error"}`

**Service unavailable (503)** (AI assistant only) `{"message":false,"status":503,"err_message":"the assistant is not available right now, try again later"}`

### 17.3 Status code catalogue (only those the backend emits)

| HTTP | Meaning in this backend |
|---|---|
| 200 / 201 | Success (201 for creations: signup, create property, add room/bed, upload photos, create booking, create group, create FAQ) |
| 400 | Validation, wrong/expired OTP, business precondition on input (incomplete listing, missing gender, photo limits), multer errors, invalid ObjectId cast |
| 401 | Missing/invalid/expired/revoked token, wrong login credentials |
| 403 | Role not allowed, unconfirmed e-mail on login, gender mismatch, creator leaving own group, admin switching role |
| 404 | Unknown route, resource missing **or not owned by the caller**, file not found |
| 409 | State conflicts (duplicate e-mail/phone, bed unavailable, listing under review, OTP still active, already member, …) |
| 413 | JSON body too large (framework) |
| 429 | Rate limits (IP, per-user assistant, OTP counters, OTP attempts) |
| 500 | Unexpected / email provider failure / AI misconfiguration / DB or Redis down |
| 503 | AI assistant unreachable |

### 17.4 Recommended client mapping 💡

```kotlin
sealed class AppError {
    data class Validation(val message: String, val fields: Map<String, String>) : AppError() // 400 (+cause)
    data class BadRequest(val message: String) : AppError()                                   // 400 without issues
    data class Unauthorized(val message: String) : AppError()                                 // 401
    data class Forbidden(val message: String) : AppError()                                    // 403
    data class NotFound(val message: String) : AppError()                                     // 404
    data class Conflict(val message: String) : AppError()                                     // 409
    data class RateLimited(val message: String) : AppError()                                  // 429
    data class Server(val message: String) : AppError()                                       // 500
    data class Unavailable(val message: String) : AppError()                                  // 503
    object Network : AppError()                                                               // IOException / timeout
    data class Unknown(val message: String) : AppError()
}
```

| Category | UI behaviour |
|---|---|
| Validation (400 + `cause`) | Map `path.last()` to the field and show `message` inline |
| 400 without `cause` | Snackbar with `err_message` |
| 401 | Handled by the Authenticator; if it surfaces → "Session expired", go to login (except on `/auth/*` where it means wrong credentials) |
| 403 | On login: route to e-mail confirmation. Elsewhere: role/permission screen (and refresh profile — the role may have changed) |
| 404 | "Not found / no longer available"; remove the item from local lists |
| 409 | Show the message (it is user-meaningful), refresh the affected data (bed availability, booking state) |
| 429 | Back off; disable the button; show "try again in a moment". For OTP 409/429 show the cooldown |
| 5xx | Generic "Something went wrong" + retry; never show `err_message` of 500 verbatim in production |
| Network | Offline banner + retry; keep the session |

---

## 18. Rate Limiting

### 18.1 Limits ✅ (`express-rate-limit`)

| Limiter | Applies to | Limit | Window | Key |
|---|---|---|---|---|
| Global | every route (including `GET /` and 404s) | **300 requests** | 10 minutes | client IP (`trust proxy = 1` ⇒ taken from `X-Forwarded-For`) |
| Auth | every `/auth/*` route (in addition to global) | **40 requests** | 10 minutes | client IP |
| Assistant search | `POST /assistant/search` | **15 requests** | 1 minute | authenticated **user id** |
| OTP request counter | signup/resend/forgot (per e-mail + purpose) | `OTP_MAX_TRAILS` (example 3) | `OTP_TRAILS_TTL` (example 1800 s) | e-mail |
| OTP attempts | confirm/reset (per e-mail + purpose) | `OTP_MAX_ATTEMPTS` (example 5) | until OTP expires | e-mail |

Responses: **HTTP 429**, body `{ "message": false, "status": 429, "err_message": "too many requests" }` (assistant: `"too many searches, wait a minute and try again"`).

⚠️ Counters are **per IP**. Students on the same campus Wi-Fi or mobile carrier NAT share the 300/10 min and 40/10 min budgets, so legitimate bursts can hit 429. Avoid unnecessary calls (cache, debounce, don't poll aggressively).

Rate-limit **response headers**: not configured in code (library defaults apply; `Retry-After`/`X-RateLimit-*` presence is **[UNVERIFIED]**). Do not depend on them.

### 18.2 Android handling 💡

- On 429 do **not** retry immediately. Use exponential backoff with jitter (e.g. 2 s → 4 s → 8 s, max 3 tries) for idempotent GETs; for writes show the message and let the user retry.
- If a `Retry-After` header is present, honour it; otherwise default to ~10–60 s.
- Debounce search inputs (≥ 400 ms) and cancel in-flight requests when the query changes.
- OTP screens: implement a visible resend countdown (60 s) and disable the button after 429.

---

## 19. External Services

| Service | Purpose | Backend module | Communication | Config (env names only) | Failure impact |
|---|---|---|---|---|---|
| **MongoDB** | Primary data | all repositories | Mongoose (`DB_URI_PROD` is always the URI used) | `DB_URI_PROD` | Startup logs `fail to connect` but the process keeps running; requests then fail with 500 / hang |
| **Redis** | OTP, OTP counters, token revocation | auth, token.service, authentication middleware | `redis` client | `REDIS_URI` | Startup throws (server won't start). At runtime every authenticated request fails with 500 (revocation lookup) |
| **Brevo** | Transactional e-mail (OTP) | auth | HTTPS `POST https://api.brevo.com/v3/smtp/email` with `api-key` | `BREVO_API_KEY`, `APP_EMAIL` (verified sender), `PROJECT_NAME` | signup/resend/forgot return 500 `failed to send the email, try again later` (signup deletes the user) |
| **Cloudflare R2** (S3 API) | Property photos, profile images | user, property | `@aws-sdk/client-s3`, private objects, streamed through the API | `AWS_REGION`, `AWS_BUCKET_NAME`, `AWS_ACCESS_KEY`, `AWS_SECRET_ACCESS_KEY`, `R2_ENDPOINT` | uploads fail (500); image streaming returns 404 `file not found` |
| **SAKANAK AI service** | Semantic search & index | assistant, ai-sync (called after property/bed/FAQ/booking changes) | Axios, header `X-API-Key`, 20 s search timeout (60 s upsert, 120 s rebuild) | `SAKANAK_AI_URL`, `SAKANAK_API_KEY` | search → 503/500/400 (see §10.8.1). Index sync failures are only logged; they never fail the user request |

The Android app talks **only** to the SAKANAK backend. It never calls Brevo, R2 or the AI service directly and never needs their credentials.

---

## 20. Android Integration Guide (Setup)

> Everything in this and the following sections is a **suggested** implementation (💡). The backend contract is in §4–§19.

### 20.1 Dependencies (suggested)

```kotlin
// build.gradle.kts (module)
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-kotlinx-serialization:2.11.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
implementation("androidx.datastore:datastore-preferences:1.1.1")
implementation("com.google.crypto.tink:tink-android:1.15.0")      // encrypt tokens at rest
implementation("io.coil-kt:coil-compose:2.7.0")
implementation("androidx.paging:paging-compose:3.3.2")
```
(Versions are examples; use current stable releases.)

### 20.2 Build config

```kotlin
// build.gradle.kts → android { buildTypes { … } }
debug   { buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:7000/\"") }   // emulator → host machine (see §25)
release { buildConfigField("String", "BASE_URL", "\"<PRODUCTION_BASE_URL>/\"") }  // trailing slash required by Retrofit
```

### 20.3 Serialization (kotlinx.serialization)

```kotlin
val AppJson = Json {
    ignoreUnknownKeys = true      // raw documents contain __v and other fields
    explicitNulls = false         // omit nulls when encoding; accept missing keys when decoding
    encodeDefaults = false        // IMPORTANT: backend schemas are .strict(); don't send default values/extra keys
    coerceInputValues = true      // unknown enum value / null for a defaulted property -> default
}
```

### 20.4 Envelope types and error parsing

```kotlin
@Serializable
data class ApiResponse<T>(
    val message: Boolean,               // NOTE: Boolean, not text
    val status: Int,
    val data: T? = null,                // absent for no-payload endpoints
    val extra: String? = null
)

typealias NoData = JsonElement          // use ApiResponse<NoData> for endpoints without `data`

@Serializable
data class ApiErrorBody(
    val message: Boolean = false,
    val status: Int = 0,
    @SerialName("err_message") val errMessage: String? = null,
    val cause: JsonElement? = null      // Zod issues array, or array of strings, or absent
)

@Serializable data class ZodIssue(val path: List<JsonElement> = emptyList(), val message: String = "")
```

### 20.5 Result wrapper + safe call

```kotlin
sealed interface Outcome<out T> {
    data class Ok<T>(val value: T, val extra: String? = null) : Outcome<T>
    data class Fail(val error: AppError) : Outcome<Nothing>
}

suspend fun <T : Any> apiCall(block: suspend () -> ApiResponse<T>): Outcome<T> = try {
    val r = block()
    // endpoints that return a payload always include `data` on success; for endpoints without `data` use apiCallUnit below
    Outcome.Ok(checkNotNull(r.data) { "missing data in a successful response" }, r.extra)
} catch (e: HttpException) {
    Outcome.Fail(e.toAppError())
} catch (e: IOException) {
    Outcome.Fail(AppError.Network)
}

suspend fun apiCallUnit(block: suspend () -> ApiResponse<NoData>): Outcome<Unit> = try {
    block(); Outcome.Ok(Unit)
} catch (e: HttpException) { Outcome.Fail(e.toAppError()) }
  catch (e: IOException) { Outcome.Fail(AppError.Network) }

fun HttpException.toAppError(): AppError {
    val body = runCatching {
        AppJson.decodeFromString<ApiErrorBody>(response()?.errorBody()?.string().orEmpty())
    }.getOrNull()
    val msg = body?.errMessage ?: message()
    return when (code()) {
        400 -> {
            val fields = (body?.cause as? JsonArray)?.mapNotNull {
                runCatching { AppJson.decodeFromJsonElement<ZodIssue>(it) }.getOrNull()
            }?.associate { (it.path.lastOrNull()?.jsonPrimitive?.contentOrNull ?: "_") to it.message }
            if (!fields.isNullOrEmpty()) AppError.Validation(msg, fields) else AppError.BadRequest(msg)
        }
        401 -> AppError.Unauthorized(msg)
        403 -> AppError.Forbidden(msg)
        404 -> AppError.NotFound(msg)
        409 -> AppError.Conflict(msg)
        429 -> AppError.RateLimited(msg)
        503 -> AppError.Unavailable(msg)
        in 500..599 -> AppError.Server(msg)
        else -> AppError.Unknown(msg)
    }
}
```
> Note: for the listing **submit** error (`cause` is an array of *strings*, not Zod issues) the `mapNotNull` above yields an empty map → falls back to `BadRequest`; read `cause` as `List<String>` in that one repository method.

### 20.6 Token store (encrypted DataStore)

```kotlin
data class Tokens(val access: String, val refresh: String)

class TokenStore(private val ds: DataStore<Preferences>, private val aead: Aead) {
    private val KEY = stringPreferencesKey("tokens_enc")

    suspend fun read(): Tokens? = ds.data.first()[KEY]?.let { enc ->
        runCatching {
            val plain = aead.decrypt(Base64.decode(enc, Base64.NO_WRAP), null).decodeToString()
            AppJson.decodeFromString<StoredTokens>(plain).let { Tokens(it.a, it.r) }
        }.getOrNull()
    }

    suspend fun save(t: Tokens) {
        val plain = AppJson.encodeToString(StoredTokens(t.access, t.refresh)).encodeToByteArray()
        val enc = Base64.encodeToString(aead.encrypt(plain, null), Base64.NO_WRAP)
        ds.edit { it[KEY] = enc }
    }

    suspend fun clear() { ds.edit { it.remove(KEY) } }
}
@Serializable private data class StoredTokens(val a: String, val r: String)
```
`Aead` comes from Tink's `AndroidKeysetManager` (master key in the Android Keystore).

### 20.7 Interceptor + Authenticator + clients

```kotlin
const val NO_AUTH = "X-No-Auth"

class AuthInterceptor(private val store: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        if (req.header(NO_AUTH) != null) {
            return chain.proceed(req.newBuilder().removeHeader(NO_AUTH).build())
        }
        val access = runBlocking { store.read()?.access }
        val withAuth = if (access != null) req.newBuilder().header("Authorization", "Bearer $access").build() else req
        return chain.proceed(withAuth)
    }
}

interface RefreshApi {                                   // built on a BARE OkHttpClient
    @POST("user/rotate-token")
    suspend fun rotate(@Header("Authorization") bearerRefresh: String): ApiResponse<TokenPairDto>
}

class TokenAuthenticator(
    private val store: TokenStore,
    private val refreshApi: RefreshApi,
    private val onSessionExpired: () -> Unit
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val used = response.request.header("Authorization")?.removePrefix("Bearer ")
            ?: return null                                // request had no token (e.g. /auth/login) → nothing to refresh
        if (response.priorResponse != null) return null  // already retried once → give up (prevents loops)

        synchronized(lock) {                              // single-flight refresh
            val current = runBlocking { store.read() } ?: return null
            if (current.access != used) {                 // another call already rotated the tokens
                return response.request.newBuilder().header("Authorization", "Bearer ${current.access}").build()
            }
            return try {
                val res = runBlocking { refreshApi.rotate("Bearer ${current.refresh}") }
                val pair = res.data ?: return null
                runBlocking { store.save(Tokens(pair.accessToken, pair.refreshToken)) }
                response.request.newBuilder().header("Authorization", "Bearer ${pair.accessToken}").build()
            } catch (e: HttpException) {
                if (e.code() == 401) { runBlocking { store.clear() }; onSessionExpired() }  // refresh dead → logout
                null                                      // 409 or others: don't loop
            } catch (e: IOException) {
                null                                      // offline: keep the session, let the original 401/IO error surface
            }
        }
    }
}

fun provideClients(store: TokenStore, json: Json, onExpired: () -> Unit): Pair<OkHttpClient, Retrofit> {
    val contentType = "application/json".toMediaType()

    val bare = OkHttpClient.Builder().build()
    val refreshApi = Retrofit.Builder().baseUrl(BuildConfig.BASE_URL).client(bare)
        .addConverterFactory(json.asConverterFactory(contentType)).build().create(RefreshApi::class.java)

    val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(store))
        .authenticator(TokenAuthenticator(store, refreshApi, onExpired))
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        })
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val retrofit = Retrofit.Builder().baseUrl(BuildConfig.BASE_URL).client(client)
        .addConverterFactory(json.asConverterFactory(contentType)).build()
    return client to retrofit
}
```
Mark `/auth/*` endpoints with `@Headers("X-No-Auth: 1")` so the interceptor does not attach a (possibly stale) token and the authenticator ignores their 401s.

### 20.8 Logout cleanup

```kotlin
suspend fun logout(allDevices: Boolean = false) {
    runCatching { userApi.logout(if (allDevices) LogoutRequest(actions = 0) else LogoutRequest()) } // best effort
    tokenStore.clear()
    // clear Room caches, in-memory state, WorkManager jobs, image cache if desired
    sessionEvents.emit(SessionEvent.LoggedOut)
}
```

### 20.9 Repository / ViewModel pattern

```kotlin
class BookingRepository(private val api: BookingApi) {
    suspend fun create(bedId: String, moveIn: String, months: Int): Outcome<BookingRawDto> =
        apiCall { api.create(CreateBookingRequest(bedId, moveIn, months)) }
}

class BookingVm(private val repo: BookingRepository) : ViewModel() {
    fun book(bedId: String, date: String, months: Int) = viewModelScope.launch {
        when (val r = repo.create(bedId, date, months)) {
            is Outcome.Ok -> _events.emit(Event.Booked(r.value.code))
            is Outcome.Fail -> _events.emit(Event.Error(r.error))
        }
    }
}
```

### 20.10 Paging 3 example

```kotlin
class ExplorePagingSource(
    private val api: PropertyApi,
    private val q: ExploreQuery
) : PagingSource<Int, PropertyCardDto>() {
    override fun getRefreshKey(state: PagingState<Int, PropertyCardDto>) = null
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PropertyCardDto> = try {
        val page = params.key ?: 1
        val res = api.explore(
            search = q.search, areas = q.areas.joinToString(",").ifEmpty { null },
            university = q.university, minPrice = q.minPrice, maxPrice = q.maxPrice,
            bedrooms = q.bedrooms, capacity = q.capacity, type = q.type,
            amenities = q.amenities.joinToString(",") { it.wire }.ifEmpty { null },
            sort = q.sort, page = page, limit = 10
        ).data!!
        LoadResult.Page(
            data = res.data,
            prevKey = if (page == 1) null else page - 1,
            nextKey = if (page < res.dataInfo.totalPages) page + 1 else null
        )
    } catch (e: Exception) { LoadResult.Error(e) }
}
```

---

## 21. Kotlin Data Models (DTOs)

> 💡 Suggested DTOs (kotlinx.serialization). Property names mirror the verified JSON keys. Assumption: `University` is kept as a `String` (30 known values listed in §6.3) so a newly added university does not break decoding. Dates are ISO-8601 strings (`typealias IsoInstant = String`; parse with `java.time.Instant.parse`).

```kotlin
typealias IsoInstant = String

// ---------- enums (values verified; coerceInputValues + default keeps decoding tolerant) ----------
@Serializable enum class Role { @SerialName("student") STUDENT, @SerialName("owner") OWNER, @SerialName("admin") ADMIN }
@Serializable enum class Gender { @SerialName("male") MALE, @SerialName("female") FEMALE }
@Serializable enum class Language { @SerialName("en") EN, @SerialName("ar") AR }
@Serializable enum class PropertyType { @SerialName("apartment") APARTMENT, @SerialName("sharedRoom") SHARED_ROOM }
@Serializable enum class PropertyStatus {
    @SerialName("draft") DRAFT, @SerialName("underReview") UNDER_REVIEW, @SerialName("active") ACTIVE,
    @SerialName("rejected") REJECTED, @SerialName("archived") ARCHIVED
}
@Serializable enum class GenderPolicy { @SerialName("male") MALE, @SerialName("female") FEMALE, @SerialName("any") ANY }
@Serializable enum class Amenity {
    @SerialName("wifi") WIFI, @SerialName("ac") AC, @SerialName("washingMachine") WASHING_MACHINE,
    @SerialName("desk") DESK, @SerialName("kitchen") KITCHEN, @SerialName("heater") HEATER
}
@Serializable enum class HouseRule {
    @SerialName("noSmoking") NO_SMOKING, @SerialName("quietHours") QUIET_HOURS,
    @SerialName("universityId") UNIVERSITY_ID, @SerialName("noPets") NO_PETS
}
@Serializable enum class BedStatus { @SerialName("available") AVAILABLE, @SerialName("pending") PENDING, @SerialName("occupied") OCCUPIED }
@Serializable enum class BookingStatus {
    @SerialName("pending") PENDING, @SerialName("approved") APPROVED, @SerialName("rejected") REJECTED,
    @SerialName("cancelled") CANCELLED, @SerialName("movedIn") MOVED_IN, @SerialName("movedOut") MOVED_OUT
}
@Serializable enum class NotificationType {
    @SerialName("booking") BOOKING, @SerialName("roommate") ROOMMATE, @SerialName("message") MESSAGE,
    @SerialName("property") PROPERTY, @SerialName("system") SYSTEM
}
@Serializable enum class Membership {
    @SerialName("creator") CREATOR, @SerialName("member") MEMBER, @SerialName("requested") REQUESTED,
    @SerialName("full") FULL, @SerialName("none") NONE
}
@Serializable enum class AssistantType { @SerialName("apartment") APARTMENT, @SerialName("bed") BED, @SerialName("faq") FAQ }

// wire values for query parameters
enum class PropertySort(val wire: String) { RECOMMENDED("recommended"), PRICE_ASC("priceAsc"), PRICE_DESC("priceDesc"), NEWEST("newest") }
enum class BookingTab(val wire: String) { PENDING("pending"), APPROVED("approved"), REJECTED("rejected"), CANCELLED("cancelled") }
enum class NotificationFilter(val wire: String) { ALL("all"), UNREAD("unread"), BOOKING("booking"), ROOMMATE("roommate") }
```

```kotlin
// ---------- shared ----------
@Serializable data class DataInfoDto(val count: Int, val totalPages: Int, val page: Int, val limit: Int)
@Serializable data class PagedDto<T>(val dataInfo: DataInfoDto, val data: List<T>)
@Serializable data class LatLngDto(val lat: Double, val lng: Double)

// ---------- auth ----------
@Serializable data class SignupRequest(val role: Role, val fullName: String, val email: String, val phone: String, val password: String)
@Serializable data class ConfirmOtpRequest(val email: String, val otp: String)
@Serializable data class EmailRequest(val email: String)
@Serializable data class LoginRequest(val identifier: String, val password: String)
@Serializable data class ResetPasswordRequest(val email: String, val otp: String, val newPassword: String)

@Serializable data class AuthUserDto(
    @SerialName("_id") val id: String, val fullName: String, val email: String,
    val role: Role, val image: String? = null
)
@Serializable data class LoginDataDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: AuthUserDto
)
@Serializable data class TokenPairDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String
)
@Serializable data class LogoutRequest(val actions: Int = 1)          // 0 = all devices, 1 = this session
```

```kotlin
// ---------- user ----------
@Serializable data class EmergencyContactDto(val name: String, val relation: String, val phone: String)
@Serializable data class ProfileStatsDto(                                   // all nullable: shape depends on role
    val bookings: Int? = null, val saved: Int? = null,                      // student / admin
    val properties: Int? = null, val responseRate: Int? = null, val hostingYears: Int? = null // owner
)
@Serializable data class ProfileDto(
    @SerialName("_id") val id: String, val fullName: String, val email: String,
    val phone: String? = null, val role: Role, val gender: Gender? = null, val language: Language = Language.EN,
    val image: String? = null, val university: String? = null, val faculty: String? = null,
    val studentId: String? = null, val emergencyContact: EmergencyContactDto? = null,
    val isVerified: Boolean = false, val createdAt: IsoInstant, val stats: ProfileStatsDto? = null
)
@Serializable data class UpdateProfileRequest(                              // send only changed fields (≥ 1)
    val fullName: String? = null, val phone: String? = null, val gender: Gender? = null,
    val language: Language? = null, val university: String? = null, val faculty: String? = null,
    val studentId: String? = null, val emergencyContact: EmergencyContactDto? = null
)
@Serializable data class SwitchRoleRequest(val role: Role)                  // STUDENT or OWNER
@Serializable data class RoleDto(val role: Role)
```

```kotlin
// ---------- property ----------
@Serializable data class PropertyCardDto(
    @SerialName("_id") val id: String, val title: String, val type: PropertyType, val price: Int,
    val status: PropertyStatus, val university: String? = null, val area: String? = null, val city: String? = null,
    val distanceMinutes: Int? = null, val bedrooms: Int, val bedsTotal: Int, val bedsAvailable: Int,
    val amenities: List<Amenity> = emptyList(), val cover: String? = null,
    val isVerified: Boolean, val isNew: Boolean, val isFavorite: Boolean, val approxLocation: LatLngDto? = null
)

@Serializable data class BedInRoomDto(@SerialName("_id") val id: String, val label: String, val price: Int, val isAvailable: Boolean)
@Serializable data class RoomDetailDto(
    @SerialName("_id") val id: String, val name: String, val label: String? = null, val beds: List<BedInRoomDto> = emptyList()
)
@Serializable data class PropertyOwnerDto(
    @SerialName("_id") val id: String, val fullName: String? = null, val image: String? = null,
    val isVerified: Boolean = false, val responseRate: Int? = null, val phone: String? = null
)
@Serializable data class PropertyDetailsDto(
    @SerialName("_id") val id: String, val title: String, val description: String? = null,
    val type: PropertyType, val price: Int, val status: PropertyStatus, val rejectReason: String? = null,
    val university: String? = null, val area: String? = null, val city: String? = null, val distanceMinutes: Int? = null,
    val genderPolicy: GenderPolicy, val bathrooms: Int, val bedrooms: Int, val bedsTotal: Int, val bedsAvailable: Int,
    val amenities: List<Amenity> = emptyList(), val houseRules: List<HouseRule> = emptyList(),
    val quietHoursFrom: String? = null, val photos: List<String> = emptyList(),
    val isVerified: Boolean, val isFavorite: Boolean, val rooms: List<RoomDetailDto> = emptyList(),
    val address: String? = null, val location: LatLngDto? = null, val owner: PropertyOwnerDto
)

// owner portfolio
@Serializable data class MineSummaryDto(val totalListings: Int, val bedsTotal: Int, val bedsAvailable: Int, val estMonthlyRevenue: Int)
@Serializable data class MineCountsDto(val all: Int, val active: Int, val underReview: Int, val draft: Int, val rejected: Int)
@Serializable data class MineDto(
    val summary: MineSummaryDto, val counts: MineCountsDto, val dataInfo: DataInfoDto, val data: List<PropertyCardDto>
)
@Serializable data class DashCountDto(val total: Int, val active: Int? = null)
@Serializable data class DashBedsDto(val total: Int, val available: Int, val pending: Int, val occupied: Int)
@Serializable data class ActivityDto(                                       // booking or property activity
    val type: String, val bookingId: String? = null, val propertyId: String? = null,
    val status: BookingStatus? = null, val message: String, val createdAt: IsoInstant
)
@Serializable data class DashboardDto(
    val properties: DashCountDto, val beds: DashBedsDto, val pendingRequests: Int,
    val occupancyRate: Double, val occupancyTarget: Int, val recentActivity: List<ActivityDto> = emptyList()
)

// raw documents returned by write endpoints (only fields you need; the rest ignored)
@Serializable data class PropertyRawDto(
    @SerialName("_id") val id: String, val title: String, val type: PropertyType, val price: Int,
    val status: PropertyStatus, val photos: List<String> = emptyList(), val bedsTotal: Int = 0, val bedrooms: Int = 0,
    val description: String? = null, val university: String? = null, val area: String? = null, val city: String? = null,
    val address: String? = null, val genderPolicy: GenderPolicy? = null, val rejectReason: String? = null
)
@Serializable data class RoomRawDto(@SerialName("_id") val id: String, val name: String, val label: String? = null)
@Serializable data class BedRawDto(
    @SerialName("_id") val id: String, val propertyId: String, val roomId: String, val label: String,
    val price: Int, val status: BedStatus, val tenantId: String? = null, val bookingId: String? = null
)
@Serializable data class AddRoomResultDto(val room: RoomRawDto? = null, val beds: List<BedRawDto> = emptyList())

// requests
@Serializable data class CreatePropertyRequest(val title: String, val type: PropertyType, val price: Int)
@Serializable data class UpdatePropertyRequest(
    val title: String? = null, val type: PropertyType? = null, val price: Int? = null, val description: String? = null,
    val university: String? = null, val area: String? = null, val city: String? = null, val distanceMinutes: Int? = null,
    val address: String? = null, val location: LatLngDto? = null, val genderPolicy: GenderPolicy? = null,
    val bathrooms: Int? = null, val amenities: List<Amenity>? = null, val houseRules: List<HouseRule>? = null,
    val quietHoursFrom: String? = null
)
@Serializable data class BedInput(val price: Int, val label: String? = null)
@Serializable data class AddRoomRequest(val name: String, val label: String? = null, val beds: List<BedInput>)
@Serializable data class AddBedRequest(val price: Int, val label: String? = null)
@Serializable data class UpdateBedRequest(val price: Int)
@Serializable data class DeletePhotosRequest(val keys: List<String>)
@Serializable data class ReviewRequest(val decision: String, val reason: String? = null)   // admin: "approve" | "reject"
```

```kotlin
// ---------- favorite ----------
@Serializable data class FavoriteStateDto(val propertyId: String, val isFavorite: Boolean)

// ---------- booking ----------
@Serializable data class CreateBookingRequest(val bedId: String, val moveInDate: String, val durationMonths: Int) // 3|6|9|12
@Serializable data class RejectBookingRequest(val reason: String? = null)

@Serializable data class BookingRawDto(
    @SerialName("_id") val id: String, val code: String, val studentId: String, val ownerId: String,
    val propertyId: String, val bedId: String, val moveInDate: IsoInstant, val durationMonths: Int,
    val pricePerMonth: Int, val status: BookingStatus, val rejectReason: String? = null,
    val approvedAt: IsoInstant? = null, val movedInAt: IsoInstant? = null, val movedOutAt: IsoInstant? = null,
    val createdAt: IsoInstant? = null, val updatedAt: IsoInstant? = null
)
@Serializable data class BookingPropertyDto(
    @SerialName("_id") val id: String, val title: String, val type: PropertyType? = null,
    val cover: String? = null, val area: String? = null, val city: String? = null
)
@Serializable data class BookingBedDto(@SerialName("_id") val id: String, val label: String, val roomName: String? = null)
@Serializable data class BookingOwnerDto(
    @SerialName("_id") val id: String, val fullName: String, val image: String? = null, val phone: String? = null
)
@Serializable data class MyBookingDto(
    @SerialName("_id") val id: String, val code: String, val status: BookingStatus, val moveInDate: IsoInstant,
    val durationMonths: Int, val pricePerMonth: Int, val rejectReason: String? = null, val createdAt: IsoInstant,
    val property: BookingPropertyDto? = null, val bed: BookingBedDto? = null, val owner: BookingOwnerDto? = null
)
@Serializable data class BookingCountsDto(
    val all: Int, val pending: Int, val approved: Int, val rejected: Int, val cancelled: Int? = null // absent for owner
)
@Serializable data class MyBookingsDto(val counts: BookingCountsDto, val dataInfo: DataInfoDto, val data: List<MyBookingDto>)

@Serializable data class RequestStudentDto(
    @SerialName("_id") val id: String, val fullName: String, val image: String? = null,
    val university: String? = null, val faculty: String? = null, val isVerified: Boolean = false
)
@Serializable data class OwnerRequestDto(
    @SerialName("_id") val id: String, val code: String, val status: BookingStatus, val moveInDate: IsoInstant,
    val durationMonths: Int, val pricePerMonth: Int, val rejectReason: String? = null, val createdAt: IsoInstant,
    val student: RequestStudentDto? = null, val property: BookingPropertyDto? = null, val bed: BookingBedDto? = null
)
@Serializable data class OwnerRequestsDto(val counts: BookingCountsDto, val dataInfo: DataInfoDto, val data: List<OwnerRequestDto>)
@Serializable data class BookingStateDto(@SerialName("_id") val id: String, val status: BookingStatus)  // cancel
```

```kotlin
// ---------- occupancy ----------
@Serializable data class OccPropertyDto(@SerialName("_id") val id: String, val title: String, val address: String? = null, val status: PropertyStatus)
@Serializable data class OccSummaryDto(val total: Int, val occupied: Int, val pending: Int, val available: Int, val occupancyRate: Double)
@Serializable data class TenantDto(@SerialName("_id") val id: String, val fullName: String, val image: String? = null)
@Serializable data class OccBookingDto(@SerialName("_id") val id: String, val code: String, val moveInDate: IsoInstant, val durationMonths: Int)
@Serializable data class OccBedDto(
    @SerialName("_id") val id: String, val label: String, val price: Int, val status: BedStatus,
    val tenant: TenantDto? = null, val booking: OccBookingDto? = null
)
@Serializable data class OccRoomSummaryDto(val total: Int, val occupied: Int)
@Serializable data class OccRoomDto(
    @SerialName("_id") val id: String, val name: String, val label: String? = null,
    val summary: OccRoomSummaryDto, val beds: List<OccBedDto> = emptyList()
)
@Serializable data class OccupancyDto(val property: OccPropertyDto, val summary: OccSummaryDto, val rooms: List<OccRoomDto>)
```

```kotlin
// ---------- notification ----------
@Serializable data class NotificationDto(
    @SerialName("_id") val id: String, val userId: String? = null, val type: NotificationType,
    val title: String, val body: String, val data: Map<String, String>? = null,
    val isRead: Boolean, val createdAt: IsoInstant
)
@Serializable data class NotificationPageDto(val dataInfo: DataInfoDto, val unreadCount: Int, val data: List<NotificationDto>)
@Serializable data class UnreadCountDto(val unreadCount: Int)
@Serializable data class UpdatedCountDto(val updated: Int)

// ---------- assistant ----------
@Serializable data class AssistantSearchRequest(
    val query: String, val type: AssistantType? = null, val university: String? = null,
    val maxPrice: Int? = null, val genderPolicy: GenderPolicy? = null, val availableOnly: Boolean? = null,
    val limit: Int? = null                                   // 1..10 (server default 5)
)
@Serializable data class AssistantBedDto(@SerialName("_id") val id: String, val label: String, val price: Int, val roomName: String? = null)
@Serializable data class AssistantFaqDto(@SerialName("_id") val id: String, val question: String, val answer: String)
@Serializable data class AssistantResultDto(                // polymorphic by `type`; only the relevant members are non-null
    val type: AssistantType, val property: PropertyCardDto? = null,
    val bed: AssistantBedDto? = null, val faq: AssistantFaqDto? = null
)
@Serializable data class AssistantSearchDto(
    val query: String, val language: Language, val message: String, val total: Int, val results: List<AssistantResultDto> = emptyList()
)

// ---------- community ----------
@Serializable data class PersonDto(@SerialName("_id") val id: String, val fullName: String, val image: String? = null)
@Serializable data class GroupDto(
    @SerialName("_id") val id: String, val name: String, val university: String, val area: String,
    val description: String = "", val rentPerPerson: Int, val maxMembers: Int, val creatorId: String,
    val members: List<PersonDto> = emptyList(), val isFull: Boolean, val membership: Membership,
    val requests: List<PersonDto>? = null,                  // only for the creator
    val createdAt: IsoInstant
)
@Serializable data class CreateGroupRequest(
    val name: String, val university: String, val area: String, val description: String? = null,
    val rentPerPerson: Int, val maxMembers: Int
)
@Serializable data class IdDto(@SerialName("_id") val id: String)
```

---

## 22. Retrofit API Interfaces

> 💡 Paths have **no leading slash** (Retrofit `baseUrl` ends with `/`). All JSON responses use `ApiResponse<…>`; endpoints without `data` use `ApiResponse<NoData>`.

```kotlin
interface AuthApi {
    @Headers("X-No-Auth: 1") @POST("auth/signup")
    suspend fun signup(@Body body: SignupRequest): ApiResponse<AuthUserDto>

    @Headers("X-No-Auth: 1") @PATCH("auth/confirm_otp")
    suspend fun confirmOtp(@Body body: ConfirmOtpRequest): ApiResponse<NoData>

    @Headers("X-No-Auth: 1") @POST("auth/resend_otp")
    suspend fun resendOtp(@Body body: EmailRequest): ApiResponse<NoData>

    @Headers("X-No-Auth: 1") @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginDataDto>

    @Headers("X-No-Auth: 1") @POST("auth/forget_password_send_otp")
    suspend fun forgotPassword(@Body body: EmailRequest): ApiResponse<NoData>

    @Headers("X-No-Auth: 1") @PATCH("auth/update_password")
    suspend fun updatePassword(@Body body: ResetPasswordRequest): ApiResponse<NoData>
}

interface UserApi {
    @GET("user/profile") suspend fun profile(): ApiResponse<ProfileDto>
    @PATCH("user/profile") suspend fun updateProfile(@Body body: UpdateProfileRequest): ApiResponse<ProfileDto>
    @PATCH("user/switch-role") suspend fun switchRole(@Body body: SwitchRoleRequest): ApiResponse<RoleDto>
    @POST("user/logout") suspend fun logout(@Body body: LogoutRequest): ApiResponse<NoData>

    @Multipart @PATCH("user/profile-image")
    suspend fun uploadProfileImage(@Part attachment: MultipartBody.Part): ApiResponse<String>   // data = storage key

    @Streaming @GET("user/image/{key}")                                                          // rarely needed: use Coil with the full URL
    suspend fun image(@Path("key", encoded = true) key: String): ResponseBody
}

interface PropertyApi {
    // student
    @GET("property/explore")
    suspend fun explore(
        @Query("search") search: String? = null,
        @Query("areas") areas: String? = null,                 // CSV
        @Query("university") university: String? = null,
        @Query("minPrice") minPrice: Int? = null,
        @Query("maxPrice") maxPrice: Int? = null,
        @Query("bedrooms") bedrooms: Int? = null,
        @Query("capacity") capacity: Int? = null,
        @Query("type") type: String? = null,                   // apartment | sharedRoom
        @Query("amenities") amenities: String? = null,         // CSV of wire values
        @Query("sort") sort: String? = null,                   // recommended|priceAsc|priceDesc|newest
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): ApiResponse<PagedDto<PropertyCardDto>>

    @GET("property/recommended") suspend fun recommended(@Query("limit") limit: Int? = null): ApiResponse<List<PropertyCardDto>>
    @GET("property/recent")      suspend fun recent(@Query("limit") limit: Int? = null): ApiResponse<List<PropertyCardDto>>
    @GET("property/{id}")        suspend fun details(@Path("id") id: String): ApiResponse<PropertyDetailsDto>

    // owner
    @GET("property/mine")
    suspend fun mine(@Query("status") status: String? = null, @Query("page") page: Int? = null, @Query("limit") limit: Int? = null): ApiResponse<MineDto>
    @GET("property/dashboard") suspend fun dashboard(): ApiResponse<DashboardDto>

    @POST("property")                  suspend fun create(@Body body: CreatePropertyRequest): ApiResponse<PropertyRawDto>
    @PATCH("property/{id}")            suspend fun update(@Path("id") id: String, @Body body: UpdatePropertyRequest): ApiResponse<PropertyRawDto>
    @DELETE("property/{id}")           suspend fun delete(@Path("id") id: String): ApiResponse<NoData>
    @PATCH("property/{id}/submit")     suspend fun submit(@Path("id") id: String): ApiResponse<PropertyRawDto>

    @POST("property/{id}/rooms")
    suspend fun addRoom(@Path("id") id: String, @Body body: AddRoomRequest): ApiResponse<AddRoomResultDto>
    @DELETE("property/{id}/rooms/{roomId}")
    suspend fun deleteRoom(@Path("id") id: String, @Path("roomId") roomId: String): ApiResponse<NoData>
    @POST("property/{id}/rooms/{roomId}/beds")
    suspend fun addBed(@Path("id") id: String, @Path("roomId") roomId: String, @Body body: AddBedRequest): ApiResponse<BedRawDto>
    @PATCH("property/{id}/beds/{bedId}")
    suspend fun updateBed(@Path("id") id: String, @Path("bedId") bedId: String, @Body body: UpdateBedRequest): ApiResponse<BedRawDto>
    @DELETE("property/{id}/beds/{bedId}")
    suspend fun deleteBed(@Path("id") id: String, @Path("bedId") bedId: String): ApiResponse<NoData>

    @Multipart @POST("property/{id}/photos")
    suspend fun uploadPhotos(@Path("id") id: String, @Part photos: List<MultipartBody.Part>): ApiResponse<List<String>>

    // DELETE with a JSON body → must use @HTTP
    @HTTP(method = "DELETE", path = "property/{id}/photos", hasBody = true)
    suspend fun deletePhotos(@Path("id") id: String, @Body body: DeletePhotosRequest): ApiResponse<List<String>>
}

interface FavoriteApi {
    @GET("favorite") suspend fun list(@Query("page") page: Int? = null, @Query("limit") limit: Int? = null): ApiResponse<PagedDto<PropertyCardDto>>
    @POST("favorite/{id}")   suspend fun add(@Path("id") propertyId: String): ApiResponse<FavoriteStateDto>
    @DELETE("favorite/{id}") suspend fun remove(@Path("id") propertyId: String): ApiResponse<FavoriteStateDto>
}

interface BookingApi {
    @POST("booking") suspend fun create(@Body body: CreateBookingRequest): ApiResponse<BookingRawDto>
    @GET("booking/mine")
    suspend fun mine(@Query("status") status: String? = null, @Query("page") page: Int? = null, @Query("limit") limit: Int? = null): ApiResponse<MyBookingsDto>
    @GET("booking/requests")
    suspend fun requests(@Query("status") status: String? = null, @Query("page") page: Int? = null, @Query("limit") limit: Int? = null): ApiResponse<OwnerRequestsDto>
    @PATCH("booking/{id}/approve") suspend fun approve(@Path("id") id: String): ApiResponse<BookingRawDto>
    @PATCH("booking/{id}/reject")  suspend fun reject(@Path("id") id: String, @Body body: RejectBookingRequest): ApiResponse<BookingRawDto>
    @PATCH("booking/{id}/cancel")  suspend fun cancel(@Path("id") id: String): ApiResponse<BookingStateDto>
}

interface OccupancyApi {
    @GET("occupancy/property/{id}") suspend fun board(@Path("id") id: String): ApiResponse<OccupancyDto>
    @Streaming @GET("occupancy/property/{id}/export") suspend fun exportCsv(@Path("id") id: String): ResponseBody
    @PATCH("occupancy/beds/{bedId}/move-in")  suspend fun moveIn(@Path("bedId") bedId: String): ApiResponse<BedRawDto>
    @PATCH("occupancy/beds/{bedId}/move-out") suspend fun moveOut(@Path("bedId") bedId: String): ApiResponse<BedRawDto>
}

interface NotificationApi {
    @GET("notification")
    suspend fun list(@Query("filter") filter: String? = null, @Query("page") page: Int? = null, @Query("limit") limit: Int? = null): ApiResponse<NotificationPageDto>
    @GET("notification/unread-count") suspend fun unreadCount(): ApiResponse<UnreadCountDto>
    @PATCH("notification/read-all")   suspend fun readAll(): ApiResponse<UpdatedCountDto>
    @PATCH("notification/{id}/read")  suspend fun markRead(@Path("id") id: String): ApiResponse<NotificationDto>
}

interface AssistantApi {
    @POST("assistant/search") suspend fun search(@Body body: AssistantSearchRequest): ApiResponse<AssistantSearchDto>
}

interface CommunityApi {
    @GET("community")
    suspend fun list(@Query("search") search: String? = null, @Query("university") university: String? = null,
                     @Query("page") page: Int? = null, @Query("limit") limit: Int? = null): ApiResponse<PagedDto<GroupDto>>
    @POST("community")                       suspend fun create(@Body body: CreateGroupRequest): ApiResponse<GroupDto>
    @GET("community/{id}")                   suspend fun get(@Path("id") id: String): ApiResponse<GroupDto>
    @POST("community/{id}/join")             suspend fun join(@Path("id") id: String): ApiResponse<GroupDto>
    @PATCH("community/{id}/requests/{userId}/accept")  suspend fun accept(@Path("id") id: String, @Path("userId") userId: String): ApiResponse<GroupDto>
    @PATCH("community/{id}/requests/{userId}/decline") suspend fun decline(@Path("id") id: String, @Path("userId") userId: String): ApiResponse<GroupDto>
    @DELETE("community/{id}/membership")     suspend fun leave(@Path("id") id: String): ApiResponse<GroupDto>
    @DELETE("community/{id}")                suspend fun delete(@Path("id") id: String): ApiResponse<IdDto>
}
```

Notes:
- Admin-only endpoints (`/property/review-queue`, `/property/{id}/review`, `/user/verify/{userId}`, `/assistant/sync|health|faqs…`) are intentionally omitted from the interfaces above; add them only if you build an admin screen.
- Retrofit sends an empty body for `@POST`/`@PATCH` methods without `@Body` (approve, cancel, move-in…); the backend does not read a body for those routes.
- `PATCH /booking/{id}/reject`: pass `RejectBookingRequest()` → encodes to `{}` (OK) or `RejectBookingRequest("reason")`.
- Do **not** add `@Headers("Content-Type: …")` to multipart methods.

---

## 23. End-to-End User Flows

### 23.1 Registration → first login

```mermaid
sequenceDiagram
    autonumber
    participant App as Android App
    participant API as Backend
    participant RD as Redis
    participant BR as Brevo
    App->>API: POST /auth/signup
    API->>API: unique email/phone, create user (hashed pw, encrypted phone)
    API->>RD: SET OTP hash (TTL OTP_TTL)
    API->>BR: send OTP e-mail
    API-->>App: 201 {user}
    App->>API: PATCH /auth/confirm_otp {email, otp}
    API->>RD: verify hash, count attempts
    API-->>App: 200
    App->>API: POST /auth/login
    API-->>App: 200 {access_token, refresh_token, user}
    App->>API: GET /user/profile
    API-->>App: 200 profile (role decides navigation)
```

Android state: `Anonymous → PendingConfirmation(email) → Authenticated(role)`. On login 403 go back to `PendingConfirmation`.

### 23.2 Owner publishes a listing

```mermaid
sequenceDiagram
    autonumber
    participant O as Owner App
    participant API as Backend
    participant R2 as R2
    participant A as Admin
    O->>API: POST /property {title,type,price}
    API-->>O: 201 draft (_id)
    O->>API: PATCH /property/:id {university, area, city, address, location, ...}
    O->>API: POST /property/:id/rooms {name, beds[]}
    O->>API: POST /property/:id/photos (≥3 files)
    API->>R2: PutObject × N
    API-->>O: 201 photo keys
    O->>API: PATCH /property/:id/submit
    API-->>O: 200 underReview (or 400 with missing list)
    A->>API: PATCH /property/:id/review {decision}
    API->>API: status active|rejected, notify owner, index in AI
    O->>API: GET /notification (property notification)
    O->>API: GET /property/mine
```

### 23.3 Student finds and books a bed

1. `GET /property/recommended` + `GET /property/recent` (home) → `GET /property/explore` (search).
2. `GET /property/{id}` → read `rooms[].beds[]` (pick `isAvailable` bed).
3. `POST /booking` → 201; show code `SK-######`.
4. Poll/pull-to-refresh `GET /booking/mine` or watch `GET /notification/unread-count`.
5. After approval: owner `phone` appears in `/booking/mine`; `address` + exact `location` appear in `GET /property/{id}`.
6. Owner confirms move-in → booking status `movedIn` (student cannot cancel anymore).

(See the full sequence in §12.3.)

### 23.4 Roommate group

`GET /community` → `POST /community/{id}/join` (membership `requested`) → creator gets `roommate` notification → `PATCH …/requests/{userId}/accept` → student sees `membership: "member"` on next fetch.

### 23.5 AI assistant

`POST /assistant/search` → render `results[]` by `type` → tapping a property/bed result opens `GET /property/{property._id}`.

---

## 24. State Management Implications

| Topic | Backend behaviour | Android handling |
|---|---|---|
| Auth state | Session valid until revoked/expired; revocation also by password reset or logout-all | Single `SessionState` flow; any failed rotation ⇒ `LoggedOut` |
| Role | Read from DB each request; can change via switch-role | Re-fetch profile after `switch-role` and on any 403 `forbidden account` |
| Profile | `isVerified` resets when university/studentId change | Refresh profile after edits |
| Ownership | Other users' ids return 404 | Treat 404 as "gone/not yours", remove from lists |
| Favorites | `isFavorite` present on cards/details; idempotent add/remove | Optimistic toggle, reconcile with response; remove from saved list on un-favorite |
| Bookings | Status changes by owner; no push | Refresh on screen resume/pull-to-refresh; after 404 on cancel, refetch list |
| Bed availability | Changes when owners approve/cancel/move-out | Always re-fetch details before booking; handle 409 `this bed is not available` |
| Notifications | `isRead` stored server-side; `unreadCount` returned with list | Update badge from `unreadCount`; `read-all` returns `updated`; a single `read` returns the updated item |
| Pagination | Page-number based; list may change between pages | Reset to page 1 on refresh; de-duplicate by `_id` |
| Deleted resources | Deleting a property removes favourites; archived hidden | Handle 404 on details opened from stale lists |
| Updated resources | Raw docs returned by writes are partial for UI needs | After a write, either patch local state from the response fields you trust or refetch the shaped endpoint (details/list) |
| Media | Keys are stable; URL needs auth | Cache by key |

Safe local updates (no refetch needed): favorite toggle, mark notification read, booking cancel (`status → cancelled`), logout. Refetch after: approve/reject (counts change), room/bed changes (`bedsTotal`, `bedrooms`), photo changes, role switch.

---

## 25. Environment and Deployment

| Item | Value |
|---|---|
| Development base URL | `http://<DEV_MACHINE_HOST>:7000` (default port from `.env.example`) |
| Staging / Production URL | **[UNKNOWN – not in repo]** → `<PRODUCTION_BASE_URL>` |
| Server port | `PORT` env, default **7000** |
| TLS | Not handled by the app (plain HTTP listener). Production must be HTTPS behind a proxy; `trust proxy = 1` assumes exactly one proxy hop |
| Deployment platform | **[UNKNOWN]** (no Dockerfile/Procfile/CI in the repository) |
| Run commands | `npm run build` → `npm start` (`node dist/index.js`); config file is read from `./src/config/.env.<NODE_ENV>` relative to the working directory (default `NODE_ENV=development`) |
| Dependencies | MongoDB, Redis, Brevo account, Cloudflare R2 bucket, SAKANAK AI service |
| Env-specific behaviour | `NODE_ENV=production`: hides `stack`, hides `cause` of 5xx and replaces 5xx messages with `Internal server error`. MongoDB always uses `DB_URI_PROD`, in every environment |

### 25.1 Environment variables actually read by the code (names only; never commit values)

`NODE_ENV`, `PORT`, `PROJECT_NAME`, `DB_URI_PROD`, `REDIS_URI`, `SALT`, `ENCRYPTION_KEY` (32 chars), `ISSUER`, `ACCESS_TOKEN_SIGNATURE`, `ACCESS_TOKEN_EXPIRES_IN` (seconds), `REFRESH_TOKEN_SIGNATURE`, `REFRESH_TOKEN_EXPIRES_IN` (seconds), `OTP_TTL`, `OTP_TRAILS_TTL`, `OTP_MAX_TRAILS`, `OTP_MAX_ATTEMPTS`, `APP_EMAIL`, `BREVO_API_KEY`, `AWS_REGION`, `AWS_BUCKET_NAME`, `AWS_ACCESS_KEY`, `AWS_SECRET_ACCESS_KEY`, `R2_ENDPOINT`, `SAKANAK_AI_URL`, `SAKANAK_API_KEY`.
Declared but **unused** by the code: `DB_URI`, `WEB_CLIENT_ID`, `APP_PASSWORD`, `IVLENGTH`, `ALLOWED_ORIGINS`.
The Android app needs **none** of these.

### 25.2 Android networking during development

- Inside the Android **emulator**, `localhost` / `127.0.0.1` is the emulator itself, **not** your computer. The emulator exposes the host machine through the special alias `10.0.2.2` (Android SDK convention), so a backend on port 7000 is reached at `http://10.0.2.2:7000/`.
- On a **physical device** use your computer's LAN IP (`http://<YOUR_LAN_IP>:7000/`), same Wi-Fi, firewall open for the port. (Placeholders: no real address is known.)
- Plain `http://` is blocked by default on Android 9+. For **debug builds only** add a network security config allowing cleartext for your dev host (or `android:usesCleartextTraffic="true"` in a debug manifest). Production must use HTTPS.
- Remember the global limiter is per IP; during development all your devices share one IP.

---

## 26. API Testing Reference

**Existing assets:** the repository contains **no** Postman collection, Apidog export, Swagger/OpenAPI file, or automated tests (`package.json` has no test script or test framework). Only `docs/AI_SYNC_CONTRACT.md` (AI index contract) exists. No test results are claimed in this document.

### 26.1 Suggested manual sequence (curl)

```bash
BASE=http://localhost:7000

# 1) register + confirm (OTP arrives by e-mail)
curl -s -X POST $BASE/auth/signup -H 'Content-Type: application/json' \
  -d '{"role":"student","fullName":"Test Student","email":"test@example.com","phone":"01012345678","password":"Str0ng!Pass"}'
curl -s -X PATCH $BASE/auth/confirm_otp -H 'Content-Type: application/json' -d '{"email":"test@example.com","otp":"<OTP>"}'

# 2) login → copy access_token / refresh_token
curl -s -X POST $BASE/auth/login -H 'Content-Type: application/json' -d '{"identifier":"test@example.com","password":"Str0ng!Pass"}'

# 3) authenticated call
curl -s $BASE/user/profile -H "Authorization: Bearer $ACCESS"

# 4) explore
curl -s "$BASE/property/explore?sort=newest&limit=5" -H "Authorization: Bearer $ACCESS"

# 5) rotate (only when the access token is expired or within 5 min of expiry; otherwise expect 409)
curl -s -X POST $BASE/user/rotate-token -H "Authorization: Bearer $REFRESH"

# 6) upload a profile image
curl -s -X PATCH $BASE/user/profile-image -H "Authorization: Bearer $ACCESS" -F "attachment=@/path/avatar.jpg"

# 7) logout
curl -s -X POST $BASE/user/logout -H "Authorization: Bearer $ACCESS" -H 'Content-Type: application/json' -d '{}'
```

### 26.2 Scenarios worth testing

| Scenario | Expectation (from the code) |
|---|---|
| Login before confirming e-mail | 403 `please confirm your email first` |
| Resend OTP immediately | 409 with remaining seconds |
| 4th OTP request in the window (example config) | 429 |
| 6 wrong OTPs | 429 `too many wrong attempts…` |
| Unknown query key on explore | 400 `Validation Error` |
| Owner token on `/property/explore` | 403 `forbidden account` |
| Rotate right after login | 409 (access token still valid) |
| Use access token after rotate/logout | 401 `you are logged out pls login again` |
| Two students request one bed, owner approves one | other becomes `rejected` with auto reason; notification created |
| Student with `gender: female` requests a `male` property | 403 |
| Submit listing with 2 photos | 400 `Listing is incomplete: …` with `cause` list |
| Upload > 5 MB / non-image | 400 `File too large` / `Invalid file format` |
| > 300 calls in 10 min from one IP | 429 |

---

## 27. Edge Cases and Important Warnings

| # | Situation (verified) | What the Android app should do |
|---|---|---|
| 1 | `message` is a **Boolean** in every envelope (but a string in `GET /` and inside the assistant `data.message`) | Never bind `message` as `String` in the envelope DTO |
| 2 | `data` key is absent for no-payload endpoints | `data: T? = null` |
| 3 | `cause` may be a Zod-issue array **or** a list of strings (listing submit) | Parse as `JsonElement` and branch |
| 4 | `.strict()` schemas reject unknown keys/query params | `encodeDefaults=false`; send only documented keys |
| 5 | Query arrays are CSV, not repeated keys | Join with `,` |
| 6 | Images/keys are not URLs and need the Bearer header | Authenticated Coil client; URL = `BASE_URL + "user/image/" + key` |
| 7 | Tokens share one `jti`; revoking one kills both; rotate revokes the old pair | Single-flight refresh; never reuse an old refresh token |
| 8 | Rotate only allowed near/after access expiry (409 otherwise) | Refresh reactively on 401 |
| 9 | Password reset / logout-all log out every device | Expect 401 + failed rotate → login screen |
| 10 | `iat` has second precision; `changeCredentialTime` compared in ms | A token issued in the same second as a "logout-all" may still be accepted/rejected inconsistently; log in again after a reset |
| 11 | Redis outage ⇒ every authenticated call 500 | Show generic server error; allow retry |
| 12 | Owner-mode user gets 403 on student endpoints | Role-based navigation; refetch profile |
| 13 | `GET /favorite` pages can be shorter than `limit` | Use `totalPages` |
| 14 | `GET /property/recommended|recent` return a flat array | Separate DTO types |
| 15 | `counts.cancelled` absent in owner requests | Nullable field |
| 16 | Write endpoints return raw documents with `__v`, missing optionals | Tolerant DTOs |
| 17 | `DELETE /property/:id/photos` has a JSON body | `@HTTP(hasBody = true)` |
| 18 | Phone returned/stored as `+20…` even if input was `010…` | Don't compare raw input to response |
| 19 | Booking creation does not hold the bed; approval can fail with 409 or auto-reject others | Explain "request" semantics in UI; handle `rejected` with `rejectReason` |
| 20 | `moveInDate` "not in the past" uses server-local midnight | Don't offer today's date near midnight; prefer tomorrow+ |
| 21 | Duplicate taps | Booking: 409 `you already have a request for this bed`; favourites idempotent; disable buttons while a request is in flight |
| 22 | Concurrent edits on a listing | 409 `the property cannot be edited now` / `…under review` — refetch |
| 23 | AI search outage | 503; show retry, fall back to normal search |
| 24 | OTP e-mail failure on signup deletes the user | Allow signing up again with the same e-mail |
| 25 | `forget_password_send_otp` returns 409 only when the account exists and an OTP is active | Always show neutral copy; don't surface the 409 text literally if privacy matters |
| 26 | Multipart wrong field name | 400 `Unexpected field` — part name must be `attachment` |
| 27 | HEIC / large camera photos | Convert to JPEG and downscale first |
| 28 | `location` object in PATCH is `{lat,lng}`; responses use the same shape (`approxLocation`/`location`), never GeoJSON | Use `LatLngDto` |
| 29 | A bed with an active booking can't be edited/deleted (409); deleting a room needs all beds `available` | Disable actions for non-available beds |
| 30 | Notification list has no delete | Don't offer swipe-to-delete (or hide locally only) |

---

## 28. Complete Endpoint Checklist

**Registered endpoints: 66** = 65 module routes + `GET /`. (Counted from `router.get/post/patch/delete` calls in each `*.controller.ts`: auth 6, user 8, property 19, favorite 3, booking 6, occupancy 4, notification 4, assistant 7, community 8 = 65; plus the root route in `app.bootstrap.ts`.) Plus the catch-all 404 handler (not an endpoint).

| # | Module | Method | Path | Auth | Roles | Documented |
|---:|---|---|---|---|---|:--:|
| 1 | root | GET | `/` | None | — | ✅ §10.10 |
| 2 | auth | POST | `/auth/signup` | None | — | ✅ §10.1.1 |
| 3 | auth | PATCH | `/auth/confirm_otp` | None | — | ✅ |
| 4 | auth | POST | `/auth/resend_otp` | None | — | ✅ |
| 5 | auth | POST | `/auth/login` | None | — | ✅ |
| 6 | auth | POST | `/auth/forget_password_send_otp` | None | — | ✅ |
| 7 | auth | PATCH | `/auth/update_password` | None | — | ✅ |
| 8 | user | GET | `/user/profile` | access | all | ✅ §10.2.1 |
| 9 | user | PATCH | `/user/profile` | access | all | ✅ |
| 10 | user | PATCH | `/user/switch-role` | access | student, owner | ✅ |
| 11 | user | POST | `/user/rotate-token` | **refresh** | all | ✅ |
| 12 | user | POST | `/user/logout` | access | all | ✅ |
| 13 | user | PATCH | `/user/profile-image` | access | all | ✅ |
| 14 | user | GET | `/user/image/*path` | access | all | ✅ |
| 15 | user | PATCH | `/user/verify/:userId` | access | admin | ✅ |
| 16 | property | GET | `/property/explore` | access | student | ✅ §10.3.1 |
| 17 | property | GET | `/property/recommended` | access | student | ✅ |
| 18 | property | GET | `/property/recent` | access | student | ✅ |
| 19 | property | GET | `/property/mine` | access | owner | ✅ |
| 20 | property | GET | `/property/dashboard` | access | owner | ✅ |
| 21 | property | GET | `/property/review-queue` | access | admin | ✅ |
| 22 | property | POST | `/property` | access | owner | ✅ |
| 23 | property | GET | `/property/:propertyId` | access | student, owner, admin | ✅ |
| 24 | property | PATCH | `/property/:propertyId` | access | owner | ✅ |
| 25 | property | DELETE | `/property/:propertyId` | access | owner | ✅ |
| 26 | property | PATCH | `/property/:propertyId/submit` | access | owner | ✅ |
| 27 | property | PATCH | `/property/:propertyId/review` | access | admin | ✅ |
| 28 | property | POST | `/property/:propertyId/rooms` | access | owner | ✅ |
| 29 | property | DELETE | `/property/:propertyId/rooms/:roomId` | access | owner | ✅ |
| 30 | property | POST | `/property/:propertyId/rooms/:roomId/beds` | access | owner | ✅ |
| 31 | property | PATCH | `/property/:propertyId/beds/:bedId` | access | owner | ✅ |
| 32 | property | DELETE | `/property/:propertyId/beds/:bedId` | access | owner | ✅ |
| 33 | property | POST | `/property/:propertyId/photos` | access | owner | ✅ |
| 34 | property | DELETE | `/property/:propertyId/photos` | access | owner | ✅ |
| 35 | favorite | GET | `/favorite` | access | student | ✅ §10.4.1 |
| 36 | favorite | POST | `/favorite/:propertyId` | access | student | ✅ |
| 37 | favorite | DELETE | `/favorite/:propertyId` | access | student | ✅ |
| 38 | booking | POST | `/booking` | access | student | ✅ §10.5.1 |
| 39 | booking | GET | `/booking/mine` | access | student | ✅ |
| 40 | booking | GET | `/booking/requests` | access | owner | ✅ |
| 41 | booking | PATCH | `/booking/:bookingId/approve` | access | owner | ✅ |
| 42 | booking | PATCH | `/booking/:bookingId/reject` | access | owner | ✅ |
| 43 | booking | PATCH | `/booking/:bookingId/cancel` | access | student | ✅ |
| 44 | occupancy | GET | `/occupancy/property/:propertyId` | access | owner | ✅ §10.6.1 |
| 45 | occupancy | GET | `/occupancy/property/:propertyId/export` | access | owner | ✅ |
| 46 | occupancy | PATCH | `/occupancy/beds/:bedId/move-in` | access | owner | ✅ |
| 47 | occupancy | PATCH | `/occupancy/beds/:bedId/move-out` | access | owner | ✅ |
| 48 | notification | GET | `/notification` | access | all | ✅ §10.7.1 |
| 49 | notification | GET | `/notification/unread-count` | access | all | ✅ |
| 50 | notification | PATCH | `/notification/read-all` | access | all | ✅ |
| 51 | notification | PATCH | `/notification/:notificationId/read` | access | all | ✅ |
| 52 | assistant | POST | `/assistant/search` | access | student | ✅ §10.8.1 |
| 53 | assistant | POST | `/assistant/sync` | access | admin | ✅ |
| 54 | assistant | GET | `/assistant/health` | access | admin | ✅ |
| 55 | assistant | GET | `/assistant/faqs` | access | admin | ✅ |
| 56 | assistant | POST | `/assistant/faqs` | access | admin | ✅ |
| 57 | assistant | PATCH | `/assistant/faqs/:faqId` | access | admin | ✅ |
| 58 | assistant | DELETE | `/assistant/faqs/:faqId` | access | admin | ✅ |
| 59 | community | GET | `/community` | access | student | ✅ §10.9.1 |
| 60 | community | POST | `/community` | access | student | ✅ |
| 61 | community | GET | `/community/:groupId` | access | student | ✅ |
| 62 | community | POST | `/community/:groupId/join` | access | student | ✅ |
| 63 | community | PATCH | `/community/:groupId/requests/:userId/accept` | access | student (creator) | ✅ |
| 64 | community | PATCH | `/community/:groupId/requests/:userId/decline` | access | student (creator) | ✅ |
| 65 | community | DELETE | `/community/:groupId/membership` | access | student | ✅ |
| 66 | community | DELETE | `/community/:groupId` | access | student (creator) | ✅ |

**Totals:** 66 registered · 66 documented. Not an endpoint but documented: catch-all 404 (§10.10.2).

---

## 29. Open Questions and Unverified Items

| # | Item | Why it matters |
|---|---|---|
| 1 | Production / staging base URLs, deployment platform | Not in the repo; needed for `BASE_URL` and HTTPS config |
| 2 | Real `ACCESS_TOKEN_EXPIRES_IN` / `REFRESH_TOKEN_EXPIRES_IN` and OTP limits | `.env.example` shows 3600 s / 31536000 s / 300 s / 3 / 5 only as examples |
| 3 | How admin accounts are created | Sign-up cannot create `admin`; irrelevant unless an admin app is built |
| 4 | Rate-limit response headers (`Retry-After`, `X-RateLimit-*`) | Library defaults, not configured in code — not verified at runtime |
| 5 | Server timezone | Affects the "move-in date not in the past" check |
| 6 | Shape of `location` (empty `coordinates`) inside raw documents returned by `POST /property` | Mongoose default for the GeoJSON sub-path was not run; shaped endpoints (`details`, cards) return `null` when no point exists |
| 7 | Push notifications (FCM) | **Not implemented** — a backend change is required if the product needs push |
| 8 | Whether `ALLOWED_ORIGINS` should restrict CORS | Currently unused (CORS is `*`); no effect on Android |
| 9 | Exact Zod issue JSON keys beyond `code`/`path`/`message` | Derived from the Zod 4 library, not captured from a live response |
| 10 | Numeric `actions` enum acceptance for logout (`0`/`1`) | Read from `zod.enum(LogoutTypeEnum)` with a numeric TypeScript enum; verify once against a running server |

All other statements in this document were taken directly from the source code. Nothing was executed against a running server, so no test results are claimed.
