package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;
import java.util.Scanner;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * La classe `Client` représente un client qui se connecte à un serveur en
 * utilisant un socket.
 * Elle crée une connexion de socket au serveur et démarre deux threads: un
 * thread `MessageReceiver`
 * pour recevoir des messages du serveur, et un thread `MessageSender` pour
 * envoyer des messages au serveur.
 * 
 * @see MessageReceiver
 * @see MessageSender
 */
public class Client {
    /**
     * Le nom de l'hôte du serveur auquel se connecter.
     */
    private final String HOST;

    /**
     * Le port du serveur auquel se connecter.
     */
    private final int PORT;

    /**
     * Le socket client utilisé pour se connecter au serveur.
     */
    private Socket clientSocket;

    /**
     * Le thread `MessageReceiver` qui reçoit les messages du serveur.
     */
    private MessageReceiver messageReceiver;

    /**
     * Le thread `MessageSender` qui envoie des messages au serveur.
     */
    private MessageSender messageSender;

    /**
     * Le nom d'utilisateur du client.
     */
    private String username;

    /**
     * Le scanner utilisé pour lire l'entrée depuis la console.
     */
    Scanner scanner = new Scanner(System.in);

    /**
     * Drapeau (flag) pour indiquer si le client est fermé.
     * Cela est utilisé pour arrêter les threads `messageReceiver` et
     * `messageSender`.
     */
    private volatile boolean isClosed = false;

    /**
     * Crée un nouveau client avec l'hôte et le port spécifiés.
     *
     * @param host L'hôte du serveur auquel se connecter.
     * @param port Le port du serveur auquel se connecter.
     * @throws ChatAppException Si une erreur se produit lors de la connexion au
     *                          serveur.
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
     * Retourne le nom de l'hôte du serveur auquel se connecter.
     * 
     * @return Le nom de l'hôte du serveur auquel se connecter.
     */
    public String getHost() {
        return HOST;
    }

    /**
     * Retourne le port du serveur auquel se connecter.
     * 
     * @return Le port du serveur auquel se connecter.
     */
    public int getPort() {
        return PORT;
    }

    /**
     * Retourne le socket client utilisé pour se connecter au serveur.
     * 
     * @return Le socket client utilisé pour se connecter au serveur.
     */
    public Socket getClientSocket() {
        return clientSocket;
    }

    /**
     * Définit le socket client utilisé pour se connecter au serveur.
     * 
     * @param clientSocket Le socket client utilisé pour se connecter au serveur.
     */
    public void setClientSocket(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    /**
     * Ferme le socket client.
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
     * Retourne le nom d'utilisateur du client.
     * 
     * @return Le nom d'utilisateur du client.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Définit le nom d'utilisateur du client.
     * 
     * @param username Le nom d'utilisateur du client.
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Envoie le nom d'utilisateur au serveur et attend la validation du nom
     * d'utilisateur.
     * 
     * @throws ChatAppException Si une erreur se produit lors de la réception ou de
     *                          l'envoi de messages.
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
     * Retourne le drapeau (flag) indiquant si le client est fermé.
     * 
     * @return `true` si le client est fermé, `false` sinon.
     */
    public synchronized boolean isClosed() {
        return isClosed;
    }

    /**
     * Définit le drapeau (flag) indiquant si le client est fermé.
     * 
     * @param closed `true` si le client est fermé, `false` sinon.
     */
    public synchronized void setClosed(boolean closed) {
        isClosed = closed;
    }

    /**
     * Exécute le client en démarrant les threads `messageReceiver` et
     * `messageSender`.
     * 
     * @throws ChatAppException Si une erreur se produit lors de l'exécution du
     *                          client.
     */
    public void runClient() throws ChatAppException {
        System.out.println("[o] Connecté au serveur " + HOST + " sur le port " + PORT + ".");
        replyUsername();
        System.out.println("[o] Tapez 'exit' pour quitter le chat.");
        System.out.println("    Tapez '!help' ou '!h' pour afficher les commandes disponibles.\n");
        messageReceiver.start();
        messageSender.start();
    }

    /**
     * Ferme le client en arrêtant les threads `messageReceiver` et `messageSender`,
     * et en fermant le socket client.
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
     * Le point d'entrée de l'application client.
     * 
     * @param args Les arguments de la ligne de commande: <host> <port>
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
