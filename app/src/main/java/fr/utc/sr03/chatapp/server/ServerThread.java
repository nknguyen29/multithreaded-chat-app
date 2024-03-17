package fr.utc.sr03.chatapp.server;

import java.io.*;
import java.net.*;

public class ServerThread extends Thread
{
    private final Server SERVER;
    private final Socket SOCKET;

    public ServerThread(Server server, Socket socket)
    {
        SERVER = server;
        SOCKET = socket;
    }

    public Server getServer()
    {
        return SERVER;
    }

    public Socket getSocket()
    {
        return SOCKET;
    }

    public void TESTaffichage()
    {
        System.out.println("CECI EST UN TEST");
        System.out.println("JE PEUX AFFICHER DES CHOSES");
    }

    public void run()
    {
        try {
            DataInputStream in = new DataInputStream(SOCKET.getInputStream());
            DataOutputStream out = new DataOutputStream(SOCKET.getOutputStream());

            TESTaffichage();

            String message = "";

            do {
                message = in.readUTF();
                System.out.println("Message reçu: " + message);
                out.writeUTF("Message reçu: " + message);
            } while (true);

        } catch (IOException e) {
            System.out.println("Erreur dans le serveur: " + e.getMessage());
        }
    }
}
