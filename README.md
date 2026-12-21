# Bookstore — Système distribué de gestion et d'achat de livres

Plateforme client-serveur combinant plusieurs applications desktop et Web, des protocoles de communication personnalisés, une API REST et une base de données centralisée.

Le système permet de gérer un catalogue de livres et de réaliser des achats à distance à travers différentes architectures réseau.

## Architecture générale

```text
Client Qt ───────────────────┐
Client Encodage Java ─────────┴─ OBEP ── Serveur C/C++ ─────┐
                                                          │
Client Achat Java ────────────── BSPP ── Serveur Java ──────┤
                                                          ├── MySQL
Client Achat sécurisé ───────── BSPPS ─ Serveur sécurisé ──┤
                                                          │
Application Vue.js ───────────── HTTP ── API REST Java ─────┘
```

## Fonctionnalités
### Gestion du catalogue
- Encodage des livres, auteurs et sujets
- Consultation et recherche multicritère
- Gestion des quantités disponibles en stock
- Accès concurrent depuis plusieurs applications clientes

### Gestion des achats
- Inscription et authentification des clients
- Ajout, modification et suppression des articles du panier
- Vérification et mise à jour du stock
- Annulation et validation des achats
- Persistance des données dans MySQL

## Communication réseau et sécurité
Le projet repose sur trois protocoles applicatifs :

| Protocole | Utilisation | Communication |
|---|---|---|
| OBEP | Encodage du catalogue | TCP |
| BSPP | Achat de livres | TCP / objets Java sérialisés |
| BSPPS | Achat sécurisé | TCP / cryptographie |

Le serveur C/C++ utilise un pool de threads POSIX.
Les serveurs Java mettent en œuvre les modèles multi-threads
avec pool de threads et création de threads à la demande.

Le protocole BSPPS intègre plusieurs mécanismes cryptographiques :

- Authentification par digest SHA-256 salé
- Échange d'une clé de session via RSA
- Chiffrement symétrique AES
- Signatures électroniques SHA256withRSA
- Authentification des réponses par HMAC-SHA256
- Gestion des clés et certificats avec Java KeyStore

La cryptographie est implémentée à l'aide de Bouncy Castle.

## API REST et application Web

L'API REST est développée en Java avec le serveur HTTP du JDK,
sans framework Web supplémentaire.

Elle repose sur une architecture en couches :

```text
Router → Controller → Service → Repository → JDBC / MySQL
```

- Injection des dépendances et séparation des responsabilités
- Requêtes préparées et pool de connexions JDBC
- Authentification par token Bearer
- Gestion des erreurs HTTP et des requêtes CORS

L'application Web est une SPA développée avec Vue.js 3 et TypeScript,
utilisant la Composition API, Vue Router et des composants réutilisables.

Les appels HTTP sont centralisés dans des DAO respectant
les principes SOLID.

## Technologies

| Domaine | Technologies |
|---|---|
| Backend | C/C++, Java, JDBC, Maven |
| Interfaces desktop | Qt, Java Swing |
| Frontend | Vue.js 3, TypeScript, Vite |
| Base de données | MySQL |
| Réseau | TCP, HTTP, sockets, multi-threading |
| Sécurité | Bouncy Castle, RSA, AES, SHA-256, HMAC |
| Tests | Postman |

## Structure du dépôt

```text
Projet_DACSC/
├── CLinux/     # Serveur d'encodage et client Qt
├── Java/       # Clients Swing, serveurs Java et API REST
└── VueJS/      # Application Web
```

## Exécution

Démarrer MySQL et configurer les accès à la base de données.

### Encodage des livres

1. Lancer le serveur d'encodage C/C++ sous Linux (port 5000).
2. Lancer le client Qt ou le client Java (`Main.java`).

### Achat de livres

1. Lancer `ServeurAchat.java` (port 5001).
2. Lancer `MainWindowClientAchat.java`.

### Achat sécurisé

1. Lancer `ServerAchatSecure.java` (port 5002).
2. Lancer `MainWindowClientAchatSecure.java`.

### Achat en ligne

1. Lancer `BookApiApplication.java` (port 8080).
2. Dans le dossier VueJS, exécuter :

```bash
npm install
npm run dev
```

3. Ouvrir http://localhost:5173 dans un navigateur.

Les applications Java sont exécutées depuis IntelliJ IDEA.
Le frontend Vue.js peut être lancé depuis Visual Studio Code.