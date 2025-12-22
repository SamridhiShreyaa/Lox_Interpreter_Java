package nox.interpreter;

import java.util.HashMap;
import java.util.Map;
import nox.parser.Token;

public class Environment {
    private final Environment enclosing;
    private final Map<String, Object> values = new HashMap<>();

    // Global environment
    public Environment() {
        this.enclosing = null;
    }

    // Local environment
    public Environment(Environment enclosing) {
        this.enclosing = enclosing;
    }

    
    public void define(String name, Object value) {
        values.put(name, value);
    }

    public Object get(String name, int line) {
        if (values.containsKey(name)) {
            return values.get(name);
        }
        if (enclosing != null) {
            return enclosing.get(name, line);
        }
        Token token = new Token("IDENTIFIER", name, null, line);
        throw new RuntimeError(token, "Undefined variable '" + name + "'.");
    }

    public void assign(String name, Object value, int line) {
        if (values.containsKey(name)) {
            values.put(name, value);
            return;
        }
        if (enclosing != null) {
            enclosing.assign(name, value, line);
            return;
        }
        Token token = new Token("IDENTIFIER", name, null, line);
        throw new RuntimeError(token, "Undefined variable '" + name + "'.");
    }

    public Environment ancestor(int distance) {
        Environment environment = this;
        for (int i = 0; i < distance; i++) {
            environment = environment.enclosing;
        }
        return environment;
    }

    public Object getAt(int distance, String name) {
        return ancestor(distance).values.get(name);
    }

    public void assignAt(int distance, String name, Object value) {
        ancestor(distance).values.put(name, value);
    }
}