package dev.cbc.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Parser for CBC's supported TOML configuration subset. */
public final class ConfigParser {
    private ConfigParser() {}

    private static final class RuleBuilder {
        String id;
        List<String> path;
        int minimumPermissionLevel = 3;
        boolean consoleBypass = true;
        final Map<Integer, CommandRule.ArgumentMatcher> matchers = new HashMap<>();

        CommandRule build(int line) {
            if (id == null || id.isBlank()) throw error(line, "rule id is required");
            if (path == null || path.isEmpty()) throw error(line, "rule path must be a non-empty string array");
            try {
                return new CommandRule(id, path, minimumPermissionLevel, consoleBypass, matchers);
            } catch (IllegalArgumentException ex) {
                throw error(line, ex.getMessage());
            }
        }
    }

    public static CbcConfig parse(String source) {
        if (source == null) throw new IllegalArgumentException("Configuration text is null");
        boolean enabled = true;
        boolean consoleBypass = true;
        boolean logDenials = true;
        List<CommandRule> rules = new ArrayList<>();
        RuleBuilder current = null;
        String section = "";
        int lineNo = 0;

        for (String raw : source.lines().toList()) {
            lineNo++;
            String line = stripComment(raw).trim();
            if (line.isEmpty()) continue;
            if (line.equals("[general]")) {
                section = "general";
                continue;
            }
            if (line.equals("[[rules]]")) {
                if (current != null) rules.add(current.build(lineNo));
                current = new RuleBuilder();
                current.consoleBypass = consoleBypass;
                section = "rules";
                continue;
            }
            if (line.equals("[rules.argument_matchers]")) {
                if (current == null) throw error(lineNo, "argument matcher section must follow a [[rules]] table");
                section = "matchers";
                continue;
            }

            int equals = line.indexOf('=');
            if (equals <= 0) throw error(lineNo, "expected key = value");
            String key = line.substring(0, equals).trim();
            String value = line.substring(equals + 1).trim();
            try {
                switch (section) {
                    case "general" -> {
                        switch (key) {
                            case "enabled" -> enabled = bool(value, lineNo);
                            case "console_bypass" -> {
                                consoleBypass = bool(value, lineNo);
                                if (current != null) current.consoleBypass = consoleBypass;
                            }
                            case "log_denials" -> logDenials = bool(value, lineNo);
                            default -> throw error(lineNo, "unknown general key: " + key);
                        }
                    }
                    case "rules" -> {
                        if (current == null) throw error(lineNo, "rule field outside [[rules]]");
                        switch (key) {
                            case "id" -> current.id = string(value, lineNo);
                            case "path" -> current.path = stringArray(value, lineNo);
                            case "minimum_permission_level" -> current.minimumPermissionLevel = integer(value, lineNo);
                            case "console_bypass" -> current.consoleBypass = bool(value, lineNo);
                            default -> throw error(lineNo, "unknown rule key: " + key);
                        }
                    }
                    case "matchers" -> {
                        if (current == null) throw error(lineNo, "matcher outside [[rules]]");
                        int index;
                        try {
                            index = Integer.parseInt(key);
                        } catch (NumberFormatException ex) {
                            throw error(lineNo, "matcher key must be a zero-based argument index");
                        }
                        if (index < 0) throw error(lineNo, "matcher index cannot be negative");
                        String matcherName = string(value, lineNo);
                        try {
                            CommandRule.ArgumentMatcher matcher = CommandRule.ArgumentMatcher.valueOf(matcherName);
                            if (current.matchers.put(index, matcher) != null) {
                                throw error(lineNo, "duplicate matcher index " + index);
                            }
                        } catch (IllegalArgumentException ex) {
                            if (ex.getMessage() != null && ex.getMessage().startsWith("line ")) throw ex;
                            throw error(lineNo, "unknown argument matcher: " + matcherName);
                        }
                    }
                    default -> throw error(lineNo, "key outside a supported table");
                }
            } catch (IllegalArgumentException ex) {
                if (ex.getMessage() != null && ex.getMessage().startsWith("line ")) throw ex;
                throw error(lineNo, ex.getMessage() == null ? "invalid value" : ex.getMessage());
            }
        }

        if (current != null) rules.add(current.build(Math.max(1, lineNo)));
        return new CbcConfig(enabled, consoleBypass, logDenials, new RuleSet(rules));
    }

    private static String stripComment(String input) {
        boolean quoted = false;
        boolean escaped = false;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (quoted && c == 92) {
                escaped = true;
                continue;
            }
            if (c == '"') quoted = !quoted;
            if (c == '#' && !quoted) return input.substring(0, i);
        }
        return input;
    }

    private static boolean bool(String value, int line) {
        if ("true".equals(value)) return true;
        if ("false".equals(value)) return false;
        throw error(line, "expected true or false");
    }

    private static int integer(String value, int line) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw error(line, "expected an integer");
        }
    }

    private static String string(String value, int line) {
        if (value.length() < 2 || value.charAt(0) != '"' || value.charAt(value.length() - 1) != '"') {
            throw error(line, "expected a double-quoted string");
        }
        StringBuilder decoded = new StringBuilder();
        for (int i = 1; i < value.length() - 1; i++) {
            char c = value.charAt(i);
            if (c == 92 && i + 1 < value.length() - 1) {
                char next = value.charAt(++i);
                if (next == '"' || next == 92) decoded.append(next);
                else {
                    decoded.append((char) 92);
                    decoded.append(next);
                }
            } else {
                decoded.append(c);
            }
        }
        return decoded.toString();
    }

    private static List<String> stringArray(String value, int line) {
        if (!value.startsWith("[") || !value.endsWith("]")) {
            throw error(line, "expected an array of strings");
        }
        String body = value.substring(1, value.length() - 1).trim();
        if (body.isEmpty()) return List.of();
        List<String> items = new ArrayList<>();
        StringBuilder item = new StringBuilder();
        boolean quoted = false;
        boolean escaped = false;

        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (escaped) {
                item.append(c);
                escaped = false;
                continue;
            }
            if (quoted && c == 92) {
                item.append(c);
                escaped = true;
                continue;
            }
            if (c == '"') {
                quoted = !quoted;
                item.append(c);
                continue;
            }
            if (c == ',' && !quoted) {
                items.add(string(item.toString().trim(), line));
                item.setLength(0);
            } else {
                item.append(c);
            }
        }
        if (quoted) throw error(line, "unterminated string in array");
        items.add(string(item.toString().trim(), line));
        return List.copyOf(items);
    }

    private static IllegalArgumentException error(int line, String message) {
        return new IllegalArgumentException("line " + line + ": " + message);
    }
}
