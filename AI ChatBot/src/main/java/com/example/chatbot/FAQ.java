package com.example.chatbot;

public class FAQ {
    private final String category;
    private final String question;
    private final String answer;

    public FAQ(String category, String question, String answer) {
        this.category = category == null || category.isBlank() ? "General" : category.trim();
        this.question = question == null ? "" : question.trim();
        this.answer = answer == null ? "" : answer.trim();
    }

    public String getCategory() { return category; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
}
