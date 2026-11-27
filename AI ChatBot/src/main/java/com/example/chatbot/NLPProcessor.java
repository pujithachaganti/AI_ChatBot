package com.example.chatbot;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class NLPProcessor {
    private static final Set<String> STOP_WORDS = Set.of("a", "an", "the", "is", "are", "was", "were", "what", "how", "do", "does", "can", "could", "i", "you", "me", "my", "your", "to", "of", "in", "for", "and", "or", "it", "this", "that", "please", "tell");

    public String normalize(String text) {
        String plain = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase();
        return plain.replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    public List<String> tokenize(String text) {
        String normalized = normalize(text);
        if (normalized.isBlank()) return List.of();
        return Arrays.stream(normalized.split(" ")).filter(token -> token.length() > 1 && !STOP_WORDS.contains(token)).collect(Collectors.toList());
    }
}
