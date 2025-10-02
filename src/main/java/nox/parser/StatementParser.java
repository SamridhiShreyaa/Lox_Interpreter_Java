package nox.parser;

import java.util.ArrayList;
import java.util.List;

public class StatementParser {

    public static List<Stmt> parse(String source) {
        List<Stmt> statements = new ArrayList<>();

        // First, remove line comments but preserve the structure for multi-line strings
        StringBuilder cleanedSource = new StringBuilder();
        String[] lines = source.split("\n", -1); // -1 to preserve empty lines
        
        boolean inString = false;
        for (String line : lines) {
            StringBuilder cleanedLine = new StringBuilder();
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (c == '"' && (i == 0 || line.charAt(i-1) != '\\')) {
                    inString = !inString;
                }
                
                // If we encounter // and we're not in a string, ignore the rest of the line
                if (!inString && c == '/' && i + 1 < line.length() && line.charAt(i + 1) == '/') {
                    break;
                }
                cleanedLine.append(c);
            }
            
            String trimmedLine = cleanedLine.toString().trim();
            if (!trimmedLine.isEmpty() || inString) {
                cleanedSource.append(cleanedLine.toString()).append("\n");
            }
        }
        
        // Now split by semicolons, being careful about strings
        String sourceStr = cleanedSource.toString();
        List<String> statementStrings = new ArrayList<>();
        StringBuilder currentStatement = new StringBuilder();
        inString = false;
        
        for (int i = 0; i < sourceStr.length(); i++) {
            char c = sourceStr.charAt(i);
            
            if (c == '"' && (i == 0 || sourceStr.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (c == ';' && !inString) {
                String stmt = currentStatement.toString().trim();
                if (!stmt.isEmpty()) {
                    statementStrings.add(stmt);
                }
                currentStatement = new StringBuilder();
            } else {
                currentStatement.append(c);
            }
        }
        
        // Handle the last statement if it doesn't end with semicolon
        String lastStmt = currentStatement.toString().trim();
        if (!lastStmt.isEmpty()) {
            statementStrings.add(lastStmt);
        }
        
        // Parse each statement
        for (String stmtStr : statementStrings) {
            String trimmed = stmtStr.trim();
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
                Expr expr = LiteralParser.parseLiteral(trimmed);
                statements.add(new Stmt.Expression(expr));
            }
        }
        return statements;
    }
}