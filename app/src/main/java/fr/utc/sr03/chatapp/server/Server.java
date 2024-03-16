package fr.utc.sr03.chatapp.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.*;

public class Server
{
    private static final Logger LOGGER = Logger.getLogger(Server.class.getName());
    private final int PORT;

    public Server(int port)
    {
        PORT = port;
    }

    public int getPort()
    {
        return PORT;
    }

    public void runServer()
    {
        try {
            ServerSocket serverSocket = new ServerSocket(PORT);
            System.out.println("Server is running on port " + PORT + "...");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in the server: " + e.getMessage(), e);
        }
    }

    public static void main(String[] args)
    {
        if (args.length < 1)
        {
            System.out.println("Usage: java Server <port>");

            // The argument serves as a status code;
            // by convention, a nonzero status code indicates abnormal termination.
            System.exit(1);
        }

        int port = 0;
        try {
            port = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            // System.out.println("Argument invalide: l'argument <port> doit être un entier.");
            LOGGER.log(Level.SEVERE, "Argument invalide: l'argument <port> doit être un entier.", e);
            System.exit(1);
        }
        if (port < 0 || port > 65535)
        {
            // System.out.println("Argument invalide: l'argument <port> doit être compris entre 0 et 65535.");
            System.exit(1);
        }

        new Server(port).runServer();
    }
}
