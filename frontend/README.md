<div align="center">

<img src="src/assets/logo.png" alt="SAKANAK Logo" width="120" height="120" />

# SAKANAK Client

**Trusted Student Housing in Egypt**

A role-based React & TypeScript web application connecting university students in Egypt with verified apartments, individual beds, and roommate housing groups—alongside property management, occupancy tracking, and moderation workflows for owners and administrators.

[![React](https://img.shields.io/badge/React-18.3.1-163A58?style=flat-square&logo=react&logoColor=white)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.5.3-163A58?style=flat-square&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Vite](https://img.shields.io/badge/Vite-5.4.1-006B5E?style=flat-square&logo=vite&logoColor=white)](https://vitejs.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-3.4.10-006B5E?style=flat-square&logo=tailwindcss&logoColor=white)](https://tailwindcss.com/)
[![React Router](https://img.shields.io/badge/React_Router-6.26.0-0A2540?style=flat-square&logo=reactrouter&logoColor=white)](https://reactrouter.com/)

[Overview](#project-overview) •
[Features](#features-and-functionality) •
[Tech Stack](#technology-stack) •
[Architecture](#project-architecture) •
[Getting Started](#installation-and-local-development) •
[API Integration](#api-and-backend-integration) •
[Deployment](#environment-and-configuration)

</div>

---

## Project Overview

**SAKANAK** (`sakanak-frontend`) is the frontend Single-Page Application (SPA) for a student accommodation marketplace tailored to 30 Egyptian universities and governorates.

### Problem & Purpose
University students relocating for study often struggle to find verified, budget-appropriate housing near campus, book a single bed instead of an entire apartment, or coordinate with compatible roommates. Conversely, property owners need a structured way to list rooms and beds, screen booking requests, and track live bed occupancy.

### Target Audience & Role-Based Experience
The application serves three distinct user roles behind guarded routes:

- **Students (`/student`)**: Discover recommended and recently added listings, search and filter properties, save favorites, book individual beds for 3/6/9/12-month durations, query an Arabic/English AI housing assistant, and form or join roommate groups.
- **Property Owners (`/owner`)**: Monitor occupancy and request KPIs, create and submit listings through a 5-step wizard, approve or reject student booking requests, confirm tenant move-ins/move-outs, and export occupancy rosters as CSV.
- **Administrators (`/admin`)**: Audit submitted listings in the review queue and approve or reject them with mandatory feedback.

> **Privacy-First Contact Gating**: Exact street addresses and owner phone numbers remain hidden (`null` from the backend) on property listings and pending bookings until a student's booking is `approved` or `movedIn`.

---

## Features and Functionality

### 1. Authentication & Account Lifecycle
- **Splash & Onboarding**: Timed splash redirect (`/`) and 3-slide onboarding flow (`/onboarding`) introducing apartment search, bed booking, and roommate groups.
- **Registration & Role Selection**: Role picker (`/role-select`) supporting `student` and `owner` registration (`/signup`) with client-side validation matching backend rules (name length, email format, Egyptian phone regex `^(?:\+?20|0)?1[0125]\d{8}$`, strong password policy).
- **Email OTP Verification**: 6-digit OTP confirmation (`/confirm-otp`) with a 30-second resend cooldown.
- **Login & Password Recovery**: Email or phone login (`/login`) with inline detection of unverified accounts (`403` → direct link to `/confirm-otp`), plus a 2-step OTP password reset flow (`/forgot-password`).
- **Session & Role Switching**: Automatic JWT access-token rotation and instant Student ↔ Owner role switching (`PATCH /user/switch-role`) from the profile screen (disabled for `admin`).

### 2. Student Experience (`/student`)
- **Home Dashboard**: Personalized greeting, quick-action cards (`Find Apartment`, `Find a Bed`, `Find Roommates`), and **Recommended** / **Recently Added** property grids.
- **Explore & Filtering**: Debounced keyword search (`400ms`), property type (`apartment` / `sharedRoom`), university selector (30 Egyptian universities), max price presets, sort order (`recommended`, `priceAsc`, `priceDesc`, `newest`), multi-select amenity pills (`wifi`, `ac`, `washingMachine`, `desk`, `kitchen`, `heater`), and server-driven pagination.
- **Property Details & Bed Booking**: Multi-photo authenticated gallery, property specs, amenities, house rules (with quiet hours), room-by-room `BedPicker`, locked/unlocked `OwnerContactCard`, and `BookingRequestForm` (move-in date + `3 | 6 | 9 | 12` months).
- **My Bookings**: Tabbed view (`All`, `Pending`, `Approved`, `Rejected`, `Cancelled`) with status counts, rejection reason display, unlocked `tel:` call button, and confirmation modal for cancelling `pending` or `approved` requests.
- **Saved Favorites**: Optimistic heart-toggle on property cards (`useFavoriteToggle` with rollback on failure) and paginated `/student/favorites` page.
- **AI Housing Assistant**: Clean bilingual (Arabic/English with `dir="auto"` and response `rtl`/`ltr` handling) chat interface calling `POST /assistant/search` and rendering matched apartment cards, bed cards, and FAQ answers inline.
- **Roommate Community**: Searchable, university-filterable roommate groups (`/student/community`), group creation (`/student/community/new`), group detail view with member roster, join/leave/cancel-request actions, and creator-only join-request `Accept` / `Decline` controls.

### 3. Owner Experience (`/owner`)
- **Owner Dashboard**: Summary cards (total properties, available beds, occupied beds, pending requests), occupancy progress bar vs. target, and recent activity feed.
- **Listings Management**: Tabbed portfolio (`All`, `Active`, `Under review`, `Drafts`, `Rejected`) with estimated monthly revenue, edit/continue links, occupancy links for active listings, and deletion confirmation.
- **5-Step Property Wizard (`/owner/properties/new`, `/owner/properties/:id/edit`)**:
  1. **Basics**: Title, property type, monthly price.
  2. **Details**: Description, university, area, city, street address, latitude/longitude (with browser Geolocation API button), minutes to campus, bathrooms, gender policy, amenities, and house rules.
  3. **Rooms & Beds**: Create rooms with 1–6 beds, add beds to existing rooms, and remove rooms/beds.
  4. **Photos**: Upload 3–10 images (`<= 5 MB` each, `image/*` validated) with cover badge and delete support.
  5. **Review & Submit**: Live readiness checklist mirroring backend submission requirements before `PATCH /property/:id/submit`.
- **Booking Requests**: Tabbed queue (`Pending`, `Approved`, `Rejected`) with student verification badge, university/faculty info, accept action, and optional-reason rejection modal.
- **Live Occupancy & CSV Export (`/owner/properties/:id`)**: Room-by-room bed status (`Available`, `Reserved`, `Occupied`), `Confirm Move-In` (`pending` → `occupied`), `Confirm Move-Out` (`occupied` → `available`), and authenticated CSV roster download (`ExportButton`).

### 4. Admin Moderation (`/admin`)
- **Property Review Queue**: Paginated queue of `underReview` listings displaying cover photo, bed/photo counts, location, owner info, **Approve** action, and **Reject** modal requiring a 5–500 character reason.

### 5. Cross-Role Features
- **Notifications (`/notifications`)**: 60-second background polling for unread count in the header badge, filter tabs (`All`, `Unread`, `Bookings`, `Roommates`), mark-all-read, and click-to-read deep navigation.
- **Profile & Localization (`/profile`)**: Authenticated avatar upload (`<= 5 MB`), diff-based profile editing, role-specific stats, EN / عربي language switcher with automatic `dir="rtl"` / `dir="ltr"` document switching, and logout.

### Implemented vs. Partial / Unwired Capabilities
To keep expectations accurate with the current codebase:
- **Partial Localization**: [src/localization/ar.ts](src/localization/ar.ts) translates 41 core navigation, status, and button keys; most form labels, headings, and error messages remain in English, while RTL layout uses logical CSS properties (`ms-`, `me-`, `ps-`, `start-`, `end-`).
- **Typed Backend Wrappers Without UI**: `userEndpoints.verifyUser`, `communityEndpoints.remove`, `propertyEndpoints.updateBed`, `Profile.emergencyContact`, and `ExploreQuery` filters (`areas`, `minPrice`, `bedrooms`, `capacity`) exist in the service/type layer without corresponding UI controls.
- **Unused UI Primitive**: [StarRating.tsx](src/components/ui/StarRating.tsx) remains in `src/components/ui/` as a standalone primitive.

---

## Technology Stack

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| **UI Library** | [React](https://react.dev/) | `^18.3.1` | Component rendering, hooks, and Context-based state |
| **DOM Renderer** | [React DOM](https://react.dev/) | `^18.3.1` | Browser mounting (`createRoot` with `StrictMode`) |
| **Language** | [TypeScript](https://www.typescriptlang.org/) | `^5.5.3` | Strict static typing (`strict: true`, `noEmit: true`) |
| **Build Tool** | [Vite](https://vitejs.dev/) | `^5.4.1` | Fast HMR dev server (port `3000`) and production bundling |
| **Vite Plugin** | [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react) | `^4.3.1` | React Fast Refresh and JSX transform |
| **Routing** | [React Router DOM](https://reactrouter.com/) | `^6.26.0` | Nested layouts, `RoleGuard` / `GuestOnly`, and URL params |
| **Styling** | [Tailwind CSS](https://tailwindcss.com/) | `^3.4.10` | Utility-first styling, RTL logical classes, custom theme palette |
| **CSS Pipeline** | [PostCSS](https://postcss.org/) & [Autoprefixer](https://github.com/postcss/autoprefixer) | `^8.4.41` / `^10.4.20` | Tailwind CSS processing and vendor prefixing |
| **Icons** | [Lucide React](https://lucide.dev/) | `^0.439.0` | Tree-shakeable SVG UI icons |
| **HTTP & Auth** | Native `fetch` + `localStorage` | Web Standard | Custom `client.ts` wrapper with JWT refresh queue |

> **No external state or form libraries**: Global state uses React Context (`AuthContext`, `LangContext`, `ToastContext`), data fetching uses custom `useQuery` / `useMutation` hooks, and validation uses custom regex/helper rules in [src/utils/validators.ts](src/utils/validators.ts). No testing or linting packages are currently configured in `package.json`.

---

## Project Architecture

The frontend uses a **Feature-Modular Layered Architecture**: thin route pages delegate to self-contained feature modules, which consume shared UI primitives, contexts, hooks, and a centralized typed API client.

```mermaid
flowchart TB
    subgraph Entry["Entry & Providers"]
        Main["main.tsx -> App.tsx"] --> Providers["BrowserRouter -> LangProvider -> ToastProvider -> AuthProvider"]
        Providers --> Router["AppRouter (GuestOnly / RoleGuard)"]
    end

    subgraph Presentation["Pages & Feature Modules"]
        Router --> Pages["src/pages/* (Thin Route Wrappers)"]
        Pages --> Features["src/features/* (10 Domain Modules)"]
        Features --> SharedUI["src/components/{ui, layout, shared}"]
    end

    subgraph Data["Hooks & Service Layer"]
        Features --> Hooks["useQuery / useMutation / useDebounce"]
        Hooks --> Endpoints["src/services/endpoints/* (9 REST Modules)"]
        Endpoints --> Client["src/services/api/client.ts (Auth, Refresh Queue, Errors)"]
        Client --> TokenStore["tokenStore.ts (localStorage)"]
        Client --> Backend[("SAKANAK Backend API\nVITE_API_URL")]
    end
```

### Directory Structure

```text
sakanak-client/
├── public/
│   └── favicon.png                 # Browser tab & Apple touch icon
├── src/
│   ├── app/
│   │   ├── App.tsx                 # Root component composing Providers + AppRouter
│   │   ├── providers.tsx           # BrowserRouter, LangProvider, ToastProvider, AuthProvider
│   │   └── router.tsx              # Public, /student/*, /owner/*, and /admin/* routes
│   ├── assets/
│   │   └── logo.png                # Application logo (used in AuthLayout, Sidebar, Header)
│   ├── components/
│   │   ├── layout/                 # Shell, Sidebar, MobileNav, Header, navItems.ts
│   │   ├── shared/                 # AuthImage, AuthLayout, ConfirmDialog, PageHeader, PropertyCover, StatCard
│   │   └── ui/                     # Reusable primitives (Button, Field, Modal, Tabs, Pagination, Pill, etc.)
│   ├── features/
│   │   ├── admin/                  # Property review queue hook & cards
│   │   ├── assistant/              # Bilingual AI housing search chat UI
│   │   ├── auth/                   # Login, signup, OTP, forgot-password, onboarding, RoleGuard
│   │   ├── bookings/               # Student bookings & owner request approval/rejection
│   │   ├── community/              # Roommate groups list, creation, details, join requests
│   │   ├── notifications/          # Notification feed & 60s unread-count polling hook
│   │   ├── occupancy/              # Room/bed occupancy tracker, move-in/out, CSV export
│   │   ├── owner/                  # Owner dashboard, listings, 5-step PropertyWizard
│   │   ├── profile/                # Profile view, avatar upload, edit form, role switch, logout
│   │   └── properties/             # Student home, explore filters, details, bed picker, favorites
│   ├── hooks/                      # Generic useQuery, useMutation, useDebounce
│   ├── localization/               # EN-keyed Arabic dictionary (ar.ts) & translate helper
│   ├── pages/                      # Thin route components grouped by admin/, auth/, owner/, shared/, student/
│   ├── services/
│   │   ├── api/                    # fetch client (client.ts), ApiError parser (errors.ts), tokenStore.ts
│   │   └── endpoints/              # Typed REST wrappers for 9 backend domains
│   ├── store/                      # AuthContext, LangContext, ToastContext
│   ├── styles/
│   │   └── index.css               # Tailwind directives + .btn, .btn2, .btn-danger, .card, .inp
│   ├── types/                      # Shared TypeScript interfaces, enums, and API envelope types
│   ├── utils/                      # Validators, formatters, university labels, blob download, storage
│   ├── main.tsx                    # ReactDOM.createRoot mount
│   └── vite-env.d.ts               # Vite environment type declarations
├── .env.example                    # Example environment variable template
├── index.html                      # HTML entry with Inter font & favicon links
├── package.json                    # Scripts and dependencies
├── tailwind.config.js              # Custom color tokens & font configuration
├── tsconfig.json                   # Strict TypeScript compiler options
├── vercel.json                     # SPA fallback rewrite configuration
└── vite.config.ts                  # Vite configuration (dev server port 3000)
```

### Key Architectural Patterns
- **Centralized Request & Refresh Queue** ([src/services/api/client.ts](src/services/api/client.ts)): Decodes JWT `exp` claims via `tokenExpiresAt` and proactively rotates tokens via `POST /user/rotate-token` when `< 4 minutes` remain, or reactively on `401`. Concurrent callers share a single `refreshing` promise. If rotation fails, `tokenStore.clear()` runs and `window.dispatchEvent(new Event("sakanak:logout"))` logs out `AuthContext`.
- **Authenticated Binary Assets** ([src/components/shared/AuthImage.tsx](src/components/shared/AuthImage.tsx)): Because backend images at `/user/image/<key>` require a `Bearer` token, `AuthImage` fetches them as blobs via `requestBlob()` and caches `URL.createObjectURL` promises per session.
- **Event-Driven Cross-Component Sync**: `NotificationsView` dispatches `"sakanak:notifications-changed"` on read actions so `Header`'s `useUnreadCount` refreshes immediately without prop drilling.

---

## Application Screenshots

No application screenshots are currently stored in this repository.

If you plan to add a visual showcase later, the highest-value screens to capture and place under a `docs/screenshots/` folder are:
1. **Student Home & Explore** (`/student`, `/student/explore`) — property cards, filters, and RTL/LTR toggle.
2. **Property Details & Bed Picker** (`/student/properties/:id`) — gallery, bed selection, and booking form.
3. **AI Housing Assistant** (`/student/assistant`) — bilingual chat conversation and matched cards.
4. **Owner Dashboard & Property Wizard** (`/owner`, `/owner/properties/new`) — KPIs and multi-step listing flow.
5. **Live Occupancy & Admin Review Queue** (`/owner/properties/:id`, `/admin`).

---

## Installation and Local Development

### Prerequisites
- **Node.js** (v18+ recommended for Vite 5 & TypeScript 5.5) and **npm** (included with Node.js; `package-lock.json` is committed).
- A running **SAKANAK Backend** instance whose `ALLOWED_ORIGINS` includes `http://localhost:3000`.

### Setup Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/Eslam-Alaa-ElDeen/sakanak-client.git
   cd sakanak-client
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Configure environment variables**
   ```bash
   cp .env.example .env
   ```
   Edit `.env` if your backend is not running on `http://localhost:7000`.

4. **Start the development server**
   ```bash
   npm run dev
   ```
   Open [http://localhost:3000](http://localhost:3000) in your browser.

### Available Scripts (`package.json`)

| Command | Action | Description |
|---|---|---|
| `npm run dev` | `vite` | Starts the Vite dev server on `http://localhost:3000` |
| `npm run build` | `tsc && vite build` | Runs TypeScript type-checking (`noEmit`) and builds `dist/` |
| `npm run preview` | `vite preview` | Locally previews the production `dist/` bundle |

### Environment Variables

| Variable | Required | Default | Description |
|---|---|---|---|
| `VITE_API_URL` | Recommended | `http://localhost:7000` | Backend base URL without a trailing slash or `/api/v1` prefix |

### Troubleshooting Local Setup
- **CORS errors in browser console**: Ensure the backend `ALLOWED_ORIGINS` includes `http://localhost:3000` (or your deployed frontend origin).
- **`Cannot reach the server, check your connection`**: Verify `VITE_API_URL` in `.env` has no trailing slash and the backend server is reachable.
- **PowerShell script execution policy error on Windows**: Run `npm.cmd run dev` / `npm.cmd run build` if `npm.ps1` is blocked by system execution policy.

---

## API and Backend Integration

All backend requests go through [src/services/api/client.ts](src/services/api/client.ts) and typed wrappers in [src/services/endpoints/](src/services/endpoints/index.ts).

> **Note**: The backend repository is separate and not included or linked in this workspace.

### Response & Error Contract ([src/types/api.ts](src/types/api.ts), [src/services/api/errors.ts](src/services/api/errors.ts))
- **Success Envelope**: `{ message: true, status: number, data: T, extra?: string }` (paginated lists use `data: { dataInfo: { count, totalPages, page, limit }, data: T[] }`).
- **Failure Envelope**: `{ message: false, status: number, err_message: string, cause?: unknown }`. `ApiError` parses Zod-style `cause` arrays into `fieldErrors` for inline form feedback.
- **Multipart Uploads**: `api.upload()` sends `FormData` with field name `attachment` for profile avatars (`PATCH /user/profile-image`) and property photos (`POST /property/:id/photos`).

### Endpoint Groups

| Domain | Endpoints File | Backend Routes Called |
|---|---|---|
| **Auth** | [auth.endpoints.ts](src/services/endpoints/auth.endpoints.ts) | `POST /auth/signup`, `PATCH /auth/confirm_otp`, `POST /auth/resend_otp`, `POST /auth/login`, `POST /auth/forget_password_send_otp`, `PATCH /auth/update_password` |
| **User** | [user.endpoints.ts](src/services/endpoints/user.endpoints.ts) | `GET /user/profile`, `PATCH /user/profile`, `PATCH /user/switch-role`, `POST /user/logout`, `PATCH /user/profile-image`, `PATCH /user/verify/:userId`, `POST /user/rotate-token`, `GET /user/image/:key` |
| **Property** | [property.endpoints.ts](src/services/endpoints/property.endpoints.ts) | `GET /property/explore`, `/recommended`, `/recent`, `/:id`, `/mine`, `/dashboard`, `/review-queue`; `POST /property`, `/:id/rooms`, `/:id/rooms/:roomId/beds`, `/:id/photos`; `PATCH /property/:id`, `/:id/submit`, `/:id/beds/:bedId`, `/:id/review`; `DELETE /property/:id`, `/:id/rooms/:roomId`, `/:id/beds/:bedId`, `/:id/photos` |
| **Favorite** | [favorite.endpoints.ts](src/services/endpoints/favorite.endpoints.ts) | `GET /favorite`, `POST /favorite/:propertyId`, `DELETE /favorite/:propertyId` |
| **Booking** | [booking.endpoints.ts](src/services/endpoints/booking.endpoints.ts) | `POST /booking`, `GET /booking/mine`, `GET /booking/requests`, `PATCH /booking/:id/approve`, `PATCH /booking/:id/reject`, `PATCH /booking/:id/cancel` |
| **Occupancy** | [occupancy.endpoints.ts](src/services/endpoints/occupancy.endpoints.ts) | `GET /occupancy/property/:propertyId`, `GET /occupancy/property/:propertyId/export`, `PATCH /occupancy/beds/:bedId/move-in`, `PATCH /occupancy/beds/:bedId/move-out` |
| **Community** | [community.endpoints.ts](src/services/endpoints/community.endpoints.ts) | `GET /community`, `GET /community/:groupId`, `POST /community`, `POST /community/:groupId/join`, `PATCH /community/:groupId/requests/:userId/accept`, `PATCH /community/:groupId/requests/:userId/decline`, `DELETE /community/:groupId/membership`, `DELETE /community/:groupId` |
| **Notifications** | [notification.endpoints.ts](src/services/endpoints/notification.endpoints.ts) | `GET /notification`, `GET /notification/unread-count`, `PATCH /notification/read-all`, `PATCH /notification/:id/read` |
| **Assistant** | [assistant.endpoints.ts](src/services/endpoints/assistant.endpoints.ts) | `POST /assistant/search` |

---

## Environment and Configuration

- **Development vs. Production**:
  - Development runs `vite` on port `3000` with unbundled ES modules and HMR.
  - Production runs `tsc && vite build`, emitting static hashed assets and `index.html` into `dist/` (which also includes `public/favicon.png`).
  - `VITE_API_URL` is inlined at build time by Vite (`import.meta.env.VITE_API_URL`), so production deployments must set `VITE_API_URL` in the hosting environment before building.
- **Vercel SPA Routing ([vercel.json](vercel.json))**:
  - Rewrites `/(.*)` to `/index.html` so direct navigation or page reloads on nested client routes (such as `/student/explore` or `/owner/properties/new`) resolve properly on Vercel.
- **Public & Bundled Assets**:
  - Static files in `public/` (`public/favicon.png`) are served from `/` for `<link rel="icon">` in `index.html`.
  - Imported assets in `src/assets/` (`src/assets/logo.png`) are hashed and bundled by Vite.

---

## Quality, Security, and Performance

### Implemented Practices
- **Type Safety**: `tsconfig.json` enforces `"strict": true` and `"isolatedModules": true`, and `npm run build` runs `tsc` before `vite build`.
- **Frontend Validation & Hygiene**: Input validation in [validators.ts](src/utils/validators.ts) prevents malformed auth/form submissions early; React JSX escaping is preserved throughout (no `dangerouslySetInnerHTML`); `.env` is gitignored.
- **Race-Condition & Network Safeguards**:
  - `useDebounce` delays search queries by `400ms` (`300ms` in Community) to reduce API chatter.
  - `useQuery` tracks an incrementing request counter (`counter.current`) so stale responses never overwrite newer state.
  - `AuthImage` caches downloaded image object URLs in memory per session to avoid duplicate `/user/image/:key` fetches.
- **Responsive & Accessible Layout**: Desktop sticky `Sidebar` (`md:flex`) transitions to a fixed bottom `MobileNav` (`md:hidden`); modals support `Escape`-to-close and backdrop click dismissal; interactive icons include `aria-label` attributes.

### Current Limitations & Recommended Improvements
- **No Automated Tests or Linter**: There are currently no unit, integration, or E2E test suites (e.g., Vitest / Playwright) and no ESLint/Prettier configuration in the repository.
- **`localStorage` Token Storage**: Access/refresh tokens (`sk_access`, `sk_refresh`) are stored in `localStorage` via `tokenStore.ts`, which is standard for cross-origin SPAs without `HttpOnly` cookies but assumes strict XSS hygiene.
- **Known Minor Code Quirks**:
  - `useQuery` creates an `AbortController` and passes its `signal`, but cleanup increments `counter.current` without calling `controller.abort()`.
  - `PropertyWizardPage` keys `PropertyWizard` on `id ?? "new"`, which remounts the wizard at step `0` immediately after creating a new draft and redirecting to `/owner/properties/:id/edit`.

---

## Contributing and Project Information

### Contributing Workflow
1. Fork or branch from `main`.
2. Keep pages under `src/pages/` thin and place domain logic inside `src/features/<domain>/`.
3. Add new API calls under `src/services/endpoints/` with matching TypeScript types in `src/types/`.
4. Verify your changes compile cleanly before opening a pull request:
   ```bash
   npm run build
   ```

### License & Repository
- **Repository**: [Eslam-Alaa-ElDeen/sakanak-client](https://github.com/Eslam-Alaa-ElDeen/sakanak-client)
- **License**: No `LICENSE` file is currently present in this repository.
