package com.univ.tchat.bean;

import com.univ.tchat.model.Message;
import com.univ.tchat.service.MessageService;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Named
@RequestScoped
public class TchatBean {
    
    @EJB
    private MessageService messageService;

    private List<Message> derniersMessages;
    
    // Simule l'utilisateur actuellement connecté (pour l'envoi de messages tests)
    private Integer currentUserId = 1;
    @PostConstruct
    public void init() {
        this.derniersMessages = messageService.getDerniersMessages();
    }

    public List<Message> getDerniersMessages() {
        return derniersMessages;
    }
    
    public Integer getCurrentUserId() { // <-- CORRIGÉ
        return currentUserId;
    }
    
    public void setCurrentUserId(Integer currentUserId) { // <-- CORRIGÉ
        this.currentUserId = currentUserId;
    }
    
    // Utile pour la conversion de date dans la vue
    public DateTimeFormatter getFormatter() {
        return DateTimeFormatter.ofPattern("HH:mm:ss");
    }
}