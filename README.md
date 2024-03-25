# `SR03` - Application de chat *multithread* en Java

```text
Devoir 1 .... :
.... Application Client-Serveur
.... de Chat *Multithreadée*
.... avec des Sockets en Java

Date ............ : 2024-03-25
UV ......... : SR03 - Architecture des applications internet
............ : Université de Technologie de Compiègne (UTC)
Auteurs .... : Nam Khanh NGUYEN, Adhavane MOUDOUGANNANE
```

## Introduction

**Attention :** Pour lancer le projet, il faut fournir les arguments nécessaires pour le serveur et les clients. Pour lancer le serveur, il faut fournir le port sur lequel le serveur doit écouter (par exemple `8080`). Pour lancer un client, il faut fournir le nom d'hôte et le port du serveur auquel le client doit se connecter (par exemple `localhost` `8080`). Plus de détails dans la section [Scénarios d'installation et d'utilisation](#scénarios-dinstallation-et-dutilisation).

### Contexte du projet

Dans le cadre de l'UV *SR03 - Architecture des applications internet*, nous avons été amenés à réaliser une **application client-serveur de chat *multi-threadée* avec des sockets en Java**. Cette application permettra à plusieurs utilisateurs de communiquer entre eux en temps réel. Chaque utilisateur dispose d'un pseudo unique et peut envoyer des messages à tous les autres utilisateurs connectés au serveur, grâce à une **architecture client-serveur**.

Dans la suite de ce document, nous allons expliquer les objectifs, les concepts et l'architecture de l'application, les choix de conception, les scénarios d'installation et d'utilisation, ainsi que les réflexions sur le projet.

### Fonctionnalités attendues

#### Le client

- Se connecter au serveur avec un nom d'hôte et un port
- Envoyer des messages au serveur grâce à un *thread* d'envoi
- Recevoir des messages du serveur grâce à un *thread* de réception
- Demander à l'utilisateur de choisir un pseudo
  - Ce pseudo sera envoyé au serveur pour vérification (**unicité**).
  - Si le serveur n'accepte pas le pseudo, le client demandera à l'utilisateur d'en choisir un autre
  - Si le serveur l'accepte, le client pourra commencer à envoyer et recevoir des messages
- Se déconnecter du serveur avec un mot-clé (`exit` par exemple)
- Gérer les erreurs et exceptions (déconnexion soudaine, communication échouée, saisie incorrecte, etc.)

#### Le serveur

- Accepter les connexions clients et lancer un *thread* de communication pour chaque client
- Gérer la validité des pseudos des clients
  - Vérifier l'unicité du pseudo (avec une liste des pseudos qui sont en cours d'être utilisés)
  - Envoyer un message d'erreur si le pseudo existe déjà
  - Accepter le pseudo et ajouter le client à la liste des clients connectés
  - Supprimer le client de la liste des clients connectés lorsqu'il se déconnecte
  - Libérer également son pseudo pour qu'un autre client puisse l'utiliser
