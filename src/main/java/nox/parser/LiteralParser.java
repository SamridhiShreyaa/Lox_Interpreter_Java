package nox.parser;

public class LiteralParser {
    public static Expr parseLiteral(String source) {
        // Strip surrounding parentheses
        while (source.startsWith("(") && source.endsWith(")")) {
            source = source.substring(1, source.length() - 1).trim();
        }

        // Handle logical NOT
        if (source.startsWith("!")) {
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("BANG", "!", null), right);
        }

        // Handle negative numbers
        if (source.startsWith("-")) {
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("MINUS", "-", null), right);
        }

        // Handle boolean and nil literals
        switch (source) {
            case "true": return new Expr.Literal(true);
            case "false": return new Expr.Literal(false);
            case "nil": return new Expr.Literal(null);
        }

        // Handle string literals
        if (source.startsWith("\"") && source.endsWith("\"")) {
            String unquoted = source.substring(1, source.length() - 1);
            return new Expr.Literal(unquoted);
        }

        // Handle number literals (always use Double)
        try {
            return new Expr.Literal(Double.parseDouble(source));
        } catch (NumberFormatException e) {
            throw new RuntimeException("Unsupported literal: " + source);
        }
    }
}
