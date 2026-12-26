# Gestion des stages et suivi des étudiants

Mini-projet Spring Boot (IIT).

## Lancer avec Docker

    docker compose up --build

## Lancer en développement (base H2)

    ./mvnw spring-boot:run

Sous Windows : `.\mvnw spring-boot:run`

## Tests

    ./mvnw test

## Adresses

| Espace | URL |
| --- | --- |
| Accueil | http://localhost:8080/ |
| Administrateur (SSR) | http://localhost:8080/admin/stages |
| Enseignant (SSR) | http://localhost:8080/enseignants |
| Étudiant (CSR) | http://localhost:8080/etudiant.html |
| API REST | http://localhost:8080/api/etudiants |
