# Gestion des stages

Application Spring Boot de gestion des stages. Les anciennes pages Thymeleaf restent disponibles ; les espaces administrateur, enseignant et étudiant sont aussi proposés dans une application Angular servie depuis `/app/`.

## Espace étudiant en développement

Prérequis : Node.js 22 et le backend Spring Boot démarré sur le port `8082` (voir `server.port` dans `src/main/resources/application.properties`).

```bash
cd frontend
npm install
npm start
```

Ouvrir l'URL affichée par Angular CLI. Le proxy de développement transmet `/api` au backend Spring Boot.

## Construction Docker

```bash
docker compose up --build
```

Le Dockerfile construit d'abord l'application Angular, place ses fichiers sous `static/app`, puis construit l'application Spring Boot.
Après le démarrage, ouvrir `http://localhost:8082/app/index.html`. Les URL de l'application Angular utilisent le fragment (`#/admin`, `#/enseignant`, `#/etudiant`).

L'espace étudiant permet de consulter son stage, déclarer l'avancement des étapes modifiables et déposer des liens HTTP(S). L'administration gère les étudiants, enseignants, entreprises et stages ; l'enseignant suit les stages qui lui sont affectés.
