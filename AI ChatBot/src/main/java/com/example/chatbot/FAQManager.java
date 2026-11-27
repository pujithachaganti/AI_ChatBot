package com.example.chatbot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FAQManager {
    private final Path file;
    private final NLPProcessor nlp;
    private final List<FAQ> faqs = new ArrayList<>();
    private static final double MIN_SCORE = 0.13;

    public FAQManager(Path file, NLPProcessor nlp) throws IOException {
        this.file = file;
        this.nlp = nlp;
        load();
    }

    public synchronized void load() throws IOException {
        if (!Files.exists(file)) {
            Files.createDirectories(file.getParent());
            Files.writeString(file, "category,question,answer\n", StandardCharsets.UTF_8);
        }
        faqs.clear();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            List<String> cols = parseCsvLine(lines.get(i));
            if (cols.size() >= 3 && !cols.get(1).isBlank()) faqs.add(new FAQ(cols.get(0), cols.get(1), cols.get(2)));
        }
    }

    public synchronized void add(FAQ faq) throws IOException {
        if (faq.getQuestion().isBlank() || faq.getAnswer().isBlank()) throw new IllegalArgumentException("Question and answer are required.");
        Files.createDirectories(file.getParent());
        Files.writeString(file, csv(faq.getCategory()) + "," + csv(faq.getQuestion()) + "," + csv(faq.getAnswer()) + System.lineSeparator(), StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        faqs.add(faq);
    }

    public synchronized String findAnswer(String query) {
        if (faqs.isEmpty()) return null;
        List<String> queryTokens = nlp.tokenize(query);
        if (queryTokens.isEmpty()) return null;
        Map<String, Integer> documentFrequency = new HashMap<>();
        List<Set<String>> docs = new ArrayList<>();
        for (FAQ faq : faqs) {
            Set<String> terms = new HashSet<>(nlp.tokenize(faq.getQuestion() + " " + faq.getAnswer()));
            docs.add(terms);
            terms.forEach(term -> documentFrequency.merge(term, 1, Integer::sum));
        }
        double best = 0;
        FAQ winner = null;
        Set<String> qTerms = new HashSet<>(queryTokens);
        for (int i = 0; i < faqs.size(); i++) {
            Set<String> terms = docs.get(i);
            double score = cosineTfIdf(qTerms, terms, documentFrequency, faqs.size());
            Set<String> intersection = new HashSet<>(qTerms);
            intersection.retainAll(terms);
            if (!intersection.isEmpty()) score += 0.08 * intersection.size() / Math.sqrt(qTerms.size() * terms.size());
            if (score > best) { best = score; winner = faqs.get(i); }
        }
        return best >= MIN_SCORE && winner != null ? winner.getAnswer() : null;
    }

    public synchronized List<FAQ> getFaqs() { return List.copyOf(faqs); }

    private double cosineTfIdf(Set<String> a, Set<String> b, Map<String, Integer> df, int count) {
        double dot = 0, normA = 0, normB = 0;
        for (String term : a) { double w = weight(term, df, count); normA += w * w; if (b.contains(term)) dot += w * weight(term, df, count); }
        for (String term : b) { double w = weight(term, df, count); normB += w * w; }
        return normA == 0 || normB == 0 ? 0 : dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
    private double weight(String term, Map<String, Integer> df, int count) { return Math.log(1.0 + (count + 1.0) / (df.getOrDefault(term, 0) + 1.0)); }
    private String csv(String value) { return "\"" + value.replace("\"", "\"\"") + "\""; }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>(); StringBuilder field = new StringBuilder(); boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { field.append('"'); i++; }
                else quoted = !quoted;
            } else if (c == ',' && !quoted) { fields.add(field.toString()); field.setLength(0); }
            else field.append(c);
        }
        fields.add(field.toString()); return fields;
    }
}
