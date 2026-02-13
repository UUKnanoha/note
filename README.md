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
2. Optional env overrides (defaults are already configured):
   - `DB_HOST` (default `192.168.17.130`)
   - `DB_PORT` (default `3306`)
   - `DB_USER` (default `root`)
   - `DB_PASSWORD` (default `123456`)
   - `PLATFORM_DB_NAME` (default `note_platform`)
   - `TA_DB_NAME` (default `note_ta`)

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
- Endpoints are placeholders and return scaffold responses.
- Business logic, crypto flow, and persistence implementation are intentionally not included.
