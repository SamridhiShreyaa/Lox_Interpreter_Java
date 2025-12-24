package nox.interpreter;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import nox.parser.Stmt;
import nox.parser.Expr;
import nox.parser.Token;

public class Interpreter implements Expr.Visitor<Object>, Stmt.Visitor<Void> {

    private final Environment globals = new Environment();
    private Environment environment = globals;
    private final Map<Expr, Integer> locals = new HashMap<>();

    public Interpreter() {
        // Register native functions
        globals.define("clock", new ClockFunction());
    }

    public Object evaluate(Expr expr) {
        return expr.accept(this);
    }

    public void resolve(Expr expr, int depth) {
        locals.put(expr, depth);
    }

    @Override
    public Object visitAssignExpr(Expr.Assign expr) {
        Object value = evaluate(expr.value);
        
        Integer distance = locals.get(expr);
        if (distance != null) {
            environment.assignAt(distance, expr.name, value);
        } else {
            globals.assign(expr.name, value, expr.line);
        }
        return value;
    }

    @Override
    public Void visitBlockStmt(Stmt.Block stmt) {
        executeBlock(stmt.statements, new Environment(environment));
        return null;
    }
    
    public void executeBlock(List<Stmt> statements, Environment newEnv) {
        Environment previous = this.environment;
        try {
            // Switch to the new environment
            this.environment = newEnv;

            for (Stmt statement : statements) {
                execute(statement);
            }
        } finally {
            // Restore the previous environment
            this.environment = previous;
        }
    }

    @Override
    public Void visitIfStmt(Stmt.If stmt) {
        Object condition = evaluate(stmt.condition);
        if (isTruth(condition)) {
            execute(stmt.thenBranch);
        } else if (stmt.elseBranch != null) {
            execute(stmt.elseBranch);
        }
        return null;
    }

    @Override
    public Void visitWhileStmt(Stmt.While stmt) {
        while (isTruth(evaluate(stmt.condition))) {
            execute(stmt.body);
        }
        return null;
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal expr) {
        Object value = expr.value;
        return value;
    }

    @Override
    public Object visitGroupingExpr(Expr.Grouping expr) {
        return evaluate(expr.expression);
    }

    @Override
    public Object visitVariableExpr(Expr.Variable expr) {
        Integer distance = locals.get(expr);
        if (distance != null) {
            return environment.getAt(distance, expr.name);
        } else {
            return globals.get(expr.name, expr.line);
        }
    }

    @Override
    public Object visitThisExpr(Expr.This expr) {
        Integer distance = locals.get(expr);
        if (distance != null) {
            return environment.getAt(distance, "this");
        } else {
            return globals.get("this", expr.line);
        }
    }

