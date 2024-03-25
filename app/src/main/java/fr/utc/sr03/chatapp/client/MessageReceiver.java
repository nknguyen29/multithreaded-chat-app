package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * La classe `MessageReceiver` est un thread qui reçoit des messages du serveur
 * pour un client.
 * Il lit les messages du flux d'entrée et les affiche dans la console.
 */
public class MessageReceiver extends Thread {
    /**
     * Le client auquel ce récepteur de messages est associé.
     */
    private final Client CLIENT;

    /**
     * Le flux d'entrée utilisé pour lire les messages du serveur.
     */
    private DataInputStream in;

    /**
     * Construit un nouveau récepteur de messages pour le client spécifié.
     * 
     * @param client le client pour lequel ce récepteur de messages est associé
     * @throws ChatAppException si une erreur survient lors de la création du flux
     *                          d'entrée
     */
    public MessageReceiver(Client client) throws ChatAppException {
        CLIENT = client;
        Socket socket = client.getClientSocket();
        try {
            in = new DataInputStream(socket.getInputStream());
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la création du flux d'entrée pour le client "
                    + socket.getInetAddress().getHostAddress() + ":" + socket.getPort());
        }

        setDaemon(true);
    }

    /**
     * Retourne le client associé à ce récepteur de messages.
     * 
     * @return le client associé à ce récepteur de messages
     */
    public Client getClient() {
        return CLIENT;
    }

    /**
     * Retourne le flux d'entrée utilisé pour lire les messages du serveur.
     * 
     * @return le flux d'entrée utilisé pour lire les messages du serveur
     */
    public DataInputStream getIn() {
        return in;
    }

    /**
     * Modifie le flux d'entrée utilisé pour lire les messages du serveur.
     * 
     * @param in le nouveau flux d'entrée utilisé pour lire les messages du serveur
     */
    public void setIn(DataInputStream in) {
        this.in = in;
    }

    /**
     * Ferme le flux d'entrée utilisé pour lire les messages du serveur.
     */
    public void closeIn() {
        System.out.println("[*] Fermeture du flux d'entrée...");
        try {
            if (in != null)
                in.close();
            System.out.println("[o] Flux d'entrée fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du flux d'entrée.");
            System.out.println("    Attention: fuite mémoire potentielle.");
        }
    }

    /**
     * Ferme le récepteur de messages.
     */
    public void closeMessageReceiver() {
        System.out.println("[*] Fermeture du thread récepteur de messages...");
        closeIn();
        System.out.println("[o] Thread récepteur de messages fermé avec succès.");
    }

    /**
     * Lit un message du flux d'entrée.
     * 
     * @return le message lu du flux d'entrée
     * @throws ChatAppException si une erreur survient lors de la lecture du message
     */
    public String receiveMessage() throws ChatAppException {
        try {
            return in.readUTF();
        } catch (SocketException e) {
            if (e.getMessage().equals("Connection reset")) {
                throw new ChatAppException("\033[2K\r[!] Connexion perdue avec le serveur\n"
                        + "    Vérifiez que le serveur est toujours en ligne.");
            } else {
                throw new ChatAppException("[!] Erreur lors de la réception d'un message pour le client "
                        + CLIENT.getHost() + ":" + CLIENT.getPort());
            }
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la réception d'un message pour le client "
                    + CLIENT.getHost() + ":" + CLIENT.getPort());
        }
    }

    /**
     * Lit un statut du flux d'entrée.
     * 
     * @return le statut lu du flux d'entrée
     * @throws ChatAppException si une erreur survient lors de la lecture du statut
     */
    public boolean receiveStatus() throws ChatAppException {
        try {
            return in.readBoolean();
        } catch (IOException e) {
            throw new ChatAppException("Erreur lors de la réception du statut pour le client "
                    + CLIENT.getHost() + ":" + CLIENT.getPort());
        }
    }

    /**
     * Exécute le thread récepteur de messages.
     */
    @Override
    public void run() {
        String message = "";
        try {
            do {
                message = receiveMessage();

                System.out.println("\033[2K\r" + message);
                // System.out.print("[ " + CLIENT.getUsername() + " ] ");
                System.out.print("[>] ");
            } while (true);
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());
            CLIENT.closeClient();
        }
    }
}
