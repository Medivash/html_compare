import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;

/**
 * Utility that normalizes an HTML document into a linear sequence of structural tokens so the
 * structure can be compared to another document without considering attributes or text nodes.
 */
public final class HtmlStructure {
    private final List<Token> tokens;

    private HtmlStructure(List<Token> tokens) {
        this.tokens = Collections.unmodifiableList(new ArrayList<>(tokens));
    }

    public List<Token> tokens() {
        return tokens;
    }

    public static HtmlStructure fromHtml(String html) throws IOException {
        ParserDelegator delegator = new ParserDelegator();
        StructureCollector collector = new StructureCollector();
        try (Reader reader = new StringReader(html)) {
            delegator.parse(reader, collector, true);
        }
        return new HtmlStructure(collector.tokens);
    }

    static final class Token {
        enum Kind { START, END, SELF_CLOSING, TEXT, COMMENT }

        private final Kind kind;
        private final String tagName;
        private final int depth;
        private final String text;

        Token(Kind kind, String tagName, int depth) {
            this(kind, tagName, depth, "");
        }

        Token(Kind kind, String tagName, int depth, String text) {
            this.kind = kind;
            this.tagName = tagName;
            this.depth = depth;
            this.text = normalizeText(kind, text);
        }

        Kind kind() {
            return kind;
        }

        String tagName() {
            return tagName;
        }

        int depth() {
            return depth;
        }

        String text() {
            return text;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            Token other = (Token) obj;
            return depth == other.depth
                    && kind == other.kind
                    && tagName.equals(other.tagName)
                    && text.equals(other.text);
        }

        @Override
        public int hashCode() {
            int result = kind.hashCode();
            result = 31 * result + tagName.hashCode();
            result = 31 * result + depth;
            result = 31 * result + text.hashCode();
            return result;
        }

        @Override
        public String toString() {
            if (kind == Kind.TEXT || kind == Kind.COMMENT) {
                String snippet = text.length() > 40 ? text.substring(0, 37) + "..." : text;
                return kind + "[depth=" + depth + ", text=\"" + snippet + "\"]";
            }
            return kind + "(" + tagName + ", depth=" + depth + ")";
        }
    }

        private static String normalizeText(Token.Kind kind, String text) {
            if (text == null) {
                return "";
            }
            if (kind == Token.Kind.TEXT || kind == Token.Kind.COMMENT) {
                return text.replaceAll("\\s+", " ").trim();
            }
            return text;
        }

        private static final class StructureCollector extends HTMLEditorKit.ParserCallback {
        private final List<Token> tokens = new ArrayList<>();
        private int depth = 0;

        @Override
        public void handleStartTag(HTML.Tag tag, MutableAttributeSet attrs, int pos) {
            addToken(Token.Kind.START, tag);
            depth++;
        }

        @Override
        public void handleEndTag(HTML.Tag tag, int pos) {
            depth = Math.max(0, depth - 1);
            addToken(Token.Kind.END, tag);
        }

        @Override
        public void handleSimpleTag(HTML.Tag tag, MutableAttributeSet attrs, int pos) {
            addToken(Token.Kind.SELF_CLOSING, tag);
        }

        @Override
        public void handleText(char[] data, int pos) {
            String text = new String(data);
            if (!text.isEmpty()) {
                tokens.add(new Token(Token.Kind.TEXT, "#text", depth, text));
            }
        }

        @Override
        public void handleComment(char[] data, int pos) {
            String text = new String(data);
            tokens.add(new Token(Token.Kind.COMMENT, "#comment", depth, text));
        }

        private void addToken(Token.Kind kind, HTML.Tag tag) {
            tokens.add(new Token(kind, tag.toString(), depth));
        }
    }
}


