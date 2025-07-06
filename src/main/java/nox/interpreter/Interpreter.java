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
            throw new RuntimeException("Operand must be a number.");
    }

    @Override
    public Object visitBinaryExpr(Expr.Binary expr){
        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);
        if (!(left instanceof Number) || !(right instanceof Number)) {
            throw new RuntimeException("Operands must be numbers.");
        }      
        double leftVal = ((Number) left).doubleValue();
        double rightVal = ((Number) right).doubleValue();
        switch (expr.operator.type){
            case "*":
                return (Double)leftVal * (Double)rightVal;
            case "/":
                return (Double)leftVal / (Double)rightVal;
            case "+":
                if (left instanceof Double && right instanceof Double) {
                return (double)right + (double)left;
              }
              /* if(left instanceof Integer && right instanceof Integer){
                   return (int) right + (int) left;
               }
               if(left instanceof Token && right instanceof Token) {
                   return (int) ((Token) left).getValue() + (int) ((Token)
               right).getValue();
               }*/
              if (left instanceof String && right instanceof String) {
                return (String)left + (String)right;
              }
              break;
            case "-":
                return (Double)leftVal - (Double)rightVal;
        }
        return null;
    }
}
