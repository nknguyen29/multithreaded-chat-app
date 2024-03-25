package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;
import java.util.Scanner;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * The `Client` class establishes a connection with the server, 
 * sends and receives messages using the `MessageSender` and `MessageReceiver` threads,
 * and send the client's username to the server for validation.
 * 
 * @param HOST the hostname of the server
 * @param PORT the port number of the server
 * @param clientSocket the client's socket
 * @param messageReceiver the message receiver thread
 * @param messageSender the message sender thread
 * @param username the client's username
 * @param scanner the scanner ²to read user input
 * @param isClosed the flag to indicate if the client is closed
 */
public class Client 
{
    private final String HOST;
    private final int PORT;
    private Socket clientSocket;
    private MessageReceiver messageReceiver;
    private MessageSender messageSender;
    private String username;

    Scanner scanner = new Scanner(System.in);

    // Flag to indicate if the client is closed
    // This is used to stop the messageReceiver and messageSender threads
    private volatile boolean isClosed = false;

    public Client(String host, int port) throws ChatAppException
    {
        HOST = host;
        PORT = port;

        isClosed = false;

        try {
            clientSocket = new Socket(HOST, PORT);
            System.out.println("[o] Connexion établie avec succès.");
        } catch (UnknownHostException e) {
            throw new ChatAppException("[!] Connexion impossible: hôte " + HOST + " inconnu.");
        } catch (ConnectException e) {
            throw new ChatAppException(
                    "[!] Connexion impossible: le serveur " + HOST + " sur le port " + PORT + " est injoignable.");
        } catch (SecurityException e) {
            throw new ChatAppException("[!] Connexion impossible: le port " + PORT + " est protégé par un pare-feu.");
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la connexion au serveur.");
        }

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
            System.out.println("[!] Erreur lors de la fermeture du socket client");
            System.out.println("    Attention: fuite mémoire potentielle.");
        }
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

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
        // Keep asking for a username until it's accepted

        System.out.println("\n[o] Nom d'utilisateur validé: " + username);
        System.out.println();
    }

    public synchronized boolean isClosed()
    {
        return isClosed;
    }

    public synchronized void setClosed(boolean closed)
    {
        isClosed = closed;
    }

    public void runClient() throws ChatAppException
    {
        System.out.println("[o] Connecté au serveur " + HOST + " sur le port " + PORT + ".");
        replyUsername();
        messageReceiver.start();
        messageSender.start();
    }

    public synchronized void closeClient()
    {
        isClosed = true;

        System.out.println("[*] Déconnexion du serveur...");
        messageReceiver.closeMessageReceiver();
        messageSender.closeMessageSender();
        closeClientSocket();
        System.out.println("[o] Déconnecté du serveur.");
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

        String client = "█▀▀ █░░ █ █▀▀ █▄░█ ▀█▀ - Client\n"
                      + "█▄▄ █▄▄ █ █▄▄ █░▀█ ░█░ - de Chat";

        System.out.println("\n" + title);
        System.out.println("\n" + authors);
        System.out.println(date);
        System.out.println("\n" + course);
        System.out.println(university);
        System.out.println("\n\n" + client);
        System.out.println();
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

        printTitle();

        try {
            Client client = new Client(host, port);
            if (client.getClientSocket() != null)
            {
                client.runClient();
                // Wait for the messageReceiver and messageSender threads to finish
                while (!client.isClosed()
                        && client.messageReceiver.isAlive()
                        && client.messageSender.isAlive()) {
                }
            }
            if (!client.isClosed()) client.closeClient();
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n\nMerci d'avoir utilisé notre application !");
        System.out.println("À bientôt !");
        System.exit(0);
    }
}
