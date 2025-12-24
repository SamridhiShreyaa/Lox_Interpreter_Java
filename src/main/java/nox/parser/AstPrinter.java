package nox.parser;

public class AstPrinter implements Expr.Visitor<String> {
    public String print(Expr expr) {
        return expr.accept(this);
    }

    @Override
    public String visitBinaryExpr(Expr.Binary expr) {
        return parenthesize(expr.operator.lexeme, expr.left, expr.right);
    }

    @Override
    public String visitUnaryExpr(Expr.Unary expr) {
        return parenthesize(expr.operator.lexeme, expr.right);
    }

    @Override
    public String visitLiteralExpr(Expr.Literal expr) {
        if (expr.value == null) return "nil";
        if (expr.value instanceof Boolean) return ((Boolean) expr.value) ? "true" : "false";
        if (expr.value instanceof Double) return formatNumber((Double) expr.value);
        // For strings and others, print raw value
        return expr.value.toString();
    }

    @Override
    public String visitGroupingExpr(Expr.Grouping expr) {
        return parenthesize("group", expr.expression);
    }

    @Override
    public String visitVariableExpr(Expr.Variable expr) {
        return expr.name;
    }

    @Override
    public String visitAssignExpr(Expr.Assign expr) {
        return "(= " + expr.name + " " + expr.value.accept(this) + ")";
    }

    @Override
    public String visitLogicalExpr(Expr.Logical expr) {
        return parenthesize(expr.operator.lexeme, expr.left, expr.right);
    }

    @Override
    public String visitCallExpr(Expr.Call expr) {
        StringBuilder sb = new StringBuilder();
        sb.append("(");
        sb.append("call ");
        sb.append(expr.callee.accept(this));
        for (Expr argument : expr.arguments) {
            sb.append(" ");
            sb.append(argument.accept(this));
        }
        sb.append(")");
        return sb.toString();
    }

    @Override
    public String visitGetExpr(Expr.Get expr) {
        return "(get " + expr.object.accept(this) + " " + expr.name + ")";
    }

    @Override
    public String visitSetExpr(Expr.Set expr) {
        return "(set " + expr.object.accept(this) + " " + expr.name + " " + expr.value.accept(this) + ")";
    }

    @Override
    public String visitThisExpr(Expr.This expr) {
        return "this";
    }

    @Override
    public String visitSuperExpr(Expr.Super expr) {
        return "(super " + expr.method + ")";
    }

    private String parenthesize(String name, Expr... exprs) {
        StringBuilder sb = new StringBuilder();
        sb.append("(");
        sb.append(name);
        for (Expr e : exprs) {
            sb.append(" ");
            sb.append(e.accept(this));
        }
        sb.append(")");
        return sb.toString();
    }

    private String formatNumber(Double num) {
        // Ensure numbers look like the scanner: integer as x.0
        if (num == Math.floor(num)) {
            return String.format("%.1f", num);
        }
        return num.toString();
    }
}
