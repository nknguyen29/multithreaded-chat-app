package fr.utc.sr03.chatapp;

/**
 * Represents an exception specific to the chat app.
 */
public class ChatAppException extends Exception
{
    /**
     * Constructs a new ChatAppException with the detail message.
     *
     * @param message the detail message
     */
    public ChatAppException(String message)
    {
        super(message);
    }
}
