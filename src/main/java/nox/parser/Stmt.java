package nox.parser;

import nox.parser.Expr;

public abstract class Stmt {
    public interface Visitor<R> {
        R visitPrintStmt(Print stmt);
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
}
