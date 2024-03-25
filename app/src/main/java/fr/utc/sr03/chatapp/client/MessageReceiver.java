package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * The MessageReceiver class is a thread that receives messages from the server
 * for a client.
 * It reads messages from the input stream and prints them to the console.
 */
public class MessageReceiver extends Thread {
    /**
     * The client that this message receiver is associated with.
     */
    private final Client CLIENT;

    /**
     * The input stream used to read messages from the server.
     */
    private DataInputStream in;

    /**
     * Constructs a new MessageReceiver for the specified client.
     * 
     * @param client the client to receive messages for
     * @throws ChatAppException if an error occurs while creating the input stream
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
     * Returns the client that this message receiver is associated with.
     * 
     * @return the client
     */
    public Client getClient() {
        return CLIENT;
    }

    /**
     * Returns the input stream used to read messages from the server.
     * 
     * @return the input stream
     */
    public DataInputStream getIn() {
        return in;
    }

    /**
     * Sets the input stream used to read messages from the server.
     * 
     * @param in the input stream
     */
    public void setIn(DataInputStream in) {
        this.in = in;
    }

    /**
     * Closes the input stream used to read messages from the server.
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
     * Closes the message receiver thread.
     */
    public void closeMessageReceiver() {
        System.out.println("[*] Fermeture du thread récepteur de messages...");
        closeIn();
        System.out.println("[o] Thread récepteur de messages fermé avec succès.");
    }

    /**
     * Receives a message from the server.
     * 
     * @return the message received
     * @throws ChatAppException if an error occurs while receiving the message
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
     * Receives a status from the server.
     * 
     * @return the status received
     * @throws ChatAppException if an error occurs while receiving the status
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
     * The run method of the message receiver thread.
     * It receives messages from the server and prints them to the console.
     */
    @Override
    public void run() {
        String message = "";
        try {
            do {
                message = receiveMessage();

                System.out.println("\033[2K\r" + message);
                System.out.print("[ " + CLIENT.getUsername() + " ] ");
            } while (true);
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());
            CLIENT.closeClient();
        }
    }
}
