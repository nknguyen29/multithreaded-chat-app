package fr.utc.sr03.chatapp.server;

import java.net.*;
import java.io.*;
import java.util.*;

public class Server
{
    private final int PORT;
    private ServerSocket serverSocket;
    private HashSet<ServerThread> serverThreads = new HashSet<ServerThread>();
    private HashSet<String> connectedUsernames = new HashSet<String>();

    public Server(int port)
    {
        System.out.println("[*] Initialisation du serveur...");

        PORT = port;

        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("[o] Serveur initialisé avec succès.");
        } catch (BindException e) {
            System.out.println("[!] Accès refusé: le port " + PORT + " est déjà utilisé par un autre processus.");
        } catch (SecurityException e) {
            System.out.println("[!] Accès refusé: le port " + PORT + " est protégé par un pare-feu.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la création du serveur.");
        }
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
    }

    public void removeServerThread(ServerThread serverThread)
    {
        serverThreads.remove(serverThread);
    }

    public void closeServerThreads()
    {
        if (serverThreads.isEmpty()) return;

        System.out.println("[*] Fermeture des connexions clients...");
        for (ServerThread serverThread : serverThreads) {
            serverThread.closeClient();
            removeServerThread(serverThread);
        }
        System.out.println("[o] Connexions clients fermées avec succès.");
    }

    public HashSet<String> getConnectedUsernames()
    {
        return connectedUsernames;
    }

    public void addConnectedUsername(String username)
    {
        connectedUsernames.add(username);
    }

    public void removeConnectedUsername(String username)
    {
        // No need to check if the username is in the set
        // because the remove method does nothing if the element is not present.
        connectedUsernames.remove(username);
    }

    public boolean isUsernameTaken(String username)
    {
        return connectedUsernames.contains(username);
    }

    public void broadcastMessage(String message)
    {
        for (ServerThread serverThread : serverThreads) {
            serverThread.sendMessage(message);
        }
    }

    private void addShutdownHook()
    {
        Runtime.getRuntime().addShutdownHook(new Thread() {
            public void run()
            {
                closeServer();
            }
        });
    }

    public void runServer()
    {
        try {
            System.out.println("[o] Serveur en écoute sur le port " + PORT
                    + " à l'adresse " + InetAddress.getLocalHost().getHostAddress());
            System.out.println("[>] Appuyez sur Ctrl + C pour arrêter le serveur.");
            System.out.println("[*] En attente de connexions...");

            addShutdownHook(); // Fermer le serveur proprement lors de l'arrêt

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Nouvelle connexion: " + socket.getInetAddress().getHostAddress());

                ServerThread serverThread = new ServerThread(this, socket);
                addServerThread(serverThread);
                serverThread.start();
            }
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de l'écoute sur le port " + PORT);
        } finally {
            closeServer();
        }
    }

    public void closeServer()
    {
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

        Server server = new Server(port);

        if (server.getServerSocket() != null) {
            server.runServer();
            server.closeServer();
        }
    }
}
