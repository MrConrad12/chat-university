package com.univ.tchat.service;

import com.univ.tchat.model.Etudiant;
import com.univ.tchat.model.Message;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;

@Stateless 
public class MessageService {

    @PersistenceContext(unitName = "tchatPU")
    private EntityManager em;

    /** Enregistre un nouveau message. */
    public Message enregistrerMessage(Message message) {
        // Le Etudiant attaché doit exister dans la session EntityManager
        // On utilise find() avec l'ID Integer
        Etudiant auteur = em.find(Etudiant.class, message.getAuteur().getId()); // <-- Utilise Integer ID
        if (auteur == null) {
             throw new IllegalArgumentException("Auteur ID " + message.getAuteur().getId() + " non trouvé.");
        }
        message.setAuteur(auteur);
        em.persist(message);
        em.flush();
        return message;
    }
    /** Récupère les 50 derniers messages. */
    public List<Message> getDerniersMessages() {
        TypedQuery<Message> query = em.createQuery(
            "SELECT m FROM Message m JOIN FETCH m.auteur ORDER BY m.dateEnvoi DESC", Message.class);
        query.setMaxResults(50);
        return query.getResultList();
    }
}