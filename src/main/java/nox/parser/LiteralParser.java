package nox.parser;

public class LiteralParser {
    public static Expr parseLiteral(String source) {
        source = source.trim();

        // Remove outermost parentheses if balanced
        while (source.startsWith("(") && source.endsWith(")")) {
            int depth = 0;
            boolean balanced = true;
            for (int i = 0; i < source.length(); i++) {
                char c = source.charAt(i);
                if (c == '(') depth++;
                else if (c == ')') depth--;
                if (depth == 0 && i < source.length() - 1) {
                    balanced = false;
                    break;
                }
            }
            if (!balanced) break;
            source = source.substring(1, source.length() - 1).trim();
        }


        // Step 1: Binary operator split (lowest precedence: left-to-right)
        String[] ops = { "+", "-", "*", "/" };
        for (String op : ops){
            int splitIndex = findSplitIndex(source, op);
            if (splitIndex != -1) {
                String leftPart = source.substring(0, splitIndex).trim();
                String rightPart = source.substring(splitIndex + 1).trim();
                Expr left = parseLiteral(leftPart);
                Expr right = parseLiteral(rightPart);

                return new Expr.Binary(left, new Token(opToType(op), op, null), right);
            }
        }

        // Step 2: Unary operators
        if (source.startsWith("!")) {
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("BANG", "!", null), right);
        }

        if (source.startsWith("-")) {
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("MINUS", "-", null), right);
        }

        // Step 3: Boolean and nil
        switch (source) {
            case "true": return new Expr.Literal(true);
            case "false": return new Expr.Literal(false);
            case "nil": return new Expr.Literal(null);
        }

        // Step 4: String literal
        if (source.startsWith("\"") && source.endsWith("\"")) {
            return new Expr.Literal(source.substring(1, source.length() - 1));
        }

        // Step 5: Number
        try {
            return new Expr.Literal(Double.parseDouble(source));
        } catch (NumberFormatException e) {
            throw new RuntimeException("Unsupported literal: " + source);
        }
    }

    private static String opToType(String op) {
    switch (op) {
        case "+": return "PLUS";
        case "-": return "MINUS";
        case "*": return "STAR";
        case "/": return "SLASH";
        default: return "UNKNOWN";
    }
}
    // Finds the first top-level * or / (ignores nested parentheses)
    private static int findSplitIndex(String source, String op) {
        int depth = 0;
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '(') 
                depth++;
            else if (c == ')')
                 depth--;
            else if (source.startsWith(op, i) && depth == 0) {
                return i;
            }
        }
        return -1;
    }
}
