package fr.utc.sr03.chatapp.client;

import java.io.*;
import java.net.*;
import java.util.*;

public class MessageSender extends Thread
{
    private final Socket SOCKET;

    public MessageSender(Socket socket)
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
            DataOutputStream out = new DataOutputStream(SOCKET.getOutputStream());
            Scanner scanner = new Scanner(System.in);
            String message = "";

            do {
                message = scanner.nextLine();
                out.writeUTF(message);
            } while (!message.equals("exit"));
        } catch (IOException e) {
            System.out.println("Erreur dans le client: " + e.getMessage());
        }
    }
}
