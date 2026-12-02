# TicketBook - Movie Ticket Booking Platform

Spring Boot 3 + JPA/Hibernate + JWT backend, React (Vite) frontend.

## Database (MySQL)
1. Install MySQL 8 and run:  `CREATE DATABASE ticketbook;`
2. Put your MySQL username/password in `backend/src/main/resources/application.properties`.
Tables are created automatically by Hibernate; demo data is seeded once.

## Run the backend (IntelliJ IDEA)
1. Install JDK 17 or newer.
2. File > Open > select the `backend` folder (the one with pom.xml) > "Open as Project". Wait for Maven to download dependencies.
3. If IntelliJ asks, click "Enable annotation processing" (needed for Lombok).
4. Run `TicketBookApplication`  ->  http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Demo data (movies, theatres, shows) is created automatically on first start.

## Run the frontend (VS Code)
1. Install Node.js 18+.
2. File > Open Folder > select the `frontend` folder.
3. Terminal:  `npm install`  then  `npm run dev`   ->  http://localhost:5173

## Demo logins
- User:  user@demo.com / user123
- Admin: admin@demo.com / admin123

## Booking flow
Movie > Showtime > pick seats > "Proceed to Pay" (seats locked for 5 min) > "Pay" (mock payment) > CONFIRMED.
Unpaid bookings are released automatically by a scheduled job.

## Concurrency design
- `SELECT ... FOR UPDATE` (pessimistic lock) on the chosen seats, ordered by id (no deadlocks)
- `@Version` optimistic locking on ShowSeat as a second safety net
- Seat lock with expiry + scheduled job (`BookingExpiryJob`) to release unpaid seats
- Idempotent pay (double-click safe)
- Test: `BookingConcurrencyTest` - 30 threads fight for one seat, exactly 1 wins (run: `mvn test`)

## Adding the payment gateway later
Replace the body of `BookingService.pay()` with the Razorpay/Stripe flow + webhook that calls the same "mark seats BOOKED" logic.
