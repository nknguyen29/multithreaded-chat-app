package fr.utc.sr03.chatapp.server;

import java.net.*;
import java.io.*;
import java.util.*;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * La classe `Server` représente un serveur qui accepte les connexions de
 * clients en utilisant un socket.
 * Elle crée un socket serveur pour écouter les connexions entrantes des clients
 * et crée un thread `ServerThread` pour chaque client connecté.
 * 
 * @see ServerThread
 */
public class Server {
    /**
     * Le port sur lequel le serveur écoute les connexions entrantes.
     */
    private final int PORT;

    /**
     * Le socket serveur utilisé pour écouter les connexions entrantes des clients.
     */
    private ServerSocket serverSocket;

    /**
     * La liste des threads serveur associés à chaque client connecté.
     * Cette liste est utilisée pour envoyer des messages à tous les clients.
     */
    private HashSet<ServerThread> serverThreads = new HashSet<ServerThread>();

    /**
     * La table de hachage qui associe les noms d'utilisateur aux threads serveur.
     * Cette table est utilisée pour envoyer des messages à un client spécifique.
     */
    private HashMap<String, ServerThread> serverThreadsByUsername = new HashMap<String, ServerThread>();

    /**
     * Drapeau (flag) pour indiquer si le serveur est fermé.
     * Cela est utilisé pour arrêter les threads `serverThreads`.
     */
    private volatile boolean isClosed = false;

    /**
     * Le hook de fermeture utilisé pour arrêter le serveur proprement.
     */
    private Thread shutdownHook;

    /**
     * Construit un nouveau serveur qui écoute les connexions entrantes sur le port
     * spécifié.
     * 
     * @param port le port sur lequel le serveur écoute les connexions entrantes
     * @throws ChatAppException si une erreur survient lors de la création du socket
     *                          serveur
     */
    public Server(int port) throws ChatAppException {
        System.out.println("[*] Initialisation du serveur...");

        PORT = port;

        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("[o] Serveur initialisé avec succès sur le port " + PORT);
        } catch (BindException e) {
            throw new ChatAppException(
                    "[!] Accès refusé: le port " + PORT + " est déjà utilisé par un autre processus.");
        } catch (SecurityException e) {
            throw new ChatAppException("[!] Accès refusé: le port " + PORT + " est protégé par un pare-feu.");
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la création du serveur.");
        }

