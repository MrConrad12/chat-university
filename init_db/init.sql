-- Le conteneur Docker crée déjà la base de données 'pg_tchat' et l'utilisateur.

-- \connect pg_tchat; -- (Non nécessaire si l'on utilise un fichier d'init standard)

-- ----------------------------------------------------
-- Création des tables
-- ----------------------------------------------------

-- Création de la table Etudiant
CREATE TABLE ETUDIANT (
    ID SERIAL PRIMARY KEY,
    NOM VARCHAR(100) NOT NULL UNIQUE,
    EMAIL VARCHAR(100) NOT NULL UNIQUE
);

-- Création de la table Message
CREATE TABLE MESSAGE (
    ID SERIAL PRIMARY KEY,
    TEXTE TEXT NOT NULL,
    DATE_ENVOI TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    AUTEUR_ID INTEGER NOT NULL,
    FOREIGN KEY (AUTEUR_ID) REFERENCES ETUDIANT(ID)
);

-- ----------------------------------------------------
-- Insertion des données initiales (Étudiant de test)
-- ----------------------------------------------------

INSERT INTO ETUDIANT (NOM, EMAIL) VALUES ('EtudiantTest', 'test@univ.com');
INSERT INTO ETUDIANT (NOM, EMAIL) VALUES ('AdminTchat', 'admin@univ.com');