package nox;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import nox.interpreter.Interpreter;
import nox.parser.Expr;
import nox.parser.LiteralParser;
import nox.parser.Parser;

public class Main {
  public static void main(String[] args) {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    System.err.println("Logs from your program will appear here!");

    if (args.length < 2) {
      System.err.println("Usage: ./your_program.sh tokenize <filename>");
      System.exit(1);
    }

    String command = args[0];
    String filename = args[1];

    if (!command.equals("tokenize")) {
      System.err.println("Unknown command: " + command);
      System.exit(1);
    }

    String fileContents = "";
    try {
      fileContents = Files.readString(Path.of(filename));
    } catch (IOException e) {
      System.err.println("Error reading file: " + e.getMessage());
      System.exit(1);
    }
    
    // Uncomment this block to pass the first stage
    
     if (command.equals("tokenize")) {
            Parser scanner = new Parser();
            boolean error = scanner.tokenize(fileContents);
            System.out.println("EOF  null");
            System.exit(error ? 65 : 0);
        } else if (command.equals("evaluate")) {
            Expr expr = LiteralParser.parseLiteral(fileContents.trim());
            Interpreter interpreter = new Interpreter();
            Object result = interpreter.evaluate(expr);
            System.out.println(result == null ? "nil" : result.toString());
        } else {
            System.err.println("Unknown command: " + command);
            System.exit(1);
        }
  }
}
