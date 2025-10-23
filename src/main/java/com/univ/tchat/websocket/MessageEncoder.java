package com.univ.tchat.websocket;

import com.univ.tchat.model.Message;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

public class MessageEncoder implements Encoder.Text<Message> {
    private Jsonb jsonb;

    @Override
    public void init(EndpointConfig ec) {
        jsonb = JsonbBuilder.create();
    }

    @Override
    public String encode(Message message) throws EncodeException {
        // S'assurer que l'auteur est initialisé pour l'encodeur (Hibernate Lazy Loading)
        if (message.getAuteur() != null && message.getAuteur().getNom() == null) {
            // Dans un scénario EJB, l'entité est gérée, ici c'est une simplification
            // qui devrait être gérée dans le service via JOIN FETCH.
        }
        return jsonb.toJson(message);
    }

    @Override
    public void destroy() {}
}