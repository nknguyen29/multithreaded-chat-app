package fr.utc.sr03.chatapp.client;

public class Client 
{
    private final String HOST;
    private final int PORT;

    public Client(String host, int port)
    {
        HOST = host;
        PORT = port;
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
        try {
            int port = Integer.parseInt(args[1]);
            new Client(host, port).runClient();
        } catch (NumberFormatException e) {
            System.out.println("Numéro de port invalide : " + args[1]);
            System.exit(1);
        }
    }
}
