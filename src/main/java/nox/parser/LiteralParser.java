package nox.parser;

public class LiteralParser {
    
    public static Expr parseLiteral(String source) {
        return parseLiteral(source, 1);
    }
    
    public static Expr parseLiteral(String source, int line) {
        source = source.trim();
        if (source.isEmpty()) {
            throw new RuntimeException("Cannot parse empty expression.");
        }

        // Check for grouping parentheses and create Grouping expression
        if (isWrappedInParens(source)) {
            String inner = source.substring(1, source.length() - 1).trim();
            Expr innerExpr = parseLiteral(inner, line);
            return new Expr.Grouping(innerExpr);
        }

        // Check for assignment (right-associative, lowest precedence)
        // We need to find = that's not part of ==, !=, <=, >=
        int assignIndex = findAssignmentIndex(source);
        if(assignIndex != -1){
            String leftPart = source.substring(0, assignIndex).trim();
            String rightPart = source.substring(assignIndex + 1).trim();
            if(leftPart.isEmpty() || rightPart.isEmpty()){
                throw new RuntimeException("Invalid assignment expression: " + source);
            }
            
            // Check if this is a property assignment (obj.prop = value)
            int dotIndex = leftPart.lastIndexOf('.');
            if (dotIndex > 0 && dotIndex < leftPart.length() - 1) {
                String objectPart = leftPart.substring(0, dotIndex).trim();
                String propertyName = leftPart.substring(dotIndex + 1).trim();
                
                if (isValidIdentifier(propertyName)) {
                    Expr object = parseLiteral(objectPart, line);
                    Expr value = parseLiteral(rightPart, line);
                    return new Expr.Set(object, propertyName, value, line);
                }
            }
            
            // Regular variable assignment
            if(!isValidIdentifier(leftPart)){
                throw new RuntimeException("Invalid variable name in assignment: " + leftPart);
            }
            Expr value = parseLiteral(rightPart, line);
            return new Expr.Assign(leftPart, value, line);
        }

        //  Parse logical OR (lower precedence than AND)
        int splitIndex = findLogicalOr(source);
        if (splitIndex != -1) {
            String leftPart = source.substring(0, splitIndex).trim();
            String rightPart = source.substring(splitIndex + 2).trim();
            if (leftPart.isEmpty() || rightPart.isEmpty()) {
                throw new RuntimeException("Invalid logical expression: " + source);
            }
            Expr left = parseLiteral(leftPart, line);
            Expr right = parseLiteral(rightPart, line);
            return new Expr.Logical(left, new Token("OR", "or", null, line), right);
        }

        // Parse logical AND (higher precedence than OR)
        splitIndex = findLogicalAnd(source);
        if (splitIndex != -1) {
            String leftPart = source.substring(0, splitIndex).trim();
            String rightPart = source.substring(splitIndex + 3).trim();
            if (leftPart.isEmpty() || rightPart.isEmpty()) {
                throw new RuntimeException("Invalid logical expression: " + source);
            }
            Expr left = parseLiteral(leftPart, line);
            Expr right = parseLiteral(rightPart, line);
            return new Expr.Logical(left, new Token("AND", "and", null, line), right);
        }
        // Step 1: Binary operator split (lowest precedence: left-to-right)
        // Proper precedence order: equality, comparison, term, factor
        String[] equalityOps = { "==", "!=" };
        String[] comparisonOps = { ">=", "<=", ">", "<" };
        String[] termOps = { "+", "-" };
        String[] factorOps = { "*", "/" };
        
        // Parse equality operators first (lowest precedence)
        splitIndex = findSplitIndex(source, equalityOps);
        if (splitIndex != -1) {
            for (String op : equalityOps) {
                if (source.startsWith(op, splitIndex)) {
                    String leftPart = source.substring(0, splitIndex).trim();
                    String rightPart = source.substring(splitIndex + op.length()).trim();
                    if (leftPart.isEmpty() || rightPart.isEmpty()) {
                        continue;
                    }
                    Expr left = parseLiteral(leftPart, line);
                    Expr right = parseLiteral(rightPart, line);
                    return new Expr.Binary(left, new Token(opToType(op), op, null, line), right);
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
                    Expr left = parseLiteral(leftPart, line);
                    Expr right = parseLiteral(rightPart, line);
                    return new Expr.Binary(left, new Token(opToType(op), op, null, line), right);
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
                    Expr left = parseLiteral(leftPart, line);
                    Expr right = parseLiteral(rightPart, line);
                    return new Expr.Binary(left, new Token(opToType(op), op, null, line), right);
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
                    Expr left = parseLiteral(leftPart, line);
                    Expr right = parseLiteral(rightPart, line);
                    return new Expr.Binary(left, new Token(opToType(op), op, null, line), right);
                }
            }
        }

        // Step 2: Unary operators
        if (source.startsWith("!") && !source.startsWith("!=")) {
            Expr right = parseLiteral(source.substring(1).trim(), line);
            return new Expr.Unary(new Token("BANG", "!", null, line), right);
        }

        if (source.startsWith("-") && !isStringLiteral(source)) {
            String rest = source.substring(1).trim();
            if (!rest.isEmpty() && !rest.startsWith("=")) {
                Expr right = parseLiteral(rest, line);
                return new Expr.Unary(new Token("MINUS", "-", null, line), right);
            }
        }

        // Step 3: Function call and property access
        // Handle chained calls like foo()() or foo()(arg) and property access like obj.prop
        Expr expr = tryParseCallOrProperty(source, line);
        if (expr != null) {
            return expr;
        }

        // Step 3.5: Super keyword (must be super.method)
        if (source.startsWith("super.")) {
            String methodName = source.substring(6).trim();
            if (isValidIdentifier(methodName)) {
                return new Expr.Super(methodName, line);
            }
            throw new RuntimeException("Invalid super usage: " + source);
        }

        // Step 4: Boolean, nil, and this
        switch (source) {
            case "true": return new Expr.Literal(true);
            case "false": return new Expr.Literal(false);
            case "nil": return new Expr.Literal(null);
            case "this": return new Expr.This(line);
        }

        // Step 5: String literal
        if (source.startsWith("\"") && source.endsWith("\"") && source.length() >= 2) {
            String content = source.substring(1, source.length() - 1);
            return new Expr.Literal(content);
        }

        // Step 6: Number
        try {
            return new Expr.Literal(Double.parseDouble(source));
        } catch (NumberFormatException e) {
            // Step 7: Variable identifier
            if (isValidIdentifier(source)) {
                return new Expr.Variable(source, line);
            }
            throw new RuntimeException("Unsupported literal: " + source);
        }
    }

