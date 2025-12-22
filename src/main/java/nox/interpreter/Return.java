package nox.interpreter;

public class Return extends RuntimeException {
    public final Object value;

    public Return(Object value) {
        super(null, null, false, false); // Disable stack trace for performance
        this.value = value;
    }
    
}
