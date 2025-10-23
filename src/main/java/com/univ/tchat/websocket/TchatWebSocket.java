package com.univ.tchat.websocket;

import com.univ.tchat.model.Message;
import com.univ.tchat.service.MessageService;
import jakarta.ejb.EJB; // Utilisation de l'injection EJB pour les services stateless
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@ServerEndpoint(
    value = "/ws/tchat",
    decoders = TchatMessageDecoder.class,
    encoders = MessageEncoder.class
)
public class TchatWebSocket {

    @EJB
    private MessageService messageService;

    private static final Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
    }

    @OnMessage
    public void onMessage(TchatMessageInput input, Session session) {
        try {
            if (input.getAuteurId() == null || input.getTexte() == null || input.getTexte().trim().isEmpty()) {
                session.getBasicRemote().sendText("{\"error\":\"Message invalide.\"");
                return;
            }
            
            // 1. Création de l'entité Message
            Message msg = new Message();
            msg.setTexte(input.getTexte());
            // Création d'un "stub" d'auteur avec seulement l'ID (le service JPA le trouvera)
            msg.setAuteur(new com.univ.tchat.model.Etudiant()); 
            msg.getAuteur().setId(input.getAuteurId()); 
            msg.setDateEnvoi(LocalDateTime.now());
            
            // 2. Sauvegarde du message dans la base
            Message savedMsg = messageService.enregistrerMessage(msg);

            // 3. Diffusion de l'objet Message SÉRIALISÉ (encodé par MessageEncoder)
            broadcast(savedMsg);

        } catch (Exception e) {
            System.err.println("Erreur de traitement du message: " + e.getMessage());
        }
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("Erreur sur session " + session.getId() + ": " + throwable.getMessage());
    }

    private static void broadcast(Message message) {
        sessions.forEach(session -> {
            try {
                // sendObject utilise MessageEncoder
                session.getBasicRemote().sendObject(message); 
            } catch (IOException | EncodeException e) {
                System.err.println("Erreur de diffusion: " + e.getMessage());
            }
        });
    }
}