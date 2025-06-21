package nox.parser;

public abstract class Expr {

    public interface Visitor<R> {
        R visitLiteralExpr(Literal expr);
    }
    public abstract <R>R accept(Visitor<R> visitor);

    public static class Literal extends Expr {

        public final Object value;

        public Literal(Object value){
            this.value = value;
        }

        @Override
        public <R> R accept(Visitor<R> visitor){
            return visitor.visitLiteralExpr(this);
        }
    }
}
