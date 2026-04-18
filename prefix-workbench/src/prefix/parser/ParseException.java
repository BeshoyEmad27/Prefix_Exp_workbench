package prefix.parser;

/**
 * ParseException.java
 * Thrown by the parser when it encounters a syntax error.
 * Carries a human-readable message including source location.
 */
public class ParseException extends RuntimeException {
    public final int line;
    public final int column;

    public ParseException(String message, int line, int column) {
        super(String.format("Syntax error at L%d:C%d — %s", line, column, message));
        this.line   = line;
        this.column = column;
    }
}
