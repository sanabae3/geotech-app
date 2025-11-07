# Geotech Lab – User Journey & Authentication Flow

A **secure, stateless, JWT + HttpOnly refresh token** authentication system with **silent refresh**, **public endpoint protection**, and **real user profile loading**.

---

## User Journey Overview

| Step | Action | Backend | Frontend |   |
|------|------|--------|----------|---|
| 1 | **Open App** | — | `AppComponent` → `AuthService.init()` |   |
| 2 | **Login** | `/user/login` → `200` + JWT + `refresh_token` cookie | Saves JWT → loads `/user/profile` |   |
| 3 | **Access Dashboard** | `/user/profile` → `200` | Shows real user (Sana Bae, etc.) |   |
| 4 | **JWT Expires** | — | `authInterceptor` adds expired token → `401` |   |
| 5 | **Silent Refresh** | `/user/refresh` → new JWT | `tokenRefreshInterceptor` retries → success |   |
| 6 | **Logout** | Clear cookie | Clear `localStorage` → redirect |   |

---

## Key Functions & Roles

### Backend (`com.lab.Geotech`)

| File | Role |
|------|------|
| `UserController.java` | Defines REST endpoints: `signup`, `login`, `profile`, `refresh`, `logout` |
| `UserControllerImpl.java` | Implements logic: validates, calls service, sets `refresh_token` cookie |
| `JwtFilter.java` | **Protects** all endpoints **except** `/login`, `/signup`, `/refresh` |
| `JwtUtil.java` | Generates & validates JWTs |
| `UserService.java` / `UserServiceImpl.java` | Business logic: signup, login, refresh |
| `UserDao.java` | JPA repository for `User` entity |
| `User.java` | Entity with `refreshToken` field (stores active refresh token) |
| `LoginResponse.java` | DTO: `{ token, refreshToken, message }` |
| `UserProfile.java` | DTO: clean user data (no password) |

---

### Frontend (`src/app`)

| File | Role |
|------|------|
| `auth.service.ts` | Central auth state: `login()`, `loadProfile()`, `init()`, `logout()`, `refreshToken()` |
| `auth.interceptor.ts` | **Adds** `Authorization: Bearer <token>` **but skips** `/login`, `/signup`, `/refresh` |
| `token-refresh.interceptor.ts` | **Catches 401** → calls `/user/refresh` → **retries original request** |
| `app.config.ts` | Registers **both interceptors** in correct order |
| `app.component.ts` | On init: `auth.init()` → loads profile if token exists |
| `app.routes.ts` | Standalone routing: `login`, `user-creation`, `dashboard` |
| `login.component.ts` | Calls `auth.login()` → navigates to dashboard |
| `home.component.ts` | Uses `auth.user$ | async` → shows real user |

---

## Authentication Flow

```mermaid diagram 
sequenceDiagram
    participant Browser
    participant Angular
    participant Spring Boot

    Browser->>Angular: Open App
    Angular->>Angular: auth.init()
    Angular->>Spring Boot: GET /user/profile (with JWT)
    Spring Boot-->>Angular: 200 + UserProfile
    Angular->>Browser: Show real user

    Note over Angular,Spring Boot: JWT expires after 10 mins

    Browser->>Angular: Click Dashboard
    Angular->>Spring Boot: GET /user/profile (expired JWT)
    Spring Boot-->>Angular: 401
    Angular->>Spring Boot: POST /user/refresh (sends cookie)
    Spring Boot-->>Angular: 200 + new JWT
    Angular->>Spring Boot: RETRY /user/profile (new JWT)
    Spring Boot-->>Angular: 200
    Angular->>Browser: Still logged in (no flicker)