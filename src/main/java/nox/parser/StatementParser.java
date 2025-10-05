package nox.parser;

import java.util.ArrayList;
import java.util.List;

public class StatementParser {

    public static List<Stmt> parse(String source) {
        return parseStatements(source, 1).statements;
    }
    
    private static class ParseResult {
        List<Stmt> statements;
        int endIndex;
        int line;
        
        ParseResult(List<Stmt> statements, int endIndex, int line) {
            this.statements = statements;
            this.endIndex = endIndex;
            this.line = line;
        }
    }
    
    private static ParseResult parseStatements(String source, int startLine) {
        List<Stmt> statements = new ArrayList<>();
        int i = 0;
        int lineNumber = startLine;
        
        while (i < source.length()) {
            char c = source.charAt(i);
            
            // Skip whitespace
            if (Character.isWhitespace(c)) {
                if (c == '\n') lineNumber++;
                i++;
                continue;
            }
            
            // Skip comments
            if (c == '/' && i + 1 < source.length() && source.charAt(i + 1) == '/') {
                while (i < source.length() && source.charAt(i) != '\n') {
                    i++;
                }
                if (i < source.length()) {
                    lineNumber++;
                    i++;
                }
                continue;
            }
            
            // Handle block start
            if (c == '{') {
                i++; // skip '{'
                int blockStartLine = lineNumber;
                ParseResult blockResult = parseBlock(source, i, lineNumber);
                statements.add(new Stmt.Block(blockResult.statements));
                i = blockResult.endIndex;
                lineNumber = blockResult.line;
                continue;
            }
            
            // Find the end of the statement (semicolon or newline for some cases)
            int stmtStart = i;
            int stmtLine = lineNumber;
            StringBuilder stmt = new StringBuilder();
            boolean inString = false;
            int braceDepth = 0;
            
            while (i < source.length()) {
                c = source.charAt(i);
                
                if (c == '\n') lineNumber++;
                
                if (c == '"' && (i == 0 || source.charAt(i - 1) != '\\')) {
                    inString = !inString;
                }
                
                if (!inString) {
                    if (c == '{') braceDepth++;
                    if (c == '}') braceDepth--;
                    
                    if (c == ';' && braceDepth == 0) {
                        i++; // skip semicolon
                        break;
                    }
                }
                
                stmt.append(c);
                i++;
            }
            
            String stmtStr = stmt.toString().trim();
            if (!stmtStr.isEmpty()) {
                Stmt parsedStmt = parseStatement(stmtStr, stmtLine);
                if (parsedStmt != null) {
                    statements.add(parsedStmt);
                }
            }
        }
        
        return new ParseResult(statements, i, lineNumber);
    }
    
    private static ParseResult parseBlock(String source, int startIndex, int startLine) {
        List<Stmt> statements = new ArrayList<>();
        int i = startIndex;
        int lineNumber = startLine;
        
        while (i < source.length()) {
            char c = source.charAt(i);
            
            // Skip whitespace
            if (Character.isWhitespace(c)) {
                if (c == '\n') lineNumber++;
                i++;
                continue;
            }
            
            // Skip comments
            if (c == '/' && i + 1 < source.length() && source.charAt(i + 1) == '/') {
                while (i < source.length() && source.charAt(i) != '\n') {
                    i++;
                }
                if (i < source.length()) {
                    lineNumber++;
                    i++;
                }
                continue;
            }
            
            // Handle block end
            if (c == '}') {
                i++; // skip '}'
                return new ParseResult(statements, i, lineNumber);
            }
            
            // Handle nested block
            if (c == '{') {
                i++; // skip '{'
                ParseResult nestedBlock = parseBlock(source, i, lineNumber);
                statements.add(new Stmt.Block(nestedBlock.statements));
                i = nestedBlock.endIndex;
                lineNumber = nestedBlock.line;
                continue;
            }
            
            // Parse regular statement
            int stmtLine = lineNumber;
            StringBuilder stmt = new StringBuilder();
            boolean inString = false;
            int braceDepth = 0;
            
            while (i < source.length()) {
                c = source.charAt(i);
                
                if (c == '\n') lineNumber++;
                
                if (c == '"' && (i == 0 || source.charAt(i - 1) != '\\')) {
                    inString = !inString;
                }
                
                if (!inString) {
                    if (c == '{') braceDepth++;
                    if (c == '}') {
                        if (braceDepth == 0) break; // End of block
                        braceDepth--;
                    }
                    
                    if (c == ';' && braceDepth == 0) {
                        i++; // skip semicolon
                        break;
                    }
                }
                
                stmt.append(c);
                i++;
            }
            
            String stmtStr = stmt.toString().trim();
            if (!stmtStr.isEmpty()) {
                Stmt parsedStmt = parseStatement(stmtStr, stmtLine);
                if (parsedStmt != null) {
                    statements.add(parsedStmt);
                }
            }
        }
        
        // If we reach here, the block was never closed
        System.err.println("[line " + lineNumber + "] Error at end: Expect '}'.");
        System.exit(65);
        return null;
    }
    
