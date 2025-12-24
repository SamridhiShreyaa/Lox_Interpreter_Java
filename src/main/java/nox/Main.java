package nox;

import nox.parser.*;
import nox.interpreter.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.err.println("Logs from your program will appear here!");

        if (args.length < 2) {
        System.err.println("Usage: ./your_program.sh <command> what <filename>");
        System.exit(1);
        }

        String command = args[0];
        String filename = args[1];
        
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
            }
            
            else if (command.equals("evaluate")) {
                Interpreter interpreter = new Interpreter();
                try {
                    Expr expr = LiteralParser.parseLiteral(fileContents.trim());
                    Object result = interpreter.evaluate(expr);

                    if (result instanceof Double) {
                        double num = (Double) result;
                        if (num == (long) num)
                            System.out.println(String.format("%d", (long) num));
                        else
                            System.out.println(num);
                    } else {
                        System.out.println(result == null ? "nil" : result.toString());
                    }

                    System.exit(0);
                } catch (RuntimeError error) {
                    // Runtime error from invalid unary operand (like -"hello")
                    System.err.println(error.getMessage());
                    System.err.println("[line " + error.token.line + "]");
                    System.exit(70); // Runtime error exit code
                } catch (RuntimeException e) {
                    // Optional: Catch any syntax error from parser
                    System.err.println("Error: " + e.getMessage());
                    System.exit(65); // Syntax error exit code
                }
            }

            else if (command.equals("parse")) {
                try {
                    Expr expr = LiteralParser.parseLiteral(fileContents.trim());
                    AstPrinter printer = new AstPrinter();
                    System.out.println(printer.print(expr));
                    System.exit(0);
                } catch (RuntimeException e) {
                    System.err.println("Syntax error: " + e.getMessage());
                    System.exit(65);
                }
            }
            else if (command.equals("run")) {
                Interpreter interpreter = new Interpreter();
                try {
                    List<Stmt> statements = StatementParser.parse(fileContents.trim());
                    
                    // Resolve variables before execution
                    Resolver resolver = new Resolver(interpreter);
                    resolver.resolve(statements);
                    
                    interpreter.executeAll(statements);
                    System.exit(0);
                } catch (ResolverError error) {
                    System.err.println("[line " + error.line + "] Error at '" + error.varName + "': " + error.getMessage());
                    System.exit(65);
                } catch (RuntimeError error) {
                    System.err.println(error.getMessage());
                    System.err.println("[line " + error.token.line + "]");
                    System.exit(70);
                } catch (RuntimeException e) {
                    System.err.println("Syntax error: " + e.getMessage());
                    System.exit(65);
                }
            }
            else {
                System.err.println("Unknown command: " + command);
                System.exit(1);
            }
    }
}
