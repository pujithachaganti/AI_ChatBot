# Java AI Chatbot

A local Java Swing chatbot with lightweight NLP, rule-based intent detection, FAQ similarity matching, and persistent CSV storage. No API keys, paid services, or third-party libraries are required.

## Requirements

- macOS with JDK 17 or newer (`java -version`)
- VS Code with the **Extension Pack for Java** (recommended)

## Run in VS Code

1. Open this project folder in VS Code.
2. Open `src/main/java/com/example/chatbot/Main.java` and click **Run** above `main`, or use the integrated terminal:

   ```sh
   javac -d out $(find src/main/java -name '*.java')
   java -cp out com.example.chatbot.Main
   ```

The FAQ file at `data/faqs.csv` is loaded on startup. If the file is missing, the app creates it with starter FAQs. New questions added through **Add FAQ** are saved there and are available the next time the app starts.

## Features

- Swing chat window with separate user and bot message styling, scrollable history, Enter-to-send, and clear-chat action.
- Text normalization and tokenization; greeting, farewell, help, thanks, and small-talk intents.
- FAQ lookup using keyword overlap and cosine similarity over TF-IDF vectors, with a friendly fallback when confidence is low.
- Persistent, categorized FAQs. Use **Add FAQ** to add a question, answer, and category.
- All processing runs locally in Java.

## Project structure

```text
src/main/java/com/example/chatbot/
  Main.java            Application entry point
  ChatUI.java          Swing interface
  Chatbot.java         Response orchestration
  NLPProcessor.java    Normalization and tokenization
  IntentDetector.java  Conversational intent rules
  FAQManager.java      CSV-backed FAQ storage and matching
  FAQ.java             FAQ data model
  ChatMessage.java     Conversation message model
data/faqs.csv          Starter and user-added FAQ data
```

CSV fields are `category,question,answer`. Values containing commas or quotes are quoted and escaped automatically. To add FAQs without the UI, append rows using the same CSV format.
