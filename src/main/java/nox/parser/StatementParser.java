package nox.parser;

import java.util.ArrayList;
import java.util.List;

public class StatementParser {

    public static List<Stmt> parse(String source) {
        Parser parser = new Parser(source);
        return parser.parseProgram();
    }
    
    private static class Parser {
        private final String source;
        private int current = 0;
        private int line = 1;
        
        Parser(String source) {
            this.source = source;
        }
        
        List<Stmt> parseProgram() {
            List<Stmt> statements = new ArrayList<>();
            while (!isAtEnd()) {
                skipWhitespaceAndComments();
                if (isAtEnd()) break;
                statements.add(declaration());
            }
            return statements;
        }
        
        private Stmt declaration() {
            try {
                if (match("class")) return classDeclaration();
                if (match("fun")) return functionDeclaration();
                if (match("var")) return varDeclaration();
                return statement();
            } catch (RuntimeException e) {
                throw e;
            }
        }
        
        private Stmt classDeclaration() {
            skipWhitespace();
            int declarationLine = line;
            String name = parseIdentifier();
            
            skipWhitespace();
            Expr.Variable superclass = null;
            if (peek() == '<') {
                advance();
                skipWhitespace();
                String superclassName = parseIdentifier();
                superclass = new Expr.Variable(superclassName, line);
                skipWhitespace();
            }
            
            consume('{', "Expect '{' before class body.");
            
            // Parse methods
            java.util.List<Stmt.Function> methods = new java.util.ArrayList<>();
            skipWhitespaceAndComments();
            
            while (!isAtEnd() && peek() != '}') {
                skipWhitespaceAndComments();
                if (peek() == '}') break;
                
                // Parse method (similar to function but without 'fun' keyword)
                int methodLine = line;
                String methodName = parseIdentifier();
                
                skipWhitespace();
                consume('(', "Expect '(' after method name.");
                
                java.util.List<String> parameters = new java.util.ArrayList<>();
                skipWhitespace();
                
                if (peek() != ')') {
                    do {
                        skipWhitespace();
                        parameters.add(parseIdentifier());
                        skipWhitespace();
                        
                        if (peek() == ',') {
                            advance();
                            skipWhitespace();
                        } else {
                            break;
                        }
                    } while (peek() != ')');
                }
                
                consume(')', "Expect ')' after parameters.");
                
                skipWhitespace();
                consume('{', "Expect '{' before method body.");
                
                java.util.List<Stmt> body = new java.util.ArrayList<>();
                while (!isAtEnd() && peek() != '}') {
                    skipWhitespaceAndComments();
                    if (peek() == '}') break;
                    body.add(declaration());
                }
                
                consume('}', "Expect '}' after method body.");
                
                methods.add(new Stmt.Function(methodName, parameters, body, methodLine));
                skipWhitespaceAndComments();
            }
            
            consume('}', "Expect '}' after class body.");
            
            return new Stmt.Class(name, superclass, methods, declarationLine);
        }
        
        private Stmt functionDeclaration() {
            skipWhitespace();
            int declarationLine = line;
            String name = parseIdentifier();
            
            skipWhitespace();
            consume('(', "Expect '(' after function name.");
            
            java.util.List<String> parameters = new java.util.ArrayList<>();
            skipWhitespace();
            
            if (peek() != ')') {
                do {
                    skipWhitespace();
                    parameters.add(parseIdentifier());
                    skipWhitespace();
                    
                    if (peek() == ',') {
                        advance();
                        skipWhitespace();
                    } else {
                        break;
                    }
                } while (peek() != ')');
            }
            
            consume(')', "Expect ')' after parameters.");
            
            skipWhitespace();
            consume('{', "Expect '{' before function body.");
            
            java.util.List<Stmt> body = new java.util.ArrayList<>();
            while (!isAtEnd() && peek() != '}') {
                skipWhitespaceAndComments();
                if (peek() == '}') break;
                body.add(declaration());
            }
            
            consume('}', "Expect '}' after function body.");
            
            return new Stmt.Function(name, parameters, body, declarationLine);
        }
        
        private Stmt varDeclaration() {
            skipWhitespace();
            int declarationLine = line;
            String name = parseIdentifier();
            
            Expr initializer = null;
            skipWhitespace();
            
            if (peek() == '=') {
                advance();
                skipWhitespace();
                int exprLine = line;
                String expr = parseExpression();
                initializer = LiteralParser.parseLiteral(expr, exprLine);
            }
            
            consume(';', "Expect ';' after variable declaration.");
            return new Stmt.Var(name, initializer, declarationLine);
        }
        
        private Stmt statement() {
            skipWhitespace();
            
            if (match("if")) return ifStatement();
            if (match("while")) return whileStatement();
            if (match("for")) return forStatement();
            if (match("return")) return returnStatement();
            if (peek() == '{') return blockStatement();
            if (match("print")) return printStatement();
            
            return expressionStatement();
        }
        
