package fr.utc.sr03.chatapp.server;

import java.net.*;
import java.io.*;
import java.util.*;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * The `Server` class is a chat server that listens for incoming connections
 * from clients and manages the communication between them.
 * 
 * It provides methods to start and stop the server, manage server threads, and handle
 * client connections.
 * 
 * The server is multithreaded, allowing multiple clients to connect and communicate
 * simultaneously.
 * 
 * @param PORT The port number on which the server listens for incoming connections.
 * @param serverSocket The server socket used to accept client connections.
 * @param serverThreads A set of server threads representing connected clients.
 * @param serverThreadsByUsername A map of server threads indexed by client usernames.
 * @param isClosed A flag indicating whether the server is closed or not.
 * @param shutdownHook A thread that is executed when the server is shut down.
 */
public class Server
{
    private final int PORT;
    private ServerSocket serverSocket;
    private HashSet<ServerThread> serverThreads = new HashSet<ServerThread>();
    private HashMap<String, ServerThread> serverThreadsByUsername = new HashMap<String, ServerThread>();

    private volatile boolean isClosed = false;
    private Thread shutdownHook;

    public Server(int port) throws ChatAppException
    {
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
            public void run()
            {
                closeServer();

                System.out.println("\n\nMerci d'avoir utilisé notre application !");
                System.out.println("À bientôt !");
            }
        };
        Runtime.getRuntime().addShutdownHook(shutdownHook);
    }

    public int getPort()
    {
        return PORT;
    }

    public ServerSocket getServerSocket()
    {
        return serverSocket;
    }

    public void setServerSocket(ServerSocket serverSocket)
    {
        this.serverSocket = serverSocket;
    }

    public void closeServerSocket()
    {
        System.out.println("[*] Fermeture du socket serveur...");
        try {
            serverSocket.close();
            System.out.println("[o] Socket serveur fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du socket serveur.");
        }
    }

    public HashSet<ServerThread> getServerThreads()
    {
        return serverThreads;
    }

    public void addServerThread(ServerThread serverThread)
    {
        serverThreads.add(serverThread);
        System.out.println("[o] Nouveau thread serveur ajouté pour le client "
                + serverThread.getClientSocket().getInetAddress().getHostAddress() + ":"
                + serverThread.getClientSocket().getPort());
    }

    public void removeServerThread(ServerThread serverThread)
    {
        serverThreads.remove(serverThread);
        System.out.println("[o] Thread serveur retiré pour le client "
                + serverThread.getClientSocket().getInetAddress().getHostAddress() + ":"
                + serverThread.getClientSocket().getPort());
    }

    public void closeServerThreads()
    {
        if (serverThreads.isEmpty()) return;

        System.out.println("[*] Fermeture des connexions clients...");
        for (ServerThread serverThread : serverThreads) {
            serverThread.closeServerThread();
            removeServerThread(serverThread);
        }
        System.out.println("[o] Connexions clients fermées avec succès.");
    }

    public HashMap<String, ServerThread> getServerThreadsByUsername()
    {
        return serverThreadsByUsername;
    }

    public void addServerThreadByUsername(String username, ServerThread serverThread)
    {
        serverThreadsByUsername.put(username, serverThread);
        System.out.println("[o] Association du thread serveur avec le nom d'utilisateur: "
                + username);
    }

    public void removeServerThreadByUsername(String username)
    {
        // No need to check if the username is in the map
        // because the remove method does nothing if the key is not present.
        serverThreadsByUsername.remove(username);
        System.out.println("[o] Dissociation du thread serveur avec le nom d'utilisateur: "
                + username);
    }

    public String findUsernameByServerThread(ServerThread serverThread)
    {
        for (Map.Entry<String, ServerThread> entry : serverThreadsByUsername.entrySet()) {
            if (entry.getValue().equals(serverThread)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public void removeServerThreadByUsername(ServerThread serverThread)
    {
        String username = findUsernameByServerThread(serverThread);
        if (username != null) {
            removeServerThreadByUsername(username);
        }
    }

    public Set<String> getConnectedUsernames()
    {
        return serverThreadsByUsername.keySet();
    }

    public boolean isUsernameTaken(String username)
    {
        for (String connectedUsername : getConnectedUsernames()) {
            if (connectedUsername.equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
        // return serverThreadsByUsername.containsKey(username);
    }

    public synchronized boolean isClosed()
    {
        return isClosed;
    }

    public synchronized void setClosed(boolean closed)
    {
        isClosed = closed;
    }

    public Thread getShutdownHook()
    {
        return shutdownHook;
    }

    public void setShutdownHook(Thread shutdownHook)
    {
        this.shutdownHook = shutdownHook;
    }

    public void broadcastMessage(String message) throws ChatAppException
    {
        for (ServerThread serverThread : serverThreads) {
            serverThread.sendMessage(message);
        }
    }

    public void broadcastMessage(String message, ServerThread sender) throws ChatAppException
    {
        for (ServerThread serverThread : serverThreads) {
            if (!serverThread.equals(sender)) {
                serverThread.sendMessage(message);
            }
        }
    }

    public void runServer() throws ChatAppException
    {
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

    public void closeServer()
    {
        isClosed = true;

        System.out.println("[*] Arrêt du serveur...");
        closeServerThreads();
        closeServerSocket();
        System.out.println("[o] Serveur arrêté avec succès.");
    }

    private static void printTitle()
    {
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

    public static void main(String[] args)
    {
        if (args.length < 1)
        {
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
        if (port < 0 || port > 65535)
        {
            System.out.println("Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            System.exit(1);
        }

        printTitle();

        try {
            Server server = new Server(port);
            server.runServer();
            if (!server.isClosed())
            {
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