- Diffuser les messages d'un client à tous les autres clients
- Avertir les clients lorsqu'un nouveau client se connecte et se déconnecte
- Gérer les erreurs et exceptions (déconnexion soudaine, communication échouée, saisie incorrecte, etc.)
- Gérer les commandes des clients (`exit` pour se déconnecter, `help` pour afficher l'aide, etc.)

## Concepts et architecture de l'application

L'application est basée sur une **architecture client-serveur**. Ci-dessous, nous décrivons les principales étapes de l'application, ainsi que les classes et les *threads* implémentés pour chaque étape.

### Fonctionnement général

1. Le serveur est lancé sur une machine distante avec un port spécifique (par exemple le port 8080).  
   Le serveur est un processus qui tourne en permanence et qui accepte les connexions des clients.
2. Le client se connecte au serveur avec le nom d'hôte et le port du serveur.  
   À chaque connexion, le serveur lance un ***thread* pour gérer la communication avec le client**.  
   Chaque client est un processus qui se connecte au serveur et qui dispose **deux *threads***, un pour envoyer des messages et un pour recevoir des messages.
3. Le client choisit un pseudo unique. Il doit d'abord envoyer le pseudo au serveur pour vérification.
   - Si le pseudo est accepté, le client peut commencer à envoyer et recevoir des messages.
   - Si le pseudo est refusé, le client doit choisir un autre pseudo.
4. Le client peut envoyer au ***thread* du serveur** associé grâce à son ***thread* d'envoi**.
   Inversement, le client peut recevoir des messages du *thread* du serveur associé grâce à son ***thread* de réception**.
5. Les messages sont diffusés **à tous les autres clients connectés** par le serveur.
   De plus, le serveur peut avertir les clients lorsqu'un nouveau client se connecte et se déconnecte.

<img src="imgs/schema3.png" alt="Schéma de l'architecture client-serveur" width="600"/>

<u>Schéma de l'architecture client-serveur</u>

#### Coté client

- `Client.java` - la classe principale du côté client
  - Le constructeur de la classe `Client` crée un socket pour se connecter au serveur.  
    Ce socket sera utilisé par les *threads* `MessageSender` et `MessageReceiver`.
  - Cette classe contient la méthode `runClient()`.
    - Cette méthode essaie d'abord de gérer le pseudo (avec `attemptSetUserName`, la méthode demande à l'utilisateur de choisir un pseudo, envoie le pseudo au serveur, attend la confirmation du serveur et demande à l'utilisasteur de choisir un autre pseudo si nécessaire).
    - Puis, `runClient()` lance les méthodes `messageSender()` et `messageReceiver()` pour lancer les *thread*s capable d'envoyer et de recevoir des messages.
- `MessageSender.java` : un *thread* disposant d'un `DataOutputStream` crée à partir du socket de Client, qui envoie les messages au serveur.
- `MessageReceiver.java` : un *thread* disposant d'un `DataInputStream` crée à partir du socket de Client, qui reçoit les messages du serveur.
- `main` : la méthode principale qui crée une instance de `Client` et lance la méthode `runClient()`. **Cette méthode vérifie d'abord si les arguments de la ligne de commande sont corrects (nom d'hôte et port).**

#### Coté serveur

- `Server.java` - la classe principale du côté serveur
  - Le constructeur de la classe `Server` crée un `ServerSocket` pour accepter les connexions des clients. Ce `ServerSocket` sera utilisé par les *threads* `ServerThread`.
  - Cette classe contient la méthode `runServer()`.
    - Cette méthode lance un *thread* pour chaque client qui se connecte au serveur.
- `ServerThread.java` : un *thread* capable de :
  - vérifier l'unicité du pseudo avec une liste des pseudos qui sont en cours d'être utilisés (en appelant la méthode du serveur `SERVER.handleNewUser()`) ;
  - ajouter le client à la liste des clients connectés ;
  - recevoir les messages d'un client avec un `DataInputStream` ;
  - diffuser les messages d'un client à tous les autres clients (en appelant la méthode du serveur `SERVER.broadcastMessage()`, utilisant un DataOutputStream pour chaque client connecté) ;
  - gérer les commandes de déconnexion ;
  - supprimer le client de la liste des clients connectés et libérer son pseudo.
- `main` : la méthode principale qui crée une instance de `Server` et lance la méthode `runServer()`. **Cette méthode vérifie d'abord si les arguments de la ligne de commande sont corrects (port).**

### Objectifs et cas d'utilisation théoriques

L'objectif de ce projet, en plus de valider les compétences en Java, est de comprendre le fonctionnement d'une application client-serveur *multithreadée*. Il s'agit de mettre en pratique les notions de sockets, de *threads*, de gestion des erreurs et des exceptions.

Les cas d'utilisation théoriques sont les suivants :

1. **Connexion d'un client** :
   - Un utilisateur se connecte au serveur.
   - L'utilisateur choisit un pseudo.
     - Le pseudo est accepté ou refusé par le serveur, en fonction de son unicité.
     - L'utilisateur doit choisir un autre pseudo si le pseudo est refusé.
   - L'utilisateur envoie un message.
   - L'utilisateur reçoit des messages des autres utilisateurs.
