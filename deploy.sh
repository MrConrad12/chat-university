#!/bin/bash

# --- CONFIGURATION INITIALE ---

# Chemin vers la racine du projet Maven (le dossier contenant pom.xml)
MAVEN_PROJECT_DIR="."

# Chemin vers la racine de GlassFish 7
GLASSFISH_DIR="./glassfish7"

# Nom du domaine GlassFish (généralement domain1)
GLASSFISH_DOMAIN="domain1"

# Nom du fichier WAR après compilation (doit correspondre à la sortie de Maven)
WAR_FILENAME="MonProjetTchat.war"

# Chemin absolu vers le fichier WAR compilé
WAR_PATH="$MAVEN_PROJECT_DIR/target/$WAR_FILENAME"

# Nom de l'application sur le serveur (nom du contexte)
APP_NAME="MonProjetTchat"

# --- VÉRIFICATIONS PRÉLIMINAIRES ---

echo "--- 1. Verification des chemins ---"

# Vérifier si le projet Maven existe
if [ ! -d "$MAVEN_PROJECT_DIR" ]; then
    echo "ERREUR: Dossier Maven introuvable : $MAVEN_PROJECT_DIR"
    exit 1
fi

# Vérifier si GlassFish existe
if [ ! -d "$GLASSFISH_DIR" ]; then
    echo "ERREUR: Dossier GlassFish introuvable : $GLASSFISH_DIR"
    exit 1
fi

# --- 2. ARRÊT DU DOMAINE (Pour un déploiement propre) ---
echo "--- 2. Arrêt du domaine GlassFish ($GLASSFISH_DOMAIN) ---"
"$GLASSFISH_DIR/glassfish/bin/asadmin" stop-domain $GLASSFISH_DOMAIN

# --- 3. COMPILATION MAVEN ---
echo "--- 3. Compilation du projet Maven ---"
cd "$MAVEN_PROJECT_DIR"
# Nettoyer et packager le projet (crée le WAR)
mvn clean package -DskipTests
MAVEN_EXIT_CODE=$?
cd - > /dev/null # Revenir au répertoire initial

if [ $MAVEN_EXIT_CODE -ne 0 ]; then
    echo "ERREUR: La compilation Maven a échoué. Arrêt du script."
    exit $MAVEN_EXIT_CODE
fi

# Vérifier si le WAR a été créé
if [ ! -f "$WAR_PATH" ]; then
    echo "ERREUR: Le fichier WAR n'a pas été trouvé après compilation à $WAR_PATH"
    exit 1
fi

# --- 4. DÉMARRAGE DU DOMAINE ---
echo "--- 4. Démarrage du domaine GlassFish ($GLASSFISH_DOMAIN) ---"
"$GLASSFISH_DIR/glassfish/bin/asadmin" start-domain $GLASSFISH_DOMAIN
# Laissez un instant au serveur pour démarrer
sleep 5 

# --- 5. DÉPLOIEMENT ---
echo "--- 5. Déploiement de l'application ($APP_NAME) ---"
# Utilisation de --force pour s'assurer que l'ancienne version est écrasée
"$GLASSFISH_DIR/glassfish/bin/asadmin" deploy --force "$WAR_PATH"
DEPLOY_EXIT_CODE=$?

if [ $DEPLOY_EXIT_CODE -ne 0 ]; then
    echo "ERREUR: Le déploiement GlassFish a échoué."
    echo "Veuillez vérifier les logs du serveur GlassFish pour les détails."
    exit $DEPLOY_EXIT_CODE
else
    echo "--- Déploiement réussi ! 🎉 ---"
    echo "Application disponible à : http://localhost:8080/$APP_NAME/tchat.xhtml"
fi

exit 0