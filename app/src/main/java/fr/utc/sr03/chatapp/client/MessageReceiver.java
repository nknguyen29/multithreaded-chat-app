package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;

public class MessageReceiver extends Thread
{
    private final Client CLIENT;
    private DataInputStream in;

    public MessageReceiver(Client client)
    {
        CLIENT = client;
        Socket socket = client.getClientSocket();
        try {
            in = new DataInputStream(socket.getInputStream());
        } catch (IOException e) {
            System.out.println("Erreur lors de la création des flux d'entrée/sortie: " + e.getMessage());
        }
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
        try {
            if (in != null) in.close();
        } catch (IOException e) {
            System.out.println("Erreur lors de la fermeture du flux d'entrée: " + e.getMessage());
            System.out.println("Attention: fuite mémoire potentielle.");
        }
    }

    public void closeMessageReceiver()
    {
        closeIn();
    }

    public String receiveMessage() throws IOException
    {
        return in.readUTF();
    }

    public void run()
    {
        try {
            String message = "";
            do {
                message = receiveMessage();
                System.out.println(message);
            } while (!message.equals("!exit"));
        } catch (IOException e) {
            System.out.println("Erreur lors de la réception du message: " + e.getMessage());
        } finally {
            CLIENT.closeClient();
        }
    }
}