2. **Déconnexion d'un client** :
   - L'utilisateur envoie un message de déconnexion.
     - Dans ce cas, le serveur supprime l'utilisateur de la liste des utilisateurs connectés, libère son pseudo et informe les autres utilisateurs de sa déconnexion.
     - L'utilisateur peut se déconnecter sans que le serveur ne reçoive de message de déconnexion.
       - Dans ce cas, le serveur doit gérer la déconnexion de l'utilisateur et informer les autres utilisateurs de sa déconnexion.
       - Le serveur doit également gérer les déconnexions soudaines (crash du serveur par exemple).

## Choix de conception

### Gestion de client-serveur

Le serveur accepte les connexions des clients (avec la méthode `accept()`) et lance un *thread* pour chaque client :

```java
    public void runServer() throws ChatAppException
    {
      // ...
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Connexion établie");

                ServerThread serverThread = new ServerThread(this, socket);
                addServerThread(serverThread);
                serverThread.start();
            }
      // ...
    }
```

<img src="imgs/schema.png" alt="Connexion d'un client au serveur" width="600"/>

<u>Connexion d'un client au serveur</u>

Le client se connecte au serveur et lance deux *threads* : un pour envoyer des messages et un pour recevoir des messages.

<img src="imgs/schema2.png" alt="Connexion d'un client au serveur et lancement des *threads* de communication" width="600"/>

<u>Connexion d'un client au serveur et lancement des *threads* de communication</u>


Avant de commencer à envoyer et recevoir des messages, le client doit d'abord choisir un pseudo unique. Pour cela, la méthode `replyUsername()` est appelée dans `runClient()`.

```java
    public void runClient() throws ChatAppException
    {
        System.out.println("Connecté au serveur");
        replyUsername();
        messageReceiver.start();
        messageSender.start();
    }
```

Le serveur gère les pseudos, les messages et les déconnexions avec des *threads* `ServerThread` :

```java
    @Override
    public void run()
    {
        try {
            String username = askUsername();
            String message = "";
            do {
                message = receiveMessage();
                // ...
                SERVER.broadcastMessage(username + "a dit" + message, this);
            } while (!message.equals("!exit") && !message.equals("exit"));

            System.out.println("[!] Déconnexion de " + username);
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());
        } finally {
            closeServerThread();
        }
    }
```

### Gestion des pseudos (question 1)

- Le client demande à l'utilisateur de choisir un pseudo.
  - Ce pseudo est envoyé au serveur pour vérification (unicité).
  - Si le serveur n'accepte pas le pseudo, le client demande à l'utilisateur d'en choisir un autre.
  - Si le serveur l'accepte, le client peut commencer à envoyer et recevoir des messages.

#### Choix du pseudo côté client

Pour implémenter cette logique, le client va donc devoir exécuter une séquence d'actions avant que l'utilisateur puisse envoyer et recevoir des messages : il s'agit de la méthode `replyUsername()`.

```java
   public void replyUsername() throws ChatAppException
    {
        String question = messageReceiver.receiveMessage();
        String message = "";
        boolean validUsername = false;

        do {
            System.out.print(question);
            username = scanner.nextLine().trim();

            messageSender.sendMessage(username);
            System.out.println("[*] En attente de validation du nom d'utilisateur...");

            message = messageReceiver.receiveMessage();
            System.out.print(message);
            validUsername = messageReceiver.receiveStatus();
        } while (!validUsername);

        System.out.println("\n[o] Nom d'utilisateur validé: " + username);
        System.out.println();
    }
```

- La méthode `replyUsername()`, attends d'abord que le serveur lui envoie un message pour demander au client de choisir un pseudo. Elle pose donc cette question à l'utilisateur.
- L'utilisateur va choisir son pseudo avec le terminal. `replyUsername()` va ensuite envoyer ce pseudo au serveur.
- Le serveur lui répondra si le pseudo est accepté ou non avec un booléen.
  - Pour cela, la classe `MessageReceiver` dispose de `receiveMessage()` qui permet de lire les messages du serveur, ainsi que `receiveStatus()` qui permet de lire les status du serveur.
- Si le pseudo est accepté, la méthode affiche la confirmation. Sinon, elle demande à l'utilisateur de choisir un autre pseudo.

#### Validation du pseudo côté serveur

