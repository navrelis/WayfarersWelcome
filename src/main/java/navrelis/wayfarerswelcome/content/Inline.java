package navrelis.wayfarerswelcome.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Variables and the inline Markdown subset: **bold**, *italic*, `key`, [label](url), bare http(s) URLs. */
public final class Inline {
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>\\[\\]{}`]+");

    private Inline() {}

    /** Replaces {name} with its value; unknown names stay literal; \{ is a literal brace. */
    public static String substitute(String s, Map<String, String> vars) {
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length() && s.charAt(i + 1) == '{') {
                out.append('{');
                i++;
            } else if (c == '{') {
                int end = s.indexOf('}', i + 1);
                String value = end < 0 ? null : vars.get(s.substring(i + 1, end));
                if (value == null) {
                    out.append(c);
                } else {
                    out.append(value);
                    i = end;
                }
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    public static List<Span> parse(String s, Map<String, String> vars) {
        return parse(substitute(s, vars));
    }

    /** Parses already substituted text. Unclosed markers stay literal. */
    public static List<Span> parse(String s) {
        List<Span> out = new ArrayList<>();
        parse(s, false, false, null, out);
        return out;
    }

    private static void parse(String s, boolean bold, boolean italic, String link, List<Span> out) {
        StringBuilder text = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            int end;
            if (s.startsWith("**", i) && (end = s.indexOf("**", i + 2)) > i + 2) {
                flush(text, bold, italic, link, out);
                parse(s.substring(i + 2, end), true, italic, link, out);
                i = end + 2;
            } else if (c == '*' && !s.startsWith("**", i) && (end = s.indexOf('*', i + 1)) > i + 1) {
                flush(text, bold, italic, link, out);
                parse(s.substring(i + 1, end), bold, true, link, out);
                i = end + 1;
            } else if (c == '`' && (end = s.indexOf('`', i + 1)) > i + 1) {
                flush(text, bold, italic, link, out);
                out.add(new Span(s.substring(i + 1, end), false, false, true, link));
                i = end + 1;
            } else if (c == '[' && link == null && (end = linkEnd(s, i)) > 0) {
                int mid = s.indexOf("](", i);
                flush(text, bold, italic, link, out);
                parse(s.substring(i + 1, mid), bold, italic, s.substring(mid + 2, end).trim(), out);
                i = end + 1;
            } else {
                text.append(c);
                i++;
            }
        }
        flush(text, bold, italic, link, out);
    }

    /** Index of the ')' closing a [label](url) that starts at i, or -1. */
    private static int linkEnd(String s, int i) {
        int mid = s.indexOf("](", i + 1);
        if (mid < 0 || s.indexOf(']', i + 1) != mid) return -1;
        int end = s.indexOf(')', mid + 2);
        return end > mid + 2 ? end : -1;
    }

    /** Plain text outside a [label](url) link: bare http/https URLs become links to themselves. */
    private static void flush(StringBuilder text, boolean bold, boolean italic, String link, List<Span> out) {
        if (text.isEmpty()) return;
        String s = text.toString();
        text.setLength(0);
        int start = 0;
        Matcher m = link == null ? URL.matcher(s) : null;
        while (m != null && m.find()) {
            String url = m.group();
            while (".,;:!?'\")".indexOf(url.charAt(url.length() - 1)) >= 0) url = url.substring(0, url.length() - 1);
            if (url.endsWith("://")) continue;
            if (m.start() > start) out.add(new Span(s.substring(start, m.start()), bold, italic, false, null));
            out.add(new Span(url, bold, italic, false, url));
            start = m.start() + url.length();
        }
        if (start < s.length()) out.add(new Span(s.substring(start), bold, italic, false, link));
    }

    /** Plain text of spans. */
    public static String plain(List<Span> spans) {
        StringBuilder b = new StringBuilder();
        for (Span s : spans) b.append(s.text());
        return b.toString();
    }
}
