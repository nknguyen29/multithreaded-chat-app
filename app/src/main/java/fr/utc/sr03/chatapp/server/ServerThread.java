package fr.utc.sr03.chatapp.server;

import java.io.*;
import java.net.*;

public class ServerThread extends Thread
{
    private final Server SERVER;
    private final Socket CLIENT_SOCKET;
    private DataInputStream in;
    private DataOutputStream out;

    public ServerThread(Server server, Socket clientSocket)
    {
        System.out.println("[*] Initialisation d'un nouveau thread serveur pour le client "
                + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort());

        SERVER = server;
        CLIENT_SOCKET = clientSocket;

        try {
            in = new DataInputStream(CLIENT_SOCKET.getInputStream());
            out = new DataOutputStream(CLIENT_SOCKET.getOutputStream());
            System.out.println("[o] Thread serveur initialisé avec succès pour le client "
                    + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort());
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la création des flux d'entrée/sortie pour le client "
                    + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort());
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
        try {
            out.writeUTF(message);
            out.flush();
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de l'envoi du message: " + message + " au client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
            closeClient();
            SERVER.removeServerThreadByUsername(this);
            SERVER.removeServerThread(this);
        }
    }

    public String receiveMessage()
    {
        try {
            return in.readUTF();
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la réception du message du client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
            closeClient();
            SERVER.removeServerThreadByUsername(this);
            SERVER.removeServerThread(this);
            return null;
        }
    }

    public void sendStatus(boolean status)
    {
        System.out.println("[o] Envoi du statut: " + status + " au client "
                + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
        try {
            out.writeBoolean(status);
            out.flush();
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de l'envoi du statut " + status + " au client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
            closeClient();
            SERVER.removeServerThreadByUsername(this);
            SERVER.removeServerThread(this);
        }
    }

    public boolean receiveStatus()
    {
        try {
            return in.readBoolean();
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la réception du statut du client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
            closeClient();
            SERVER.removeServerThreadByUsername(this);
            SERVER.removeServerThread(this);
            return false;
        }
    }

    public String askUsername()
    {
        String username = "";
        System.out.println("[*] Demande de nom d'utilisateur pour le client "
                + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
        sendMessage("\n[>] Veuillez entrer un nom d'utilisateur: ");

        boolean isUsernameValid = false;
        do {
            username = receiveMessage();
            System.out.println("[o] Nom d'utilisateur reçu de " + CLIENT_SOCKET.getInetAddress().getHostAddress()
                    + ":" + CLIENT_SOCKET.getPort() + ": " + username);

            if (SERVER.isUsernameTaken(username)) {
                sendMessage("[!] Ce nom d'utilisateur est déjà pris.");
                sendStatus(false);
            } else if (username.equals("")) {
                sendMessage("[!] Le nom d'utilisateur ne peut pas être vide.");
                sendStatus(false);
            } else {
                isUsernameValid = true;
            }
        } while (!isUsernameValid);

        sendMessage("[o] Pas très original, mais bon.. Nom d'utilisateur accepté.");
        sendStatus(true);

        SERVER.addServerThreadByUsername(username, this);
        // SERVER.broadcastMessage(username + " a rejoint la conversation.");

        return username;
    }

    @Override
    public void run()
    {
        try {
            String username = askUsername();

        String message = "";
            do {
                message = in.readUTF();
                System.out.println("Message reçu: " + message);
                // SERVER.broadcastMessage(username + " a dit: " + message);
            } while (!message.equals("!exit"));

            System.out.println("Fermeture de la connexion avec " + username);
        } catch (IOException e) {
            System.out.println("Erreur dans le serveur: 5555");
        } finally {
            closeClient();
            SERVER.removeServerThreadByUsername(this);
            SERVER.removeServerThread(this);
        }
    }
}
