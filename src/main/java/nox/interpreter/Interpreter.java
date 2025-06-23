package nox.interpreter;
import nox.parser.Expr;

public class Interpreter {
    public Object evaluate(Expr expr) {
        if (expr instanceof Expr.Literal) {
            Object value = ((Expr.Literal) expr).value;

            if (value instanceof Double) {
                double num = (Double) value;
                if (num == (long) num) {
                    return String.format("%d", (long) num);
                } else {
                    return String.format("%s", num);
                }
            }
            return value; 
        }
        throw new RuntimeException("Unknown expression type.");
    }
}

