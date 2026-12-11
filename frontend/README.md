# DataChannel React Frontend – Phase 6

## Requirements
Install Node.js 20+ (LTS) and npm.

## Setup
1. Extract this ZIP to a folder such as `C:\\Projects\\datachannel-react-frontend`.
2. Open a terminal in that folder.
3. Copy `.env.example` to `.env` (PowerShell: `Copy-Item .env.example .env`; macOS/Linux: `cp .env.example .env`).
4. Ensure `.env` contains `VITE_API_BASE_URL=http://localhost:8080/api/v1`.
5. Run `npm install`.
6. Start your Spring Boot backend in its own terminal: `mvn spring-boot:run`.
7. Run `npm run dev` in the frontend terminal.
8. Open http://localhost:5173.

## Screens
Overview, Users, Channels (create and assign publisher/subscriber permissions), Publish Data (metadata + payload), Publications (pagination, inspect and download).

## API contract assumed
Create user `{name, role}`; create channel `{adminUserId, channelName}`; assign permission `{adminUserId, userId}`; publish `{publisherId, metadata, data}`. Publication listing expects a Spring Page response (`content`, `totalPages`). The app sends subscriberId as a query parameter for listing and downloading.

## CORS
Allow origin `http://localhost:5173` on `/api/**` in Spring Boot. If Spring Security is enabled later, configure CORS in its security filter chain too.

## Note
This is a development frontend aligned with the earlier Phase 2/3 API design. It passes user IDs in requests because the current learning API expects them; this is not secure authentication. Implement Phase 4 JWT authentication before exposing it publicly. Payload handling is text-based.