Pour communiquer à la méthode `replyUsername()` du client, le serveur dispose de `askUsername()` dans `ServerThread`.

```java
    public String askUsername() throws ChatAppException
    {
        String username = "";
        sendMessage("Veuillez entrer un nom d'utilisateur: ");
        boolean isUsernameValid = false;

        do {
            username = receiveMessage();

            if (SERVER.isUsernameTaken(username)) {
                sendMessage("[!] Ce nom d'utilisateur est déjà pris.");
                sendStatus(false);
            } else if (username.isEmpty()) {
                sendMessage("[!] Le nom d'utilisateur ne peut pas être vide.");
                sendStatus(false);
            } else {
                isUsernameValid = true;
            }
        } while (!isUsernameValid);

        sendStatus(true);
        SERVER.addServerThreadByUsername(username, this);
        return username;
    }
```

- La méthode `askUsername()` demande au client de choisir un pseudo.
  - Elle vérifie si le pseudo est déjà pris ou vide avec `isUsernameTaken()`.
    - `isUsernameTaken()` se base sur une dictionnaire `serverThreadsByUsername`, qui contient les pseudos des clients connectés avec les *thread*s correspondants.
    - `isUsernameTaken()` fonctionne également même si le pseudo est en majuscule ou minuscule (par exemple 'DAvid' ou 'dAvId') en utilisant `equalsIgnoreCase()`.
  - Si le pseudo est valide, elle l'ajoute à la liste des pseudos utilisés et renvoie le status true.
    - Pour cela, la classe `ServerThread` dispose de `sendStatus()` qui permet d'envoyer un status code au client, ainsi que `sendMessage()` qui permet d'envoyer des messages au client.
  - La méthode `addServerThreadByUsername()` ajoute le pseudo et le client à la dictionnaire des pseudos utilisés `serverThreadsByUsername`.

### Gestion des messages (question 2)

Le client peut se déconnecter du serveur en envoyant un message de déconnexion. Dans ce cas, le serveur **supprime le client de la liste des clients connectés**, **libère son pseudo**, **informe les autres clients de sa déconnexion** et supprime le *thread* dédié au client.

Dans l'autre sens i.e. le serveur se déconnecte du client, pour l'instant, il n'existe pas de fonctionnalité pour demander "gentiment" au client de se déconnecter du serveur ("bannir" un client depuis le terminal du serveur). La seule exception à gérer est donc si le serveur se déconnecte du client de manière soudaine (crash du serveur par exemple). Dans ce cas, le client doit afficher au terminal un message d'erreur et de se déconnecter.

Lorsque le serveur se déconnecte de manière soudainement, le `MessageReceiver` *thread* du client est le premier à recevoir une exception. Le client peut donc gérer cette exception et se déconnecter du serveur.

```java
    public String receiveMessage() throws ChatAppException
    {
        try {
            return in.readUTF();
        } catch (SocketException e) {
            if (e.getMessage().equals("Connection reset")) {
                throw new ChatAppException("[!] Connexion perdue avec le serveur\n"
                        + "    Vérifiez que le serveur est toujours en ligne.");
            } else {
                throw new ChatAppException("[!] Erreur lors de la réception d'un message pour le client "
                        + CLIENT.getHost() + ":" + CLIENT.getPort());
            }
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la réception d'un message pour le client "
                    + CLIENT.getHost() + ":" + CLIENT.getPort());
        }
    }
```

L'exception a donc été levée par `MessageReceiver`, ce *thread* fait appel à la méthode `closeClient()` de `Client` pour se déconnecter du serveur. Le `main()` de `Client` va finalement afficher le message de déconnexion à l'utilisateur au terminal.

En plus, du côté serveur, nous avons implémenté un *shutdown hook* qui fait appel à méthode `closeServer()`, qui ferme les *thread*s du serveur et le socket du serveur. Le *shutdown hook* est un *thread* qui s'exécute quand le serveur est arrêté (avec `CTRL+C` par exemple). L'idée est de pouvoir fermer le serveur proprement en utilisant `Ctrl+C` dans le terminal.

```java
    public void closeServer()
    {
        isClosed = true;

        System.out.println("[*] Arrêt du serveur...");
        closeServerThreads();
        closeServerSocket();
        System.out.println("[o] Serveur arrêté avec succès.");
    }
```

