package com.souhail.events.model;

import java.time.LocalDateTime;

public class Reservation {
    private int id;
    private int userId;
    private int evenementId;
    private int nbPlaces;
    private String statut;           // EN_ATTENTE / PAYEE / ANNULEE
    private String stripePaymentId;
    private LocalDateTime dateReservation;

    // Champs issus de la jointure (read-only, alimentes par ReservationDAO.findAllWithUserAndEvent)
    private String userNom;
    private String userEmail;
    private String evenementTitre;
    private LocalDateTime evenementDate;
    private java.math.BigDecimal evenementPrix;

    public Reservation() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getEvenementId() { return evenementId; }
    public void setEvenementId(int evenementId) { this.evenementId = evenementId; }

    public int getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(int nbPlaces) { this.nbPlaces = nbPlaces; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getStripePaymentId() { return stripePaymentId; }
    public void setStripePaymentId(String stripePaymentId) { this.stripePaymentId = stripePaymentId; }

    public LocalDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDateTime dateReservation) { this.dateReservation = dateReservation; }

    public String getUserNom() { return userNom; }
    public void setUserNom(String userNom) { this.userNom = userNom; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getEvenementTitre() { return evenementTitre; }
    public void setEvenementTitre(String evenementTitre) { this.evenementTitre = evenementTitre; }

    public LocalDateTime getEvenementDate() { return evenementDate; }
    public void setEvenementDate(LocalDateTime evenementDate) { this.evenementDate = evenementDate; }

    public java.math.BigDecimal getEvenementPrix() { return evenementPrix; }
    public void setEvenementPrix(java.math.BigDecimal evenementPrix) { this.evenementPrix = evenementPrix; }
}
