package nox.interpreter;

import nox.parser.Expr;
import nox.parser.Token;

public class Interpreter implements Expr.Visitor<Object> {

    public Object evaluate(Expr expr) {
        return expr.accept(this);
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal expr) {
        Object value = expr.value;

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

    @Override
    public Object visitUnaryExpr(Expr.Unary expr) {
        Object right = evaluate(expr.right);

        switch (expr.operator.type) {
            case "BANG":
                return !isTruth(right);
            case "MINUS":
                checkNumberOperand(expr.operator, right);
                return -((Double) right);
        }

        return null;
    }

    private boolean isTruth(Object value) {
        if (value == null) return false;
        if (value instanceof Boolean) return (Boolean) value;
        return true;
    }

    private void checkNumberOperand(Token operator, Object operand) {
        if (operand instanceof Double) return;
        throw new RuntimeException("Operand must be a number.");
    }

    public static String stringify(Object object) {
    if (object == null) return "nil";
    if (object instanceof Double) {
        double num = (Double) object;
        if (num == (long) num) {
            return String.format("%d", (long) num);
        } else {
            return String.format("%s", num);
        }
    }
    return object.toString();
}

}
