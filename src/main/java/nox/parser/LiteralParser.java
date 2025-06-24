package nox.parser;

public class LiteralParser {
    public static Expr parseLiteral(String source) {
        // Remove all outer parentheses
        while (source.startsWith("(") && source.endsWith(")")) {
            source = source.substring(1, source.length() - 1).trim();
        }

        // Handle '!' unary operator
        if (source.startsWith("!")) {
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("BANG", "!", null), right);
        }

        // Handle '-' unary operator
        if (source.startsWith("-")) {
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("MINUS", "-", null), right);
        }

        // Handle boolean and nil literals
        switch (source) {
            case "true":
                return new Expr.Literal(true);
            case "false":
                return new Expr.Literal(false);
            case "nil":
                return new Expr.Literal(null);
        }

        // Handle string literals
        if (source.startsWith("\"") && source.endsWith("\"")) {
            String unquoted = source.substring(1, source.length() - 1);
            return new Expr.Literal(unquoted);
        }

        // Handle number literals (all as Double)
        try {
            return new Expr.Literal(Double.parseDouble(source));
        } catch (NumberFormatException e) {
            return new Expr.Literal("Unsupported literal");
        }
    }
}
