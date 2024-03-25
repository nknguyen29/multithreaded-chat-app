package fr.utc.sr03.chatapp.server;

import java.io.*;
import java.net.*;

import fr.utc.sr03.chatapp.ChatAppException;

/**
 * La classe `ServerThread` est un thread qui gère la communication avec un
 * client.
 * Il lit les messages du flux d'entrée et les diffuse à tous les clients
 * connectés.
 * Il envoie également des messages aux clients.
 */
public class ServerThread extends Thread {
    /**
     * Le serveur auquel ce thread serveur est associé.
     */
    private final Server SERVER;

    /**
     * Le socket client associé à ce thread serveur.
     */
    private final Socket CLIENT_SOCKET;

    /**
     * Le flux d'entrée utilisé pour lire les messages du client.
     */
    private DataInputStream in;

    /**
     * Le flux de sortie utilisé pour envoyer des messages au client.
     */
    private DataOutputStream out;

    /**
     * Construit un nouveau thread serveur pour le serveur spécifié et le socket
     * client spécifié.
     * 
     * @param server       le serveur pour lequel ce thread serveur est associé
     * @param clientSocket le socket client associé à ce thread serveur
     */
    public ServerThread(Server server, Socket clientSocket) {
        System.out.println("[*] Initialisation d'un nouveau thread serveur pour le client "
                + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort());

        SERVER = server;
        CLIENT_SOCKET = clientSocket;

        try {
            System.out.println("[*] Création des flux d'entrée/sortie pour le thread serveur du client "
                    + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort());
            in = new DataInputStream(CLIENT_SOCKET.getInputStream());
            out = new DataOutputStream(CLIENT_SOCKET.getOutputStream());
            System.out.println("[o] Thread serveur initialisé avec succès pour le client "
                    + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort());
        } catch (IOException e) {
            System.out
                    .println("[!] Erreur lors de la création des flux d'entrée/sortie pour le thread serveur du client "
                            + clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort());
            closeServerThread();
        }

    //     COMMANDS.add(new HashMap<String, ArrayList<String>>() {{
    //         put("commands", new ArrayList<String>() {{
    //             add("help");
    //             add("h");
    //         }});
    //         put("parameters", new ArrayList<String>());
    //         put("description", new ArrayList<String>() {{
    //             add("Afficher la liste des commandes disponibles");
    //         }});
    //         put("methodName", new ArrayList<String>() {{
    //             add("commandHelp");
    //         }});
    //     }});
    //     COMMANDS.add(new HashMap<String, ArrayList<String>>() {{
    //         put("commands", new ArrayList<String>() {{
    //             add("server");
    //             add("serverinfo");
    //             add("info");
    //         }});
    //         put("parameters", new ArrayList<String>());
    //         put("description", new ArrayList<String>() {{
    //             add("Afficher les informations du serveur");
    //         }});
    //         put("methodName", new ArrayList<String>() {{
    //             add("commandServer");
    //         }});
    //     }});
    //     COMMANDS.add(new HashMap<String, ArrayList<String>>() {{
    //         put("commands", new ArrayList<String>() {{
    //             add("users");
    //         }});
    //         put("parameters", new ArrayList<String>());
    //         put("description", new ArrayList<String>() {{
    //             add("Afficher la liste des utilisateurs connectés");
    //         }});
    //         put("methodName", new ArrayList<String>() {{
    //             add("commandUsers");
    //         }});
    //     }});
    //     COMMANDS.add(new HashMap<String, ArrayList<String>>() {{
    //         put("commands", new ArrayList<String>() {{
    //             add("private");
    //             add("p");
    //             add("dm");
    //             add("@");
    //         }});
    //         put("parameters", new ArrayList<String>() {{
    //             add("<utilisateur>");
    //             add("<message>");
    //         }});
    //         put("description", new ArrayList<String>() {{
    //             add("Envoyer un message privé à un utilisateur");
    //         }});
    //         put("methodName", new ArrayList<String>() {{
    //             add("commandPrivate");
    //         }});
    //     }});
    //     COMMANDS.add(new HashMap<String, ArrayList<String>>() {{
    //         put("commands", new ArrayList<String>() {{
    //             add("exit");
    //             add("quit");
    //             add("q");
    //             add("bye");
    //             add("logout");
    //             add("disconnect");
    //             add("close");
    //             add("stop");
    //             add("kill");
    //         }});
    //         put("parameters", new ArrayList<String>());
    //         put("description", new ArrayList<String>() {{
    //             add("Déconnecter le client");
    //         }});
    //         put("methodName", new ArrayList<String>() {{
    //             add("commandExit");
    //         }});
    //     }});
    // }

    /**
     * Retourne le serveur associé à ce thread serveur.
     * 
     * @return le serveur associé à ce thread serveur
     */
    public Server getServer() {
        return SERVER;
    }

    /**
     * Retourne le socket client associé à ce thread serveur.
     * 
     * @return le socket client associé à ce thread serveur
     */
    public Socket getClientSocket() {
        return CLIENT_SOCKET;
    }

    /**
     * Ferme le socket client associé à ce thread serveur.
     */
    public void closeClientSocket() {
        System.out.println("[*] Fermeture du socket client " + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":"
                + CLIENT_SOCKET.getPort() + " connecté au thread serveur...");
        try {
            if (CLIENT_SOCKET != null)
                CLIENT_SOCKET.close();
            System.out.println("[o] Socket client " + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":"
                    + CLIENT_SOCKET.getPort() + " fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du socket client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress()
                    + ":" + CLIENT_SOCKET.getPort());
            System.out.println("    Attention: fuite mémoire potentielle.");
        }
    }

    /**
     * Retourne le flux d'entrée utilisé pour lire les messages du client.
     * 
     * @return le flux d'entrée utilisé pour lire les messages du client
     */
    public DataInputStream getIn() {
        return in;
    }

    /**
     * Modifie le flux d'entrée utilisé pour lire les messages du client.
     * 
     * @param in le nouveau flux d'entrée utilisé pour lire les messages du client
     */
    public void setIn(DataInputStream in) {
        this.in = in;
    }

    /**
     * Ferme le flux d'entrée utilisé pour lire les messages du client.
     */
    public void closeIn() {
        System.out.println("[*] Fermeture du flux d'entrée du thread serveur du client "
                + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort() + "...");
        try {
            if (in != null)
                in.close();
            System.out.println("[o] Flux d'entrée " + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":"
                    + CLIENT_SOCKET.getPort() + " fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du flux d'entrée du thread serveur du client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
            System.out.println("    Attention: fuite mémoire potentielle.");
        }
    }

    /**
     * Retourne le flux de sortie utilisé pour envoyer des messages au client.
     * 
     * @return le flux de sortie utilisé pour envoyer des messages au client
     */
    public DataOutputStream getOut() {
        return out;
    }

    /**
     * Modifie le flux de sortie utilisé pour envoyer des messages au client.
     * 
     * @param out le nouveau flux de sortie utilisé pour envoyer des messages au
     *            client
     */
    public void setOut(DataOutputStream out) {
        this.out = out;
    }

    /**
     * Ferme le flux de sortie utilisé pour envoyer des messages au client.
     */
    public void closeOut() {
        System.out.println("[*] Fermeture du flux de sortie du thread serveur du client "
                + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort() + "...");
        try {
            if (out != null)
                out.close();
            System.out.println("[o] Flux de sortie " + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":"
                    + CLIENT_SOCKET.getPort() + " fermé avec succès.");
        } catch (IOException e) {
            System.out.println("[!] Erreur lors de la fermeture du flux de sortie du thread serveur du client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
            System.out.println("    Attention: fuite mémoire potentielle.");
        }
    }

    /**
     * Ferme le thread serveur du client.
     */
    public void closeServerThread() {
        System.out.println("[*] Fermeture du thread serveur du client "
                + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort() + "...");
        closeIn();
        closeOut();
        closeClientSocket();
        SERVER.removeServerThreadByUsername(this);
        SERVER.removeServerThread(this);
        System.out.println("[o] Thread serveur du client " + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":"
                + CLIENT_SOCKET.getPort() + " fermé avec succès.");
    }

    /**
     * Envoie un message au client.
     * 
     * @param message le message à envoyer
     * @throws ChatAppException si une erreur survient lors de l'envoi du message
     */
    public void sendMessage(String message) throws ChatAppException {
        try {
            out.writeUTF(message);
            out.flush();
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de l'envoi du message: <"
                    + message.substring(0, Math.min(10, message.length())) + (message.length() > 10 ? "..." : "")
                    + "> au client " + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
        }
    }

    /**
     * Lit un message du flux d'entrée.
     * 
     * @return le message lu du flux d'entrée
     * @throws ChatAppException si une erreur survient lors de la lecture du message
     */
    public String receiveMessage() throws ChatAppException {
        try {
            return in.readUTF();
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la réception du message du client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
        }
    }

    /**
     * Envoie un statut au client.
     * 
     * @param status le statut à envoyer
     * @throws ChatAppException si une erreur survient lors de l'envoi du statut
     */
    public void sendStatus(boolean status) throws ChatAppException {
        System.out.println("[o] Envoi du statut: " + status + " au client "
                + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
        try {
            out.writeBoolean(status);
            out.flush();
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de l'envoi du statut " + status + " au client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
        }
    }

    /**
     * Lit un statut du flux d'entrée.
     * 
     * @return le statut lu du flux d'entrée
     * @throws ChatAppException si une erreur survient lors de la lecture du statut
     */
    public boolean receiveStatus() throws ChatAppException {
        try {
            return in.readBoolean();
        } catch (IOException e) {
            throw new ChatAppException("[!] Erreur lors de la réception du statut du client "
                    + CLIENT_SOCKET.getInetAddress().getHostAddress() + ":" + CLIENT_SOCKET.getPort());
        }
    }

    /**
     * Demande un nom d'utilisateur au client.
     * 
     * @return le nom d'utilisateur entré par le client
     * @throws ChatAppException si une erreur survient lors de la demande du nom
     *                          d'utilisateur
     */
    public String askUsername() throws ChatAppException {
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
            } else if (username.isEmpty()) {
                sendMessage("[!] Le nom d'utilisateur ne peut pas être vide.");
                sendStatus(false);
            } else if (username.startsWith("!")) {
                sendMessage("[!] Le nom d'utilisateur ne peut pas commencer par '!'.");
                sendStatus(false);
            } else {
                isUsernameValid = true;
            }
        } while (!isUsernameValid);

        sendMessage("[o] Pas très original, mais bon.. Nom d'utilisateur accepté.");
        sendStatus(true);

        SERVER.addServerThreadByUsername(username, this);

        return username;
    }

    // public void commandHelp()
    // {
    //     sendMessage("\n[>] Liste des commandes disponibles:\n");
    //     for (HashMap<String, ArrayList<String>> command : COMMANDS) {
    //         sendMessage("    - " + String.join(", ", command.get("commands")) + " "
    //                 + String.join(" ", command.get("parameters")) + "\n"
    //                 + "        " + String.join("\n        ", command.get("description")));
    //     }
    // }

    // public void commandUsers()
    // {
    //     sendMessage("\n[>] Liste des utilisateurs connectés:\n");
    //     for (Map.Entry<String, ServerThread> entry : SERVER.getServerThreadsByUsername().entrySet()) {
    //         sendMessage("    - " + entry.getKey() + "("
    //                 + entry.getValue().getClientSocket().getInetAddress().getHostAddress() + ":"
    //                 + entry.getValue().getClientSocket().getPort() + ")");
    //     }
    // }

    // public void commandServer()
    // {
    //     sendMessage("\n[>] Informations du serveur:\n"
    //             + "    - Adresse IP: " + SERVER.getServerSocket().getInetAddress().getHostAddress() + "\n"
    //             + "    - Port: " + SERVER.getServerSocket().getLocalPort() + "\n"
    //             + "    - Nombre de clients connectés: " + SERVER.getServerThreads().size() + "\n");
    // }

    /**
     * Exécute le thread serveur.
     */
    @Override
    public void run() {
        try {
            String username = askUsername();
            SERVER.broadcastMessage("\n       [-] " + username + " a rejoint le chat [-]\n");

            String message = "";
            do {
                message = receiveMessage();
                System.out.println(
                        "[o] Message reçu de " + username + ": <" + message.substring(0, Math.min(10, message.length()))
                                + (message.length() > 10 ? "..." : "") + ">");

                if (message.trim().startsWith("!")) {
                    String[] messageParts = message.substring(1).trim().split("\\s+", 2);
                    for (HashMap<String, ArrayList<String>> command : COMMANDS) {
                        if (command.get("commands").contains(messageParts[0])) {
                            if (command.get("parameters").size() == messageParts.length - 1) {
                                if (messageParts.length == 1) {
                                    try {
                                        Method method = this.getClass().getMethod(command.get("methodName").get(0));
                                        method.invoke(this);
                                    } catch (Exception e) {
                                        System.out.println("[!] Erreur lors de l'exécution de la commande " + messageParts[0]);
                                    }
                                } else {
                                    try {
                                        Method method = this.getClass().getMethod(command.get("methodName").get(0), String[].class);
                                        method.invoke(this, (Object) messageParts);
                                    } catch (Exception e) {
                                        System.out.println("[!] Erreur lors de l'exécution de la commande " + messageParts[0]);
                                    }
                                }
                            } else {
                                sendMessage("[!] Commande " + messageParts[0] + " incorrecte. Utilisez " + messageParts[0]
                                        + " avec les paramètres suivants:");
                                sendMessage("    " + String.join(" ", command.get("parameters")));
                            }
                        }
                    }
                } else {
                    SERVER.broadcastMessage("[ " + username + " ] " + message, this);
                }
            } while (!message.equals("!exit"));

            System.out.println("[*] Déconnexion de " + username);
            SERVER.broadcastMessage("\n       [-] " + username + " s'est déconnecté [-]\n");
        } catch (ChatAppException e) {
            System.out.println(e.getMessage());

            // For debugging purposes
            // System.out.println("[!] Arrêt du ServerThread pour " +
            // CLIENT_SOCKET.getInetAddress().getHostAddress()
            // + ":" + CLIENT_SOCKET.getPort() + " car une exception a été levée: " +
            // e.getMessage());
        } finally {
            closeServerThread();
        }
    }
}