        private Stmt ifStatement() {
            skipWhitespace();
            consume('(', "Expect '(' after 'if'.");
            
            int exprLine = line;
            String conditionStr = parseParenthesizedExpression();
            Expr condition = LiteralParser.parseLiteral(conditionStr, exprLine);
            
            skipWhitespace();
            Stmt thenBranch = statement();
            
            Stmt elseBranch = null;
            skipWhitespace();
            if (match("else")) {
                skipWhitespace();
                elseBranch = statement();
            }
            
            return new Stmt.If(condition, thenBranch, elseBranch);
        }
        
        private Stmt whileStatement() {
            skipWhitespace();
            consume('(', "Expect '(' after 'while'.");
            
            int exprLine = line;
            String conditionStr = parseParenthesizedExpression();
            Expr condition = LiteralParser.parseLiteral(conditionStr, exprLine);
            
            skipWhitespace();
            Stmt body = statement();
            
            return new Stmt.While(condition, body);
        }
        
        private Stmt blockStatement() {
            advance(); // consume '{'
            List<Stmt> statements = new ArrayList<>();
            
            while (!isAtEnd() && peek() != '}') {
                skipWhitespaceAndComments();
                if (peek() == '}') break;
                statements.add(declaration());
            }
            
            if (isAtEnd()) {
                System.err.println("[line " + line + "] Error at end: Expect '}'.");
                System.exit(65);
            }
            
            consume('}', "Expect '}' after block.");
            return new Stmt.Block(statements);
        }
        
        private Stmt printStatement() {
            skipWhitespace();
            if (peek() == ';') {
                System.err.println("[line " + line + "] Error at ';': Expect expression.");
                System.exit(65);
            }
            
            int exprLine = line;
            String expr = parseExpression();
            if (expr.isEmpty()) {
                System.err.println("[line " + line + "] Error at ';': Expect expression.");
                System.exit(65);
            }
            
            Expr expression = LiteralParser.parseLiteral(expr, exprLine);
            consume(';', "Expect ';' after value.");
            return new Stmt.Print(expression);
        }
        
        private Stmt expressionStatement() {
            int exprLine = line;
            String expr = parseExpression();
            Expr expression = LiteralParser.parseLiteral(expr, exprLine);
            consume(';', "Expect ';' after expression.");
            return new Stmt.Expression(expression);
        }
        
        private Stmt returnStatement() {
            int returnLine = line;
            skipWhitespace();
            
            Expr value = null;
            if (peek() != ';') {
                String expr = parseExpression();
                if (!expr.isEmpty()) {
                    value = LiteralParser.parseLiteral(expr, returnLine);
                }
            }
            
            consume(';', "Expect ';' after return value.");
            return new Stmt.Return(value, returnLine);
        }
        
        private Stmt forStatement() {
            skipWhitespace();
            consume('(', "Expect '(' after 'for'.");
            
            // Parse initializer
            Stmt initializer = null;
            skipWhitespace();
            if (peek() == ';') {
                advance();
            } 
            else if (match("var")) {
                initializer = varDeclaration();
            } 
            else {
                initializer = expressionStatement();
            }

            // Parse condition
            Expr condition = null;
            skipWhitespace();
            if (peek() != ';') {
                int exprLine = line;
                String condExpr = parseExpression();
                condition = LiteralParser.parseLiteral(condExpr, exprLine);
            }
            consume(';', "Expect ';' after loop condition.");

            // Parse increment
            Expr increment = null;
            skipWhitespace();
            if (peek() != ')') {
                int exprLine = line;
                String incExpr = parseUntilCloseParen();
                increment = LiteralParser.parseLiteral(incExpr, exprLine);
            }
            consume(')', "Expect ')' after for clauses.");

            skipWhitespace();
            Stmt body = statement();

            // Desugar: for loop -> while loop
            // If there's an increment, add it to the end of the body
            if (increment != null) {
                body = new Stmt.Block(java.util.Arrays.asList(
                    body,
                    new Stmt.Expression(increment)
                ));
            }
            
            // Create while loop with condition (default to true if omitted)
            if (condition == null) {
                condition = new Expr.Literal(true);
            }
            body = new Stmt.While(condition, body);
            
            // If there's an initializer, run it before the loop
            if (initializer != null) {
                body = new Stmt.Block(java.util.Arrays.asList(initializer, body));
            }
            
            return body;
        } 
        
