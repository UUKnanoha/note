# Architecture Skeleton

## Bounded services
- Platform Service (`:8080`): account/auth, event lifecycle, ballot submission, tally trigger, bulletin board, trace request, anti-abuse, audit/admin
- TA Service (`:8081`): credential issuance, vote token issuance/revocation, trace review/execute

## Role boundaries
- User: register/login, create event, vote, view bulletin board, submit trace request
- Admin: dashboard and maintenance only (no credential issuance, no trace execution)
- TA: credential/token/trace authority

## Module mapping
- M1 Auth: `com.note.platform.modules.auth`
- M2 Admin: `com.note.platform.modules.admin`
- M3 Event: `com.note.platform.modules.event`
- M4 TA credential/token: `com.note.ta.modules.credential`, `com.note.ta.modules.token`
- M5 Ballot: `com.note.platform.modules.ballot`
- M6 Tally: `com.note.platform.modules.tally`
- M7 Bulletin board: `com.note.platform.modules.bulletin`
- M8 Trace: platform request + TA execution
- M9 Anti-abuse: `com.note.platform.modules.risk`
- M10 Audit: `com.note.platform.modules.audit`

## Current status
- API routes are scaffolded.
- Domain logic, DB integration, security policies, and cryptographic workflow are pending implementation.
