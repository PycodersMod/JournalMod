package com.pycoder.journalmod.config;

/** Parses the existing "name":"content" page entry format. */
final class PageEntryParser {
    private PageEntryParser() {}

    static Entry parse(String pageConfig) {
        String entry = pageConfig.trim();
        int separator = findEntrySeparator(entry);
        if (separator < 0) {
            return new Entry(entry, "");
        }

        String name = unquote(entry.substring(0, separator).trim());
        String content = unquote(entry.substring(separator + 1).trim());
        return new Entry(name, content);
    }

    private static int findEntrySeparator(String entry) {
        boolean inQuotes = false;
        boolean escaped = false;

        for (int i = 0; i < entry.length(); i++) {
            char character = entry.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (character == '\\') {
                escaped = true;
                continue;
            }
            if (character == '"') {
                inQuotes = !inQuotes;
                continue;
            }
            if (character == ':' && !inQuotes) {
                return i;
            }
        }

        return -1;
    }

    private static String unquote(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    record Entry(String name, String content) {}
}
