package nox.parser;

import java.util.ArrayList;
import java.util.List;

public class StatementParser {

    public static List<Stmt> parse(String source) {
        List<Stmt> statements = new ArrayList<>();

        // Remove comments while preserving string content
        StringBuilder cleanedSource = new StringBuilder();
        boolean inString = false;
        
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            
            // Track if we're inside a string
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
                cleanedSource.append(c);
            }
            // Skip comments outside of strings
            else if (!inString && c == '/' && i + 1 < source.length() && source.charAt(i + 1) == '/') {
                // Skip until end of line
                while (i < source.length() && source.charAt(i) != '\n') {
                    i++;
                }
                if (i < source.length()) {
                    cleanedSource.append('\n'); // Preserve the newline
                }
            }
            else {
                cleanedSource.append(c);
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
                
            if (trimmed.startsWith("print ")) {
                String exprSource = trimmed.substring(5).trim();
                if (exprSource.isEmpty()) {
                    throw new RuntimeException("Expected expression after 'print'.");
                }
                Expr expr = LiteralParser.parseLiteral(exprSource);
                statements.add(new Stmt.Print(expr));
            } else if (trimmed.startsWith("var ")) {
                String varDecl = trimmed.substring(4).trim();
                int equalsIndex = varDecl.indexOf('=');
                
                if (equalsIndex == -1) {
                    // var name; (no initializer)
                    String varName = varDecl.trim();
                    if (!isValidIdentifier(varName)) {
                        throw new RuntimeException("Invalid variable name: " + varName);
                    }
                    statements.add(new Stmt.Var(varName, null));
                } else {
                    // var name = expression;
                    String varName = varDecl.substring(0, equalsIndex).trim();
                    String initExpr = varDecl.substring(equalsIndex + 1).trim();
                    
                    if (!isValidIdentifier(varName)) {
                        throw new RuntimeException("Invalid variable name: " + varName);
                    }
                    if (initExpr.isEmpty()) {
                        throw new RuntimeException("Expected expression after '='.");
                    }
                    
                    Expr initializer = LiteralParser.parseLiteral(initExpr);
                    statements.add(new Stmt.Var(varName, initializer));
                }
            } else {
                Expr expr = LiteralParser.parseLiteral(trimmed);
                statements.add(new Stmt.Expression(expr));
            }
        }
        return statements;
    }
    
    private static boolean isValidIdentifier(String s) {
        if (s.isEmpty()) return false;
        if (!Character.isJavaIdentifierStart(s.charAt(0))) return false;
        for (int i = 1; i < s.length(); i++) {
            if (!Character.isJavaIdentifierPart(s.charAt(i))) return false;
        }
        // Don't allow reserved words
        if (s.equals("true") || s.equals("false") || s.equals("nil") || 
            s.equals("print") || s.equals("var")) {
            return false;
        }
        return true;
    }
}