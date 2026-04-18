package prefix.ast;

/**
 * Node.java  —  Abstract Syntax Tree Node Hierarchy
 *
 * Every construct in the prefix language maps to a distinct Node subclass.
 * The hierarchy is sealed: only the inner classes defined here can exist,
 * which makes exhaustive switch/visitor patterns safe and clear.
 *
 * NODE KINDS
 * ----------
 * IntLiteral    — integer constant, e.g. 42
 * BoolLiteral   — boolean constant, true / false
 * Identifier    — variable name, e.g. x
 * BinaryOp      — arithmetic:   (+ e1 e2), (- e1 e2), (* e1 e2), (/ e1 e2)
 * CompareOp     — comparison:   (< e1 e2), (> e1 e2), (= e1 e2)
 * BoolBinaryOp  — logical:      (and e1 e2), (or e1 e2)
 * BoolUnaryOp   — logical:      (not e)
 * LetExpr       — binding:      (let x 10)
 * Program       — root; list of top-level expressions
 *
 * DESIGN DECISION: The AST is purely structural — it captures WHAT was written,
 * not what it evaluates to. No evaluation happens here.  The tree can be pretty-
 * printed, traversed for code generation, or type-checked independently.
 */
public abstract class Node {

    /** Pretty-print with indentation. Override in every subclass. */
    public abstract String prettyPrint(int indent);

    protected String pad(int indent) {
        return "  ".repeat(indent);
    }

    // ======================================================= //
    //  Leaf nodes                                              //
    // ======================================================= //

    public static class IntLiteral extends Node {
        public final int value;
        public IntLiteral(int value) { this.value = value; }

        @Override public String prettyPrint(int indent) {
            return pad(indent) + "IntLiteral(" + value + ")";
        }
    }

    public static class BoolLiteral extends Node {
        public final boolean value;
        public BoolLiteral(boolean value) { this.value = value; }

        @Override public String prettyPrint(int indent) {
            return pad(indent) + "BoolLiteral(" + value + ")";
        }
    }

    public static class Identifier extends Node {
        public final String name;
        public Identifier(String name) { this.name = name; }

        @Override public String prettyPrint(int indent) {
            return pad(indent) + "Identifier(" + name + ")";
        }
    }

    // ======================================================= //
    //  Compound nodes                                          //
    // ======================================================= //

    public static class BinaryOp extends Node {
        public final String operator;   // "+", "-", "*", "/"
        public final Node   left;
        public final Node   right;

        public BinaryOp(String operator, Node left, Node right) {
            this.operator = operator;
            this.left     = left;
            this.right    = right;
        }

        @Override public String prettyPrint(int indent) {
            return pad(indent) + "BinaryOp(" + operator + ")\n"
                 + left.prettyPrint(indent + 1) + "\n"
                 + right.prettyPrint(indent + 1);
        }
    }

    public static class CompareOp extends Node {
        public final String operator;   // "<", ">", "="
        public final Node   left;
        public final Node   right;

        public CompareOp(String operator, Node left, Node right) {
            this.operator = operator;
            this.left     = left;
            this.right    = right;
        }

        @Override public String prettyPrint(int indent) {
            return pad(indent) + "CompareOp(" + operator + ")\n"
                 + left.prettyPrint(indent + 1) + "\n"
                 + right.prettyPrint(indent + 1);
        }
    }

    public static class BoolBinaryOp extends Node {
        public final String operator;   // "and", "or"
        public final Node   left;
        public final Node   right;

        public BoolBinaryOp(String operator, Node left, Node right) {
            this.operator = operator;
            this.left     = left;
            this.right    = right;
        }

        @Override public String prettyPrint(int indent) {
            return pad(indent) + "BoolBinaryOp(" + operator + ")\n"
                 + left.prettyPrint(indent + 1) + "\n"
                 + right.prettyPrint(indent + 1);
        }
    }

    public static class BoolUnaryOp extends Node {
        public final String operator;   // "not"
        public final Node   operand;

        public BoolUnaryOp(String operator, Node operand) {
            this.operator = operator;
            this.operand  = operand;
        }

        @Override public String prettyPrint(int indent) {
            return pad(indent) + "BoolUnaryOp(" + operator + ")\n"
                 + operand.prettyPrint(indent + 1);
        }
    }

    public static class LetExpr extends Node {
        public final String name;
        public final Node   value;

        public LetExpr(String name, Node value) {
            this.name  = name;
            this.value = value;
        }

        @Override public String prettyPrint(int indent) {
            return pad(indent) + "LetExpr(name=" + name + ")\n"
                 + value.prettyPrint(indent + 1);
        }
    }

    public static class Program extends Node {
        public final java.util.List<Node> expressions;

        public Program(java.util.List<Node> expressions) {
            this.expressions = expressions;
        }

        @Override public String prettyPrint(int indent) {
            StringBuilder sb = new StringBuilder();
            sb.append(pad(indent)).append("Program\n");
            for (int i = 0; i < expressions.size(); i++) {
                sb.append(expressions.get(i).prettyPrint(indent + 1));
                if (i < expressions.size() - 1) sb.append("\n");
            }
            return sb.toString();
        }
    }
}
