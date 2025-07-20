package nox.parser;

import java.util.ArrayList;
import java.util.List;

public class StatementParser {

    public static List<Stmt> parse(String source) {
        List<Stmt> statements = new ArrayList<>();

        // First, remove comments
        String[] lines = source.split("\n");
        StringBuilder cleanedSource = new StringBuilder();
        
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("//")) {
                continue;
            }
            cleanedSource.append(line).append("\n");
        }
        
        // Now split by semicolons
        String[] statements_raw = cleanedSource.toString().split(";");
        for (String stmt : statements_raw) {
            String trimmed = stmt.trim();
            if (trimmed.isEmpty()) 
                continue;
                
            if (trimmed.startsWith("print")) {
                String exprSource = trimmed.substring(5).trim();
                if (exprSource.isEmpty()) {
                    throw new RuntimeException("Expected expression after 'print'.");
                }
                Expr expr = LiteralParser.parseLiteral(exprSource);
                statements.add(new Stmt.Print(expr));
            } else {
                throw new RuntimeException("Unknown statement: " + trimmed);
            }
        }
        return statements;
    }
}