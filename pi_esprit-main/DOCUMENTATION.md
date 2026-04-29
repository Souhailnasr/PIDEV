# Documentation complète — Souhail Events

Application de gestion et réservation d'événements livrée en **deux volets synchronisés** sur la même base MySQL.

## Table des matières

1. [Contexte & objectifs](#contexte--objectifs)
2. [Architecture globale](#architecture-globale)
3. [Modèle de données](#modèle-de-données)
4. [Partie JavaFX (Desktop)](#partie-javafx-desktop)
5. [Partie Symfony (Web)](#partie-symfony-web)
6. [Interopérabilité des deux apps](#interopérabilité-des-deux-apps)
7. [Sécurité](#sécurité)
8. [Couverture du cahier des charges](#couverture-du-cahier-des-charges)

---

## Contexte & objectifs

Scénario : une plateforme où un **administrateur** gère des **événements** et les **clients** peuvent s'**inscrire**, se **connecter**, **réserver** et **payer**. Deux interfaces sont livrées :

- **Application desktop JavaFX** pour l'administrateur et pour les clients qui préfèrent une app installée.
- **Application web Symfony** pour un accès depuis n'importe quel navigateur.

**Objectif technique** : démontrer la maîtrise de deux stacks très différentes (Java/JavaFX/JDBC vs PHP/Symfony/Doctrine) tout en conservant une **cohérence fonctionnelle et une interopérabilité complète** (même base, même comptes, mêmes QR codes).

---

## Architecture globale

```
                    ┌──────────────────────────────┐
                    │     MySQL : souhail_events   │
                    │   (3 tables partagees :      │
                    │    users, evenements,        │
                    │    reservations)             │
                    │    + 2 tables web :          │
                    │    reset_password_request,   │
                    │    messenger_messages)       │
                    └──────────┬───────────┬───────┘
                               │           │
                ┌──────────────┘           └────────────┐
                │                                       │
        ┌───────▼────────┐                      ┌───────▼────────┐
        │  JavaFX 21     │                      │  Symfony 7     │
        │   Desktop      │                      │    Web         │
        │                │                      │                │
        │  JDBC          │                      │  Doctrine ORM  │
        │  MVC + FXML    │                      │  MVC + Twig    │
        │  BCrypt        │                      │  BCrypt        │
        │  Stripe Java   │                      │  Stripe PHP    │
        │  ZXing (QR)    │                      │  Endroid (QR)  │
        │  iText (PDF)   │                      │  Dompdf        │
        │  Charts natif  │                      │  Chart.js CDN  │
        └────────────────┘                      └────────────────┘
                │                                       │
                │                                       │
                │       HMAC-SHA256 partage             │
                └──────── (QR interoperables) ──────────┘
```

**Points clés de conception** :
- La logique métier est dans la **base** et dans des services stateless, jamais dans la couche UI.
- BCrypt cost=10 est le **contrat de sécurité partagé** : les deux apps hashent les mots de passe de la même façon, donc un user inscrit côté A peut se connecter côté B sans re-créer son compte.
- Les QR codes encodent une **URL publique signée** (HMAC), donc le scan d'un billet généré par JavaFX ouvre la page de validation Symfony.

---

## Modèle de données

### Tables partagées

**`users`** — Admin et clients dans la même table, discriminés par `role` (enum `ADMIN` / `CLIENT`).
| Colonne | Type | Note |
|---|---|---|
| id | INT PK AUTO_INC | |
| nom | VARCHAR(100) | |
| email | VARCHAR(150) UNIQUE | |
| password_hash | VARCHAR(255) | BCrypt $2a$10$... |
| role | ENUM('ADMIN','CLIENT') | |
| telephone | VARCHAR(30) NULL | |
| created_at | TIMESTAMP | |

**`evenements`**
| Colonne | Type | Note |
|---|---|---|
| id | INT PK | |
| titre | VARCHAR(150) | |
| description | TEXT NULL | |
| lieu | VARCHAR(200) | |
| date_event | DATETIME | Doit être future (contrainte app) |
| prix | DECIMAL(10,2) | EUR, ≥ 0 |
| capacite | INT | > 0 |
| image_path | VARCHAR(255) NULL | chemin image uploadée |
| created_at | TIMESTAMP | |

**`reservations`**
| Colonne | Type | Note |
|---|---|---|
| id | INT PK | |
| user_id | INT FK → users.id (CASCADE) | |
| evenement_id | INT FK → evenements.id (CASCADE) | |
| nb_places | INT | ≥ 1, ≤ capacité restante |
| statut | ENUM('EN_ATTENTE','PAYEE','ANNULEE') | |
| stripe_payment_id | VARCHAR(255) NULL | ID retour Stripe |
| date_reservation | TIMESTAMP | |

**Jointure exigée** par le cahier des charges : `SELECT r.*, u.*, e.* FROM reservations r JOIN users u JOIN evenements e` — implémentée des deux côtés.

### Tables spécifiques à Symfony

- **`reset_password_request`** : tokens de réinitialisation de mot de passe (bundle symfonycasts).
- **`messenger_messages`** : queue asynchrone Symfony (non utilisée en production de la démo, passage en sync).

---

## Partie JavaFX (Desktop)

### Stack technique

| Composant | Bibliothèque | Version |
|---|---|---|
| UI | javafx-controls, javafx-fxml, javafx-web | 21.0.2 |
| DB | mysql-connector-j | 8.3.0 |
| Hash mot de passe | jbcrypt | 0.4 |
| Paiement | stripe-java | 26.8.0 |
| QR code | zxing core + javase | 3.5.3 |
| PDF | iText 7 core | 8.0.5 |
| Charts | `javafx.scene.chart` (natif) | — |

### Architecture MVC + JDBC

```
com.souhail.events/
├── MainApp.java                 point d'entrée, init Stripe + Seed admin
├── config/
│   ├── DBConnection.java        singleton JDBC (db.properties)
│   ├── StripeConfig.java        charge la clé (env ou stripe.properties)
│   └── SeedData.java            crée admin par défaut au 1er lancement
├── model/                       POJOs : User, Evenement, Reservation
├── dao/                         JDBC (PreparedStatement, try-with-resources)
├── service/
│   ├── AuthService              register/login, BCrypt cost=10
│   ├── PaymentService           Checkout Session Stripe
│   ├── QrCodeService            HMAC-SHA256 + ZXing
│   ├── PdfService               iText : billet + rapport admin
│   └── StatsService             agrégats SQL pour dashboard
├── controller/                  contrôleurs FXML
│   ├── auth/                    Login, Register
│   ├── admin/                   Dashboard, Clients, Événements, Réservations
│   └── client/                  Home, Réservation, MesRéservations
└── util/
    ├── Session.java             utilisateur connecté (singleton)
    ├── SceneRouter.java         navigation FXML
    └── Validators.java          regex + dates + nombres
```

### Fonctionnalités — espace Administrateur

1. **Connexion sécurisée** : BCrypt, redirection vers dashboard.
2. **Tableau de bord** : 4 KPIs (nb clients, nb événements, nb réservations, CA) + 3 graphiques JavaFX natifs :
   - `LineChart` : réservations par mois (12 derniers mois)
   - `BarChart` : top 5 événements par places réservées
   - `PieChart` : répartition des statuts
3. **CRUD Clients** : table paginée + form (nom, email, téléphone, mdp), recherche, édition, suppression.
4. **CRUD Événements** : CRUD complet + **upload d'image** (copie dans `uploads/events/`), contrôles de saisie (date future, capacité > 0, prix ≥ 0).
5. **Supervision des réservations** : vue **jointée** `users JOIN reservations JOIN evenements` avec filtre par statut (`TOUS/EN_ATTENTE/PAYEE/ANNULEE`), annulation, suppression, **export PDF** du rapport filtré.

### Fonctionnalités — espace Client

1. **Inscription** : contrôles forts (email valide, mdp ≥ 8 chars + 1 maj + 1 chiffre).
2. **Connexion**.
3. **Accueil** : liste des événements à venir, recherche par titre/lieu.
4. **Réservation** : sélection nb places → création en `EN_ATTENTE` → ouverture **Stripe Checkout dans une WebView JavaFX** → paiement carte test → listener sur URL de retour `/success` ou `/cancel` → mise à jour du statut en base.
5. **Mes Réservations** : jointure avec events, bouton **Voir QR** (modal image) + bouton **Télécharger billet PDF** (iText avec QR intégré + détails) + bouton **Annuler**.

### Fonctionnalités avancées (JavaFX)

| # | Feature | Fichier |
|---|---|---|
| 1 | **API Stripe** (exigence cahier des charges) | `service/PaymentService.java` |
| 2 | **QR Code** billet scannable avec URL signée HMAC | `service/QrCodeService.java` |
| 3 | **Export PDF** : billet client + rapport admin | `service/PdfService.java` |
| 4 | **Dashboard avec graphiques** | `service/StatsService.java` + `controller/admin/AdminDashboardController.java` |

---

## Partie Symfony (Web)

### Stack technique

| Composant | Package | Version |
|---|---|---|
| Framework | symfony/skeleton + webapp-meta | 7.2 |
| ORM | symfony/orm-pack (Doctrine) | 3 |
| Sécurité | symfony/security-bundle | 7 |
| Templates | symfony/twig-bundle + Bootstrap 5 CDN | 7 / 5.3 |
| Emails | symfony/mailer + Mailpit en dev | 7 |
| **Bundle externe** (exigence) | knplabs/knp-paginator-bundle | 6.10 |
| Reset password | symfonycasts/reset-password-bundle | 1.25 |
| Paiement | stripe/stripe-php | 20 |
| QR code | endroid/qr-code | 6 |
| PDF | dompdf/dompdf | 3 |

### Architecture MVC + Doctrine

```
src/
├── Controller/
│   ├── HomeController.php
│   ├── SecurityController.php       /login /logout
│   ├── RegistrationController.php   /register
│   ├── ResetPasswordController.php  /reset-password/*
│   ├── EvenementController.php      /evenements (liste paginée)
│   ├── ReservationController.php    /reservation, /mes-reservations
│   ├── BilletController.php         /billet/{id}/{token} (public)
│   └── Admin/
│       ├── DashboardController.php
│       ├── ClientController.php
│       ├── EvenementController.php
│       └── ReservationController.php
├── Entity/                          User, Evenement, Reservation, ResetPasswordRequest
├── Repository/                      avec DQL + jointures + agrégats
├── Form/                            Registration, Client, Evenement, ChangePassword
├── Security/
│   └── LoginFormAuthenticator.php   CSRF + remember-me
└── Service/
    ├── StripeService.php            Checkout Session
    ├── QrCodeService.php            HMAC + Endroid
    ├── PdfService.php               Dompdf (billet + rapport)
    └── MailService.php              TemplatedEmail + PJ
```

### Fonctionnalités — espace Administrateur (web)

1. **Connexion** via `/login` (mêmes identifiants que JavaFX).
2. **Dashboard** `/admin` : 4 KPIs + 3 graphiques **Chart.js** (line/bar/doughnut) alimentés par SQL.
3. **CRUD Clients** : `/admin/clients` — recherche, création, édition (avec reset de mdp optionnel), suppression.
4. **CRUD Événements** : `/admin/evenements` — upload d'image avec validation (JPG/PNG/WEBP, max 2 Mo, `SluggerInterface` pour sécuriser le nom de fichier).
5. **Supervision Réservations** : `/admin/reservations` — vue jointure Doctrine `innerJoin`, filtre statut, annulation/suppression, **export PDF** (Dompdf).

### Fonctionnalités — espace Client (web)

1. **Inscription** `/register` : form Symfony + contraintes (email RFC, mdp fort via Regex).
2. **Connexion** `/login` : CSRF natif + remember_me.
3. **Mot de passe oublié** `/reset-password` : flow complet avec token hashé + expiration 1h + anti-spam (throttle 30s configurable).
4. **Liste événements** `/evenements` : **recherche** (titre/lieu) + **filtres** (date min, prix max) + **tri** (date/prix asc/desc) + **pagination** 9 par page avec Bootstrap.
5. **Réservation** `/reservation/{id}/nouveau` → Stripe Checkout (redirection vers la page hébergée Stripe) → retour `/paiement/success/{id}?session_id=...` → vérification `payment_status=paid` → statut `PAYEE` → **email de confirmation avec billet PDF + QR en pièces jointes**.
6. **Mes Réservations** `/mes-reservations` : historique, modal QR (image affichée en modal Bootstrap), téléchargement PDF.
7. **Validation publique d'un billet** `/billet/{id}/{token}` : route publique (scannée depuis le QR), affiche l'état du billet (valide / non payé / invalide).

### Fonctionnalités avancées (Symfony)

| # | Feature | Fichier(s) clé |
|---|---|---|
| 1 | **API Stripe** Checkout (exigence cahier des charges) | `src/Service/StripeService.php` |
| 2 | **Bundle externe KnpPaginator** (exigence cahier des charges) avec recherche + filtres + tri + pagination | `src/Repository/EvenementRepository.php` + `templates/evenement/list.html.twig` |
| 3 | **Symfony Mailer** : email de confirmation HTML avec PDF + QR en pièces jointes | `src/Service/MailService.php` + `templates/emails/confirmation.html.twig` |
| 4 | **Reset password** par email avec token expirant (symfonycasts) | `src/Controller/ResetPasswordController.php` |
| 5 | **QR Code** généré avec URL signée HMAC, scannable, page de validation publique | `src/Service/QrCodeService.php` + `src/Controller/BilletController.php` |
| 6 | **Export PDF** Dompdf (billet individuel + rapport admin) | `src/Service/PdfService.php` + `templates/pdf/*.twig` |
| 7 | **Dashboard avec graphiques Chart.js** | `src/Controller/Admin/DashboardController.php` + `templates/admin/dashboard.html.twig` |
| 8 | **Upload d'images** sécurisé (validation MIME + slug) | `src/Controller/Admin/EvenementController.php` + `src/Form/EvenementType.php` |

---

## Interopérabilité des deux apps

C'est la **valeur architecturale clé** du projet : un client peut **mélanger les usages** sans friction.

| Opération | Effet croisé |
|---|---|
| Inscription d'un client côté JavaFX | Le compte est immédiatement utilisable côté web (même hash BCrypt) |
| Création d'un événement côté admin web | L'événement apparaît dans la liste JavaFX au prochain rafraîchissement |
| Paiement d'une réservation côté web | La réservation passe en `PAYEE` et est visible côté admin JavaFX avec le statut correct |
| Génération d'un QR code côté JavaFX | L'URL encodée pointe vers le serveur Symfony → scan avec téléphone → page de validation |
| Reset de mot de passe via web | Le nouveau mdp permet aussi la connexion côté JavaFX |

**Mécanismes techniques** :
- **BCrypt cost=10** identique : configuration forcée dans `security.yaml` Symfony + `BCrypt.gensalt(10)` dans JavaFX.
- **Secret HMAC partagé** : `BILLET_SECRET` (env) côté Symfony = `billet.secret` (props) côté JavaFX. Les deux utilisent `hash_hmac('sha256', ...)` / `Mac.getInstance("HmacSHA256")`, résultat tronqué à 16 hex chars.
- **Schema SQL unique** : script `sql/00_init_complete.sql` fait autorité, les deux apps le consomment sans migrations divergentes.

---

## Sécurité

| Vecteur | Protection |
|---|---|
| Injection SQL | `PreparedStatement` (JavaFX) / requêtes paramétrées Doctrine + QueryBuilder (Symfony) |
| Brute force mot de passe | BCrypt cost=10 (salage + itérations) |
| XSS | Échappement Twig par défaut, pas de `|raw` sur les données utilisateurs |
| CSRF (web) | Token CSRF sur tous les forms + login (Symfony natif) |
| Falsification de billet (QR) | Token HMAC-SHA256 vérifié côté serveur, secret non accessible au client |
| Énumération de comptes (reset password) | Message générique "check-email" si l'email existe ou non |
| Upload de fichiers dangereux | Validation MIME + `SluggerInterface` + limite de taille |
| Clés secrètes dans le code | `.env.local` et `stripe.properties` gitignorés, templates `.example` fournis |

---

## Couverture du cahier des charges

| Exigence | Desktop (JavaFX) | Web (Symfony) |
|---|---|---|
| Intégration templates front + back | FXML + CSS (navbar client + sidebar admin) ✅ | Twig + Bootstrap 5 ✅ |
| CRUD 3 entités avec jointure | 3 DAOs JDBC + `ReservationDAO.findAllWithUserAndEvent` ✅ | 3 Entities + `ReservationRepository::findAllWithUserAndEvent` (innerJoin) ✅ |
| Contrôles de saisie | `util/Validators.java` + vérifs dans chaque controller ✅ | `#[Assert\...]` + Form constraints (email/password/length/regex) ✅ |
| Bundle externe (web) | N/A | **KnpPaginatorBundle** ✅ |
| API externe | **Stripe Java SDK** (paiement WebView) ✅ | **Stripe PHP SDK** (Checkout redirection) ✅ |
| ≥ 2 fonctionnalités avancées | 4 livrées : Stripe, QR, PDF, Dashboard graphiques ✅ | 8 livrées : Stripe, KnpPaginator, Mailer+PJ, Reset password, QR URL signée, PDF, Dashboard Chart.js, Upload image ✅ |

**Bonus architectural** non exigé : **interopérabilité bi-directionnelle** JavaFX ↔ Symfony (comptes + QR + base partagée).
