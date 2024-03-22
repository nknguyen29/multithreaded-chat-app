# SR03 - Multithreaded Chat App

## Introduction

Dans le cadre de l'UV SR03, nous sommes amenés à réaliser une application de chat multithreadée en Java. Cette application permettra à plusieurs utilisateurs de communiquer entre eux en temps réel. Chaque utilisateur dispose d'un pseudo unique et peut envoyer des messages à tous les autres utilisateurs connectés au serveur, grâce à une architecture client-serveur.

## Fonctionnalités & Caractérisitques

Pour le client :

- Se connecter au serveur en précisant le nom de hôte et le port.
- Envoyer des messages au serveur en utilisant un thread.
- Recevoir des messages du serveur en utilisant un autre thread.
- Demander à l'utilisateur de choisir un pseudo.
  - Ce pseudo sera envoyé au serveur pour vérification (unicité).
  - Si le serveur n'accepte pas le pseudo, le client demandera à l'utilisateur d'en choisir un autre.
  - Si le serveur l'accepte, le client pourra commencer à envoyer et recevoir des messages.
- Se déconnecter du serveur avec un mot-clé.
- Gérer les erreurs et exceptions (connexion, communication, saisie etc).

Pour le serveur :

- Accepter les connexions des clients et lancer un thread pour chaque client.
- Gérer les pseudos des clients.
  - Vérifier l'unicité du pseudo (avec une liste des pseudos qui sont en cours d'être utilisés).
  - Envoyer un message d'erreur si le pseudo existe déjà.
  - Accepter le pseudo et ajouter le client à la liste des clients connectés.
  - Supprimer le client de la liste des clients connectés lorsqu'il se déconnecte. Libérer également son pseudo pour qu'un autre client puisse l'utiliser.
- Diffuser les messages d'un client à tous les autres clients.
- Envoyer un message à tous les clients lorsqu'un nouveau client se connecte et se déconnecte.
- Gérer les erreurs et exceptions (connexion, communication, saisie etc).
- Gérer les commandes de déconnexion (ex: !exit pour se déconnecter).

## Architecture

L'application est basée sur une architecture client-serveur. Le serveur est un processus qui tourne en permanence et qui accepte les connexions des clients. Chaque client est un processus qui se connecte au serveur et qui dispose des threads pour envoyer et recevoir des messages. Le serveur gère les connexions des clients, les pseudos, les messages et les déconnexions.

Côté client :

- `Client.java` : la classe principale du côté client :
  - Le constructeur de la classe `Client` crée un Socket pour se connecter au serveur. Ce socket sera utilisé par les threads `MessageSender` et `MessageReceiver`.
  - Cette classe contient la méthode `runClient()`.
    - Cette méthode essaie d'abord de gérer le pseudo (avec `attemptSetUserName`, la méthode demande à l'utilisateur de choisir un pseudo, envoie le pseudo au serveur, attend la confirmation du serveur et demande à l'utilisasteur de choisir un autre pseudo si nécessaire).
    - Puis, `runClient()` lance les méthodes `messageSender()` et `messageReceiver()` pour lancer les threads capable d'envoyer et de recevoir des messages.
- `MessageSender.java` : un thread disponsant d'un DataOutputStream crée à partir du Socket de Client, qui envoie les messages au serveur.
- `MessageReceiver.java` : un thread disponsant d'un DataInputStream crée à partir du Socket de Client, qui reçoit les messages du serveur.
- `main` : la méthode principale qui crée une instance de `Client` et lance la méthode `runClient()`. Cette méthode vérifie d'abord si les arguments de la ligne de commande sont corrects (nom d'hôte et port).

Côté serveur :

- `Server.java` : la classe principale du côté serveur :
  - Le constructeur de la classe `Server` crée un ServerSocket pour accepter les connexions des clients. Ce ServerSocket sera utilisé par les threads `ServerThread`.
  - Cette classe contient la méthode `runServer()`.
    - Cette méthode lance un thread pour chaque client qui se connecte au serveur.
