package nox.interpreter;

import java.util.HashMap;
import java.util.Map;
import nox.parser.Token;

public class Environment {
    private final Map<String, Object> values = new HashMap<>();

    public void define(String name, Object value) {
        values.put(name, value);
    }

    public Object get(String name, int line) {
        if (values.containsKey(name)) {
            return values.get(name);
        }
        Token token = new Token("IDENTIFIER", name, null, line);
        throw new RuntimeError(token, "Undefined variable '" + name + "'.");
    }

    public void assign(String name, Object value, int line) {
        if (values.containsKey(name)) {
            values.put(name, value);
            return;
        }
        Token token = new Token("IDENTIFIER", name, null, line);
        throw new RuntimeError(token, "Undefined variable '" + name + "'.");
    }
}