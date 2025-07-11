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
        // First split on + or -
        int splitIndex = findSplitIndex(source, new char[]{'+', '-'});
        if (splitIndex == -1) {
            // If not found, split on * or /
            splitIndex = findSplitIndex(source, new char[]{'*', '/'});
        }
            if (splitIndex != -1) {
                String leftPart = source.substring(0, splitIndex).trim();
                String rightPart = source.substring(splitIndex + 1).trim();
                Expr left = parseLiteral(leftPart);
                Expr right = parseLiteral(rightPart);
                char operatorChar = source.charAt(splitIndex);
                String op = String.valueOf(operatorChar);

                return new Expr.Binary(left, new Token(opToType(op), String.valueOf(op), null), right);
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

    // Finds the first top-level * or / (ignores nested parentheses)
    private static int findSplitIndex(String source, char[] ops) {
        int depth = 0;
        for (int i = source.length() - 1; i >= 0; i--) {
            char c = source.charAt(i);
            if (c == '(') 
                depth++;
            else if (c == ')')
                 depth--;
            else if (depth == 0) {
                for (char op : ops) {
                    if (c == op){
                        if ((op == '+' || op == '-') && i == 0)  // skip the unary + or -
                            continue; 
                        return i;
                    }
                }
            }
        }
        return -1;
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
            default: return "UNKNOWN";
        }
    }

        private static boolean isWrappedInParens(String source) {
            if (!source.startsWith("(") || !source.endsWith(")")) return false;
            int depth = 0;
            for (int i = 0; i < source.length(); i++) {
                char c = source.charAt(i);
                if (c == '(') depth++;
                else if (c == ')') depth--;
                if (depth == 0 && i < source.length() - 1) {
                    return false; // inner expr ends before last )
                }
            }
            return depth == 0; // fully balanced and wraps the whole string
        }
}
