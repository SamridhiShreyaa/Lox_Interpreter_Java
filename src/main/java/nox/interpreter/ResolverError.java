package nox.interpreter;

public class ResolverError extends RuntimeException {
    public final int line;
    public final String varName;

    public ResolverError(int line, String varName, String message) {
        super(message);
        this.line = line;
        this.varName = varName;
    }
}
