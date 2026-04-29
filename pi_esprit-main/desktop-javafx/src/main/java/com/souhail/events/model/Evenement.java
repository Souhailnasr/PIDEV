package com.souhail.events.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Evenement {
    private int id;
    private String titre;
    private String description;
    private String lieu;
    private LocalDateTime dateEvent;
    private BigDecimal prix;
    private int capacite;
    private String imagePath;
    private LocalDateTime createdAt;

    public Evenement() {}

    public Evenement(int id, String titre, String description, String lieu,
                     LocalDateTime dateEvent, BigDecimal prix, int capacite,
                     String imagePath, LocalDateTime createdAt) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.lieu = lieu;
        this.dateEvent = dateEvent;
        this.prix = prix;
        this.capacite = capacite;
        this.imagePath = imagePath;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }

    public LocalDateTime getDateEvent() { return dateEvent; }
    public void setDateEvent(LocalDateTime dateEvent) { this.dateEvent = dateEvent; }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() { return titre; }
}
