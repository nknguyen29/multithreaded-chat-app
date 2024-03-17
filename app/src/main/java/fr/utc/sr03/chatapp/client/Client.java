package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;
import java.util.*;

public class Client 
{
    private final String HOST;
    private final int PORT;
    private Socket clientSocket;
    private MessageReceiver messageReceiver;
    private MessageSender messageSender;
    private String userName;

    public Client(String host, int port)
    {
        HOST = host;
        PORT = port;

        try {
            clientSocket = new Socket(HOST, PORT);
        } catch (UnknownHostException e) {
            System.out.println("Hôte inconnu: " + HOST);
        } catch (ConnectException e) {
            System.out.println("Connexion refusée: le serveur " + HOST + " sur le port " + PORT + " n'est pas accessible.");
        } catch (SecurityException e) {
            System.out.println("Accès refusé: le port " + PORT + " est protégé par un pare-feu.");
        } catch (IOException e) {
            System.out.println("Erreur lors de la connexion au serveur: " + e.getMessage());
        }

        userName = "Anonyme" + (int)(Math.random() * 1000);

        messageReceiver = new MessageReceiver(this);
        messageSender = new MessageSender(this);
    }

    public String getHost()
    {
        return HOST;
    }

    public int getPort()
    {
        return PORT;
    }

    public Socket getClientSocket()
    {
        return clientSocket;
    }

    public void setClientSocket(Socket clientSocket)
    {
        this.clientSocket = clientSocket;
    }

    public void closeClientSocket()
    {
        try {
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {
            System.out.println("Erreur lors de la fermeture du client: " + e.getMessage());
            System.out.println("Attention: fuite mémoire potentielle.");
        }
    }

    public void closeClient()
    {
        messageReceiver.closeMessageReceiver();
        messageSender.closeMessageSender();
        closeClientSocket();
    }

    public String getUserName()
    {
        return userName;
    }

    public void runClient()
    {
        System.out.println("Connecté au serveur " + HOST + " sur le port " + PORT);

        messageReceiver.start();
        messageSender.start();
    }

    public static void main(String[] args)
    {
        if (args.length < 2)
        {
            System.out.println("Usage: java Client <host> <port>");
            System.exit(1);
        }

        String host = args[0];
        int port = 0;

        try {
            port = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.out.println("Argument invalide: l'argument <port> doit être un entier.");
            System.exit(1);
        }
        if (port < 0 || port > 65535)
        {
            System.out.println("Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            System.exit(1);
        }

        new Client(host, port).runClient();
    }
}
