package com.souhail.events.model;

import java.time.LocalDateTime;

public class User {
    private int id;
    private String nom;
    private String email;
    private String passwordHash;
    private String role;
    private String telephone;
    private LocalDateTime createdAt;

    public User() {}

    public User(int id, String nom, String email, String passwordHash,
                String role, String telephone, LocalDateTime createdAt) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.telephone = telephone;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() { return nom + " (" + email + ")"; }
}
