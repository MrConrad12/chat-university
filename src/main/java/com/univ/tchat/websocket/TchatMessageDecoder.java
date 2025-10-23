package com.univ.tchat.websocket;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;

public class TchatMessageDecoder implements Decoder.Text<TchatMessageInput> {
    private Jsonb jsonb;

    @Override
    public void init(EndpointConfig ec) {
        jsonb = JsonbBuilder.create();
    }

    @Override
    public TchatMessageInput decode(String jsonMessage) throws DecodeException {
        // Désérialise le JSON entrant vers notre modèle d'entrée
        return jsonb.fromJson(jsonMessage, TchatMessageInput.class);
    }

    @Override
    public boolean willDecode(String s) {
        return s != null && s.startsWith("{");
    }

    @Override
    public void destroy() {}
}