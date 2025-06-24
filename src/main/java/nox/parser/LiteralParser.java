package nox.parser;

public class LiteralParser {
    public static Expr parseLiteral(String source) {
        while( source.startsWith("(") && source.endsWith(")")){
            source = source.substring(1, source.length()-1);
        }
        if(source.startsWith("!")){
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("BANG", "!", null ), right);
        }
        if (source.startsWith("-")) {
            Expr right = parseLiteral(source.substring(1).trim());
            return new Expr.Unary(new Token("MINUS", "-", null), right);
        }
        switch (source) {
        case "true":
            return new Expr.Literal(true);
        case "false":
            return new Expr.Literal(false);
        case "nil":
            return new Expr.Literal(null);
        default:
            if((source.startsWith("\"") && source.endsWith("\"")) ){
                String unquoted = source.substring(1, source.length()-1);
                return new Expr.Literal(unquoted);
            }
        try{
            if(source.contains("."))
                return new Expr.Literal(Double.parseDouble(source));
            else
                return new Expr.Literal(Integer.parseInt(source));
        }
        catch (NumberFormatException e) {
            return new Expr.Literal("Unsupported literal");
        }
    }
}
}
