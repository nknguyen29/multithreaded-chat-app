package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;
import java.util.Scanner;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * The `Client` class represents a client that connects to a server using a
 * socket.
 * It creates a socket connection to the server and starts two threads: a
 * `MessageReceiver` thread
 * to receive messages from the server, and a `MessageSender` thread to send
 * messages to the server.
 * 
 * @see MessageReceiver
 * @see MessageSender
 */
public class Client {
    /**
     * The host and port of the server to connect to.
     */
    private final String HOST;

    /**
     * The port of the server to connect to.
     */
    private final int PORT;

    /**
     * The client socket used to connect to the server.
     */
    private Socket clientSocket;

    /**
     * The `MessageReceiver` thread that receives messages from the server.
     */
    private MessageReceiver messageReceiver;

    /**
     * The `MessageSender` thread that sends messages to the server.
     */
    private MessageSender messageSender;

    /**
     * The username of the client.
     */
    private String username;

    /**
     * The scanner used to read input from the console.
     */
    Scanner scanner = new Scanner(System.in);

    /**
     * Flag to indicate if the client is closed.
     * This is used to stop the `messageReceiver` and `messageSender` threads.
     */
    private volatile boolean isClosed = false;

    /**
     * Creates a new client with the specified host and port.
     * 
     * @param host The host of the server to connect to.
     * @param port The port of the server to connect to.
     * @throws ChatAppException If an error occurs while creating the client.
     */
    public Client(String host, int port) throws ChatAppException {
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

    /**
     * Returns the host of the server to connect to.
     * 
     * @return The host of the server to connect to.
     */
    public String getHost() {
        return HOST;
    }

    /**
     * Returns the port of the server to connect to.
     * 
     * @return The port of the server to connect to.
     */
    public int getPort() {
        return PORT;
    }

    /**
     * Returns the client socket used to connect to the server.
     * 
     * @return The client socket used to connect to the server.
     */
    public Socket getClientSocket() {
        return clientSocket;
    }

    /**
     * Sets the client socket used to connect to the server.
     * 
     * @param clientSocket The client socket used to connect to the server.
     */
    public void setClientSocket(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    /**
     * Closes the client socket used to connect to the server.
     */
    public void closeClientSocket() {
        try {
            if (clientSocket != null)
                clientSocket.close();
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du socket client");
            System.out.println("    Attention: fuite mémoire potentielle.");
        }
    }

    /**
     * Returns the `MessageReceiver` thread that receives messages from the server.
     * 
     * @return The `MessageReceiver` thread that receives messages from the server.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username of the client.
     * 
     * @param username The username of the client.
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the `MessageReceiver` thread that receives messages from the server.
     * 
     * @return The `MessageReceiver` thread that receives messages from the server.
     */
    public void replyUsername() throws ChatAppException {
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

    /**
     * Returns the `MessageReceiver` thread that receives messages from the server.
     * 
     * @return The `MessageReceiver` thread that receives messages from the server.
     */
    public synchronized boolean isClosed() {
        return isClosed;
    }

    /**
     * Sets the flag to indicate if the client is closed.
     * 
     * @param closed The flag to indicate if the client is closed.
     */
    public synchronized void setClosed(boolean closed) {
        isClosed = closed;
    }

    /**
     * Runs the client by starting the `messageReceiver` and `messageSender`
     * threads.
     * 
     * @throws ChatAppException If an error occurs while running the client.
     */
    public void runClient() throws ChatAppException {
        System.out.println("[o] Connecté au serveur " + HOST + " sur le port " + PORT + ".");
        replyUsername();
        messageReceiver.start();
        messageSender.start();
    }

    /**
     * Closes the client by stopping the `messageReceiver` and `messageSender`
     * threads,
     * and closing the client socket.
     */
    public synchronized void closeClient() {
        isClosed = true;

        System.out.println("[*] Déconnexion du serveur...");
        messageReceiver.closeMessageReceiver();
        messageSender.closeMessageSender();
        closeClientSocket();
        System.out.println("[o] Déconnecté du serveur.");
    }

    /**
     * Prints the title of the application.
     */
    private static void printTitle() {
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

    /**
     * The main method that runs the client application.
     * 
     * @param args The command-line arguments: host and port of the server.
     */
    public static void main(String[] args) {
        if (args.length < 2) {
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
        if (port < 0 || port > 65535) {
            System.out.println("Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            System.exit(1);
        }

        printTitle();

        try {
            Client client = new Client(host, port);
            if (client.getClientSocket() != null) {
                client.runClient();
                // Wait for the messageReceiver and messageSender threads to finish
                while (!client.isClosed()
                        && client.messageReceiver.isAlive()
                        && client.messageSender.isAlive()) {
                }
            }
            if (!client.isClosed())
                client.closeClient();
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n\nMerci d'avoir utilisé notre application !");
        System.out.println("À bientôt !");
        System.exit(0);
    }
}
