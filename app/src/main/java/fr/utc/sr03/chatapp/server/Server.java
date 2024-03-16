package fr.utc.sr03.chatapp.server;

import java.net.*;
import java.io.*;
import java.util.logging.*;

public class Server
{
    private static final Logger LOGGER = Logger.getLogger(Server.class.getName());
    private final int PORT;

    public Server(int port)
    {
        PORT = port;
    }

    public int getPort()
    {
        return PORT;
    }

    public void runServer()
    {
        try {
            ServerSocket serverSocket = new ServerSocket(PORT);
            System.out.print("Serveur en écoute sur le port " + PORT);
            System.out.println(" à l'adresse " + serverSocket.getInetAddress().getHostAddress());
            System.out.println("[CTRL+C pour arrêter le serveur]");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Nouvelle connexion: " + socket.getInetAddress().getHostAddress());
                
                ServerThread serverThread = new ServerThread(socket);
                serverThread.start();
            }
        } catch (BindException e) {
            // LOGGER.log(Level.SEVERE, "Adresse déjà utilisée: le port " + PORT + " est déjà utilisé par un autre processus.", e);
            System.out.println("Adresse déjà utilisée: le port " + PORT + " est déjà utilisé par un autre processus.");
        } catch (SecurityException e) {
            // LOGGER.log(Level.SEVERE, "Accès refusé: le port " + PORT + " est protégé par un pare-feu.", e);
            System.out.println("Accès refusé: le port " + PORT + " est protégé par un pare-feu.");
        } catch (IOException e) {
            // LOGGER.log(Level.SEVERE, "Erreur dans le serveur: " + e.getMessage(), e);
            System.out.println("Erreur dans le serveur: " + e.getMessage());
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
            // LOGGER.log(Level.SEVERE, "Argument invalide: l'argument <port> doit être un entier.", e);
            System.exit(1);
        }
        if (port < 0 || port > 65535)
        {
            System.out.println("Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            // LOGGER.log(Level.SEVERE, "Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            System.exit(1);
        }

        new Server(port).runServer();
    }
}
