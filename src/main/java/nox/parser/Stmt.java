package nox.parser;

import nox.parser.Expr;

public abstract class Stmt {
    public interface Visitor<R> {
        R visitPrintStmt(Print stmt);
        R visitExpression(Expression stmt);
    }

    public abstract <R> R accept(Visitor<R> visitor);

    public static class Print extends Stmt {
        public final Expr expression;

        public Print(Expr expression) {
            this.expression = expression;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitPrintStmt(this);
        }
    }
    public static class Expression extends Stmt {
        public final Expr expression;

        public Expression(Expr expression) {
            this.expression = expression;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            if(visitor instanceof Stmt.Visitor){
                return ((Stmt.Visitor<R>) visitor).visitExpression(this);
            }
            return null;
        }
    }           
}
