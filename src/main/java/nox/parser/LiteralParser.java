package nox.parser;

public class LiteralParser {
    public static Expr parseLiteral(String source) {
        source = source.trim();
        if (source.isEmpty()) {
            throw new RuntimeException("Cannot parse empty expression.");
        }

        // Remove outermost parentheses only if they wrap the full expression
        while (isWrappedInParens(source)) {
            source = source.substring(1, source.length() - 1).trim();
        }

        // Step 1: Binary operator split (lowest precedence: left-to-right)
        // Proper precedence order: equality, comparison, term, factor
        String[] equalityOps = { "==", "!=" };
        String[] comparisonOps = { ">=", "<=", ">", "<" };
        String[] termOps = { "+", "-" };
        String[] factorOps = { "*", "/" };
        
        // Parse equality operators first (lowest precedence)
        int splitIndex = findSplitIndex(source, equalityOps);
        if (splitIndex != -1) {
            for (String op : equalityOps) {
                if (source.startsWith(op, splitIndex)) {
                    String leftPart = source.substring(0, splitIndex).trim();
                    String rightPart = source.substring(splitIndex + op.length()).trim();
                    if (leftPart.isEmpty() || rightPart.isEmpty()) {
                        continue;
                    }
                    Expr left = parseLiteral(leftPart);
                    Expr right = parseLiteral(rightPart);
                    return new Expr.Binary(left, new Token(opToType(op), op, null, 1), right);
                }
            }
        }
        
        // Parse comparison operators
        splitIndex = findSplitIndex(source, comparisonOps);
        if (splitIndex != -1) {
            for (String op : comparisonOps) {
                if (source.startsWith(op, splitIndex)) {
                    String leftPart = source.substring(0, splitIndex).trim();
                    String rightPart = source.substring(splitIndex + op.length()).trim();
                    if (leftPart.isEmpty() || rightPart.isEmpty()) {
                        continue;
                    }
                    Expr left = parseLiteral(leftPart);
                    Expr right = parseLiteral(rightPart);
                    return new Expr.Binary(left, new Token(opToType(op), op, null, 1), right);
                }
            }
        }
        
        // Parse term operators (+ and -)
        splitIndex = findSplitIndex(source, termOps);
        if (splitIndex != -1) {
            for (String op : termOps) {
                if (source.startsWith(op, splitIndex)) {
                    String leftPart = source.substring(0, splitIndex).trim();
                    String rightPart = source.substring(splitIndex + op.length()).trim();
                    if (leftPart.isEmpty() || rightPart.isEmpty()) {
                        continue;
                    }
                    Expr left = parseLiteral(leftPart);
                    Expr right = parseLiteral(rightPart);
                    return new Expr.Binary(left, new Token(opToType(op), op, null, 1), right);
                }
            }
        }
        
        // Parse factor operators (* and /)
        splitIndex = findSplitIndex(source, factorOps);
        if (splitIndex != -1) {
            for (String op : factorOps) {
                if (source.startsWith(op, splitIndex)) {
                    String leftPart = source.substring(0, splitIndex).trim();
                    String rightPart = source.substring(splitIndex + op.length()).trim();
                    if (leftPart.isEmpty() || rightPart.isEmpty()) {
                        continue;
                    }
                    Expr left = parseLiteral(leftPart);
                    Expr right = parseLiteral(rightPart);
                    return new Expr.Binary(left, new Token(opToType(op), op, null, 1), right);
                }
            }
        }

        // Step 2: Unary operators
        if (source.startsWith("!") && !source.startsWith("!=")) {
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("BANG", "!", null, 1), right);
        }

        if (source.startsWith("-") && !isStringLiteral(source)) {
            // Make sure it's a unary minus, not part of a number or inside a string
            String rest = source.substring(1).trim();
            if (!rest.isEmpty() && !rest.startsWith("=")) {
                Expr right = parseLiteral(rest);
                return new Expr.Unary(new Token("MINUS", "-", null, 1), right);
            }
        }

        // Step 3: Boolean and nil
        switch (source) {
            case "true": return new Expr.Literal(true);
            case "false": return new Expr.Literal(false);
            case "nil": return new Expr.Literal(null);
        }

        // Step 4: String literal
        if (source.startsWith("\"") && source.endsWith("\"") && source.length() >= 2) {
            String content = source.substring(1, source.length() - 1);
            return new Expr.Literal(content);
        }

        // Step 5: Number
        try {
            return new Expr.Literal(Double.parseDouble(source));
        } catch (NumberFormatException e) {
            // Step 6: Variable identifier
            if (isValidIdentifier(source)) {
                return new Expr.Variable(source);
            }
            throw new RuntimeException("Unsupported literal: " + source);
        }
    }

    // Finds the rightmost occurrence of operators at the top level (ignores nested parentheses and strings)
    private static int findSplitIndex(String source, String[] ops) {
        int depth = 0;
        boolean inString = false;
        
        for (int i = source.length() - 1; i >= 0; i--) {
            char c = source.charAt(i);
            
            // Track string boundaries (going backwards)
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            // Only process operators outside strings
            if (!inString) {
                if (c == ')') 
                    depth++;
                else if (c == '(') 
                    depth--;
                else if (depth == 0) {
                    for (String op : ops) {
                        if (i - op.length() + 1 >= 0 && source.substring(i - op.length() + 1, i + 1).equals(op)) {
                            // Skip unary minus (or plus) at the start of the expression
                            if ((op.equals("+") || op.equals("-")) && (i - op.length() + 1) == 0)
                                continue;
                            // Skip minus if it's immediately after another operator
                            if ((op.equals("-")) && i > 0 && isOperatorChar(source.charAt(i - 1)))
                                continue;
                            return i - op.length() + 1;
                        }
                    }
                }
            }
        }
        return -1;
    }
    
    private static boolean isOperatorChar(char c) {
        return c == '>' || c == '<' || c == '=' || c == '!' || c == '+' || c == '-' || c == '*' || c == '/';
    }
    
    private static boolean isStringLiteral(String s) {
        return s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2;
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

    private static String opToType(String op) {
        switch (op) {
            case "+": return "PLUS";
            case "-": return "MINUS";
            case "*": return "STAR";
            case "/": return "SLASH";
            case ">": return "GREATER";
            case "<": return "LESS";
            case ">=": return "GREATER_EQUAL";
            case "<=": return "LESS_EQUAL";
            case "==": return "EQUAL_EQUAL";
            case "!=": return "BANG_EQUAL";
            default: throw new RuntimeException("Unknown operator: " + op);
        }
    }

    private static boolean isWrappedInParens(String source) {
        if (!source.startsWith("(") || !source.endsWith(")")) return false;
        
        int depth = 0;
        boolean inString = false;
        
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == '(') depth++;
                else if (c == ')') depth--;
                if (depth == 0 && i < source.length() - 1) {
                    return false; // inner expr ends before last )
                }
            }
        }
        return depth == 0; // fully balanced and wraps the whole string
    }
}