    private static int findSplitIndex(String source, String[] ops) {
        int depth = 0;
        boolean inString = false;
        
        for (int i = source.length() - 1; i >= 0; i--) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == ')') 
                    depth++;
                else if (c == '(') 
                    depth--;
                else if (depth == 0) {
                    for (String op : ops) {
                        if (i - op.length() + 1 >= 0 && source.substring(i - op.length() + 1, i + 1).equals(op)) {
                            if ((op.equals("+") || op.equals("-")) && (i - op.length() + 1) == 0)
                                continue;
                            // For minus, check if it's actually a unary operator
                            if (op.equals("-")) {
                                // Look back to find non-whitespace character
                                int checkPos = i - 1;
                                while (checkPos >= 0 && Character.isWhitespace(source.charAt(checkPos))) {
                                    checkPos--;
                                }
                                // If preceded by an operator or nothing, it's unary
                                if (checkPos < 0 || isOperatorChar(source.charAt(checkPos))) {
                                    continue;
                                }
                            }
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
        // Updated reserved words list
        if (s.equals("true") || s.equals("false") || s.equals("nil") || 
            s.equals("print") || s.equals("var") || s.equals("and") || 
            s.equals("or") || s.equals("if") || s.equals("else") || 
            s.equals("while") || s.equals("for") || s.equals("fun") ||
            s.equals("return") || s.equals("this") || s.equals("class") ||
            s.equals("super")) {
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
                    return false;
                }
            }
        }
        return depth == 0;
    }

