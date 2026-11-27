package com.example.chatbot;

import javax.swing.SwingUtilities;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                NLPProcessor nlp = new NLPProcessor();
                FAQManager faqManager = new FAQManager(Path.of("data", "faqs.csv"), nlp);
                new ChatUI(new Chatbot(faqManager, new IntentDetector(nlp)), faqManager).setVisible(true);
            } catch (Exception e) {
                javax.swing.JOptionPane.showMessageDialog(null, "Could not start the chatbot: " + e.getMessage(), "Startup error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