        // Parse expression until semicolon, respecting string literals and nested structures
        private String parseExpression() {
            StringBuilder expr = new StringBuilder();
            boolean inString = false;
            int parenDepth = 0;
            int braceDepth = 0;
            
            while (!isAtEnd()) {
                char c = peek();
                
                if (c == '\n') line++;
                
                if (c == '"' && (current == 0 || source.charAt(current - 1) != '\\')) {
                    inString = !inString;
                }
                
                if (!inString) {
                    if (c == '(') parenDepth++;
                    if (c == ')') parenDepth--;
                    if (c == '{') braceDepth++;
                    if (c == '}') braceDepth--;
                    
                    // Stop at semicolon only if not nested
                    if (c == ';' && parenDepth == 0 && braceDepth == 0) {
                        break;
                    }
                }
                
                expr.append(c);
                advance();
            }
            
            return expr.toString().trim();
        }
        
        // Parse expression inside parentheses (for if/while conditions)
        private String parseParenthesizedExpression() {
            StringBuilder expr = new StringBuilder();
            boolean inString = false;
            int depth = 1;
            
            while (!isAtEnd() && depth > 0) {
                char c = peek();
                
                if (c == '\n') line++;
                
                if (c == '"' && (current == 0 || source.charAt(current - 1) != '\\')) {
                    inString = !inString;
                }
                
                if (!inString) {
                    if (c == '(') depth++;
                    if (c == ')') {
                        depth--;
                        if (depth == 0) {
                            advance(); // consume closing ')'
                            break;
                        }
                    }
                }
                
                expr.append(c);
                advance();
            }
            
            return expr.toString().trim();
        }
        
        // Parse valid identifier (variable name)
        private String parseIdentifier() {
            StringBuilder name = new StringBuilder();
            
            if (!Character.isJavaIdentifierStart(peek())) {
                throw new RuntimeException("Expected identifier.");
            }
            
            while (!isAtEnd() && Character.isJavaIdentifierPart(peek())) {
                name.append(peek());
                advance();
            }
            
            String identifier = name.toString();
            
            // Reserved words cannot be used as identifiers
            if (identifier.equals("true") || identifier.equals("false") || 
                identifier.equals("nil") || identifier.equals("print") || 
                identifier.equals("var") || identifier.equals("if") || 
                identifier.equals("else") || identifier.equals("while") ||
                identifier.equals("for") || identifier.equals("and") || 
                identifier.equals("or") || identifier.equals("fun") ||
                identifier.equals("return")) {
                throw new RuntimeException("Cannot use reserved word as identifier: " + identifier);
            }
            
            return identifier;
        }
        
        // Check if next characters match keyword (and not part of larger identifier)
        private boolean match(String keyword) {
            skipWhitespace();
            if (isAtEnd()) return false;
            
            int start = current;
            for (int i = 0; i < keyword.length(); i++) {
                if (isAtEnd() || peek() != keyword.charAt(i)) {
                    current = start;
                    return false;
                }
                advance();
            }
            
            // Ensure keyword is not part of a larger identifier
            if (!isAtEnd() && Character.isJavaIdentifierPart(peek())) {
                current = start;
                return false;
            }
            
            return true;
        }
        
        // Consume expected character or exit with error
        private void consume(char expected, String message) {
            skipWhitespace();
            if (peek() != expected) {
                System.err.println("[line " + line + "] Error: " + message);
                System.exit(65);
            }
            advance();
        }
        
        private void skipWhitespace() {
            while (!isAtEnd() && Character.isWhitespace(peek())) {
                if (peek() == '\n') line++;
                advance();
            }
        }
        
        // Skip whitespace and line comments
        private void skipWhitespaceAndComments() {
            while (true) {
                skipWhitespace();
                if (isAtEnd()) break;
                
                if (peek() == '/' && peekNext() == '/') {
                    // Skip until end of line
                    while (!isAtEnd() && peek() != '\n') {
                        advance();
                    }
                    if (!isAtEnd()) {
                        line++;
                        advance();
                    }
                } else {
                    break;
                }
            }
        }
        
        private char peek() {
            if (isAtEnd()) return '\0';
            return source.charAt(current);
        }
        
        private char peekNext() {
            if (current + 1 >= source.length()) return '\0';
            return source.charAt(current + 1);
        }
        
        private char advance() {
            return source.charAt(current++);
        }
        
        private boolean isAtEnd() {
            return current >= source.length();
        }

        // Parse until closing paren (for increment clause in for loop)
        private String parseUntilCloseParen() {
            StringBuilder result = new StringBuilder();
            boolean inString = false;
            int parenDepth = 0;
            
            while (!isAtEnd()) {
                char c = peek();
                
                if (c == '"' && (current == 0 || source.charAt(current - 1) != '\\')) {
                    inString = !inString;
                }
                
                if (!inString) {
                    if (c == ')') {
                        if (parenDepth == 0) {
                            break;  // Stop at the closing paren, don't consume it
                        }
                        parenDepth--;
                    } else if (c == '(') {
                        parenDepth++;
                    }
                }
                
                if (c == '\n') line++;
                result.append(c);
                advance();
            }
            
            return result.toString().trim();
        }
    }
}