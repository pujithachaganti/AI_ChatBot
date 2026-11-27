package com.example.chatbot;

import java.time.LocalDateTime;

public class ChatMessage {
    public enum Sender { USER, BOT }
    private final Sender sender;
    private final String text;
    private final LocalDateTime timestamp;

    public ChatMessage(Sender sender, String text) {
        this.sender = sender;
        this.text = text;
        this.timestamp = LocalDateTime.now();
    }

    public Sender getSender() { return sender; }
    public String getText() { return text; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
