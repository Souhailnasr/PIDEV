# Souhail Events

Application desktop JavaFX pour la gestion et reservation d'evenements.

## Stack

- **Java 17** + **JavaFX 21** (UI)
- **Maven** (build)
- **MySQL 8+** (persistance)
- **Stripe** (API paiement, mode test)
- **ZXing** (QR codes)
- **iText 7** (PDF)
- **BCrypt** (hash mot de passe)

## Pre-requis

1. JDK 17+ installe et `JAVA_HOME` positionne.
2. Maven 3.9+ installe (`mvn -v` pour verifier).
3. MySQL 8+ en ecoute sur `localhost:3306`.
4. Compte Stripe (facultatif) pour recuperer une cle de test `sk_test_...`.

## Installation

### 1. Base de donnees

```bash
mysql -u root -p < sql/schema.sql
```

Cela cree la base `souhail_events`, les 3 tables, un compte admin par defaut et 3 evenements de demo.

**Compte admin** : `admin@souhail.com` / `Admin123!`

### 2. Configuration JDBC

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Puis edite `db.properties` pour renseigner ton mot de passe MySQL.

### 3. Cle Stripe (optionnel mais necessaire pour la demo paiement)

1. Cree un compte sur https://dashboard.stripe.com
2. Recupere la cle secrete **de test** dans Dashboard > Developers > API keys.
3. Expose-la en variable d'environnement :

**Windows (cmd)**
```
set STRIPE_SECRET_KEY=sk_test_xxx
```

**Windows (PowerShell)**
```
$env:STRIPE_SECRET_KEY="sk_test_xxx"
```

**Linux / macOS**
```
export STRIPE_SECRET_KEY=sk_test_xxx
```

### 4. Lancer l'application

```bash
mvn clean javafx:run
```

## Carte de test Stripe

Pour la demo de paiement, utilise :

- Numero : `4242 4242 4242 4242`
- Date : n'importe quelle date future (ex : `12/34`)
- CVC : `123`
- Code postal : `12345`

## Fonctionnalites

### Administrateur
- Connexion securisee (hash BCrypt)
- Tableau de bord : KPIs + graphiques (LineChart, BarChart, PieChart)
- CRUD clients, evenements, reservations (avec jointure)
- Supervision des reservations (filtre par statut, annulation)
- Export PDF des reservations

### Client
- Inscription + connexion
- Consultation / recherche d'evenements a venir
- Reservation avec paiement Stripe (mode test)
- Billet QR code + billet PDF telechargeable
- Annulation de reservation

## Cahier des charges couvert

| Exigence | Ou |
|---|---|
| CRUD 3 entites | `dao/UserDAO`, `dao/EvenementDAO`, `dao/ReservationDAO` |
| Jointure | `ReservationDAO.findAllWithUserAndEvent` (users JOIN reservations JOIN evenements) |
| Controles de saisie | `util/Validators` + appels dans chaque controller |
| API externe | `service/PaymentService` (Stripe) |
| Fonctionnalite avancee #1 | `service/QrCodeService` (ZXing) |
| Fonctionnalite avancee #2 | `service/PdfService` (iText) |
| Fonctionnalite avancee #3 | `service/StatsService` + charts JavaFX (dashboard admin) |

## Structure

```
src/main/java/com/souhail/events/
  MainApp.java
  config/     (DB, Stripe)
  model/      (POJOs)
  dao/        (JDBC)
  service/    (Auth, Payment, QR, PDF, Stats)
  controller/ (auth, admin, client)
  util/       (Session, SceneRouter, Validators)
src/main/resources/
  com/souhail/events/view/   (FXML)
  css/style.css
  db.properties
sql/
  schema.sql
```
