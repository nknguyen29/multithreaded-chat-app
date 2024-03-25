package fr.utc.sr03.chatapp;

/**
 * La classe `ChatAppException` est une classe d'exception personnalisée pour
 * l'application ChatApp.
 * Elle est utilisée pour lancer des exceptions avec des messages personnalisés.
 */
public class ChatAppException extends Exception {
    /**
     * Construit une nouvelle `ChatAppException` avec le message détaillé spécifié.
     * 
     * @param message
     */
    public ChatAppException(String message) {
        super(message);
    }
}
