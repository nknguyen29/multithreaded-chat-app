package fr.utc.sr03.chatapp.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.logging.*;

public class Client 
{
    private static final Logger LOGGER = Logger.getLogger(Client.class.getName());
    private final String HOST;
    private final int PORT;

    public Client(String host, int port)
    {
        HOST = host;
        PORT = port;
    }

    public String getHost()
    {
        return HOST;
    }

    public int getPort()
    {
        return PORT;
    }

    public void runClient()
    {
        try {
            Socket socket = new Socket(HOST, PORT);
            OutputStream os = socket.getOutputStream();
            InputStream is = socket.getInputStream();
            Scanner scanner = new Scanner(System.in);
            byte b[] = new byte[1000];
            String message = null;

            while (true) {
                is.read(b);
                message = new String(b);
                System.out.println("Server: " + message);
                
                System.out.print("Client: ");
                message = scanner.nextLine();
                os.write(message.getBytes());
                os.flush();
            }

            // socket.close();
            // scanner.close();
            // os.close();
            // is.close();
        } catch (IOException e) {
            Logger.getLogger(Client.class.getName()).log(Level.SEVERE, null, e);
            // e.printStackTrace();
        }
    }

    public static void main(String[] args)
    {
        if (args.length < 2)
        {
            System.out.println("Usage: java Client <host> <port>");
            System.exit(1);
        }

        String host = args[0];
        int port = 0;

        try {
            port = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            // System.out.println("Argument invalide: l'argument <port> doit être un entier.");
            LOGGER.log(Level.SEVERE, "Argument invalide: l'argument <port> doit être un entier.", e);
            System.exit(1);
        }
        if (port < 0 || port > 65535)
        {
            // System.out.println("Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            LOGGER.log(Level.SEVERE, "Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            System.exit(1);
        }

        new Client(host, port).runClient();
    }
}
