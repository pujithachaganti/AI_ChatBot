package com.example.chatbot;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;

public class ChatUI extends JFrame {
    private static final Color BG = new Color(247, 248, 252);
    private static final Color NAVY = new Color(25, 36, 62);
    private static final Color ACCENT = new Color(92, 99, 240);
    private static final Color MUTED = new Color(119, 127, 148);
    private final Chatbot chatbot;
    private final FAQManager faqManager;
    private final JPanel messages = new JPanel();
    private final JScrollPane scroll;
    private final JTextField input = new JTextField();
    private final JButton send = new JButton("Send  ➤");
    private final JLabel status = new JLabel("●  Local and ready");

    public ChatUI(Chatbot chatbot, FAQManager faqManager) {
        super("Nova  ·  Java Chatbot");
        this.chatbot = chatbot;
        this.faqManager = faqManager;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 620));
        setSize(760, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        messages.setLayout(new BoxLayout(messages, BoxLayout.Y_AXIS));
        messages.setBackground(BG);
        messages.setBorder(new EmptyBorder(22, 24, 24, 24));
        scroll = new JScrollPane(messages);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        add(buildComposer(), BorderLayout.SOUTH);
        addMessage(new ChatMessage(ChatMessage.Sender.BOT, "Hi! I’m Nova, your local AI chatbot. Ask me about Java, AI, machine learning, or type “help” to see what I know."));
        input.addActionListener(this::sendMessage);
        send.addActionListener(this::sendMessage);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(18, 24, 17, 24));
        JPanel identity = new JPanel(new BorderLayout(12, 0)); identity.setOpaque(false);
        JLabel avatar = new JLabel("✦", SwingConstants.CENTER);
        avatar.setOpaque(true); avatar.setBackground(ACCENT); avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 21)); avatar.setPreferredSize(new Dimension(44, 44));
        avatar.setBorder(BorderFactory.createLineBorder(ACCENT, 1, true));
        JPanel names = new JPanel(); names.setOpaque(false); names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Nova"); title.setFont(new Font("SansSerif", Font.BOLD, 17)); title.setForeground(NAVY);
        status.setFont(new Font("SansSerif", Font.PLAIN, 12)); status.setForeground(new Color(45, 157, 111));
        names.add(title); names.add(Box.createVerticalStrut(4)); names.add(status);
        identity.add(avatar, BorderLayout.WEST); identity.add(names, BorderLayout.CENTER);
        JButton clear = new JButton("Clear chat");
        clear.setFont(new Font("SansSerif", Font.PLAIN, 12)); clear.setForeground(MUTED);
        clear.setFocusPainted(false); clear.setContentAreaFilled(false); clear.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        clear.addActionListener(e -> { messages.removeAll(); addMessage(new ChatMessage(ChatMessage.Sender.BOT, "Chat cleared. What would you like to talk about?")); });
        header.add(identity, BorderLayout.WEST); header.add(clear, BorderLayout.EAST);
        return header;
    }

    private JPanel buildComposer() {
        JPanel outer = new JPanel(new BorderLayout(0, 10)); outer.setBackground(Color.WHITE);
        outer.setBorder(new EmptyBorder(14, 20, 12, 20));
        JPanel row = new JPanel(new BorderLayout(10, 0)); row.setOpaque(false);
        input.setFont(new Font("SansSerif", Font.PLAIN, 14)); input.setForeground(NAVY);
        input.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225, 228, 237), 1, true), new EmptyBorder(12, 14, 12, 14)));
        input.setToolTipText("Write a message…");
        send.setFont(new Font("SansSerif", Font.BOLD, 13)); send.setForeground(Color.WHITE); send.setBackground(ACCENT);
        send.setFocusPainted(false); send.setBorder(new EmptyBorder(0, 18, 0, 18)); send.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.add(input, BorderLayout.CENTER); row.add(send, BorderLayout.EAST);
        JPanel foot = new JPanel(new BorderLayout()); foot.setOpaque(false);
        JLabel hint = new JLabel("Nova can make mistakes. Your messages stay on this device."); hint.setForeground(MUTED); hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JButton addFaq = new JButton("＋ Add FAQ"); addFaq.setFont(new Font("SansSerif", Font.PLAIN, 11)); addFaq.setForeground(ACCENT); addFaq.setFocusPainted(false); addFaq.setContentAreaFilled(false); addFaq.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        addFaq.addActionListener(e -> addFaq());
        foot.add(hint, BorderLayout.WEST); foot.add(addFaq, BorderLayout.EAST);
        outer.add(row, BorderLayout.CENTER); outer.add(foot, BorderLayout.SOUTH);
        return outer;
    }

    private void sendMessage(ActionEvent event) {
        String text = input.getText().trim();
        if (text.isEmpty()) return;
        input.setText("");
        addMessage(new ChatMessage(ChatMessage.Sender.USER, text));
        send.setEnabled(false); status.setText("●  Thinking…"); status.setForeground(ACCENT);
        Timer timer = new Timer(320, e -> {
            addMessage(new ChatMessage(ChatMessage.Sender.BOT, chatbot.reply(text)));
            send.setEnabled(true); status.setText("●  Local and ready"); status.setForeground(new Color(45, 157, 111)); input.requestFocusInWindow();
        });
        timer.setRepeats(false); timer.start();
    }

    private void addMessage(ChatMessage message) {
        boolean user = message.getSender() == ChatMessage.Sender.USER;
        JPanel line = new JPanel(new FlowLayout(user ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 5)); line.setOpaque(false); line.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea bubble = new JTextArea(message.getText()); bubble.setWrapStyleWord(true); bubble.setLineWrap(true); bubble.setEditable(false); bubble.setFocusable(false);
        bubble.setFont(new Font("SansSerif", Font.PLAIN, 14)); bubble.setForeground(user ? Color.WHITE : NAVY);
        bubble.setBackground(user ? ACCENT : Color.WHITE); bubble.setBorder(new EmptyBorder(12, 15, 12, 15));
        int maxWidth = Math.max(240, Math.min(480, getWidth() - 180));
        bubble.setSize(new Dimension(maxWidth, Short.MAX_VALUE));
        Dimension preferred = bubble.getPreferredSize();
        bubble.setPreferredSize(new Dimension(Math.min(maxWidth, Math.max(90, preferred.width)), preferred.height));
        line.add(bubble); messages.add(line);
        messages.add(Box.createVerticalStrut(4)); messages.revalidate(); messages.repaint();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(scroll.getVerticalScrollBar().getMaximum()));
    }

    private void addFaq() {
        JTextField category = new JTextField("General"); JTextField question = new JTextField(); JTextArea answer = new JTextArea(5, 28); answer.setLineWrap(true); answer.setWrapStyleWord(true);
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 4));
        form.add(new JLabel("Category")); form.add(category); form.add(new JLabel("Question")); form.add(question); form.add(new JLabel("Answer")); form.add(new JScrollPane(answer));
        int result = JOptionPane.showConfirmDialog(this, form, "Add a FAQ", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try { faqManager.add(new FAQ(category.getText(), question.getText(), answer.getText())); addMessage(new ChatMessage(ChatMessage.Sender.BOT, "FAQ saved. I’ll use it when you ask a similar question.")); }
            catch (IOException | IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Could not save FAQ", JOptionPane.ERROR_MESSAGE); }
        }
    }
}
