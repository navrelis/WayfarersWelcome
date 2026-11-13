package navrelis.wayfarerswelcome.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Front matter between --- lines, then the body in the Markdown subset. */
public final class PageParser {
    private static final Pattern ID = Pattern.compile("[a-z0-9_]+");

    private PageParser() {}

    /** Throws IllegalArgumentException with a readable message when the front matter is broken. */
    public static Page parse(String text, Map<String, String> vars) {
        String[] lines = text.replace("﻿", "").replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        if (!lines[0].trim().equals("---")) throw new IllegalArgumentException("the file does not start with a --- front matter line");
        String id = null, title = null, tab = null, wayfarer = "", mascot = "idle";
        int order = 0;
        int i = 1;
        for (; i < lines.length && !lines[i].trim().equals("---"); i++) {
            String line = lines[i];
            int colon = line.indexOf(':');
            if (colon < 0) continue;
            String value = line.substring(colon + 1).trim();
            switch (line.substring(0, colon).trim()) {
                case "id" -> id = value;
                case "title" -> title = value;
                case "tab" -> tab = value;
                case "order" -> {
                    try {
                        order = Integer.parseInt(value);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("order is not a whole number: " + value);
                    }
                }
                case "wayfarer" -> wayfarer = value;
                case "mascot" -> mascot = value;
                default -> {}
            }
        }
        if (i >= lines.length) throw new IllegalArgumentException("the front matter has no closing --- line");
        if (id == null || !ID.matcher(id).matches()) throw new IllegalArgumentException("id is missing or not made of a-z, 0-9 and _: " + id);
        title = title == null ? id : Inline.substitute(title, vars);
        tab = tab == null ? title : Inline.substitute(tab, vars);
        return new Page(id, title, tab, order, Inline.parse(wayfarer, vars), mascot, parseBody(lines, i + 1, vars));
    }

    private enum Kind { NONE, PARAGRAPH, BULLET, CALLOUT }

    private static List<Block> parseBody(String[] lines, int start, Map<String, String> vars) {
        List<Block> blocks = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        Kind kind = Kind.NONE;
        for (int i = start; i < lines.length; i++) {
            String line = lines[i].stripTrailing();
            String trimmed = line.trim();
            Kind next;
            String content;
            if (trimmed.isEmpty()) {
                kind = flush(kind, text, blocks, vars);
                continue;
            } else if (line.startsWith("# ") || line.startsWith("## ")) {
                kind = flush(kind, text, blocks, vars);
                int level = line.startsWith("# ") ? 1 : 2;
                blocks.add(new Block.Heading(level, Inline.parse(line.substring(level + 1).trim(), vars)));
                continue;
            } else if (trimmed.equals("::ram-check::") || trimmed.equals("::tip::")) {
                kind = flush(kind, text, blocks, vars);
                blocks.add(trimmed.equals("::tip::") ? new Block.Tip() : new Block.RamCheck());
                continue;
            } else if (line.startsWith("- ")) {
                kind = flush(kind, text, blocks, vars);
                next = Kind.BULLET;
                content = line.substring(2).trim();
            } else if (line.startsWith(">")) {
                if (kind != Kind.CALLOUT) kind = flush(kind, text, blocks, vars);
                next = Kind.CALLOUT;
                content = line.substring(1).trim();
            } else {
                if (kind == Kind.CALLOUT) kind = flush(kind, text, blocks, vars);
                next = kind == Kind.NONE ? Kind.PARAGRAPH : kind;
                content = trimmed;
            }
            if (!text.isEmpty()) text.append(' ');
            text.append(content);
            kind = next;
        }
        flush(kind, text, blocks, vars);
        return blocks;
    }

    private static Kind flush(Kind kind, StringBuilder text, List<Block> blocks, Map<String, String> vars) {
        if (kind != Kind.NONE && !text.isEmpty()) {
            List<Span> spans = Inline.parse(text.toString(), vars);
            blocks.add(switch (kind) {
                case BULLET -> new Block.Bullet(spans);
                case CALLOUT -> new Block.Callout(spans);
                default -> new Block.Paragraph(spans);
            });
        }
        text.setLength(0);
        return Kind.NONE;
    }

    /** tips.md: one tip per "- " line. */
    public static List<List<Span>> parseTips(String text, Map<String, String> vars) {
        List<List<Span>> tips = new ArrayList<>();
        for (String line : text.replace("﻿", "").split("\r?\n")) {
            if (line.startsWith("- ") && !line.substring(2).isBlank()) tips.add(Inline.parse(line.substring(2).trim(), vars));
        }
        return tips;
    }

    /** The page shown in place of a file that could not be read. */
    public static Page errorPage(String fileName, String message) {
        String id = "error_" + fileName.toLowerCase().replaceAll("[^a-z0-9_]", "_");
        return new Page(id, "Broken page", fileName, Integer.MAX_VALUE, List.of(), "idle", List.of(
                new Block.Heading(1, List.of(Span.plain("This page could not be read"))),
                new Block.Paragraph(List.of(Span.plain("File: "), new Span("pages/" + fileName, false, true, false, null))),
                new Block.Callout(List.of(Span.plain(String.valueOf(message))))));
    }
}