    private static Stmt parseStatement(String trimmed, int line) {
        if (trimmed.isEmpty()) return null;
        
        // Check for print statement
        if (trimmed.equals("print") || trimmed.startsWith("print ") || trimmed.startsWith("print\t")) {
            if (trimmed.equals("print")) {
                System.err.println("[line " + line + "] Error at ';': Expect expression.");
                System.exit(65);
            }
            
            int printLen = 5;
            if (trimmed.length() <= printLen) {
                System.err.println("[line " + line + "] Error at ';': Expect expression.");
                System.exit(65);
            }
            
            String exprSource = trimmed.substring(printLen).trim();
            
            if (exprSource.isEmpty()) {
                System.err.println("[line " + line + "] Error at ';': Expect expression.");
                System.exit(65);
            }
            
            Expr expr = LiteralParser.parseLiteral(exprSource, line);
            return new Stmt.Print(expr);
        }
        
        // Check for var statement
        if (trimmed.startsWith("var ")) {
            String varDecl = trimmed.substring(4).trim();
            
            int equalsIndex = -1;
            boolean inStr = false;
            for (int i = 0; i < varDecl.length(); i++) {
                char c = varDecl.charAt(i);
                if (c == '"' && (i == 0 || varDecl.charAt(i-1) != '\\')) {
                    inStr = !inStr;
                }
                if (!inStr && c == '=' && (i == 0 || (varDecl.charAt(i-1) != '!' && varDecl.charAt(i-1) != '=' && varDecl.charAt(i-1) != '<' && varDecl.charAt(i-1) != '>'))) {
                    if (i + 1 < varDecl.length() && varDecl.charAt(i+1) != '=') {
                        equalsIndex = i;
                        break;
                    }
                }
            }
            
            if (equalsIndex == -1) {
                String varName = varDecl.trim();
                if (!isValidIdentifier(varName)) {
                    throw new RuntimeException("Invalid variable name: " + varName);
                }
                return new Stmt.Var(varName, null);
            } else {
                String varName = varDecl.substring(0, equalsIndex).trim();
                String initExpr = varDecl.substring(equalsIndex + 1).trim();
                
                if (!isValidIdentifier(varName)) {
                    throw new RuntimeException("Invalid variable name: " + varName);
                }
                if (initExpr.isEmpty()) {
                    throw new RuntimeException("Expected expression after '='.");
                }
                
                Expr initializer = LiteralParser.parseLiteral(initExpr, line);
                return new Stmt.Var(varName, initializer);
            }
        }
        
        // Expression statement
        Expr expr = LiteralParser.parseLiteral(trimmed, line);
        return new Stmt.Expression(expr);
    }
    
    private static boolean isValidIdentifier(String s) {
        if (s.isEmpty()) return false;
        if (!Character.isJavaIdentifierStart(s.charAt(0))) return false;
        for (int i = 1; i < s.length(); i++) {
            if (!Character.isJavaIdentifierPart(s.charAt(i))) return false;
        }
        if (s.equals("true") || s.equals("false") || s.equals("nil") || 
            s.equals("print") || s.equals("var")) {
            return false;
        }
        return true;
    }
}