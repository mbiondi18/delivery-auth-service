# auth-service

Identity & JWT issuing service for the delivery platform. Owns `auth_db` (accounts + roles).

## Endpoints
| Method | Path | Body | Returns |
|---|---|---|---|
| POST | `/auth/register` | `{email, password, role?}` | `{token, email, role}` |
| POST | `/auth/login` | `{email, password}` | `{token, email, role}` |

- `role` is optional on register; defaults to `CUSTOMER`. Valid: `CUSTOMER`, `DRIVER`, `ADMIN`.
- The JWT carries the account role as a claim; other services validate it for role-based access.

## Run locally
```bash
docker compose up -d --build
```
- Service: http://localhost:9001
- Postgres: localhost:5433 (db `auth_db`, user `auth`)

## Quick test
```bash
# register
curl -X POST http://localhost:9001/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@demo.com","password":"password123"}'

# login
curl -X POST http://localhost:9001/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@demo.com","password":"password123"}'
```
