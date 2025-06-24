package nox.parser;

public class Token {
    public final String type;
    public final String lexeme;
    public final Object literal;

    public Token(String type, String lexeme, Object literal) {
        this.type = type;
        this.lexeme = lexeme;
        this.literal = literal;
    }
    @Override
    public String toString() {
        return type + " " + lexeme + " " + literal;
    }
}
