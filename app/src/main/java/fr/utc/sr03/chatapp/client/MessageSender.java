package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;
import java.util.*;

import fr.utc.sr03.chatapp.ChatAppException;

public class MessageSender extends Thread
{
    private final Client CLIENT;
    private DataOutputStream out;
    private Scanner scanner;

    public MessageSender(Client client) throws ChatAppException
    {
        CLIENT = client;
        Socket socket = client.getClientSocket();
        try {
            out = new DataOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la création du flux de sortie pour le client "
                    + socket.getInetAddress().getHostAddress() + ":" + socket.getPort());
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
        System.out.println("[*] Fermeture du flux de sortie...");
        try {
            if (out != null) out.close();
            System.out.println("[o] Flux de sortie fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du flux de sortie.");
            System.out.println("    Attention: fuite mémoire potentielle.");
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
        System.out.println("[*] Fermeture du thread émetteur de messages...");
        closeOut();
        scanner.close();
        System.out.println("[o] Thread émetteur de messages fermé avec succès.");
    }

    public void sendMessage(String message) throws ChatAppException
    {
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

    public void sendStatus(boolean status) throws ChatAppException
    {
        try {
            out.writeBoolean(status);
            out.flush();
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de l'envoi du statut: " + status + " au serveur "
                    + CLIENT.getHost() + ":" + CLIENT.getPort());
        }
    }

    @Override
    public void run()
    {
        String message = "";
        try {
            do {
                System.out.print("[ " + CLIENT.getUsername() + " ] ");
                message = scanner.nextLine();
                System.out.println("ALERT 1");
                if (CLIENT.isClosed()){
                    System.out.println("ALERT 2");
                    break;
                }
                sendMessage(message);
            } while (!message.equals("!exit"));
        } catch (NoSuchElementException e) {
            if (!CLIENT.isClosed()) {
                System.out.println("[!] Erreur lors de la lecture de l'entrée utilisateur.");
                CLIENT.closeClient();
            }
        } catch (ChatAppException e) {
            if (!CLIENT.isClosed()) {
                System.out.println(e.getMessage());
                CLIENT.closeClient();
                System.out.println("DEBUG: MSGSEND: CLIENT CLOSED");
            }
        }
    }
}
