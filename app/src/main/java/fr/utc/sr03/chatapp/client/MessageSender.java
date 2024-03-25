package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;
import java.util.*;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * La classe `MessageSender` est un thread qui envoie des messages au serveur.
 */
public class MessageSender extends Thread {
    /**
     * Le client auquel ce thread émetteur de messages est associé.
     */
    private final Client CLIENT;

    /**
     * Le flux de sortie utilisé pour envoyer des messages au serveur.
     */
    private DataOutputStream out;

    /**
     * Le scanner utilisé pour lire l'entrée depuis la console.
     */
    private Scanner scanner;

    /**
     * Construit un nouveau thread émetteur de messages pour le client spécifié.
     * 
     * @param client le client pour lequel ce thread émetteur de messages est
     *               associé
     * @throws ChatAppException si une erreur survient lors de la création du flux
     *                          de sortie
     */
    public MessageSender(Client client) throws ChatAppException {
        CLIENT = client;
        Socket socket = client.getClientSocket();
        try {
            out = new DataOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la création du flux de sortie pour le client "
                    + socket.getInetAddress().getHostAddress() + ":" + socket.getPort());
        }
        scanner = new Scanner(System.in);

        setDaemon(true);
    }

    /**
     * Retourne le client associé à ce thread émetteur de messages.
     * 
     * @return le client associé à ce thread émetteur de messages
     */
    public Client getClient() {
        return CLIENT;
    }

    /**
     * Retourne le flux de sortie utilisé pour envoyer des messages au serveur.
     * 
     * @return le flux de sortie utilisé pour envoyer des messages au serveur
     */
    public DataOutputStream getOut() {
        return out;
    }

    /**
     * Modifie le flux de sortie utilisé pour envoyer des messages au serveur.
     * 
     * @param out le nouveau flux de sortie utilisé pour envoyer des messages au
     *            serveur
     */
    public void setOut(DataOutputStream out) {
        this.out = out;
    }

    /**
     * Ferme le flux de sortie utilisé pour envoyer des messages au serveur.
     */
    public void closeOut() {
        System.out.println("[*] Fermeture du flux de sortie...");
        try {
            if (out != null)
                out.close();
            System.out.println("[o] Flux de sortie fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du flux de sortie.");
            System.out.println("    Attention: fuite mémoire potentielle.");
        }
    }

    /**
     * Retourne le scanner utilisé pour lire l'entrée depuis la console.
     * 
     * @return le scanner utilisé pour lire l'entrée depuis la console
     */
    public Scanner getScanner() {
        return scanner;
    }

    /**
     * Modifie le scanner utilisé pour lire l'entrée depuis la console.
     * 
     * @param scanner le nouveau scanner utilisé pour lire l'entrée depuis la
     *                console
     */
    public void setScanner(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Ferme le thread émetteur de messages.
     */
    public void closeMessageSender() {
        System.out.println("[*] Fermeture du thread émetteur de messages...");
        closeOut();
        System.out.println("[o] Thread émetteur de messages fermé avec succès.");
    }

    /**
     * Envoie un message au serveur.
     * 
     * @param message le message à envoyer au serveur
     * @throws ChatAppException si une erreur survient lors de l'envoi du message
     */
    public void sendMessage(String message) throws ChatAppException {
        try {
            out.writeUTF(message);
            out.flush();
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de l'envoi du message: <"
                    + message.substring(0, Math.min(10, message.length()))
                    + (message.length() > 10 ? "..." : "")
                    + "> au serveur " + CLIENT.getHost() + ":" + CLIENT.getPort());
        }
    }

    /**
     * Envoie un statut au serveur.
     * 
     * @param status le statut à envoyer au serveur
     * @throws ChatAppException si une erreur survient lors de l'envoi du statut
     */
    public void sendStatus(boolean status) throws ChatAppException {
        try {
            out.writeBoolean(status);
            out.flush();
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de l'envoi du statut: " + status + " au serveur "
                    + CLIENT.getHost() + ":" + CLIENT.getPort());
        }
    }

    /**
     * Exécute le thread émetteur de messages.
     */
    @Override
    public void run() {
        String message = "";
        try {
            do {
                // System.out.print("[ " + CLIENT.getUsername() + " ] ");
                System.out.print("[>] ");

                message = scanner.nextLine();
                if (CLIENT.isClosed()) {
                    System.out.print("\033[F"); // Move cursor up one line
                    break;
                }
                sendMessage(message);
            } while (!message.equals("!exit") && !message.equals("exit"));
        } catch (NoSuchElementException e) {
            if (!CLIENT.isClosed()) {
                System.out.println("\033[F\r[!] Erreur lors de la lecture de l'entrée utilisateur.");
                CLIENT.closeClient();
            }
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());
            CLIENT.closeClient();
        }
    }
}
