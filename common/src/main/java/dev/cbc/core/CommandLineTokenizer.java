package dev.cbc.core;

import java.util.ArrayList;
import java.util.List;

/** Quote- and selector-aware tokenizer for the standalone rule core. */
public final class CommandLineTokenizer {
    private CommandLineTokenizer() {}

    public static List<String> tokenize(String input) {
        if (input == null || input.isBlank()) return List.of();
        String text = input.strip();
        if (text.startsWith("/")) text = text.substring(1);
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        char quote = 0;
        boolean escaped = false;
        int selectorDepth = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escaped) { current.append(c); escaped = false; continue; }
            if (quote != 0) {
                if (c == '\\') escaped = true;
                else if (c == quote) quote = 0;
                else current.append(c);
                continue;
            }
            if (c == '"' || c == '\'') { quote = c; continue; }
            if (c == '[') selectorDepth++;
            if (c == ']' && selectorDepth > 0) selectorDepth--;
            if (Character.isWhitespace(c) && selectorDepth == 0) {
                if (!current.isEmpty()) { tokens.add(current.toString()); current.setLength(0); }
            } else current.append(c);
        }
        if (quote != 0) throw new IllegalArgumentException("Unclosed quoted argument");
        if (!current.isEmpty()) tokens.add(current.toString());
        return List.copyOf(tokens);
    }
}
