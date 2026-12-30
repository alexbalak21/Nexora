# Build steps
1. Foundation (this delivery)
2. Accounts, login, tokens, workspaces and roles
3. Projects, members, People & teams
4. Tickets, comments, board, calendar
5. Attachments
6. Messaging, real-time, dashboard
7. Notifications, search, production hardening

## Run step 1 (Java 21+, Maven, Node, Docker)
    cp .env.example .env                 # set a local password
    docker compose up -d db
    export SPRING_DATASOURCE_PASSWORD=<same password>
    cd backend && mvn spring-boot:run    # in a second terminal: cd frontend && npm install && npm run dev

Check: http://localhost:8080/api/health/ready should report UP.
The app is at http://localhost:5173.
Maven wrapper: run `mvn wrapper:wrapper` once inside backend/ and commit the result.
