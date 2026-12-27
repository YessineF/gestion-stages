# Gestion des stages

Application Spring Boot de gestion des stages. Les anciennes pages Thymeleaf restent disponibles ; les espaces administrateur, enseignant et étudiant sont aussi proposés dans une application Angular servie depuis `/app/`.

## Comptes et authentification

L'administrateur est créé au démarrage à partir de `ADMIN_EMAIL` et `ADMIN_PASSWORD`.
Pour un lancement local, définissez ces variables dans votre terminal avant de démarrer
Spring Boot. Ne réutilisez pas de mot de passe personnel.

Avec Docker Compose, copiez `.env.example` vers `.env`, définissez un vrai mot de passe
fort dans `.env`, puis lancez :

```bash
docker compose up --build
```

Le fichier `.env` est ignoré par Git et ne doit pas être partagé. Connectez-vous avec le
compte administrateur configuré. Depuis l'administration, créez les profils étudiants et
enseignants en renseignant leur adresse e-mail et un mot de passe initial d'au moins
10 caractères. Le mot de passe est haché côté serveur. Les profils de démonstration sans
compte peuvent toujours être inscrits via `POST /api/auth/register`; il n'y a plus de page
d'inscription. Le rôle est attribué par le serveur depuis le profil.

Les sessions utilisent un cookie et les formulaires/API protègent les requêtes modifiant
des données avec CSRF.

## Angular en développement

Prérequis : Node.js 22 et le backend Spring Boot démarré sur le port `8082` (voir `server.port` dans `src/main/resources/application.properties`).

```bash
cd frontend
npm install
npm start
```

Ouvrir l'URL affichée par Angular CLI. Le proxy de développement transmet `/api` au backend Spring Boot.
Les routes Angular utilisent le fragment (`#/admin`, `#/enseignant`, `#/etudiant`).

## Construction Docker

```bash
docker compose up --build
```

Le Dockerfile construit d'abord l'application Angular, place ses fichiers sous `static/app`, puis construit l'application Spring Boot.
Après le démarrage, ouvrir `http://localhost:8082/app/index.html`.

L'application comprend les espaces administrateur, enseignant et étudiant ainsi qu'une
page de connexion. L'espace étudiant permet de consulter
son stage, déclarer l'avancement des étapes modifiables et déposer des liens HTTP(S).
L'administration gère les étudiants, enseignants, entreprises et stages ; l'enseignant
consulte et suit uniquement les stages qui lui sont affectés. Les pages Thymeleaf restent
disponibles avec la même authentification par session.
