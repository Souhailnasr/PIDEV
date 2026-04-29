# Souhail Events - Partie Web (Symfony)

Application web Symfony 7 pour la gestion et reservation d'evenements.
**Partage la base MySQL `souhail_events` avec l'app JavaFX** - les comptes utilisateurs sont communs (BCrypt cost=10 identique).

## Stack

- PHP 8.2 (XAMPP), Symfony 7, Doctrine ORM, Twig + Bootstrap 5 (CDN)
- **Bundle externe** : KnpPaginatorBundle (pagination + recherche)
- **API externe** : Stripe Checkout (mode test)
- **Fonctionnalites avancees** :
  1. Paiement Stripe Checkout
  2. Email de confirmation + billet PDF + QR en piece jointe (Symfony Mailer)
  3. Recherche / filtres / pagination stylisee (KnpPaginator)
  4. Reset password par email (symfonycasts/reset-password-bundle)

## Installation

### 1. Pre-requis
- PHP 8.2+ (XAMPP fournit PHP `C:\xampp\php\php.exe`)
- Composer 2+
- MySQL en marche (XAMPP `C:\xampp\mysql`)
- La base **`souhail_events` doit etre creee et peuplee par la partie JavaFX** (import de `dhia/sql/schema.sql`) avant.

### 2. Tables additionnelles web-only
```bash
"C:\xampp\mysql\bin\mysql.exe" -u root souhail_events < sql/web_only.sql
```
Cela ajoute `reset_password_request` + `messenger_messages` a la base deja existante. **Les 3 tables partagees (`users`, `evenements`, `reservations`) ne sont pas touchees**.

### 3. Dependances PHP
```bash
composer install
```

### 4. Configuration
Le fichier `.env.local` est deja cree avec la bonne `DATABASE_URL`. Edite-le si ton mot de passe MySQL n'est pas vide.

Pour Stripe, la cle de test est deja dans `.env.local`. Tu peux la remplacer par ta propre `sk_test_...`.

### 5. Demarrer
```bash
php -S 127.0.0.1:8000 -t public
```
(ou `symfony server:start` si tu as la Symfony CLI)

Ouvre `http://127.0.0.1:8000`.

## Comptes

- **Admin partage avec JavaFX** : `admin@souhail.com` / `Admin123!` (cree par la partie JavaFX au 1er run)
- Tu peux aussi creer un client via `/register`. Il pourra ensuite se connecter aussi bien cote web que cote JavaFX.

## Parcours de demo

1. `/` -> landing avec evenements a venir.
2. Login admin -> redirige sur `/admin` (dashboard avec 4 KPIs + 3 graphiques Chart.js).
3. Admin -> Evenements -> creer un evenement (upload image testable).
4. Admin -> Reservations -> vue jointee + export PDF.
5. Logout. Creer un compte via `/register`.
6. Login client -> `/evenements` (pagination, recherche, tri par date/prix).
7. Selectionner un evenement -> `Reserver` -> saisir nb places -> `Payer et reserver`.
8. Redirection vers Stripe Checkout, carte test `4242 4242 4242 4242`, date future, CVC 123.
9. Retour `/paiement/success` -> statut `PAYEE` en base -> email confirmation dans le profiler Symfony (`/_profiler/` -> Mailer).
10. `/mes-reservations` -> `Billet PDF` (telechargement) + modal `QR`.
11. `/reset-password` -> saisir email -> lien dans le profiler Mailer -> nouveau mdp.

## Structure

```
souhail-web/
├── sql/web_only.sql           # tables additionnelles pour web
├── .env.local                 # DATABASE_URL, STRIPE_SECRET_KEY
├── src/
│   ├── Controller/            # Home, Security, Registration, Reset, Evenement, Reservation
│   │   └── Admin/             # Dashboard, Client, Evenement, Reservation
│   ├── Entity/                # User, Evenement, Reservation, ResetPasswordRequest
│   ├── Repository/
│   ├── Form/                  # Registration, Client, Evenement
│   ├── Security/              # LoginFormAuthenticator
│   └── Service/               # Stripe, QrCode, Pdf, Mail
├── templates/
│   ├── base.html.twig         # layout Bootstrap 5
│   ├── admin/                 # layout + dashboard + CRUD
│   ├── client, evenement, reservation, registration, security, reset_password
│   ├── emails/                # templates emails
│   └── pdf/                   # templates Dompdf
└── public/uploads/events/     # images uploadees
```

## Cahier des charges couvert

| Exigence | Ou |
|---|---|
| Integration templates front-office + back-office | `templates/` (Bootstrap 5) |
| CRUD 3 entites avec jointure | Admin CRUD + `ReservationRepository::findAllWithUserAndEvent` |
| Controles de saisie | `#[Assert\...]` sur entites + contraintes sur Forms |
| Bundle externe | `knplabs/knp-paginator-bundle` |
| Fonctionnalite avancee #1 | Stripe Checkout (`StripeService`) |
| Fonctionnalite avancee #2 | Symfony Mailer + PDF/QR en pieces jointes (`MailService`) |
| Fonctionnalite avancee #3 | Reset password email (symfonycasts) |
| Fonctionnalite avancee #4 | Pagination + recherche + filtres + tri |