Un autre souci était de gérer les déconnexions si le client se déconnecte sans envoyer de message de déconnexion. Notre solution consiste de gérer les exceptions dans `ServerThread`. Si le `ServeurThread` reçoit une exception (notamment au niveau de la réception et émission de messages), il considère que le client s'est déconnecté et fait donc appel à `closeServerThread()` pour fermer le *thread* du client.

```java
    @Override
    public void run()
    {
        try {
            String username = askUsername();
            String message = "";
            do {
                message = receiveMessage();
                // ...
                SERVER.broadcastMessage(username + " a dit " + message, this);
            } while (!message.equals("!exit") && !message.equals("exit"));

            System.out.println("Déconnexion de " + username);
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());
        } finally {
            closeServerThread();
        }
    }
```

### Gestion des exceptions

Pour les exceptions, nous avons fait une classe `ChatAppException` qui hérite de `Exception`. **Cette classe permet de gérer les exceptions personnalisées pour notre application de chat.**

Pour l'instant, les exceptions qui se produisent lors de déroulement de l'application sont gérées par les *threads* `MessageSender` et `MessageReceiver` du côté client, et par les *threads* `ServerThread` du côté serveur. **Les exceptions sont attrapées, gérées et affichés au terminal en français pour l'utilisateur.**

### Réflexions

#### Comment gérer les confirmations du serveur ?

- Pour l'instant, le serveur envoie un message de confirmation au client pour lui dire si le pseudo est accepté. Le client attend ce message pour savoir s'il doit demander à l'utilisateur de choisir un autre pseudo.
  - Nous avons pensé à utiliser des codes de retour (par exemple `200` pour `"OK"`, `400` pour `"KO"`) pour gérer les confirmations du serveur. Cela permettrait de ne pas envoyer de message de confirmation, mais d'envoyer un code de retour. Cela pourrait être plus rapide et plus efficace.
  - Une autre solution est à utiliser des exceptions pour gérer les erreurs et les confirmations du serveur. Cela permettrait de ne pas envoyer de message de confirmation, mais de simplement envoyer une exception.
- Au début, **nous avons envisagé d'implémenter le serveur en *Singleton***, pour pouvoir utiliser sa méthode de vérification directement depuis le code client.
  - Dans ce cas, le client lance la méthode `SERVER.isUsernameTaken()` pour vérifier le pseudo, puis décider lui-même si le pseudo est accepté ou non. Cela permettrait de ne pas envoyer de message de confirmation.
  - Cependant, cela pourrait poser des problèmes, notamment **en termes de sécurité**. En effet, il pourrait être possible de manipuler le client pour ajouter des clients sans vérifier l'unicité du pseudo. Comme mentionné ci-dessus, le client décide lui-même si le pseudo est accepté ou non.
  - Dans un scénario réel, i.e. lors du déploiement, le serveur sera tourné sur une machine de confiance, mais le programme client sera donné aux utilisateurs. Dans ce cas, il n'est pas possible de faire totalement confiance au client.

## Scénarios d'installation et d'utilisation

### Installation et lancement du projet

Le projet se trouve sur GitLab à l'adresse suivante : [https://gitlab.utc.fr/amoudoug/sr03-multithreaded-chat-app](https://gitlab.utc.fr/amoudoug/sr03-multithreaded-chat-app).

Il faut cloner le projet sur la machine locale, puis ouvrir le projet dans un IDE (par exemple VS Code, IntelliJ IDEA, Eclipse, etc.).

```bash
git clone https://gitlab.utc.fr/amoudoug/sr03-multithreaded-chat-app.git
```

#### Visual Studio Code

Le projet a été testé sous Visual Studio Code, et il y a un `launch.json` pour lancer le serveur et les clients avec des arguments par défaut (port 8080 pour le serveur, et `localhost` avec port 8080 pour le client).

Le port par défaut utilisé est `8080`, `localhost`. Ouvrez le répertoire dans VS Code, allez dans l'onglet *Run and Debug* et lancez le serveur.

<img src="imgs/image.png" alt="Lancement du serveur" width="400"/>

