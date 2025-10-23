// tchat.js

// Les variables d'état (ws) et d'injection (currentUserId, contextPath) restent globales
var ws = null;
// Les variables d'éléments DOM sont initialisées à null, puis mises à jour tardivement.
var messageInput = null; 
var messageArea = null; 

// Nouvelle fonction d'initialisation du DOM, appelée à la fin du chargement de la page
function initializeDOM() {
    // Les IDs sont maintenant trouvés car le formulaire est chargé
    messageInput = document.getElementById('tchatForm:messageInput'); 
    messageArea = document.getElementById('messageArea');

    if (!messageInput || !messageArea) {
        console.error("Erreur critique : Les éléments HTML requis (messageInput ou messageArea) sont introuvables. Vérifiez les IDs JSF.");
    }
}

function connectWebSocket() {
    // ... (Reste inchangé) ...
    var location = window.location;
    var wsUri = (location.protocol === "https:" ? "wss:" : "ws:") + 
                "//" + location.host + contextPath + "/ws/tchat"; 

    ws = new WebSocket(wsUri);

    ws.onmessage = function(event) {
        var msgData = JSON.parse(event.data);
        displayMessage(msgData);
    };

    ws.onopen = function() {
        console.log("Connexion WebSocket établie!");
    };

    ws.onerror = function(event) {
        console.error("Erreur WebSocket:", event);
    };
}

function displayMessage(msg) {
    // ... (Reste inchangé) ...
    var date = new Date(msg.dateEnvoi);
    var timeString = date.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

    var newMessage = document.createElement('div');
    newMessage.className = 'message';
    newMessage.innerHTML = 
        '<span class="auteur">' + msg.auteur.nom + '</span>' +
        '<span class="date">' + timeString + '</span> : ' +
        msg.texte;
    
    messageArea.prepend(newMessage);
}

function sendMessage() {
    // Vérification ajoutée au début pour s'assurer que l'initialisation a eu lieu
    if (!messageInput) {
        alert("La page est toujours en cours de chargement ou un élément essentiel manque. Veuillez patienter.");
        return;
    }
    
    if (ws && ws.readyState === WebSocket.OPEN) { 
        var text = messageInput.value.trim();
        if (text) {
            if (currentUserId === 0) {
                console.error("Erreur: Aucun Auteur ID valide sélectionné.");
                alert("Erreur: Aucun Auteur ID valide sélectionné.");
                return;
            }
            
            var jsonMessage = JSON.stringify({
                "auteurId": currentUserId, 
                "texte": text
            });
            
            ws.send(jsonMessage);
            messageInput.value = '';
        }
    } else {
        console.error("Connexion Tchat non établie.");
        alert("Erreur de connexion Tchat. Veuillez recharger la page.");
    }
}