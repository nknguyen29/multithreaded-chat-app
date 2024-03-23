package fr.utc.sr03.chatapp;

import java.util.HashSet;

public class Test {
    public static void main(String[] args) {
        System.out.println("Hello, world!");

        HashSet<String> connectedUsernames = new HashSet<String>();

        connectedUsernames.add("Alice");
        connectedUsernames.add("Bob");

        connectedUsernames.remove("Mallory");

        System.out.println(connectedUsernames);
    }
}
