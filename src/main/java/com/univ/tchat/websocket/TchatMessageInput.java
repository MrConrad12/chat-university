package com.univ.tchat.websocket;

// Pas d'annotations JPA, c'est juste un DTO
public class TchatMessageInput {
    private Integer auteurId; // <-- CORRIGÉ : Integer
    private String texte;

    // Getters and Setters...
    public Integer getAuteurId() { return auteurId; } // <-- CORRIGÉ
    public void setAuteurId(Integer auteurId) { this.auteurId = auteurId; } // <-- CORRIGÉ
    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }
}