import java.util.*;

// ===== Inline Parsing =====
interface InlineParser {
    String parse(String text);
}

class ItalicParser implements InlineParser {
    public String parse(String text) {
        return text.replaceAll("(?<!\\*)\\*(?!\\*)(.*?)\\*(?!\\*)", "<i>$1</i>");
    }
}

class BoldParser implements InlineParser {
    public String parse(String text) {
        return text.replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>");
    }
}

class InlineParserChain {
    private List<InlineParser> parsers;
    public InlineParserChain() {
        parsers = List.of(new BoldParser(), new ItalicParser());
    }
    public String apply(String text) {
        for (InlineParser parser : parsers) {
            text = parser.parse(text);
        }
        return text;
    }
}

// ===== Block Parsing =====
interface BlockParser {
    boolean match(String line);
    MarkdownElement parse(String line);
}

class HeadingParser implements BlockParser {
    private InlineParserChain inlineChain = new InlineParserChain();

    public boolean match(String line) {
        return line.startsWith("#");
    }
    public MarkdownElement parse(String line) {
        int level = line.lastIndexOf('#') + 1;
        String text = line.substring(level).trim();
        text = inlineChain.apply(text);
        return new Heading(level, text);
    }
}

class ParagraphParser implements BlockParser {
    private InlineParserChain inlineChain = new InlineParserChain();

    public boolean match(String line) {
        return !line.isEmpty();
    }
    public MarkdownElement parse(String line) {
        String text = inlineChain.apply(line);
        return new Paragraph(text);
    }
}

// ===== Elements =====
abstract class MarkdownElement {
    abstract String render();
}

class Heading extends MarkdownElement {
    int level; String text;
    Heading(int level, String text) { this.level = level; this.text = text; }
    String render() { return "<h" + level + ">" + text + "</h" + level + ">"; }
}

class Paragraph extends MarkdownElement {
    String text;
    Paragraph(String text) { this.text = text; }
    String render() { return "<p>" + text + "</p>"; }
}

// ===== Parser Orchestrator =====
class MarkdownParser {
    private List<BlockParser> blockParsers = List.of(new HeadingParser(), new ParagraphParser());

    public String parse(String markdown) {
        StringBuilder html = new StringBuilder();
        for (String line : markdown.split("\n")) {
            for (BlockParser parser : blockParsers) {
                if (parser.match(line)) {
                    html.append(parser.parse(line).render());
                    break;
                }
            }
        }
        return html.toString();
    }
}

// ===== Test =====
public class MarkdownDemo {
    public static void main(String[] args) {
        MarkdownParser parser = new MarkdownParser();
        String input = "# Welcome to the *Markdown* **Parser**\nThis is a *cool* example.";
        System.out.println(parser.parse(input));
    }
}
