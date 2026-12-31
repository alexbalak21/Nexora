# Nexora (step 1: foundation)
Needs JDK 25, Maven 3.9+, Node 22+, Docker.

    docker compose up -d db
    cd backend && mvn spring-boot:run
    cd frontend && npm install && npm run dev