    private static int findAssignmentIndex(String source) {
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
                else if (c == '=' && depth == 0) {
                    if (i > 0 && (source.charAt(i-1) == '!' || source.charAt(i-1) == '=' || 
                            source.charAt(i-1) == '<' || source.charAt(i-1) == '>')) {
                    continue;
                }
                if (i + 1 < source.length() && source.charAt(i+1) == '=') {
                    continue;
                }
                return i;
                }
            }
        }
        return -1;
    }

    // Find rightmost 'or' at top level (searching right-to-left for left-associativity)
    private static int findLogicalOr(String source) {
        int depth = 0;
        boolean inString = false;
        
        for (int i = source.length() - 1; i >= 0; i--) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == ')') depth++;
                else if (c == '(') depth--;
                else if (depth == 0 && i + 2 <= source.length()) {
                    // Check for "or"
                    if (source.startsWith("or", i) && 
                        (i == 0 || !Character.isJavaIdentifierPart(source.charAt(i-1))) &&
                        (i+2 >= source.length() || !Character.isJavaIdentifierPart(source.charAt(i+2)))) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    // Find rightmost 'and' at top level
    private static int findLogicalAnd(String source) {
        int depth = 0;
        boolean inString = false;
        
        for (int i = source.length() - 1; i >= 0; i--) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == ')') depth++;
                else if (c == '(') depth--;
                else if (depth == 0 && i + 3 <= source.length()) {
                    // Check for "and"
                    if (source.startsWith("and", i) && 
                        (i == 0 || !Character.isJavaIdentifierPart(source.charAt(i-1))) &&
                        (i+3 >= source.length() || !Character.isJavaIdentifierPart(source.charAt(i+3)))) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    // Check if source is a function call (identifier followed by parentheses)
    private static int findFunctionCall(String source) {
        if (!source.endsWith(")")) return -1;
        
        int depth = 0;
        boolean inString = false;
        
        for (int i = source.length() - 1; i >= 0; i--) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == ')') depth++;
                else if (c == '(') {
                    depth--;
                    if (depth == 0) {
                        // Found matching opening paren
                        String beforeParen = source.substring(0, i).trim();
                        // Check if it looks like an identifier (allow any valid identifier pattern)
                        if (!beforeParen.isEmpty() && 
                            Character.isJavaIdentifierStart(beforeParen.charAt(0))) {
                            // Verify entire name is valid identifier characters
                            boolean validName = true;
                            for (int j = 1; j < beforeParen.length(); j++) {
                                if (!Character.isJavaIdentifierPart(beforeParen.charAt(j))) {
                                    validName = false;
                                    break;
                                }
                            }
                            if (validName) {
                                return i;
                            }
                        }
                        return -1;
                    }
                }
            }
        }
        return -1;
    }

    // Try to parse function calls, handling chained calls like foo()()
    private static Expr tryParseCall(String source, int line) {
        // Check if source ends with () pattern
        if (!source.endsWith(")")) {
            return null;
        }
        
        // Find all matching parentheses pairs
        java.util.List<CallSite> allParens = new java.util.ArrayList<>();
        
        int depth = 0;
        boolean inString = false;
        int parenStart = -1;
        
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == '(') {
                    if (depth == 0) {
                        parenStart = i;
                    }
                    depth++;
                } else if (c == ')') {
                    depth--;
                    if (depth == 0 && parenStart != -1) {
                        allParens.add(new CallSite(parenStart, i));
                        parenStart = -1;
                    }
                }
            }
        }
        
        if (allParens.isEmpty()) {
            return null;
        }
        
        // Find which parentheses are function calls vs grouping
        // A paren pair is a call if there's no space/operator before it
        // or if it comes right after another closing paren
        java.util.List<CallSite> callSites = new java.util.ArrayList<>();
        
        for (int i = 0; i < allParens.size(); i++) {
            CallSite site = allParens.get(i);
            
            if (site.start == 0) {
                // Starts at beginning - could be grouping like (false == false)
                // Only a call if it's the last one
                if (i == allParens.size() - 1) {
                    continue; // Not a call, it's the whole expression
                }
            }
            
            // Check what comes before this paren
            if (site.start > 0) {
                char before = source.charAt(site.start - 1);
                
                // If preceded by ), it's a chained call
                if (before == ')') {
                    callSites.add(site);
                }
                // If preceded by identifier character, it's a call
                else if (Character.isJavaIdentifierPart(before)) {
                    callSites.add(site);
                }
                // If preceded by a digit, it's a call (like 22())
                else if (Character.isDigit(before)) {
                    callSites.add(site);
                }
                // If preceded by a quote, it's a call (like "str"())
                else if (before == '"') {
                    callSites.add(site);
                }
            }
        }
        
        if (callSites.isEmpty()) {
            return null;
        }
        
        // Parse the callee (everything before first call site)
        CallSite firstCall = callSites.get(0);
        String calleeStr = source.substring(0, firstCall.start).trim();
        
        if (calleeStr.isEmpty()) {
            return null;
        }
        
        // Recursively parse the callee
        Expr callee = parseLiteral(calleeStr, line);
        
        // Build calls from left to right
        for (CallSite site : callSites) {
            String argsString = source.substring(site.start + 1, site.end).trim();
            java.util.List<Expr> arguments = new java.util.ArrayList<>();
            
            if (!argsString.isEmpty()) {
                java.util.List<String> argStrings = splitArguments(argsString);
                for (String argStr : argStrings) {
                    arguments.add(parseLiteral(argStr.trim(), line));
                }
            }
            
            callee = new Expr.Call(callee, new Token("LEFT_PAREN", "(", null, line), arguments, line);
        }
        
        return callee;
    }

    // Try to parse function calls and property access, handling chains like obj.prop.foo()
    private static Expr tryParseCallOrProperty(String source, int line) {
        // Parse left to right: find base expression, then apply calls and property access
        
        // First, find all call sites and dots at the top level
        java.util.List<Object> operations = new java.util.ArrayList<>();
        int depth = 0;
        boolean inString = false;
        
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == '(') {
                    if (depth == 0 && i > 0) {
                        // Find matching close paren
                        // Only treat as call if not at start (grouping parens start at 0)
                        int closeIdx = findMatchingParen(source, i);
                        if (closeIdx > 0) {
                            operations.add(new CallOp(i, closeIdx));
                        }
                    }
                    depth++;
                } else if (c == ')') {
                    depth--;
                } else if (c == '.' && depth == 0) {
                    // Check it's not a number
                    if (i > 0 && i < source.length() - 1) {
                        char before = source.charAt(i - 1);
                        char after = source.charAt(i + 1);
                        if (!Character.isDigit(before) || !Character.isDigit(after)) {
                            operations.add(new DotOp(i));
                        }
                    }
                }
            }
        }
        
        if (operations.isEmpty()) {
            return null;
        }
        
        // Find the base expression (before the first operation)
        int firstOpPos = getFirstOpPosition(operations);
        if (firstOpPos <= 0) {
            return null;
        }
        
        String basePart = source.substring(0, firstOpPos).trim();
        if (basePart.isEmpty()) {
            return null;
        }
        
        // Special handling for 'super' - must be followed by a dot
        if (basePart.equals("super")) {
            if (operations.isEmpty() || !(operations.get(0) instanceof DotOp)) {
                throw new RuntimeException("Expect '.' after 'super'.");
            }
            // Get the first dot operation
            DotOp firstDot = (DotOp) operations.get(0);
            int nextOpPos = findNextOpPosition(operations, firstDot, source.length());
            String methodName = source.substring(firstDot.pos + 1, nextOpPos).trim();
            
            if (!isValidIdentifier(methodName)) {
                throw new RuntimeException("Invalid method name after 'super': " + methodName);
            }
            
            Expr expr = new Expr.Super(methodName, line);
            
            // Apply remaining operations (skip the first dot since we already handled it)
            for (int i = 1; i < operations.size(); i++) {
                Object op = operations.get(i);
                if (op instanceof CallOp) {
                    CallOp call = (CallOp) op;
                    String argsStr = source.substring(call.start + 1, call.end).trim();
                    java.util.List<Expr> arguments = new java.util.ArrayList<>();
                    
                    if (!argsStr.isEmpty()) {
                        java.util.List<String> argStrings = splitArguments(argsStr);
                        for (String argStr : argStrings) {
                            arguments.add(parseLiteral(argStr.trim(), line));
                        }
                    }
                    
                    expr = new Expr.Call(expr, new Token("LEFT_PAREN", "(", null, line), arguments, line);
                } else if (op instanceof DotOp) {
                    DotOp dot = (DotOp) op;
                    int nextPos = findNextOpPosition(operations, dot, source.length());
                    String propName = source.substring(dot.pos + 1, nextPos).trim();
                    
                    if (!propName.isEmpty() && isValidIdentifier(propName)) {
                        expr = new Expr.Get(expr, propName, line);
                    }
                }
            }
            
            return expr;
        }
        
        // Parse base recursively
        Expr expr = parseLiteral(basePart, line);
        
        // Apply operations left to right
        for (Object op : operations) {
            if (op instanceof CallOp) {
                CallOp call = (CallOp) op;
                String argsStr = source.substring(call.start + 1, call.end).trim();
                java.util.List<Expr> arguments = new java.util.ArrayList<>();
                
                if (!argsStr.isEmpty()) {
                    java.util.List<String> argStrings = splitArguments(argsStr);
                    for (String argStr : argStrings) {
                        arguments.add(parseLiteral(argStr.trim(), line));
                    }
                }
                
                expr = new Expr.Call(expr, new Token("LEFT_PAREN", "(", null, line), arguments, line);
            } else if (op instanceof DotOp) {
                DotOp dot = (DotOp) op;
                // Find the property name after the dot
                int nextOpPos = findNextOpPosition(operations, dot, source.length());
                String propName = source.substring(dot.pos + 1, nextOpPos).trim();
                
                if (!propName.isEmpty() && isValidIdentifier(propName)) {
                    expr = new Expr.Get(expr, propName, line);
                }
            }
        }
        
        return expr;
    }
    
    private static class CallOp {
        int start, end;
        CallOp(int start, int end) { this.start = start; this.end = end; }
    }
    
    private static class DotOp {
        int pos;
        DotOp(int pos) { this.pos = pos; }
    }
    
    private static int getFirstOpPosition(java.util.List<Object> operations) {
        if (operations.isEmpty()) return -1;
        Object first = operations.get(0);
        if (first instanceof CallOp) return ((CallOp) first).start;
        if (first instanceof DotOp) return ((DotOp) first).pos;
        return -1;
    }
    
    private static int findNextOpPosition(java.util.List<Object> operations, DotOp current, int sourceLength) {
        int currentIdx = -1;
        for (int i = 0; i < operations.size(); i++) {
            if (operations.get(i) instanceof DotOp && ((DotOp)operations.get(i)).pos == current.pos) {
                currentIdx = i;
                break;
            }
        }
        
        if (currentIdx == -1 || currentIdx + 1 >= operations.size()) {
            return sourceLength;
        }
        
        Object next = operations.get(currentIdx + 1);
        if (next instanceof CallOp) return ((CallOp) next).start;
        if (next instanceof DotOp) return ((DotOp) next).pos;
        return sourceLength;
    }
    
    private static int findMatchingParen(String source, int openIdx) {
        int depth = 1;
        boolean inString = false;
        
        for (int i = openIdx + 1; i < source.length(); i++) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == '(') depth++;
                else if (c == ')') {
                    depth--;
                    if (depth == 0) return i;
                }
            }
        }
        return -1;
    }

    // Find the position of a property access dot (.) that's not inside parentheses or strings
    private static int findPropertyAccessDot(String source) {
        int depth = 0;
        boolean inString = false;
        int lastDot = -1;
        
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            
            if (c == '"' && (i == 0 || source.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == '(') depth++;
                else if (c == ')') depth--;
                else if (c == '.' && depth == 0) {
                    // Make sure it's not a number literal like 3.14
                    if (i > 0 && i < source.length() - 1) {
                        char before = source.charAt(i - 1);
                        char after = source.charAt(i + 1);
                        if (!Character.isDigit(before) || !Character.isDigit(after)) {
                            lastDot = i;
                        }
                    } else {
                        lastDot = i;
                    }
                }
            }
        }
        
        return lastDot;
    }

    // Extract the callable name from an expression (for simple cases)
    private static String extractCallableName(Expr expr) {
        if (expr instanceof Expr.Variable) {
            return ((Expr.Variable) expr).name;
        }
        return ""; // fallback
    }
    
    // Parse a primary expression (literal or identifier)
    private static Expr parsePrimary(String source, int line) {
        source = source.trim();
        
        // Boolean literals
        if (source.equals("true")) return new Expr.Literal(true);
        if (source.equals("false")) return new Expr.Literal(false);
        if (source.equals("nil")) return new Expr.Literal(null);
        
        // String literal
        if (source.startsWith("\"") && source.endsWith("\"") && source.length() >= 2) {
            String content = source.substring(1, source.length() - 1);
            return new Expr.Literal(content);
        }
        
        // Number
        try {
            return new Expr.Literal(Double.parseDouble(source));
        } catch (NumberFormatException e) {
            // Not a number
        }
        
        // Variable identifier
        if (isValidCalleeIdentifier(source)) {
            return new Expr.Variable(source, line);
        }
        
        return null;
    }
    
    // Check if a string is a valid identifier that can be called
    private static boolean isValidCalleeIdentifier(String s) {
        if (s.isEmpty()) return false;
        if (!Character.isJavaIdentifierStart(s.charAt(0))) return false;
        for (int i = 1; i < s.length(); i++) {
            if (!Character.isJavaIdentifierPart(s.charAt(i))) return false;
        }
        return true;
    }
    
    // Helper class to track call sites
    private static class CallSite {
        int start; // Index of '('
        int end;   // Index of ')'
        
        CallSite(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }

    // Split comma-separated arguments, respecting parentheses and strings
    private static java.util.List<String> splitArguments(String argsString) {
        java.util.List<String> args = new java.util.ArrayList<>();
        if (argsString.trim().isEmpty()) {
            return args;
        }
        
        StringBuilder currentArg = new StringBuilder();
        int depth = 0;
        boolean inString = false;
        
        for (int i = 0; i < argsString.length(); i++) {
            char c = argsString.charAt(i);
            
            if (c == '"' && (i == 0 || argsString.charAt(i-1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == '(') depth++;
                else if (c == ')') depth--;
                else if (c == ',' && depth == 0) {
                    args.add(currentArg.toString().trim());
                    currentArg = new StringBuilder();
                    continue;
                }
            }
            
            currentArg.append(c);
        }
        
        if (currentArg.length() > 0) {
            args.add(currentArg.toString().trim());
        }
        
        return args;
    }
}