        isClosed = false;
        shutdownHook = new Thread() {
            public void run() {
                closeServer();

                System.out.println("\n\nMerci d'avoir utilisé notre application !");
                System.out.println("À bientôt !");
            }
        };
        Runtime.getRuntime().addShutdownHook(shutdownHook);
    }

    /**
     * Retourne le port sur lequel le serveur écoute les connexions entrantes.
     * 
     * @return le port sur lequel le serveur écoute les connexions entrantes
     */
    public int getPort() {
        return PORT;
    }

    /**
     * Retourne le socket serveur utilisé pour écouter les connexions entrantes des
     * clients.
     * 
     * @return le socket serveur utilisé pour écouter les connexions entrantes des
     *         clients
     */
    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    /**
     * Modifie le socket serveur utilisé pour écouter les connexions entrantes des
     * clients.
     * 
     * @param serverSocket le nouveau socket serveur utilisé pour écouter les
     *                     connexions entrantes des clients
     */
    public void setServerSocket(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
    }

    /**
     * Ferme le socket serveur utilisé pour écouter les connexions entrantes des
     * clients.
     */
    public void closeServerSocket() {
        System.out.println("[*] Fermeture du socket serveur...");
        try {
            serverSocket.close();
            System.out.println("[o] Socket serveur fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du socket serveur.");
        }
    }

    /**
     * Retourne la liste des threads serveur associés à chaque client connecté.
     * 
     * @return la liste des threads serveur associés à chaque client connecté
     */
    public HashSet<ServerThread> getServerThreads() {
        return serverThreads;
    }

    /**
     * Ajoute un thread serveur à la liste des threads serveur associés à chaque
     * client connecté.
     * 
     * @param serverThread le thread serveur à ajouter
     */
    public void addServerThread(ServerThread serverThread) {
        serverThreads.add(serverThread);
        System.out.println("[o] Nouveau thread serveur ajouté pour le client "
                + serverThread.getClientSocket().getInetAddress().getHostAddress() + ":"
                + serverThread.getClientSocket().getPort());
    }

    /**
     * Retire un thread serveur de la liste des threads serveur associés à chaque
     * client connecté.
     * 
     * @param serverThread le thread serveur à retirer
     */
    public void removeServerThread(ServerThread serverThread) {
        serverThreads.remove(serverThread);
        System.out.println("[o] Thread serveur retiré pour le client "
                + serverThread.getClientSocket().getInetAddress().getHostAddress() + ":"
                + serverThread.getClientSocket().getPort());
    }

    /**
     * Ferme tous les threads serveur associés à chaque client connecté.
     */
    public void closeServerThreads() {
        if (serverThreads.isEmpty())
            return;

        System.out.println("[*] Fermeture des connexions clients...");
        for (ServerThread serverThread : serverThreads) {
            serverThread.closeServerThread();
            removeServerThread(serverThread);
        }
        System.out.println("[o] Connexions clients fermées avec succès.");
    }

    /**
     * Retourne la table de hachage qui associe les noms d'utilisateur aux threads
     * serveur.
     * 
     * @return la table de hachage qui associe les noms d'utilisateur aux threads
     *         serveur
     */
    public HashMap<String, ServerThread> getServerThreadsByUsername() {
        return serverThreadsByUsername;
    }

    /**
     * Associe un thread serveur à un nom d'utilisateur.
     * 
     * @param username     le nom d'utilisateur
     * @param serverThread le thread serveur à associer
     */
    public void addServerThreadByUsername(String username, ServerThread serverThread) {
        serverThreadsByUsername.put(username, serverThread);
        System.out.println("[o] Association du thread serveur avec le nom d'utilisateur: "
                + username);
    }

    /**
     * Retire un thread serveur associé à un nom d'utilisateur.
     * 
     * @param username le nom d'utilisateur
     */
    public void removeServerThreadByUsername(String username) {
        // No need to check if the username is in the map
        // because the remove method does nothing if the key is not present.
        serverThreadsByUsername.remove(username);
        System.out.println("[o] Dissociation du thread serveur avec le nom d'utilisateur: "
                + username);
    }

    /**
     * Retourne le nom d'utilisateur associé à un thread serveur.
     * 
     * @param serverThread le thread serveur
     * @return le nom d'utilisateur associé au thread serveur
     */
    public String findUsernameByServerThread(ServerThread serverThread) {
        for (Map.Entry<String, ServerThread> entry : serverThreadsByUsername.entrySet()) {
            if (entry.getValue().equals(serverThread)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Retire un thread serveur associé à un nom d'utilisateur.
     * 
     * @param username le nom d'utilisateur
     */
    public void removeServerThreadByUsername(ServerThread serverThread) {
        String username = findUsernameByServerThread(serverThread);
        if (username != null) {
            removeServerThreadByUsername(username);
        }
    }

    /**
     * Retourne l'ensemble des noms d'utilisateur des clients connectés.
     * 
     * @return l'ensemble des noms d'utilisateur des clients connectés
     */
    public Set<String> getConnectedUsernames() {
        return serverThreadsByUsername.keySet();
    }

    /**
     * Retourne `true` si le nom d'utilisateur est déjà pris par un client connecté.
     * 
     * @param username le nom d'utilisateur
     * @return `true` si le nom d'utilisateur est déjà pris par un client connecté,
     *         `false` sinon
     */
    public boolean isUsernameTaken(String username) {
        for (String connectedUsername : getConnectedUsernames()) {
            if (connectedUsername.equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
        // return serverThreadsByUsername.containsKey(username);
    }

    /**
     * Retourne `true` si le serveur est fermé.
     * 
     * @return `true` si le serveur est fermé, `false` sinon
     */
    public synchronized boolean isClosed() {
        return isClosed;
    }

    /**
     * Modifie le drapeau (flag) indiquant si le serveur est fermé.
     * 
     * @param closed le nouveau drapeau (flag) indiquant si le serveur est fermé
     */
    public synchronized void setClosed(boolean closed) {
        isClosed = closed;
    }

    /**
     * Retourne le hook de fermeture utilisé pour arrêter le serveur proprement.
     * 
     * @return le hook de fermeture utilisé pour arrêter le serveur proprement
     */
    public Thread getShutdownHook() {
        return shutdownHook;
    }

    /**
     * Modifie le hook de fermeture utilisé pour arrêter le serveur proprement.
     * 
     * @param shutdownHook le nouveau hook de fermeture utilisé pour arrêter le
     *                     serveur proprement
     */
    public void setShutdownHook(Thread shutdownHook) {
        this.shutdownHook = shutdownHook;
    }

    /**
     * Envoie un message à tous les clients connectés.
     * 
     * @param message le message à envoyer à tous les clients connectés
     * @throws ChatAppException si une erreur survient lors de l'envoi du message
     */
    public void broadcastMessage(String message) throws ChatAppException {
        // Send only to the clients with a username.
        for (String username : serverThreadsByUsername.keySet()) {
            serverThreadsByUsername.get(username).sendMessage(message);
        }
    }

    /**
     * Envoie un message à tous les clients connectés, sauf à l'expéditeur.
     * 
     * @param message le message à envoyer à tous les clients connectés, sauf à
     *                l'expéditeur
     * @param sender  le thread serveur de l'expéditeur
     * @throws ChatAppException si une erreur survient lors de l'envoi du message
     */
    public void broadcastMessage(String message, ServerThread sender) throws ChatAppException {
        // Send the message to all clients except the sender.
        for (String username : serverThreadsByUsername.keySet()) {
            if (!serverThreadsByUsername.get(username).equals(sender)) {
                serverThreadsByUsername.get(username).sendMessage(message);
            }
        }
    }

    /**
     * Envoie un message à un client spécifique.
     * 
     * @param message  le message à envoyer au client spécifique
     * @param username le nom d'utilisateur du client spécifique
     * @throws ChatAppException si une erreur survient lors de l'envoi du message
     */
    public void runServer() throws ChatAppException {
        try {
            System.out.println("[o] Serveur en écoute sur le port " + PORT
                    + " à l'adresse " + InetAddress.getLocalHost().getHostAddress());
            System.out.println("[>] Appuyez sur Ctrl + C pour arrêter le serveur.");
            System.out.println("[*] En attente de connexions...");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[o] Connexion établie avec " + socket.getInetAddress().getHostAddress() + ":"
                        + socket.getPort());

                ServerThread serverThread = new ServerThread(this, socket);
                addServerThread(serverThread);
                serverThread.start();
            }
        } catch (UnknownHostException e) {
            throw new ChatAppException("[!] Erreur lors de la récupération de l'adresse IP de la machine hôte.");
        } catch (IOException e) {
            if (!isClosed()) {
                throw new ChatAppException("[!] Erreur lors de l'écoute sur le port " + PORT);
            }
        }
    }

    /**
     * Ferme le serveur proprement.
     */
    public void closeServer() {
        isClosed = true;

        System.out.println("[*] Arrêt du serveur...");
        closeServerThreads();
        closeServerSocket();
        System.out.println("[o] Serveur arrêté avec succès.");
    }

    /**
     * Affiche le titre de l'application.
     */
    private static void printTitle() {
        String title = "▒█▀▀▀█ ▒█▀▀█ █▀▀█ █▀▀█ - Application Client-Serveur\n"
                + "░▀▀▀▄▄ ▒█▄▄▀ █▄▀█ ░░▀▄ - de Chat Multithreaded\n"
                + "▒█▄▄▄█ ▒█░▒█ █▄▄█ █▄▄█ - avec des Sockets en Java";

        String authors = "MOUDOUGANNANE Adhavane, NGUYEN Nam Khanh";
        String date = "2024-03-25";

        String course = "SR03 - Architecture des applications internet";
        String university = "Université de Technologie de Compiègne (UTC)";

        String server = "█▀ █▀▀ █▀█ █░█ █▀▀ █░█ █▀█ - Serveur\n"
                + "▄█ ██▄ █▀▄ ▀▄▀ ██▄ █▄█ █▀▄ - de Chat";

        System.out.println("\n" + title);
        System.out.println("\n" + authors);
        System.out.println(date);
        System.out.println("\n" + course);
        System.out.println(university);
        System.out.println("\n\n" + server);
        System.out.println();
    }

    /**
     * Le point d'entrée de l'application serveur.
     * 
     * @param args les arguments de la ligne de commande
     *             - args[0]: le port sur lequel le serveur écoute les connexions
     *             entrantes
     */
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java Server <port>");

            // The argument serves as a status code;
            // by convention, a nonzero status code indicates abnormal termination.
            System.exit(1);
        }

        int port = 0;
        try {
            port = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("Argument invalide: l'argument <port> doit être un entier.");
            System.exit(1);
        }
        if (port < 0 || port > 65535) {
            System.out.println("Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            System.exit(1);
        }

        printTitle();

        try {
            Server server = new Server(port);
            server.runServer();
            if (!server.isClosed()) {
                server.closeServer();

                System.out.println("\n\nMerci d'avoir utilisé notre application !");
                System.out.println("À bientôt !");
                System.exit(0);
            }

            while (server.getShutdownHook().isAlive()) {
                // Wait for the shutdown hook to finish.
            }
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());

            System.out.println("\n\nMerci d'avoir utilisé notre application !");
            System.out.println("À bientôt !");
            System.exit(0);
        }
    }
}
