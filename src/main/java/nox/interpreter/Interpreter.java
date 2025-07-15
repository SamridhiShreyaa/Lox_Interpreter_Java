package nox.interpreter;

import nox.parser.Expr;
import nox.parser.Token;

public class Interpreter implements Expr.Visitor<Object> {

    public static class RuntimeError extends RuntimeException {
        final Token token;

        public RuntimeError(Token token, String message) {
            super(message);
            this.token = token;
        }
    }

    public Object evaluate(Expr expr) {
        return expr.accept(this);
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal expr) {
        Object value = expr.value;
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
                return -((Number) right).doubleValue();
        }

        return null;
    }
    
    private boolean isTruth(Object value) {
        if (value == null) 
            return false;
        if (value instanceof Boolean) 
            return (Boolean) value;
        return true;
    }
    
    private void checkNumberOperand(Token operator, Object operand) {
        if (!(operand instanceof Number))
            throw new RuntimeError(operator, "Operand must be a number.");
    }

    @Override
    public Object visitBinaryExpr(Expr.Binary expr){
        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);

        switch (expr.operator.type){
            case "PLUS":
                if (left instanceof Number && right instanceof Number)
                    return ((Number) left).doubleValue() + ((Number) right).doubleValue();
                if (left instanceof String && right instanceof String)
                    return (String) left + (String) right;
                throw new RuntimeError(expr.operator, "Operands must be two numbers or two strings.");
            case "MINUS":
                checkNumberOperands(expr.operator, left, right);
                return ((Number) left).doubleValue() - ((Number) right).doubleValue();
            case "STAR":
                checkNumberOperands(expr.operator, left, right);
                return ((Number) left).doubleValue() * ((Number) right).doubleValue();
            case "SLASH":
                checkNumberOperands(expr.operator, left, right);
                return ((Number) left).doubleValue() / ((Number) right).doubleValue();
            case "GREATER":
                checkNumberOperands(expr.operator, left, right);
                return ((Number)left).doubleValue() > ((Number)right).doubleValue();
            case "GREATER_EQUAL":
                checkNumberOperands(expr.operator, left, right);
                return ((Number)left).doubleValue() >= ((Number)right).doubleValue();
            case "LESS":
                checkNumberOperands(expr.operator, left, right);
                return ((Number)left).doubleValue() < ((Number)right).doubleValue();
            case "LESS_EQUAL":
                checkNumberOperands(expr.operator, left, right);
                return ((Number)left).doubleValue() <= ((Number)right).doubleValue();
            case "EQUAL_EQUAL":
                return isEqual(left, right);
            case "BANG_EQUAL":
                return !isEqual(left, right);
        }
        return null;
    }

    private void checkNumberOperands(Token operator, Object left, Object right) {
        if (!(left instanceof Number) || !(right instanceof Number))
            throw new RuntimeError(operator, "Operands must be numbers.");
    }
    
    private boolean isEqual(Object a, Object b) {
        if (a == null && b == null) return true;
        if (a == null) return false;
        return a.equals(b);
    }
}