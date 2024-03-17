package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;
import java.util.*;

public class MessageSender extends Thread
{
    private final Client CLIENT;
    private DataOutputStream out;
    private Scanner scanner;

    public MessageSender(Client client)
    {
        CLIENT = client;
        Socket socket = client.getClientSocket();
        try {
            out = new DataOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            System.out.println("Erreur lors de la création des flux d'entrée/sortie: " + e.getMessage());
        }
        scanner = new Scanner(System.in);
    }

    public Client getClient()
    {
        return CLIENT;
    }

    public DataOutputStream getOut()
    {
        return out;
    }

    public void setOut(DataOutputStream out)
    {
        this.out = out;
    }

    public void closeOut()
    {
        try {
            if (out != null) out.close();
        } catch (IOException e) {
            System.out.println("Erreur lors de la fermeture du flux de sortie: " + e.getMessage());
            System.out.println("Attention: fuite mémoire potentielle.");
        }
    }

    public Scanner getScanner()
    {
        return scanner;
    }

    public void setScanner(Scanner scanner)
    {
        this.scanner = scanner;
    }

    public void closeMessageSender()
    {
        closeOut();
        scanner.close();
    }

    public void run()
    {
        try {
            String message = "";
            out.writeUTF(CLIENT.getUserName());
            do {
                message = scanner.nextLine();
                out.writeUTF(message);
            } while (!message.equals("!exit"));
        } catch (IOException e) {
            System.out.println("Erreur lors de l'envoi du message: " + e.getMessage());
        } finally {
            CLIENT.closeClient();
        }
    }
}
