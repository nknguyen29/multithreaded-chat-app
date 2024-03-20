package fr.utc.sr03.chatapp.server;

import java.io.*;
import java.net.*;

public class ServerThread extends Thread
{
    private final Server SERVER;
    private final Socket CLIENT_SOCKET;

    private DataInputStream in;
    private DataOutputStream out;

    public ServerThread(Server server, Socket socket)
    {
        SERVER = server;
        CLIENT_SOCKET = socket;

        try {
            in = new DataInputStream(CLIENT_SOCKET.getInputStream());
            out = new DataOutputStream(CLIENT_SOCKET.getOutputStream());
        } catch (IOException e) {
            System.out.println("Erreur lors de la création des flux d'entrée/sortie: " + e.getMessage());
            closeClient();
            SERVER.removeServerThread(this);
        }
    }

    public Server getServer()
    {
        return SERVER;
    }

    public Socket getClientSocket()
    {
        return CLIENT_SOCKET;
    }

    public void closeClientSocket()
    {
        try {
            if (CLIENT_SOCKET != null) CLIENT_SOCKET.close();
        } catch (IOException e) {
            System.out.println("Erreur lors de la fermeture du client: " + e.getMessage());
            System.out.println("Attention: fuite mémoire potentielle.");
        }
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

    public void closeClient()
    {
        closeIn();
        closeOut();
        closeClientSocket();
    }

    public void sendMessage(String message)
    {
        System.out.println("Envoi du message: " + message);
        try {
            out.writeUTF(message);
            out.flush();
        } catch (IOException e) {
            System.out.println("Erreur lors de l'envoi du message: " + e.getMessage());
            closeClient();
            SERVER.removeServerThread(this);
        } finally {
            if (message.equals("!exit")) closeClient();
        }
    }

    public void run()
    {   
        try {
            String message = "";

            String userName = in.readUTF();
            
            while (SERVER.handleNewUser(userName) != 0) {
                sendMessage("ERR");
                userName = in.readUTF();
            }
            sendMessage("OK");
            SERVER.broadcastMessage(userName + " a rejoint la conversation.");
            
            do {
                message = in.readUTF();
                System.out.println("Message reçu: " + message);
                SERVER.broadcastMessage(userName + " a dit: " + message);
            } while (!message.equals("!exit"));

            if (SERVER.removeUser(userName) != 0) {
                System.out.println("Erreur lors de la suppression de l'utilisateur: " + userName);
            }
            SERVER.broadcastMessage(userName + " a quitté la conversation.");
        } catch (IOException e) {
            System.out.println("Erreur dans le serveur: " + e.getMessage());
        } finally {
            closeClient();
            SERVER.removeServerThread(this);
        }
    }
}
