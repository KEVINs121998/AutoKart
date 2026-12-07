# AutoKart backend

This Spring Boot API serves the existing AutoKart React application. It stores users, cars, customer inventory selections, bookings, seller requests, and contact enquiries in MySQL. The default 20 cars from the React mock catalog are inserted once when the `cars` table is empty.

## Requirements and setup

- Java 25 (latest LTS)
- Maven 3.8+
- MySQL 8+

Create a MySQL user/password, then open a PowerShell terminal in `backend` and configure the connection:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/autokart?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
$env:ADMIN_NAME = "AutoKart Admin"
$env:ADMIN_EMAIL = "admin@example.com"
$env:ADMIN_PASSWORD = "choose-a-strong-password"
$env:RAZORPAY_KEY_ID = "rzp_test_your_key_id"
$env:RAZORPAY_KEY_SECRET = "your_razorpay_test_key_secret"
mvn spring-boot:run
```

For local Razorpay credentials, create `backend/application-local.properties` (it is gitignored) with:

```properties
razorpay.key-id=rzp_test_your_key_id
razorpay.key-secret=your_razorpay_test_key_secret
```

Replace the example values with a test key pair from the same Razorpay account, then restart the backend. Do not put PowerShell `$env:...` commands in `application.properties`; those belong in a terminal.

The database schema is created/updated by JPA in development. The optional `ADMIN_*` values create an administrator account on startup; no public registration can create an admin. `FRONTEND_URL` defaults to `http://localhost:5173`.

The API listens on `http://localhost:8080`. The React app uses `VITE_API_BASE_URL` (default `http://localhost:8080/api`) and sends requests with credentials. Successful login creates a server-side session using an HttpOnly `JSESSIONID` cookie; BCrypt is used to store password hashes. Sessions expire after 24 hours by default (`AUTH_SESSION_TIMEOUT` can override this). `FRONTEND_URL` must exactly match the frontend origin. For cross-site HTTPS deployments, set `AUTH_COOKIE_SECURE=true` and `AUTH_COOKIE_SAME_SITE=None`; retain `Lax` for local development.

Checkout uses Razorpay Checkout in test mode. Get test API credentials from the Razorpay Dashboard and set `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET`; the backend rejects keys that are not test keys. It creates orders from the signed-in customer's inventory prices, verifies payment signatures server-side, and creates bookings only after successful verification. Never expose the key secret to the frontend. Test payments do not charge real money.

For local checkout testing when catalog prices exceed the Razorpay account limit, all cars default to ₹100 each (`APP_TEST_CAR_PRICE` can override this). This changes displayed and charged prices for the running application but does not modify stored asking prices. Razorpay order creation still requires the test credentials above; test mode is enforced by the backend.

## API endpoints

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register customer (`fname`, `address`, `city`, `email`, `pno`, `password`, `cpassword`, `terms`) |
| POST | `/api/auth/login` | Public | Sign in; creates a server-side session and returns user data |
| POST | `/api/auth/logout` | Public | Invalidate the current session |
| GET | `/api/auth/me` | Signed in | Return current user |
| PUT | `/api/users/me` | Signed in | Update name, phone (`pno`), city, and address |
| GET | `/api/cars` | Public | List available cars; accepts `search`, `condition`, `year`, `minPrice`, `maxPrice`, and `sort` (`priceLow`, `priceHigh`, `newest`, `oldest`) |
| GET | `/api/cars/{id}` | Public | Get car details |
| GET/POST | `/api/admin/cars` | Admin | List all cars / add a car |
| PUT/DELETE | `/api/admin/cars/{id}` | Admin | Update / delete a car |
| GET | `/api/inventory` | Signed in | List the signed-in customer's selected cars |
| POST/DELETE | `/api/inventory/{carId}` | Signed in | Add a car / remove a car from inventory |
| POST | `/api/payments/orders` | Signed in | Create a Razorpay test order for selected cars |
| POST | `/api/payments/verify` | Signed in | Verify Razorpay payment and create bookings |
| GET | `/api/bookings/me` | Signed in | List the customer's bookings |
| GET/DELETE | `/api/admin/bookings[/{id}]` | Admin | List upcoming bookings / delete a booking |
| POST | `/api/sell-requests` | Signed in customer | Submit car details and an image data URL |
| GET | `/api/sell-requests/me` | Signed in | List the customer's submissions |
| GET | `/api/admin/sell-requests` | Admin | List seller requests |
| PATCH | `/api/admin/sell-requests/{id}/status` | Admin | Set `{"status":"Approved"}` or `Pending` / `Rejected` |
| DELETE | `/api/admin/sell-requests/{id}` | Admin | Delete a seller request |
| POST | `/api/enquiries` | Public | Submit `name`, `email`, `phone`, and `message` (optional `subject`) |
| GET | `/api/admin/enquiries` | Admin | List contact enquiries |
| PATCH | `/api/admin/enquiries/{id}/status` | Admin | Set `{"status":"Read"}` or `New` / `Replied` |
| DELETE | `/api/admin/enquiries/{id}` | Admin | Delete an enquiry |
| GET | `/api/admin/users` | Admin | List users without password fields |
| DELETE | `/api/admin/users/{id}` | Admin | Delete a customer with no booking/sell-request history |
| GET | `/api/admin/dashboard` | Admin | Return catalog and registered-user totals and recent cars |

Services and the EMI calculator are static frontend content/calculations, so they do not have backend endpoints. Errors use JSON with `timestamp`, `status`, `error`, `message`, and optional field `details`.
