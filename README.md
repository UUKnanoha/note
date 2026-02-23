# Anonymous Voting System Scaffold

This repository contains a project scaffold based on the system design:
- `backend/platform-service`: platform domain service (identity, voting, bulletin board, anti-abuse, audit)
- `backend/ta-service`: trusted authority (credential, token, trace)
- `frontend/web-portal`: Vue 3 portal scaffold with user/admin/TA route spaces
- `backend/sql/schema.sql`: core table skeleton

## Quick start

### Database (MySQL 8)
1. Create databases:
   - run `backend/sql/init_databases.sql`
2. Initialize schema:
   - run `backend/sql/schema.sql` for fresh setup
   - run `backend/sql/migrations/V2_m1_auth_baseline.sql` for existing setup
3. Optional env overrides (defaults are already configured):
   - `DB_HOST` (default `192.168.17.130`)
   - `DB_PORT` (default `3306`)
   - `DB_USER` (default `root`)
   - `DB_PASSWORD` (default `123456`)
   - `PLATFORM_DB_NAME` (default `note_platform`)
   - `TA_DB_NAME` (default `note_ta`)
4. Mail env (required for OTP email):
   - `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`
   - `OTP_MAIL_FROM` (defaults to `MAIL_USERNAME`)

### Backend
1. `cd backend`
2. `mvn -q clean package`
3. Run services:
   - `mvn -pl platform-service spring-boot:run`
   - `mvn -pl ta-service spring-boot:run`

### Frontend
1. `cd frontend/web-portal`
2. `npm install`
3. `npm run dev` (starts frontend + both backend services)
4. If you only need frontend: `npm run dev:web`

## Notes
- M1 auth module is implemented with `register/login/refresh/logout`, JWT access/refresh, request-level token validation, and OTP-based 2FA (`/api/auth/2fa/send`, `/api/auth/2fa/verify`).
- Refresh tokens are persisted in `auth_refresh_token`, rotated on refresh, and revoked on logout.
- Login failure counting and temporary account lock are enabled (`AUTH_MAX_LOGIN_FAILURES`, `AUTH_LOCK_MINUTES`).
- Sensitive actions (`POST /api/trace/request`, `POST /api/admin/events/**/freeze`, `POST /api/admin/risk/config`) require a 2FA-verified access token.
- OTP delivery uses SMTP email. Development mode can expose code with `OTP_DEV_RETURN_CODE=true`.
- Business logic, crypto flow, and persistence implementation are intentionally not included.
