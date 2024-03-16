package fr.utc.sr03.chatapp.server;

public class Server
{
    private final int PORT;

    public Server(int port)
    {
        PORT = port;
    }

    public void runServer()
    {
        System.out.println("Server is running on port " + PORT + "...");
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

        int port = Integer.parseInt(args[0]);
        new Server(port).runServer();
    }
}