<u>Lancement du serveur</u>

Puis, lancez un ou plusieurs clients. Il est également possible d'utiliser le bouton *Run* en haut à droite sur le fichier `Client.java` et `Server.java` pour lancer le serveur et les clients directement. Assurez-vous d'être sur le bon fichier avant de cliquer sur *Run* (`Client.java` pour lancer un client et `Server.java` pour lancer le serveur).

<img src="imgs/image-2.png" alt="Lancement du client" width="600"/>

<u>Lancement du client</u>

Il est possible de lancer plusieurs clients en même temps. Il suffit de changer les terminaux dans VS Code pour voir les messages envoyés et reçus par chaque client. Le changement de terminal se fait en cliquant sur les onglets en bas à gauche de l'écran.

<img src="imgs/image-3.png" alt="Lancement de plusieurs clients" width="600"/>

<u>Lancement de plusieurs clients</u>

#### IntelliJ IDEA

Si vous utilisez un autre IDE, il faudra adapter la *launch configuration* pour pouvoir fournir les arguments nécessaires. Le serveur prend en arguments le numéro de port sur lequel il doit écouter. Les clients prennent en argument le nom d'hôte et le numéro de port du serveur auquel ils doivent se connecter.

Dans IntellJ IDEA, il faut ajouter les arguments dans les configurations de lancement du serveur et des clients, comme présente dans la capture d'écran ci-dessous. Assurez-vous de bien sélectionner `-cp app`.

<img src="imgs/image-config-idea-server.png" alt="Configuration du serveur dans IntelliJ IDEA" width="600"/>

<u>Configuration du serveur dans IntelliJ IDEA</u>

Pour le serveur, ajoutez le port sur lequel le serveur doit écouter : `8080`.

<img src="imgs/image-config-idea-client.png" alt="Configuration du client dans IntelliJ IDEA" width="600"/>

<u>Configuration du client dans IntelliJ IDEA</u>

Pour le client, ajoutez le nom d'hôte et le port du serveur auquel le client doit se connecter : `localhost 8080`.

### Cas d'utilisation

#### Lancement du serveur (cas d'utilisation 1)

<img src="imgs/image-4.png" alt="Lancement du serveur" width="600"/>

<u>Lancement du serveur</u>

- Le serveur est lancé avec le port 8080.
- Le serveur affiche un message pour indiquer qu'il est en attente de connexions.

#### Connexion d'un client (cas d'utilisation 2)

<img src="imgs/image-5.png" alt="Connexion d'un client" width="600"/>

<u>Connexion d'un client</u>

- Le client se connecte au serveur avec le nom d'hôte et le port.
- Le client demande à l'utilisateur de choisir un pseudo.

#### Choix d'un pseudo (cas d'utilisation 3)

<img src="imgs/image-6.png" alt="Choix d'un pseudo" width="600"/>

<u>Choix d'un pseudo</u>

- L'utilisateur choisit un pseudo.
- Le serveur vérifie l'unicité du pseudo.
- Si le pseudo est accepté, le client peut commencer à envoyer et recevoir des messages.

<img src="imgs/image-7.png" alt="Choix de pseudo accepté" width="600"/>

<u>Choix de pseudo accepté</u>

- Si le pseudo est refusé, le client demande à l'utilisateur de choisir un autre pseudo.

<img src="imgs/image-9.png" alt="Choix de pseudo refusé" width="600"/>

<u>Choix de pseudo refusé</u>

<img src="imgs/image-8.png" alt="Choix d'un nouveau pseudo" width="600"/>

<u>Choix d'un nouveau pseudo</u>

#### Envoi et réception de messages (cas d'utilisation 4)

<img src="imgs/image-10.png" alt="Envoi et réception de messages" width="600"/>

<u>Envoi et réception de messages</u>

- Le client envoie un message.
- Le client reçoit des messages des autres utilisateurs.
- Les messages sont diffusés à tous les utilisateurs connectés, sauf à l'utilisateur qui a envoyé le message.
- L'émetteur du message voit son message affiché à l'écran avec la mention "(moi)".

#### Déconnexion d'un client (cas d'utilisation 5)

**Déconnexion d'un client avec un message de déconnexion.**

