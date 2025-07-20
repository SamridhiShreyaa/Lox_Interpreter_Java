package nox.parser;

import java.util.ArrayList;
import java.util.List;

public class StatementParser {

    public static List<Stmt> parse(String source) {
        List<Stmt> statements = new ArrayList<>();

        String[] lines = source.split(";");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) 
                continue;
            
            // Skip comments that start with //
            if (trimmed.startsWith("//"))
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