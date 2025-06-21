package nox.interpreter;
import nox.parser.Expr;

public class Interpreter implements Expr.Visitor<Object> {

    public Object evaluate(Expr expression){
        return expression.accept(this);
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal expr){
        return expr.value;
    }
}
