package nox.parser;

public class LiteralParser {
    public static Expr parseLiteral(String source) {
        if(source.equals("true"))
            return new Expr.Literal(true);
        if(source.equals("false"))
            return new Expr.Literal(false);
        if(source.equals("nil"))
            return new Expr.Literal(null);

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
