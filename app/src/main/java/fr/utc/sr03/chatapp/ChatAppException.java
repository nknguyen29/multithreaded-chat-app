package fr.utc.sr03.chatapp;

/**
 * The `ChatAppException` class is a custom exception class for the ChatApp
 * application.
 * It is used to throw exceptions with custom messages.
 */
public class ChatAppException extends Exception {
    /**
     * Constructs a new `ChatAppException` with the specified detail message.
     * 
     * @param message the detail message
     */
    public ChatAppException(String message) {
        super(message);
    }
}
