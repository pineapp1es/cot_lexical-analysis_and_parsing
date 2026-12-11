package toc.assignment2.cot;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Cot {
    // private static final Interpreter interpreter = new Interpreter();

    private static boolean erroredOut = false;

    public static void main(String[] args) throws IOException {
        if (args.length > 1) {
            System.out.println("Usage: jcot [script]");
            System.exit(64);
        } else if (args.length == 1) {
            runFile(args[0]);
        } else {
            runPrompt();
        }
    }

    private static void runFile(String filePath) throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(filePath));
        run(new String(bytes), false);

        if (erroredOut) System.exit(65);
    }

    private static void runPrompt() throws IOException {
        InputStreamReader input = new InputStreamReader(System.in);
        BufferedReader reader = new BufferedReader(input);

        while(true) {
            System.out.print("> ");
            String line = reader.readLine();
            if (line == null) break;
            run(line, true);
            erroredOut = false;
        }
    }
    private static void run(String source, boolean isREPL) {
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();

        Parser parser = new Parser(tokens);

        List<Stmt> statements = parser.parse();
        if (erroredOut) return;

        AstPrinter printer = new AstPrinter();

        for (Stmt stmt : statements) {
            System.out.println(printer.print(stmt));
        }
    }

    static void error(int line, String message) {
        report(line, "", message);
    }

    private static void report(int line, String where, String message) {
        System.out.println("[line " + line + "] Error" + where + ": " + message);

        erroredOut = true;
    }

    static void error(Token token, String msg) {
        if (token.type == TokenType.EOF)
            report(token.line, " at end", msg);
        else
            report(token.line, " at '" + token.lexeme + "'", msg);
    }
}
