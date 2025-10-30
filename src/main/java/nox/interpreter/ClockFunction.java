package nox.interpreter;

import java.util.List;

public class ClockFunction implements LoxCallable {
    @Override
    public int arity() {
        return 0; // clock() takes no arguments
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        return (double) System.currentTimeMillis() / 1000.0;
    }

    @Override
    public String toString() {
        return "<native fn>";
    }
}