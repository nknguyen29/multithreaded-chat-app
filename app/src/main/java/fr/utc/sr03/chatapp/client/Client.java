package fr.utc.sr03.chatapp.client;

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
        System.out.println("Client is running on " + HOST + ":" + PORT + "...");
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
