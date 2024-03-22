package fr.utc.sr03.chatapp.server;

import java.net.*;
import java.io.*;
import java.util.*;

public class Server
{
    private final int PORT;
    private ServerSocket serverSocket;
    private HashSet<ServerThread> serverThreads = new HashSet<ServerThread>();
    // list of connected clients' usernames
    private HashSet<String> connectedUsernames = new HashSet<String>();

    public Server(int port)
    {
        PORT = port;

        try {
            serverSocket = new ServerSocket(PORT);
        } catch (BindException e) {
            System.out.println("Adresse déjà utilisée: le port " + PORT + " est déjà utilisé par un autre processus.");
        } catch (SecurityException e) {
            System.out.println("Accès refusé: le port " + PORT + " est protégé par un pare-feu.");
        } catch (IOException e) {
            System.out.println("Erreur lors de la création du serveur: " + e.getMessage());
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
        System.out.println("Arrêt du serveur.");
        try {
            serverSocket.close();
        } catch (IOException e) {
            System.out.println("Erreur lors de la fermeture du serveur: " + e.getMessage());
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
        for (ServerThread serverThread : serverThreads) {
            serverThread.closeClient();
            removeServerThread(serverThread);
        }
    }

    public void closeServer()
    {
        closeServerThreads();
        closeServerSocket();
    }

    public void broadcastMessage(String message)
    {
        for (ServerThread serverThread : serverThreads) {
            serverThread.sendMessage(message);
        }
    }

    // handle new user connection
    public int handleNewUser(String username)
    {
        if (connectedUsernames.contains(username))
        {
            return 1; // username already in use
        }
        else if (username.equals("!exit"))
        {
            return 2; // username is a reserved keyword
        }
        else {
            connectedUsernames.add(username); 
            return 0; // username is available
        }
    }

    public int removeUser(String username) 
    {
        if (connectedUsernames.contains(username))
        {
            connectedUsernames.remove(username);
            return 0; // success
        }
        else 
        {
            return 1; // failure
        }
    }
    

    public void runServer()
    {
        try {
            System.out.print("Serveur en écoute sur le port " + PORT);
            System.out.println(" à l'adresse " + serverSocket.getInetAddress().getHostAddress());
            System.out.println("[CTRL+C pour arrêter le serveur]"); // TODO : interface

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Nouvelle connexion: " + socket.getInetAddress().getHostAddress());

                ServerThread serverThread = new ServerThread(this, socket);
                addServerThread(serverThread);
                serverThread.start();
            }
        } catch (IOException e) {
            System.out.println("Erreur lors de l'écoute du serveur: " + e.getMessage());
        } finally {
            closeServer();
        }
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

        new Server(port).runServer();
    }
}
