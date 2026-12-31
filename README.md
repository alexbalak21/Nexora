# Nexora (step 7: messaging and notifications)
Needs JDK 25, Maven 3.9+, Node 22+, Docker.

    docker compose up -d db
    export JWT_SECRET="$(openssl rand -base64 48)"
    export SECURE_COOKIE=false   # local HTTP only
    cd backend && mvn spring-boot:run
    cd frontend && npm install && npm run dev
