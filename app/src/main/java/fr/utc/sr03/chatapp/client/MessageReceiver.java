package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;

public class MessageReceiver extends Thread
{
    private final Socket SOCKET;

    public MessageReceiver(Socket socket)
    {
        SOCKET = socket;
    }

    public Socket getSocket()
    {
        return SOCKET;
    }

    public void run()
    {
        try {
            DataInputStream in = new DataInputStream(SOCKET.getInputStream());
            String message = "";

            do {
                message = in.readUTF();
                System.out.println(message);
            } while (!message.equals("exit"));
        } catch (IOException e) {
            System.out.println("Erreur dans le client: " + e.getMessage());
        }
    }
}
