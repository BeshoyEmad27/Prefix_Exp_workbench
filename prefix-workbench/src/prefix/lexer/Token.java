package prefix.lexer;

/**
 * Token.java
 * Pairs a TokenType with the raw lexeme text and its source position.
 *
 * DISTINCTION: A TOKEN is the category (e.g. INTEGER).
 *              A LEXEME is the actual character sequence (e.g. "42").
 * Both are stored so the parser and error messages can reference either.
 */
public class Token {

    public final TokenType type;
    public final String    lexeme;   // exact characters from source
    public final int       line;     // 1-based line number
    public final int       column;   // 1-based column number

    public Token(TokenType type, String lexeme, int line, int column) {
        this.type   = type;
        this.lexeme = lexeme;
        this.line   = line;
        this.column = column;
    }

    @Override
    public String toString() {
        return String.format("Token(%s, \"%s\", L%d:C%d)", type, lexeme, line, column);
    }
}
