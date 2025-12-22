package nox.parser;

public abstract class Stmt {
    public interface Visitor<R> {
        R visitPrintStmt(Print stmt);
        R visitExpression(Expression stmt);
        R visitVarStmt(Var stmt);
        R visitBlockStmt(Block stmt);
        R visitIfStmt(If stmt);
        R visitWhileStmt(While stmt);
        R visitFunction(Function stmt);
        R visitReturnStmt(Return stmt);
        R visitClassStmt(Class stmt);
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
    
    public static class Var extends Stmt {
        public final String name;
        public final Expr initializer;
        public final int line;

        public Var(String name, Expr initializer, int line) {
            this.name = name;
            this.initializer = initializer;
            this.line = line;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitVarStmt(this);
        }
    }

    public static class Block extends Stmt {
        public final java.util.List<Stmt> statements;

        public Block(java.util.List<Stmt> statements) {
            this.statements = statements;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitBlockStmt(this);
        }
    }

    public static class If extends Stmt {
        public final Expr condition;
        public final Stmt thenBranch;
        public final Stmt elseBranch; // can be null

        public If(Expr condition, Stmt thenBranch, Stmt elseBranch) {
            this.condition = condition;
            this.thenBranch = thenBranch;
            this.elseBranch = elseBranch;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitIfStmt(this);
        }
    }

    public static class While extends Stmt {
        public final Expr condition;
        public final Stmt body;

        public While(Expr condition, Stmt body) {
            this.condition = condition;
            this.body = body;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitWhileStmt(this);
        }
    }

    public static class Function extends Stmt {
        public final String name;
        public final java.util.List<String> params;
        public final java.util.List<Stmt> body;
        public final int line;

        public Function(String name, java.util.List<String> params, java.util.List<Stmt> body, int line) {
            this.name = name;
            this.params = params;
            this.body = body;
            this.line = line;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitFunction(this);
        }
    }

    public static class Return extends Stmt {
        public final Expr value; // can be null
        public final int line;

        public Return(Expr value, int line) {
            this.value = value;
            this.line = line;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitReturnStmt(this);
        }
    }

    public static class Class extends Stmt {
        public final String name;
        public final Expr.Variable superclass;
        public final java.util.List<Function> methods;
        public final int line;

        public Class(String name, Expr.Variable superclass, java.util.List<Function> methods, int line) {
            this.name = name;
            this.superclass = superclass;
            this.methods = methods;
            this.line = line;
        }

        @Override
        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitClassStmt(this);
        }
    }
}