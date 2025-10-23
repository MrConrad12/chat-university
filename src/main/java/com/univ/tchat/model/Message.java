package com.univ.tchat.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "MESSAGE")
public class Message implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // <-- CORRIGÉ : Integer (au lieu de Long)

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "AUTEUR_ID", nullable = false)
    private Etudiant auteur;

    @Column(name = "TEXTE", nullable = false, columnDefinition = "TEXT")
    private String texte;

    @Column(name = "DATE_ENVOI", nullable = false)
    private LocalDateTime dateEnvoi = LocalDateTime.now();

    public Message() {} 

    // Getters and Setters...
    public Integer getId() { return id; } // <-- CORRIGÉ
    public void setId(Integer id) { this.id = id; } // <-- CORRIGÉ
    public Etudiant getAuteur() { return auteur; }
    public void setAuteur(Etudiant auteur) { this.auteur = auteur; }
    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }
    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(LocalDateTime dateEnvoi) { this.dateEnvoi = dateEnvoi; }
}