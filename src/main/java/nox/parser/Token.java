package nox.parser;

public class Token {
    public final String type;
    public final String lexeme;
    public final Object literal;
    public final int line;

    public Token(String type, String lexeme, Object literal) {
        this.type = type;
        this.lexeme = lexeme;
        this.literal = literal;
        this.line = 1; // For now, we'll assume everything is on line 1
    }

    public Token(String type, String lexeme, Object literal, int line) {
        this.type = type;
        this.lexeme = lexeme;
        this.literal = literal;
        this.line = line;
    }

    public String toString() {
        return type + " " + lexeme + " " + literal;
    }
}