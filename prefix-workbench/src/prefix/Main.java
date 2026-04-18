package prefix;

import java.util.List;
import prefix.ast.Node;
import prefix.lexer.Scanner;
import prefix.lexer.Token;
import prefix.parser.ParseException;
import prefix.parser.Parser;


/**
 * Main.java  —  Prefix Expression Workbench Entry Point
 *
 * Runs the compiler front-end pipeline:
 *   1. Scanner  — source text  →  token stream
 *   2. Parser   — token stream →  AST
 *   3. Pretty-print both the token stream and the AST
 *
 * Usage:
 *   java prefix.Main                   (interactive REPL mode)
 *   java prefix.Main "expr"            (single expression from command line)
 *
 * The pipeline is intentionally split into visible stages so each stage
 * can be tested and inspected independently — a requirement of the project spec.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0) {
            // ---- Single expression mode ----
            String source = String.join(" ", args);
            runPipeline(source);
        } else {
            // ---- Interactive REPL mode ----
            System.out.println("==============================================");
            System.out.println("  Prefix Expression Workbench  (REPL mode)  ");
            System.out.println("  Type an expression and press Enter.        ");
            System.out.println("  Type 'exit' to quit.                       ");
            System.out.println("==============================================\n");

            java.util.Scanner stdin = new java.util.Scanner(System.in);
            while (true) {
                System.out.print("prefix> ");
                if (!stdin.hasNextLine()) break;
                String line = stdin.nextLine().trim();
                if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) break;
                if (line.isEmpty()) continue;
                runPipeline(line);
                System.out.println();
            }
            System.out.println("Goodbye.");
        }
    }

    // ------------------------------------------------------------------ //

    /**
     * Runs the full scanner → parser → AST pipeline on a single source string.
     * Prints each stage's output, and catches + reports errors gracefully.
     */
    public static void runPipeline(String source) {
        System.out.println("──────────────────────────────────────");
        System.out.println("INPUT:   " + source);
        System.out.println("──────────────────────────────────────");

        // ---- Stage 1: Scan ----
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.tokenize();

        System.out.println("\n[STAGE 1] TOKEN STREAM");
        for (Token t : tokens) {
            System.out.println("  " + t);
        }

        if (scanner.hasErrors()) {
            System.out.println("\n[LEXICAL ERRORS]");
            for (String err : scanner.getErrors()) {
                System.out.println("  " + err);
            }
            System.out.println("⚠  Lexical errors detected. Attempting to continue parsing...");
        }

        // ---- Stage 2: Parse ----
        System.out.println("\n[STAGE 2] AST");
        try {
            Parser parser = new Parser(tokens);
            Node.Program program = parser.parseProgram();
            System.out.println(program.prettyPrint(0));
            System.out.println("\n✓ Parse successful.");
        } catch (ParseException e) {
            System.out.println("  ✗ " + e.getMessage());
        }
    }
}
