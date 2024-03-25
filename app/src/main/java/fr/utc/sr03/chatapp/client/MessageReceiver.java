package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * The MessageReceiver class is a thread that receives messages from the server for a client.
 * It reads messages from the input stream and prints them to the console.
 */
public class MessageReceiver extends Thread
{
    private final Client CLIENT;
    private DataInputStream in;

    public MessageReceiver(Client client) throws ChatAppException
    {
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

    public Client getClient()
    {
        return CLIENT;
    }

    public DataInputStream getIn()
    {
        return in;
    }

    public void setIn(DataInputStream in)
    {
        this.in = in;
    }

    public void closeIn()
    {
        System.out.println("[*] Fermeture du flux d'entrée...");
        try {
            if (in != null) in.close();
            System.out.println("[o] Flux d'entrée fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du flux d'entrée.");
            System.out.println("    Attention: fuite mémoire potentielle.");
        }
    }

    public void closeMessageReceiver()
    {
        System.out.println("[*] Fermeture du thread récepteur de messages...");
        closeIn();
        System.out.println("[o] Thread récepteur de messages fermé avec succès.");
    }

    public String receiveMessage() throws ChatAppException
    {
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

    public boolean receiveStatus() throws ChatAppException
    {
        try {
            return in.readBoolean();
        } catch (IOException e) {
            throw new ChatAppException("Erreur lors de la réception du statut pour le client "
                    + CLIENT.getHost() + ":" + CLIENT.getPort());
        }
    }

    @Override
    public void run()
    {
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