- `ServerThread.java` : un thread capable de :
  - vérifier l'unicité du pseudo avec une liste des pseudos qui sont en cours d'être utilisés (en appelant la méthode du serveur `SERVER.handleNewUser()`),
  - ajouter le client à la liste des clients connectés,
  - recevoir les messages d'un client avec un DataInputStream.
  - diffuser les messages d'un client à tous les autres clients (en appelant la méthode du serveur `SERVER.broadcastMessage()`, utilisant un DataOutputStream pour chaque client connecté),
  - gérer les commandes de déconnexion,
  - supprimer le client de la liste des clients connectés et libérer son pseudo.
- `main` : la méthode principale qui crée une instance de `Server` et lance la méthode `runServer()`. Cette méthode vérifie d'abord si les arguments de la ligne de commande sont corrects (port).

## Utilisation

Le serveur prends en argument le port sur lequel il doit écouter. Les clients prennent en argument le nom d'hôte et le port du serveur auquel ils doivent se connecter.

Pour l'instant, un launch.json pour VS Code est disponible pour lancer le serveur et les clients. Le port par défaut utilisé est 8080, localhost. Ouvrez le répertoire dans VS Code, allez dans l'onglet "Run and Debug" et lancez le serveur. Puis, lancez un ou plusieurs clients. Il est également possible d'utiliser le bouton "Run" en haut à droite sur le fichier `Client.java` et `Server.java` pour lancer le serveur et les clients directement.

Il est possible de lancer plusieurs clients en même temps. Il suffit de changer les terminals dans VS Code pour voir les messages envoyés et reçus par chaque client.

## Réflexions

Sur la façon de gérer des confirmations du serveur (par exemple si pseudo accepté ou non) :

- Pour l'instant, le serveur envoie un message de confirmation au client pour lui dire si le pseudo est accepté. Le client attend ce message pour savoir s'il doit demander à l'utilisateur de choisir un autre pseudo.
- Nous avons pensé à utiliser des codes de retour (ex: 200 pour OK, 400 pour KO) pour gérer les confirmations du serveur. Cela permettrait de ne pas envoyer de message de confirmation, mais d'envoyer un code de retour. Cela pourrait être plus rapide et plus efficace.
- Une autre solution est à utiliser des exceptions pour gérer les erreurs et les confirmations du serveur. Cela permettrait de ne pas envoyer de message de confirmation, mais de simplement envoyer une exception.
- Au début, nous avons envisagé d'utiliser Singleton pour le serveur, pour pouvoir réutiliser sa méthode de vérification de l'unicité du pseudo.
  - Dans ce cas, le client lance la méthode `SERVER.handleNewUser()` pour vérifier le pseudo, puis décider lui-même si le pseudo est accepté ou non. Cela permettrait de ne pas envoyer de message de confirmation.
  - Cependant, cela pourrait poser des problèmes, notamment en terme de sécurité. En effet, il pourrait être possible de manipuler le client pour ajouter des clients sans vérifier l'unicité du pseudo. Comme mentionné ci-dessus, le client décide lui-même si le pseudo est accepté ou non.
    - Dans un scénario réel i.e lors du déploiment, le serveur sera tourné sur une machine de confiance, mais le programme client sera donné aux utilisateurs. Dans ce cas, il n'est pas possible de faire confiance au client pour vérifier l'unicité du pseudo.
    - De ce fait, toutes les vérifications, y compris l'unicité du pseudo, doivent être faites par le serveur.
  
## Conclusion

Pour l'instant, l'application fonctionne correctement. Les clients peuvent se connecter au serveur, envoyer et recevoir des messages. Le serveur gère les connexions des clients, les pseudos, les messages et les déconnexions. Cependant, il reste encore des améliorations à apporter, notamment en terme de gestion des erreurs et exceptions, de l'interface de ligne de commande etc.

## Auteurs

- [Nam Khanh Nguyen](mailto:nam-khanh.nguyen@etu.utc.fr)
- [Adhavane Moudougannane](mailto:adhavane.moudougannane@etu.utc.fr)

Réalisé dans le cadre de l'UV SR03 : Architecture des applications internet - Université de Technologie de Compiègne.
