package com.univ.tchat.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "ETUDIANT")
public class Etudiant implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // <-- CORRIGÉ : Integer (au lieu de Long)
    
    @Column(name = "NOM", unique = true, nullable = false)
    private String nom;
    
    @Column(name = "EMAIL", unique = true, nullable = false)
    private String email;

    public Etudiant() {} 

    // Getters and Setters...
    public Integer getId() { return id; } // <-- CORRIGÉ
    public void setId(Integer id) { this.id = id; } // <-- CORRIGÉ
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}