    @Override
    public Object visitSuperExpr(Expr.Super expr) {
        Integer distance = locals.get(expr);
        if (distance == null) {
            Token token = new Token("SUPER", "super", null, expr.line);
            throw new RuntimeError(token, "Can't use 'super' outside of a class.");
        }
        
        LoxClass superclass = (LoxClass) environment.getAt(distance, "super");
        LoxInstance object = (LoxInstance) environment.getAt(distance - 1, "this");
        
        LoxFunction method = superclass.findMethod(expr.method);
        if (method == null) {
            Token token = new Token("IDENTIFIER", expr.method, null, expr.line);
            throw new RuntimeError(token, "Undefined property '" + expr.method + "'.");
        }
        
        return method.bind(object);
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
    
    @Override
    public Void visitPrintStmt(Stmt.Print stmt) {
        Object value = evaluate(stmt.expression);
        if (value instanceof Double) {
            double num = (Double) value;
            if (num == (long) num)
                System.out.println(String.format("%d", (long) num));
            else
                System.out.println(num);
        } 
        else {
            System.out.println(value == null ? "nil" : value.toString());
        }
        return null;
    }
    
    @Override
    public Void visitExpression(Stmt.Expression stmt) {
        evaluate(stmt.expression);
        return null;
    }
    
    @Override
    public Void visitVarStmt(Stmt.Var stmt) {
        Object value = null;
        if (stmt.initializer != null) {
            value = evaluate(stmt.initializer);
        }
        environment.define(stmt.name, value);
        return null;
    }

    @Override
    public Void visitFunction(Stmt.Function stmt) {
        LoxFunction function = new LoxFunction(stmt, environment);
        environment.define(stmt.name, function);
        return null;
    }

    @Override
    public Void visitClassStmt(Stmt.Class stmt) {
        Object superclass = null;
        if (stmt.superclass != null) {
            superclass = evaluate(stmt.superclass);
            if (!(superclass instanceof LoxClass)) {
                Token token = new Token("IDENTIFIER", stmt.superclass.name, null, stmt.superclass.line);
                throw new RuntimeError(token, "Superclass must be a class.");
            }
        }
        
        environment.define(stmt.name, null);
        
        if (stmt.superclass != null) {
            environment = new Environment(environment);
            environment.define("super", superclass);
        }
        
        Map<String, LoxFunction> methods = new HashMap<>();
        for (Stmt.Function method : stmt.methods) {
            boolean isInitializer = method.name.equals("init");
            LoxFunction function = new LoxFunction(method, environment, isInitializer);
            methods.put(method.name, function);
        }
        
        LoxClass klass = new LoxClass(stmt.name, (LoxClass)superclass, methods);
        
        if (stmt.superclass != null) {
            environment = environment.ancestor(1);
        }
        
        environment.assign(stmt.name, klass, stmt.line);
        return null;
    }

    @Override
    public Void visitReturnStmt(Stmt.Return stmt) {
        Object value = null;
        if (stmt.value != null) {
            value = evaluate(stmt.value);
        }
        throw new Return(value);
    }
    
    @Override
    public Object visitLogicalExpr(Expr.Logical expr) {
        Object left = evaluate(expr.left);
        
        // Short-circuit evaluation for OR
        if (expr.operator.type.equals("OR")) {
            if (isTruth(left)) {
                return left;  // Return first truthy value
            }
        } else {
            // Short-circuit evaluation for AND
            if (!isTruth(left)) {
                return left;  // Return first falsy value
            }
        }
        // Evaluate right side only if needed
        return evaluate(expr.right);
    }

    @Override
    public Object visitCallExpr(Expr.Call expr) {
        Object callee = evaluate(expr.callee);

        List<Object> arguments = new ArrayList<>();
        for (Expr argument : expr.arguments) {
            arguments.add(evaluate(argument));
        }

        if (!(callee instanceof LoxCallable)) {
            throw new RuntimeError(expr.paren, "Can only call functions and classes.");
        }

        LoxCallable function = (LoxCallable) callee;
        
        if (arguments.size() != function.arity()) {
            throw new RuntimeError(expr.paren, "Expected " +
                function.arity() + " arguments but got " +
                arguments.size() + ".");
        }

        return function.call(this, arguments);
    }

    @Override
    public Object visitGetExpr(Expr.Get expr) {
        Object object = evaluate(expr.object);
        if (object instanceof LoxInstance) {
            return ((LoxInstance) object).get(expr.name, expr.line);
        }

        Token token = new Token("IDENTIFIER", expr.name, null, expr.line);
        throw new RuntimeError(token, "Only instances have properties.");
    }

    @Override
    public Object visitSetExpr(Expr.Set expr) {
        Object object = evaluate(expr.object);

        if (!(object instanceof LoxInstance)) {
            Token token = new Token("IDENTIFIER", expr.name, null, expr.line);
            throw new RuntimeError(token, "Only instances have fields.");
        }

        Object value = evaluate(expr.value);
        ((LoxInstance) object).set(expr.name, value);
        return value;
    }
    
    public void execute(Stmt stmt) {
        stmt.accept(this);
    }
    
    public void executeAll(List<Stmt> statements) {
        for (Stmt stmt : statements) {
            execute(stmt);
        }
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