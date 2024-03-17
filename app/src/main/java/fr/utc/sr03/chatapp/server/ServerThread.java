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
            closeClientSocket();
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
        }
    }

    public void closeClient()
    {
        closeIn();
        closeOut();
        closeClientSocket();
    }

    public void run()
    {
        DataInputStream in = null;
        DataOutputStream out = null;

        try {
            in = new DataInputStream(CLIENT_SOCKET.getInputStream());
            out = new DataOutputStream(CLIENT_SOCKET.getOutputStream());

            String message = "";

            do {
                message = in.readUTF();
                System.out.println("Message reçu: " + message);
                out.writeUTF("Message reçu: " + message);
            } while (true);
        } catch (IOException e) {
            System.out.println("Erreur dans le serveur: " + e.getMessage());
        } finally {
            
        }
    }
}
