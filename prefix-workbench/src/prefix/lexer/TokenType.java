package prefix.lexer;

/**
 * TokenType.java
 * Enumerates every legal token kind in the Prefix Expression Language.
 *
 * TOKEN SPECIFICATION
 * -------------------
 * LPAREN     '('
 * RPAREN     ')'
 * PLUS       '+'
 * MINUS      '-'
 * STAR       '*'
 * SLASH      '/'
 * INTEGER    [0-9]+                          (sequence of digits)
 * IDENTIFIER [a-zA-Z_][a-zA-Z0-9_]*         (letter/underscore, then alphanum)
 * LET        keyword  "let"
 * TRUE       keyword  "true"
 * FALSE      keyword  "false"
 * AND        keyword  "and"
 * OR         keyword  "or"
 * NOT        keyword  "not"
 * LT         '<'
 * GT         '>'
 * EQ         '='
 * EOF        synthetic end-of-input sentinel
 * ERROR      unrecognised character (lexical error)
 */
public enum TokenType {
    // Delimiters
    LPAREN, RPAREN,

    // Arithmetic operators
    PLUS, MINUS, STAR, SLASH,

    // Comparison operators
    LT, GT, EQ,

    // Literals
    INTEGER,

    // Identifiers and keywords
    IDENTIFIER,
    LET,
    TRUE, FALSE,
    AND, OR, NOT,

    // Structural
    EOF,
    ERROR
}
