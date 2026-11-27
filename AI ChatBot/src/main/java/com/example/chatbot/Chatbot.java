package com.example.chatbot;

public class Chatbot {
    private final FAQManager faqManager;
    private final IntentDetector intentDetector;
    public Chatbot(FAQManager faqManager, IntentDetector intentDetector) { this.faqManager = faqManager; this.intentDetector = intentDetector; }

    public String reply(String input) {
        switch (intentDetector.detect(input)) {
            case GREETING: return "Hi there! 😊 What would you like to know? You can ask me about Java, AI, or programming.";
            case FAREWELL: return "Goodbye! It was nice chatting with you. 👋";
            case THANKS: return "You’re very welcome! Let me know if there’s anything else I can help with.";
            case HELP: return "Try asking: “What is Java?”, “What is AI?”, “What is machine learning?”, or “How can I learn Java?”. You can also add your own FAQ with the + button.";
            case SMALL_TALK:
                String normalized = input.toLowerCase();
                if (normalized.contains("how are you")) return "I’m doing well, thanks for asking! How can I help you today?";
                if (normalized.contains("your name") || normalized.contains("who are you")) return "I’m Nova, your local Java chatbot. I answer FAQs and chat about a few technology topics.";
                return "I can answer FAQs, explain basic technology topics, and chat with you. Ask me anything!";
            default:
                String answer = faqManager.findAnswer(input);
                return answer != null ? answer : "I’m not sure I understood that yet. Try rephrasing, or type “help” to see topics I know about.";
        }
    }
}