<img src="imgs/image-11.png" alt="Déconnexion d'un client avec un message de déconnexion" width="600"/>

<u>Déconnexion d'un client avec un message de déconnexion</u>

<img src="imgs/image-12.png" alt="Libération du pseudo" width="600"/>

<u>Libération du pseudo</u>

<img src="imgs/image-13.png" alt="L'interface d'un autre client'" width="600"/>

<u>L'interface d'un autre client</u>

- L'utilisateur se déconnecte du serveur avec un mot-clé (`exit` ou `!exit`).
- Le serveur supprime l'utilisateur de la liste des utilisateurs connectés, libère son pseudo et informe les autres utilisateurs de sa déconnexion.
- Les autres utilisateurs voient un message indiquant que l'utilisateur s'est déconnecté.

**Déconnexion d'un client sans message de déconnexion.**

<img src="imgs/image-14.png" alt="Déconnexion d'un client sans message de déconnexion" width="600"/>

- L'utilisateur se déconnecte du serveur sans envoyer de message de déconnexion.
- Le serveur lève une exception et supprime l'utilisateur de la liste des utilisateurs connectés, libère son pseudo et informe les autres utilisateurs de sa déconnexion.

#### Arrêt du serveur (cas d'utilisation 6)

<img src="imgs/image-15.png" alt="Arrêt du serveur" width="600"/>

<u>Arrêt du serveur</u>

- Le serveur est arrêté avec `Ctrl+C`.
- Le serveur affiche un message pour indiquer qu'il est en train de s'arrêter.
- Le serveur ferme les *thread*s et le socket du serveur.
- Le serveur affiche un message pour indiquer qu'il s'est arrêté avec succès.

<img src="imgs/image-16.png" alt="Connexion perdue avec le serveur" width="600"/>

<u>Connexion perdue avec le serveur</u>

- Le client affiche un message pour indiquer que la connexion avec le serveur a été perdue.
- Le client se déconnecte donc du serveur.

#### Commandes supplémentaires (cas d'utilisation non demandé)

Nous avons ajouté des commandes supplémentaires pour les clients :

- `!help` (`!h`) : Affiche la liste des commandes disponibles.
- `!users` : Affiche la liste des utilisateurs connectés.
- `!server` (`!serverinfo`, `!info`) : Affiche les informations du serveur.

Ce sont des commandes supplémentaires qui permettent aux utilisateurs d'obtenir des informations sur le serveur et les autres utilisateurs connectés. Ces commandes ne sont pas demandées dans le sujet, mais elles montrent comment il est possible d'ajouter des fonctionnalités supplémentaires à l'application. En effet, seul le code du `ServerThread` doit être modifié pour ajouter ces commandes. Les actions de réception et d'envoi de messages restent les mêmes. Cela montre la **flexibilité** de l'application et la **facilité d'ajout de nouvelles fonctionnalités** grâce à l'architecture client-serveur et l'écriture du **code modulaire**.

## Conclusion

Pour l'instant, l'application fonctionne correctement. Les clients peuvent **se connecter** au serveur, **envoyer et recevoir des messages**. Le serveur gère les connexions des clients, les pseudos, les messages et les déconnexions. Les **erreurs et exceptions** sont gérées et affichées au terminal en français. Le serveur et le client peuvent être arrêté proprement avec des messages ou avec `Ctrl+C`, et les **déconnexions soudaines** sont également gérées.

En termes d'améliorations futures, il existe des fonctionnalités supplémentaires à envisager (hors du cadre de projet), notamment en termes de gestion d'utilisateurs (bannir un client depuis le terminal du serveur par exemple), ou encore une fonctionnalité pour envoyer des messages privés à un utilisateur spécifique.

## Auteurs

- [Nam Khanh NGUYEN](mailto:nam-khanh.nguyen@etu.utc.fr)
- [Adhavane MOUDOUGANNANE](mailto:adhavane.moudougannane@etu.utc.fr)

*Réalisé le 25 mars 2024, à Compiègne. Dans le cadre de l'UV SR03 - Architecture des applications internet, à l'Université de Technologie de Compiègne (UTC).*

**Merci pour votre attention !**
