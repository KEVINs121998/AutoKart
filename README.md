# AutoKart

AutoKart is a React/Vite car marketplace frontend backed by a Java 25, Spring Boot, and MySQL API.

## Run locally

1. Copy `.env.example` to `.env`. Set `VITE_API_BASE_URL` to the backend API root if it is not `http://localhost:8080/api`.
2. Start the backend with MySQL configured as described in [backend/README.md](./backend/README.md).
3. From the project root, run:

   ```powershell
   npm install
   npm run dev
   ```

The backend permits credentialed requests from `FRONTEND_URL`, which defaults to `http://localhost:5173`. Set it to the exact deployed frontend origin. Login uses an HttpOnly server-side session cookie; passwords are stored as BCrypt hashes.

The existing services and EMI calculator remain frontend-only. Checkout creates a booking but does not process a real card payment.
