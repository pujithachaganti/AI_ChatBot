package com.example.chatbot;

import java.util.Set;

public class IntentDetector {
    public enum Intent { GREETING, FAREWELL, THANKS, HELP, SMALL_TALK, NONE }
    private final NLPProcessor nlp;
    public IntentDetector(NLPProcessor nlp) { this.nlp = nlp; }

    public Intent detect(String message) {
        String text = nlp.normalize(message);
        Set<String> words = text.isBlank() ? Set.of() : Set.of(text.split(" "));
        if (containsAny(words, "hello", "hi", "hey", "hiya", "howdy", "good morning", "good afternoon", "good evening")) return Intent.GREETING;
        if (containsAny(words, "bye", "goodbye", "farewell", "later", "退出")) return Intent.FAREWELL;
        if (containsAny(words, "thanks", "thank", "thx", "appreciate")) return Intent.THANKS;
        if (containsAny(words, "help", "commands", "topics", "options")) return Intent.HELP;
        if (text.contains("how are you") || text.contains("who are you") || text.contains("your name") || text.contains("what can you do")) return Intent.SMALL_TALK;
        return Intent.NONE;
    }

    private boolean containsAny(Set<String> words, String... candidates) {
        for (String candidate : candidates) {
            if (candidate.contains(" ")) { if (String.join(" ", words).contains(candidate)) return true; }
            else if (words.contains(candidate)) return true;
        }
        return false;
    }
}
