# Souhail Events — Projet Intégré (PI Esprit)

Application complète de **gestion et réservation d'événements**, livrée en **deux parties synchronisées** sur la **même base MySQL** :

| Partie | Dossier | Stack | Rôle |
|---|---|---|---|
| Desktop | [`desktop-javafx/`](desktop-javafx/) | Java 17 + JavaFX 21 + Maven | App d'administration + client desktop |
| Web | [`web-symfony/`](web-symfony/) | PHP 8.2 + Symfony 7 + Doctrine | Front-office client + back-office admin en navigateur |

Les deux applications **partagent les comptes utilisateurs** : un client inscrit côté JavaFX peut se connecter côté web (et inversement), grâce à BCrypt cost=10 identique des deux côtés. Un QR code de billet généré côté desktop est scannable et validable côté web.

📖 Pour la **liste complète des fonctionnalités**, voir [DOCUMENTATION.md](DOCUMENTATION.md).

---

## 🚀 Installation rapide (Windows + XAMPP)

### Prérequis

| Outil | Version | Où |
|---|---|---|
| **XAMPP** | 8.2+ | https://www.apachefriends.org (fournit Apache + MySQL + PHP) |
| **JDK** | 17+ | https://adoptium.net/temurin/releases/ |
| **Maven** | 3.9+ | https://maven.apache.org/download.cgi |
| **Composer** | 2+ | https://getcomposer.org/Composer-Setup.exe |
| **Mailpit** | dernière | https://github.com/axllent/mailpit/releases (optionnel, pour voir les emails) |

Les deux premiers sont obligatoires pour les deux projets. Composer et Maven sont spécifiques à chaque projet.

### Étape 1 — Démarrer MySQL

Ouvre **XAMPP Control Panel** → clique **Start** à côté de **MySQL**. Laisse Apache off si tu veux (mais utile pour phpMyAdmin).

### Étape 2 — Créer la base de données

**Option A — phpMyAdmin (graphique)**
1. Ouvre http://localhost/phpmyadmin
2. Onglet **Import** → **Choisir un fichier** → sélectionne `sql/00_init_complete.sql`
3. Bouton **Exécuter** tout en bas

**Option B — Ligne de commande**
```bash
"C:\xampp\mysql\bin\mysql.exe" -u root < sql\00_init_complete.sql
```

Cela crée la base `souhail_events` avec 5 tables : `users`, `evenements`, `reservations`, `reset_password_request`, `messenger_messages`, et 3 événements de démo.

### Étape 3 — Configurer et lancer JavaFX

```bash
cd desktop-javafx
copy src\main\resources\db.properties.example src\main\resources\db.properties
copy src\main\resources\stripe.properties.example src\main\resources\stripe.properties
```

