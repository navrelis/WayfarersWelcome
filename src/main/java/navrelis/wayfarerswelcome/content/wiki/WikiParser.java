package navrelis.wayfarerswelcome.content.wiki;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The wiki page dialect (docs/wiki-format.md, section 3) to a block tree. Never throws on content: what it does not know stays text. */
public final class WikiParser {
    private static final Pattern HEADING = Pattern.compile("(#{1,6})\\s+(.*?)(?:\\s*\\{#([^}\\s]+)\\})?");
    private static final Pattern CALLOUT = Pattern.compile(":::([a-z]+)(?:\\s+(.*))?");
    private static final Pattern RULE = Pattern.compile("-{3,}|\\*{3,}|_{3,}");
    private static final Pattern IMAGE = Pattern.compile("!\\[([^\\]]*)\\]\\(([^)\\s]+)\\s+=(\\d+)x(\\d+)(?:\\s+\"([^\"]*)\")?\\s*\\)");
    private static final Pattern ITEM = Pattern.compile("( *)([-*+]|(\\d{1,9})[.)])\\s+(.*)");
    private static final Pattern SEPARATOR = Pattern.compile("\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)*\\|?");
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>\\[\\]{}`]+");
    private static final Map<String, String> TITLES = Map.of("tip", "Tip", "note", "Note", "warning", "Warning",
            "lore", "From the Lamplighter's Journal", "spoiler", "Spoiler");
    private static final int MAX_DEPTH = 2, MAX_CALLOUT_NESTING = 4;

    private WikiParser() {}

    public static WikiDoc parse(String text) {
        String[] lines = text.replace("﻿", "").replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        String title = "";
        int start = 0;
        if (lines.length > 0 && lines[0].trim().equals("---")) {
            int end = 1;
            while (end < lines.length && !lines[end].trim().equals("---")) end++;
            if (end < lines.length) {
                for (int i = 1; i < end; i++) {
                    int colon = lines[i].indexOf(':');
                    if (colon > 0 && lines[i].substring(0, colon).trim().equals("title")) title = unquote(lines[i].substring(colon + 1).trim());
                }
                start = end + 1;
            }
        }
        return new WikiDoc(title, blocks(Arrays.asList(lines).subList(start, lines.length), 0));
    }

    private static String unquote(String s) {
        return s.length() >= 2 && (s.startsWith("\"") && s.endsWith("\"") || s.startsWith("'") && s.endsWith("'")) ? s.substring(1, s.length() - 1) : s;
    }

    private static List<WikiBlock> blocks(List<String> lines, int nesting) {
        List<WikiBlock> out = new ArrayList<>();
        StringBuilder para = new StringBuilder();
        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i);
            String t = line.trim();
            String next = i + 1 < lines.size() ? lines.get(i + 1) : null;
            Matcher m;
            if (t.isEmpty()) {
                flush(para, out);
                i++;
            } else if (!para.isEmpty() && !startsBlock(t, next, nesting)) {
                appendLine(para, t);
                i++;
            } else if (t.startsWith("```")) {
                flush(para, out);
                String fence = t.substring(0, t.length() - t.replaceFirst("^`+", "").length());
                StringBuilder code = new StringBuilder();
                i++;
                while (i < lines.size() && !lines.get(i).trim().startsWith(fence)) {
                    if (!code.isEmpty()) code.append('\n');
                    code.append(lines.get(i).stripTrailing());
                    i++;
                }
                i++;
                out.add(new WikiBlock.Code(code.toString()));
            } else if (nesting < MAX_CALLOUT_NESTING && (m = CALLOUT.matcher(t)).matches()) {
                flush(para, out);
                int end = calloutEnd(lines, i + 1);
                String kind = TITLES.containsKey(m.group(1)) ? m.group(1) : "note";
                String title = m.group(2) == null || m.group(2).isBlank() ? TITLES.get(kind) : m.group(2).trim();
                out.add(new WikiBlock.Callout(kind, title, blocks(lines.subList(i + 1, Math.min(end, lines.size())), nesting + 1)));
                i = end + 1;
            } else if ((m = HEADING.matcher(t)).matches() && !m.group(2).isEmpty()) {
                flush(para, out);
                int level = Math.max(2, Math.min(4, m.group(1).length()));
                List<WikiSpan> spans = inline(m.group(2));
                out.add(new WikiBlock.Heading(level, m.group(3) != null ? m.group(3) : slug(WikiDoc.plain(spans)), spans));
                i++;
            } else if (RULE.matcher(t).matches()) {
                flush(para, out);
                out.add(new WikiBlock.Rule());
                i++;
            } else if ((m = IMAGE.matcher(t)).matches()) {
                flush(para, out);
                out.add(new WikiBlock.Image(m.group(2), Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4)), m.group(1),
                        m.group(5) == null ? "" : m.group(5)));
                i++;
            } else if (isTableStart(t, next)) {
                flush(para, out);
                List<WikiBlock.Align> align = new ArrayList<>();
                for (String cell : cells(next.trim())) {
                    String c = cell.trim();
                    align.add(c.startsWith(":") && c.endsWith(":") ? WikiBlock.Align.CENTER : c.endsWith(":") ? WikiBlock.Align.RIGHT : WikiBlock.Align.LEFT);
                }
                List<List<WikiSpan>> header = row(t, align.size());
                List<List<List<WikiSpan>>> rows = new ArrayList<>();
                i += 2;
                while (i < lines.size() && lines.get(i).contains("|") && !lines.get(i).isBlank()) rows.add(row(lines.get(i++).trim(), align.size()));
                out.add(new WikiBlock.Table(align, header, rows));
            } else if (t.startsWith(">")) {
                flush(para, out);
                List<String> inner = new ArrayList<>();
                while (i < lines.size() && lines.get(i).trim().startsWith(">")) {
                    String q = lines.get(i++).trim().substring(1);
                    inner.add(q.startsWith(" ") ? q.substring(1) : q);
                }
                out.add(new WikiBlock.Quote(blocks(inner, MAX_CALLOUT_NESTING)));
            } else if (ITEM.matcher(line).matches()) {
                flush(para, out);
                i = list(lines, i, nesting, out);
            } else {
                appendLine(para, t);
                i++;
            }
        }
        flush(para, out);
        return out;
    }

    /** Whether a trimmed line starts a block (and so ends a paragraph or a list item). */
    private static boolean startsBlock(String t, String next, int nesting) {
        Matcher h;
        return t.startsWith("```") || nesting < MAX_CALLOUT_NESTING && (CALLOUT.matcher(t).matches() || t.equals(":::"))
                || (h = HEADING.matcher(t)).matches() && !h.group(2).isEmpty() || RULE.matcher(t).matches()
                || IMAGE.matcher(t).matches() || isTableStart(t, next) || t.startsWith(">") || ITEM.matcher(t).matches();
    }

    /** The index of the ":::" closing a callout whose body starts at from (nested callouts and code fences skipped), or lines.size(). */
    private static int calloutEnd(List<String> lines, int from) {
        int depth = 1;
        boolean fence = false;
        for (int i = from; i < lines.size(); i++) {
            String t = lines.get(i).trim();
            if (t.startsWith("```")) fence = !fence;
            else if (fence) continue;
            else if (t.equals(":::") && --depth == 0) return i;
            else if (CALLOUT.matcher(t).matches()) depth++;
        }
        return lines.size();
    }

    private static int list(List<String> lines, int i, int nesting, List<WikiBlock> out) {
        List<WikiBlock.Item> items = new ArrayList<>();
        int[] numbers = new int[MAX_DEPTH + 1];
        boolean[] ordered = new boolean[MAX_DEPTH + 1];
        Matcher m;
        while (i < lines.size() && (m = ITEM.matcher(lines.get(i))).matches()) {
            int depth = Math.min(MAX_DEPTH, m.group(1).length() / 2);
            for (int d = depth + 1; d <= MAX_DEPTH; d++) numbers[d] = 0;
            boolean isOrdered = m.group(3) != null;
            int number = 0;
            if (isOrdered) {
                number = numbers[depth] > 0 && ordered[depth] ? numbers[depth] + 1 : parseNumber(m.group(3));
                numbers[depth] = number;
            } else {
                numbers[depth] = 0;
            }
            ordered[depth] = isOrdered;
            String text = m.group(4).trim();
            int task = -1;
            if (text.startsWith("[ ] ") || text.equals("[ ]")) task = 0;
            else if (text.startsWith("[x] ") || text.startsWith("[X] ") || text.equalsIgnoreCase("[x]")) task = 1;
            if (task >= 0) text = text.substring(3).trim();
            StringBuilder sb = new StringBuilder(text);
            i++;
            while (i < lines.size()) {
                String t = lines.get(i).trim();
                String next = i + 1 < lines.size() ? lines.get(i + 1) : null;
                if (t.isEmpty() || startsBlock(t, next, nesting)) break;
                appendLine(sb, t);
                i++;
            }
            items.add(new WikiBlock.Item(depth, isOrdered, number, task, inline(sb.toString())));
        }
        out.add(new WikiBlock.ListBlock(items));
        return i;
    }

    private static int parseNumber(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private static boolean isTableStart(String t, String next) {
        return t.contains("|") && next != null && next.contains("-") && SEPARATOR.matcher(next.trim()).matches();
    }

    private static List<List<WikiSpan>> row(String line, int columns) {
        List<List<WikiSpan>> out = new ArrayList<>();
        for (String cell : cells(line)) {
            if (out.size() == columns) break;
            out.add(inline(cell.trim()));
        }
        while (out.size() < columns) out.add(List.of());
        return out;
    }

    /** Splits a table row at | outside code spans and keys; \| stays in the cell. Outer bars are optional. */
    static List<String> cells(String line) {
        String s = line.trim();
        if (s.startsWith("|")) s = s.substring(1);
        if (s.endsWith("|") && !s.endsWith("\\|")) s = s.substring(0, s.length() - 1);
        List<String> out = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                cell.append(c).append(s.charAt(i + 1));
                i += 2;
            } else if (c == '`') {
                int run = run(s, i, '`');
                int close = closingRun(s, i + run, run);
                int end = close < 0 ? i + run : close + run;
                cell.append(s, i, end);
                i = end;
            } else if (s.startsWith("[[", i) && s.indexOf("]]", i + 3) > 0) {
                int end = s.indexOf("]]", i + 3) + 2;
                cell.append(s, i, end);
                i = end;
            } else if (c == '|') {
                out.add(cell.toString());
                cell.setLength(0);
                i++;
            } else {
                cell.append(c);
                i++;
            }
        }
        out.add(cell.toString());
        return out;
    }

    /** Joins a line to a paragraph: a line ending in an odd number of backslashes ends with a hard break. */
    private static void appendLine(StringBuilder para, String line) {
        if (!para.isEmpty() && para.charAt(para.length() - 1) != '\n') para.append(' ');
        int slashes = 0;
        while (slashes < line.length() && line.charAt(line.length() - 1 - slashes) == '\\') slashes++;
        if (slashes % 2 == 1) para.append(line, 0, line.length() - 1).append('\n');
        else para.append(line);
    }

    private static void flush(StringBuilder para, List<WikiBlock> out) {
        String s = para.toString().strip();
        if (!s.isEmpty()) out.add(new WikiBlock.Paragraph(inline(s)));
        para.setLength(0);
    }

    /** A heading id from its text: lowercase, runs of other characters become "-". */
    public static String slug(String text) {
        return text.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
    }

    // ---------------------------------------------------------------- inline

    public static List<WikiSpan> inline(String s) {
        List<WikiSpan> out = new ArrayList<>();
        inline(s, 0, null, out);
        return merge(out);
    }

    private static void inline(String s, int flags, String link, List<WikiSpan> out) {
        StringBuilder text = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            int end;
            if (c == '\\' && i + 1 < s.length() && isPunct(s.charAt(i + 1))) {
                text.append(s.charAt(i + 1));
                i += 2;
            } else if (c == '\n') {
                flush(text, flags, link, out);
                out.add(new WikiSpan(WikiSpan.BREAK, 0, null));
                i++;
            } else if (s.startsWith("[[", i) && (end = s.indexOf("]]", i + 3)) > 0) {
                flush(text, flags, link, out);
                out.add(new WikiSpan(s.substring(i + 2, end).trim(), WikiSpan.KEY, link));
                i = end + 2;
            } else if (c == '`') {
                int run = run(s, i, '`');
                int close = closingRun(s, i + run, run);
                if (close < 0) {
                    text.append(s, i, i + run);
                    i += run;
                } else {
                    flush(text, flags, link, out);
                    String code = s.substring(i + run, close);
                    if (code.length() > 2 && code.startsWith(" ") && code.endsWith(" ") && !code.isBlank()) code = code.substring(1, code.length() - 1);
                    out.add(new WikiSpan(code, flags & ~(WikiSpan.BOLD | WikiSpan.ITALIC) | WikiSpan.CODE, link));
                    i = close + run;
                }
            } else if (s.startsWith("**", i) && (end = closing(s, "**", i + 2)) > 0) {
                flush(text, flags, link, out);
                inline(s.substring(i + 2, end), flags | WikiSpan.BOLD, link, out);
                i = end + 2;
            } else if (s.startsWith("~~", i) && (end = closing(s, "~~", i + 2)) > 0) {
                flush(text, flags, link, out);
                inline(s.substring(i + 2, end), flags | WikiSpan.STRIKE, link, out);
                i = end + 2;
            } else if (c == '*' && i + 1 < s.length() && s.charAt(i + 1) != ' ' && (end = closing(s, "*", i + 1)) > 0) {
                flush(text, flags, link, out);
                inline(s.substring(i + 1, end), flags | WikiSpan.ITALIC, link, out);
                i = end + 1;
            } else if (c == '[' && link == null && (end = linkEnd(s, i)) > 0) {
                int mid = labelEnd(s, i);
                flush(text, flags, link, out);
                inline(s.substring(i + 1, mid), flags, s.substring(mid + 2, end).trim(), out);
                i = end + 1;
            } else {
                text.append(c);
                i++;
            }
        }
        flush(text, flags, link, out);
    }

    private static boolean isPunct(char c) {
        return c < 128 && "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~".indexOf(c) >= 0;
    }

    private static int run(String s, int i, char c) {
        int n = 0;
        while (i + n < s.length() && s.charAt(i + n) == c) n++;
        return n;
    }

    /** Start of the next backtick run of exactly length n at or after from, or -1. */
    private static int closingRun(String s, int from, int n) {
        int i = from;
        while (i < s.length()) {
            if (s.charAt(i) == '`') {
                int r = run(s, i, '`');
                if (r == n) return i;
                i += r;
            } else {
                i++;
            }
        }
        return -1;
    }

    /** The next unescaped marker after a non-empty run that does not end in a space, or -1. */
    private static int closing(String s, String marker, int from) {
        int i = from;
        while ((i = s.indexOf(marker, i)) > 0) {
            boolean escaped = s.charAt(i - 1) == '\\';
            boolean single = marker.equals("*") && (s.startsWith("**", i) || s.charAt(i - 1) == '*');
            if (i > from && !escaped && !single && s.charAt(i - 1) != ' ') {
                // "***both***": the bold closes at the last two stars of the run, so the italic sits inside
                while (marker.equals("**") && i + 2 < s.length() && s.charAt(i + 2) == '*') i++;
                return i;
            }
            i += single ? run(s, i, '*') : marker.length();
        }
        return -1;
    }

    /** The ']' closing a link label opened at i ('[[key]]' pairs inside are skipped), or -1. */
    private static int labelEnd(String s, int i) {
        int depth = 0;
        for (int j = i; j < s.length(); j++) {
            char c = s.charAt(j);
            if (c == '\\') j++;
            else if (c == '[') depth++;
            else if (c == ']' && --depth == 0) return j;
        }
        return -1;
    }

    /** The ')' closing a [label](target) that starts at i, or -1. */
    private static int linkEnd(String s, int i) {
        int mid = labelEnd(s, i);
        if (mid < 0 || mid == i + 1 || !s.startsWith("](", mid)) return -1;
        int end = s.indexOf(')', mid + 2);
        return end > mid + 2 && s.substring(mid + 2, end).indexOf(' ') < 0 ? end : -1;
    }

    /** Plain text: bare http(s) URLs outside a link become links to themselves. */
    private static void flush(StringBuilder text, int flags, String link, List<WikiSpan> out) {
        if (text.isEmpty()) return;
        String s = text.toString();
        text.setLength(0);
        int start = 0;
        Matcher m = link == null ? URL.matcher(s) : null;
        while (m != null && m.find()) {
            String url = m.group();
            while (".,;:!?'\")".indexOf(url.charAt(url.length() - 1)) >= 0) url = url.substring(0, url.length() - 1);
            if (url.endsWith("://")) continue;
            if (m.start() > start) out.add(new WikiSpan(s.substring(start, m.start()), flags, null));
            out.add(new WikiSpan(url, flags, url));
            start = m.start() + url.length();
        }
        if (start < s.length()) out.add(new WikiSpan(s.substring(start), flags, link));
    }

    private static List<WikiSpan> merge(List<WikiSpan> spans) {
        List<WikiSpan> out = new ArrayList<>();
        for (WikiSpan s : spans) {
            WikiSpan last = out.isEmpty() ? null : out.get(out.size() - 1);
            if (last != null && !last.isBreak() && !s.isBreak() && last.flags() == s.flags() && (s.flags() & (WikiSpan.KEY | WikiSpan.CODE)) == 0
                    && java.util.Objects.equals(last.link(), s.link())) {
                out.set(out.size() - 1, new WikiSpan(last.text() + s.text(), s.flags(), s.link()));
            } else {
                out.add(s);
            }
        }
        return out;
    }
}
