package prefix.lexer;

import java.util.ArrayList;
import java.util.List;

/**
 * Scanner.java  —  Handwritten Lexical Analyser
 *
 * Converts a raw source string into a flat list of Tokens.
 * Operates independently of the parser so its output can be
 * inspected, tested, and printed before parsing begins.
 *
 * DESIGN DECISIONS
 * ----------------
 * 1. Single-pass, character-by-character scan (no regex, no split).
 * 2. Keyword recognition is done AFTER matching an IDENTIFIER pattern,
 *    by consulting a fixed keyword table — this is the classic technique
 *    used by production compilers.
 * 3. Whitespace (space, tab, newline, carriage-return) is silently skipped;
 *    it never forms part of a token.
 * 4. Unrecognised characters emit an ERROR token and continue scanning
 *    (recovery strategy: skip the bad character).
 * 5. Line and column tracking is maintained throughout so every token
 *    carries precise source location for error reporting.
 */
public class Scanner {

    private final String source;
    private int    pos    = 0;   // current character index
    private int    line   = 1;   // current line (1-based)
    private int    column = 1;   // current column (1-based)

    private final List<String> errors = new ArrayList<>();

    // ------------------------------------------------------------------ //
    //  Keyword table                                                       //
    // ------------------------------------------------------------------ //
    private static java.util.Map<String, TokenType> KEYWORDS =
        new java.util.HashMap<>();
    static {
        KEYWORDS.put("let",   TokenType.LET);
        KEYWORDS.put("true",  TokenType.TRUE);
        KEYWORDS.put("false", TokenType.FALSE);
        KEYWORDS.put("and",   TokenType.AND);
        KEYWORDS.put("or",    TokenType.OR);
        KEYWORDS.put("not",   TokenType.NOT);
    }

    public Scanner(String source) {
        this.source = source;
    }

    // ------------------------------------------------------------------ //
    //  Public API                                                          //
    // ------------------------------------------------------------------ //

    /**
     * Tokenize the entire source and return the token list.
     * The list always ends with an EOF token.
     */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (!isAtEnd()) {
            skipWhitespace();
            if (isAtEnd()) break;

            int startLine = line;
            int startCol  = column;
            char c = advance();

            switch (c) {
                case '(':  tokens.add(make(TokenType.LPAREN, "(", startLine, startCol)); break;
                case ')':  tokens.add(make(TokenType.RPAREN, ")", startLine, startCol)); break;
                case '+':  tokens.add(make(TokenType.PLUS,   "+", startLine, startCol)); break;
                case '-':  tokens.add(make(TokenType.MINUS,  "-", startLine, startCol)); break;
                case '*':  tokens.add(make(TokenType.STAR,   "*", startLine, startCol)); break;
                case '/':  tokens.add(make(TokenType.SLASH,  "/", startLine, startCol)); break;
                case '<':  tokens.add(make(TokenType.LT,     "<", startLine, startCol)); break;
                case '>':  tokens.add(make(TokenType.GT,     ">", startLine, startCol)); break;
                case '=':  tokens.add(make(TokenType.EQ,     "=", startLine, startCol)); break;

                default:
                    if (Character.isDigit(c)) {
                        tokens.add(scanInteger(c, startLine, startCol));
                    } else if (Character.isLetter(c) || c == '_') {
                        tokens.add(scanIdentifierOrKeyword(c, startLine, startCol));
                    } else {
                        // Lexical error — report and recover
                        String msg = String.format(
                            "Lexical error at L%d:C%d — unexpected character '%c'",
                            startLine, startCol, c);
                        errors.add(msg);
                        tokens.add(make(TokenType.ERROR, String.valueOf(c), startLine, startCol));
                    }
            }
        }

        tokens.add(make(TokenType.EOF, "", line, column));
        return tokens;
    }

    public List<String> getErrors() { return errors; }
    public boolean hasErrors()      { return !errors.isEmpty(); }

    // ------------------------------------------------------------------ //
    //  Scanning helpers                                                    //
    // ------------------------------------------------------------------ //

    /** Scan a maximal sequence of digits → INTEGER token. */
    private Token scanInteger(char first, int startLine, int startCol) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        while (!isAtEnd() && Character.isDigit(peek())) {
            sb.append(advance());
        }
        return make(TokenType.INTEGER, sb.toString(), startLine, startCol);
    }

    /**
     * Scan a maximal [a-zA-Z_][a-zA-Z0-9_]* sequence.
     * Then check the keyword table: if it's a keyword return that type,
     * otherwise return IDENTIFIER.
     */
    private Token scanIdentifierOrKeyword(char first, int startLine, int startCol) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        while (!isAtEnd() && (Character.isLetterOrDigit(peek()) || peek() == '_')) {
            sb.append(advance());
        }
        String text = sb.toString();
        TokenType type = KEYWORDS.getOrDefault(text, TokenType.IDENTIFIER);
        return make(type, text, startLine, startCol);
    }

    /** Skip spaces, tabs, newlines. Update line/column counters. */
    private void skipWhitespace() {
        while (!isAtEnd()) {
            char c = peek();
            if (c == '\n') {
                line++;
                column = 1;
                pos++;
            } else if (c == ' ' || c == '\t' || c == '\r') {
                column++;
                pos++;
            } else {
                break;
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  Low-level character operations                                      //
    // ------------------------------------------------------------------ //

    private char advance() {
        char c = source.charAt(pos++);
        column++;
        return c;
    }

    private char peek() {
        return source.charAt(pos);
    }

    private boolean isAtEnd() {
        return pos >= source.length();
    }

    private Token make(TokenType t, String lex, int l, int c) {
        return new Token(t, lex, l, c);
    }
}
