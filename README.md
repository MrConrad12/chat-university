# ⚙️ Configuration et Déploiement : Projet Jakarta EE (GlassFish & PostgreSQL)

Ce document détaille les étapes nécessaires pour configurer l'environnement de base de données (PostgreSQL via Docker) et le serveur d'application (GlassFish) afin de résoudre les problèmes de connexion **JNDI** et d'alignement des **ports**.

## 🎯 Objectif de Configuration

Le projet utilise une source de données gérée par GlassFish (JNDI) et une base de données PostgreSQL conteneurisée. Pour des raisons spécifiques (ex: conflit de ports), la configuration requiert l'utilisation du port **`5433`** pour la base de données sur la machine hôte.

Pour garantir le succès du déploiement, vous devez effectuer trois corrections majeures :

1.  **Driver PostgreSQL** : S'assurer que le driver est dans le *classpath* de GlassFish.
2.  **Alignement du Port** : Modifier Docker et GlassFish pour utiliser le port `5433`.
3.  **Création du JNDI** : Finaliser la création de la ressource `jdbc/tchatDS` après que la connexion ait été établie.

-----

## Étape 1 : Aligner le Port PostgreSQL (Docker)

La base de données Docker doit exposer le port `5433` à l'hôte.

1.  **Modifiez le fichier `docker-compose.yml`** : Ajustez la section `ports` pour mapper le port `5433` de l'hôte au port interne `5432` du conteneur.

    ```yaml
    # docker-compose.yml
    services:
      postgres-db:
        # ...
        ports:
          # Mappe le port hôte 5433 au port conteneur 5432
          - "5433:5432" 
    ```

2.  **Relancez le conteneur Docker :**

    ```bash
    docker compose down
    docker compose up -d
    ```

    Votre base de données PostgreSQL est maintenant accessible via `localhost:5433`.

-----

## Étape 2 : Configurer GlassFish (Driver & Pool de Connexions)

Le serveur d'application doit être configuré pour utiliser ce nouveau port et avoir accès au driver.

### 2.1 Installation du Driver

Si vous obtenez l'erreur `Class name is wrong or classpath is not set`, cela signifie que le driver PostgreSQL manque.

1.  **Copiez le fichier `postgresql-xxx.jar`** dans le répertoire des librairies du domaine GlassFish (généralement `domain1`):
    ```bash
    cp /chemin/vers/postgresql-xx.jar /chemin/vers/glassfish7/glassfish/domains/domain1/lib/
    ```
2.  **Redémarrez** votre serveur GlassFish pour que le driver soit chargé.

### 2.2 Configuration du Pool de Connexions (`TchatPool`)

1.  **Accédez** à la console d'administration GlassFish (`http://localhost:4848/`).

2.  Naviguez vers **JDBC** $\rightarrow$ **JDBC Connection Pools**.

3.  Sélectionnez votre pool (`TchatPool`).

4.  Allez dans l'onglet **Additional Properties** et définissez/vérifiez :

    | Propriété | Valeur | Rôle |
    | :--- | :--- | :--- |
    | `ServerName` | `localhost` | |
    | **`PortNumber`** | **`5433`** | **CRUCIAL : Doit correspondre à Docker.** |
    | `DatabaseName` | `pg_tchat` | |
    | `User` | `user_tchat` | |
    | `Password` | `password_tchat` | |

5.  Cliquez sur **Save**, puis sur **Ping** pour tester la connexion. Le message **"Ping succeeded."** est obligatoire pour l'étape suivante.

-----

## Étape 3 : Créer la Ressource JNDI (`jdbc/tchatDS`)

La ressource JNDI (`jdbc/tchatDS`) est l'élément que votre application (via `persistence.xml`) recherche. Elle doit être créée après la validation du Pool.

1.  Naviguez vers **JDBC** $\rightarrow$ **JDBC Resources**.
2.  Cliquez sur **New...**
3.  **JNDI Name :** Entrez **exactement** `jdbc/tchatDS`.
4.  **Pool Name :** Sélectionnez **`TchatPool`**.
5.  Cliquez sur **OK**.