Édite `src/main/resources/stripe.properties` pour y coller ta clé Stripe de test `sk_test_...` (https://dashboard.stripe.com → Developers → API keys). Sans cette clé, tu peux utiliser l'app mais pas tester les paiements.

Puis lance :

```bash
mvn clean javafx:run
```

**Au 1er lancement, le compte admin est créé automatiquement** :
- Email : `admin@souhail.com`
- Mot de passe : `Admin123!`

### Étape 4 — Configurer et lancer Symfony

**4.1. Installer les dépendances PHP** (une seule fois, environ 1 minute)

```bash
cd web-symfony
"C:\composer\composer.phar" install
```

Si Composer a été installé autrement, utilise simplement `composer install`.

**4.2. Configurer `.env.local`**

```bash
copy .env.local.example .env.local
```

Puis édite `.env.local` pour y coller ta clé Stripe et ajuster au besoin. **Important** : la valeur de `BILLET_SECRET` doit être identique à `billet.secret` dans `desktop-javafx/src/main/resources/db.properties` pour que les QR codes soient interopérables (la valeur par défaut est déjà synchronisée, ne la change que si tu veux).

**4.3. Lancer le serveur PHP**

```bash
"C:\xampp\php\php.exe" -S 127.0.0.1:8000 -t public
```

Laisse ce terminal ouvert. Ouvre http://127.0.0.1:8000 dans ton navigateur.

### Étape 5 — Lancer Mailpit (pour tester les emails)

Télécharge `mailpit-windows-amd64.exe` depuis https://github.com/axllent/mailpit/releases et double-clique dessus. Mailpit écoute sur :
- SMTP : `127.0.0.1:1025`
- Interface web : http://localhost:8025

Tous les emails envoyés par Symfony (reset password, confirmation de réservation avec billet PDF + QR en pièces jointes) apparaîtront dans cette interface.

---

## 🧪 Parcours de test (démo)

### Côté desktop JavaFX

1. Connexion **admin** (`admin@souhail.com` / `Admin123!`)
2. Tableau de bord : 4 KPIs + 3 graphiques (LineChart, BarChart, PieChart)
3. Menu **Clients**, **Événements**, **Réservations** : CRUD complets
4. Déconnexion → **Inscription** d'un compte client
5. Connexion client → choisir un événement → **Réserver** → paiement Stripe
6. Carte de test Stripe : `4242 4242 4242 4242`, date future, CVC `123`
7. **Mes Réservations** → **Voir QR** (modal) + **Télécharger PDF** (billet)

### Côté web Symfony

1. Ouvrir http://127.0.0.1:8000
2. Connexion avec **le même compte admin** (partage de base)
3. Redirection vers `/admin` → dashboard avec graphiques Chart.js
4. CRUD clients / événements (+ upload image) / réservations (avec jointure SQL)
5. Déconnexion → inscription d'un nouveau client (ou utilise celui créé côté JavaFX)
6. `/evenements` : **recherche** (titre/lieu) + **filtres** (date, prix max) + **tri** + **pagination** (9/page)
7. Réservation → redirection Stripe → carte test → retour → email de confirmation dans **Mailpit** (http://localhost:8025) avec billet PDF et QR en pièces jointes
8. `/mes-reservations` : **Voir QR** + **Télécharger PDF**
9. **Mot de passe oublié** : `/reset-password` → email dans Mailpit → lien → nouveau mdp

### Test du QR scannable (interopérabilité)

Un QR code généré par JavaFX ou Symfony encode la même URL : `http://127.0.0.1:8000/billet/{id}/{token_HMAC}`.

Scanne-le avec le lecteur QR de ton téléphone (ton PC et ton téléphone doivent être sur le même Wi-Fi, remplace `127.0.0.1` par ton IP locale dans les deux configs pour la démo). Tu atterris sur une page publique qui affiche :
- ✅ **Billet valide** + détails (client, événement, date, places)
- ⚠️ **Billet non payé** ou annulé
- ❌ **Billet invalide** (token falsifié)

---

## 📂 Structure du repo

```
pi_esprit/
├── README.md                       # ce fichier
├── DOCUMENTATION.md                # liste complète des fonctionnalités
├── sql/
│   └── 00_init_complete.sql        # script SQL unique pour les 2 projets
├── desktop-javafx/                 # app JavaFX
│   ├── pom.xml
│   ├── sql/schema.sql              # doublon (compat ancien flow)
│   └── src/main/java/com/souhail/events/
│       ├── MainApp.java
│       ├── config/                 # DB, Stripe, Seed
│       ├── model/                  # User, Evenement, Reservation
│       ├── dao/                    # CRUD JDBC (+ jointure)
│       ├── service/                # Auth, Payment, QR, PDF, Stats
│       ├── controller/             # auth/, admin/, client/
│       └── util/                   # Session, Router, Validators
└── web-symfony/                    # app Symfony
    ├── composer.json
    ├── .env.local.example          # config à copier en .env.local
    ├── sql/web_only.sql            # tables additionnelles (info)
    ├── src/
    │   ├── Controller/             # Home, Security, Admin/*, Evenement, Reservation, Billet, ResetPassword
    │   ├── Entity/                 # User, Evenement, Reservation, ResetPasswordRequest
    │   ├── Repository/             # avec jointures Doctrine
    │   ├── Form/                   # Registration, Client, Evenement, Password
    │   ├── Security/               # LoginFormAuthenticator
    │   └── Service/                # Stripe, QrCode, Pdf, Mail
    ├── templates/                  # Twig (base, home, client, admin, emails, pdf)
    └── config/packages/            # security, doctrine, messenger, knp_paginator...
```

---

## 🆘 Dépannage

| Problème | Solution |
|---|---|
| `composer` introuvable | Installer Composer, redémarrer le terminal pour recharger le PATH |
| Dompdf ou QR code : `GD extension is not enabled` | Ouvrir `C:\xampp\php\php.ini`, décommenter la ligne `;extension=gd` → `extension=gd`, redémarrer le serveur PHP |
| Mailpit vide après un reset password | Attendre 30s (anti-spam) ou supprimer les rows de `reset_password_request` via phpMyAdmin |
| Erreur Stripe "No such checkout.session" | Vérifier que `STRIPE_SECRET_KEY` est bien définie dans `.env.local` et que le serveur PHP a été redémarré après l'ajout |
| `mvn javafx:run` lent au 1er lancement | Normal, Maven télécharge JavaFX, Stripe, iText, ZXing, BCrypt. Dès la 2e fois c'est en cache |
| Port 8000 déjà utilisé | Lancer avec un autre port : `php -S 127.0.0.1:8080 -t public` |

---

## 📄 Licence & crédits

Projet académique PI (Projet Intégré) - ESPRIT.
Réalisé par **Souhail** (client : Seif).
