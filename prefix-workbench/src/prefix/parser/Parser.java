package prefix.parser;

import prefix.ast.Node;
import prefix.lexer.Token;
import prefix.lexer.TokenType;

import java.util.ArrayList;
import java.util.List;

/**
 * Parser.java  —  Handwritten Recursive-Descent Parser
 *
 * Consumes a token list produced by the Scanner and builds an AST.
 *
 * GRAMMAR (EBNF)
 * ==============
 *
 *   program     ::= expr* EOF
 *
 *   expr        ::= atom
 *                 | '(' arith_op  expr expr ')'
 *                 | '(' compare_op expr expr ')'
 *                 | '(' bool_binop expr expr ')'
 *                 | '(' 'not'      expr      ')'
 *                 | '(' 'let'      IDENTIFIER expr ')'
 *
 *   atom        ::= INTEGER
 *                 | 'true'
 *                 | 'false'
 *                 | IDENTIFIER
 *
 *   arith_op    ::= '+' | '-' | '*' | '/'
 *   compare_op  ::= '<' | '>' | '='
 *   bool_binop  ::= 'and' | 'or'
 *
 * RECURSIVE DESCENT STRUCTURE
 * ---------------------------
 * Each nonterminal in the grammar corresponds to exactly one private method:
 *
 *   parseProgram()  →  program
 *   parseExpr()     →  expr        (the main dispatch)
 *   parseAtom()     →  atom
 *
 * The parser uses ONE token of lookahead (the current token `tokens.get(pos)`)
 * to decide which alternative to take.
 *
 * DESIGN DECISIONS
 * ----------------
 * 1. After '(' we peek at the NEXT token to determine the construct kind.
 *    This is safe because the grammar is fully determined by that one symbol.
 * 2. All errors throw ParseException immediately (fail-fast strategy).
 *    The caller may catch and report them; the parser does not attempt recovery.
 * 3. The parser is completely stateless between calls except for `pos`.
 */
public class Parser {

    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ------------------------------------------------------------------ //
    //  Public API                                                          //
    // ------------------------------------------------------------------ //

    public Node.Program parseProgram() {
        List<Node> exprs = new ArrayList<>();
        while (current().type != TokenType.EOF) {
            exprs.add(parseExpr());
        }
        return new Node.Program(exprs);
    }

    // ------------------------------------------------------------------ //
    //  Nonterminal: expr                                                   //
    // ------------------------------------------------------------------ //

    /**
     * expr  ::=  atom
     *          | '(' operator  expr ...  ')'
     *
     * Lookahead: if current token is LPAREN we parse a compound form;
     * otherwise we parse an atom.
     */
    private Node parseExpr() {
        if (current().type == TokenType.LPAREN) {
            return parseCompoundExpr();
        } else {
            return parseAtom();
        }
    }

    /**
     * Dispatches on the operator token immediately after '('.
     * Each branch consumes '(' already; we still need to consume ')'.
     */
    private Node parseCompoundExpr() {
        Token lparen = consume(TokenType.LPAREN);

        Token op = current();

        // ---- arithmetic: (+ e e), (- e e), (* e e), (/ e e) ----
        if (op.type == TokenType.PLUS  || op.type == TokenType.MINUS ||
            op.type == TokenType.STAR  || op.type == TokenType.SLASH) {
            advance();
            Node left  = parseExpr();
            Node right = parseExpr();
            consume(TokenType.RPAREN);
            return new Node.BinaryOp(op.lexeme, left, right);
        }

        // ---- comparison: (< e e), (> e e), (= e e) ----
        if (op.type == TokenType.LT || op.type == TokenType.GT || op.type == TokenType.EQ) {
            advance();
            Node left  = parseExpr();
            Node right = parseExpr();
            consume(TokenType.RPAREN);
            return new Node.CompareOp(op.lexeme, left, right);
        }

        // ---- boolean binary: (and e e), (or e e) ----
        if (op.type == TokenType.AND || op.type == TokenType.OR) {
            advance();
            Node left  = parseExpr();
            Node right = parseExpr();
            consume(TokenType.RPAREN);
            return new Node.BoolBinaryOp(op.lexeme, left, right);
        }

        // ---- boolean unary: (not e) ----
        if (op.type == TokenType.NOT) {
            advance();
            Node operand = parseExpr();
            consume(TokenType.RPAREN);
            return new Node.BoolUnaryOp("not", operand);
        }

        // ---- let binding: (let IDENTIFIER expr) ----
        if (op.type == TokenType.LET) {
            advance();
            Token name = consume(TokenType.IDENTIFIER);
            Node  value = parseExpr();
            consume(TokenType.RPAREN);
            return new Node.LetExpr(name.lexeme, value);
        }

        // Unrecognised operator after '('
        throw new ParseException(
            "expected an operator after '(' but found '" + op.lexeme + "'",
            op.line, op.column);
    }

    // ------------------------------------------------------------------ //
    //  Nonterminal: atom                                                   //
    // ------------------------------------------------------------------ //

    /**
     * atom  ::=  INTEGER | 'true' | 'false' | IDENTIFIER
     */
    private Node parseAtom() {
        Token t = current();
        switch (t.type) {
            case INTEGER: {
                advance();
                return new Node.IntLiteral(Integer.parseInt(t.lexeme));
            }
            case TRUE: {
                advance();
                return new Node.BoolLiteral(true);
            }
            case FALSE: {
                advance();
                return new Node.BoolLiteral(false);
            }
            case IDENTIFIER: {
                advance();
                return new Node.Identifier(t.lexeme);
            }
            default:
                throw new ParseException(
                    "unexpected token '" + t.lexeme + "' — expected an expression",
                    t.line, t.column);
        }
    }

    // ------------------------------------------------------------------ //
    //  Low-level token operations                                          //
    // ------------------------------------------------------------------ //

    private Token current() {
        return tokens.get(pos);
    }

    private Token advance() {
        Token t = tokens.get(pos);
        if (t.type != TokenType.EOF) pos++;
        return t;
    }

    /**
     * Assert that the current token has the expected type, consume it, and return it.
     * Throws ParseException on mismatch.
     */
    private Token consume(TokenType expected) {
        Token t = current();
        if (t.type != expected) {
            throw new ParseException(
                "expected " + expected + " but found '" + t.lexeme + "'",
                t.line, t.column);
        }
        return advance();
    }
}
