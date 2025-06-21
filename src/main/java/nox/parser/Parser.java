package nox.parser;
import java.util.Map;
import java.util.HashMap;

public class Parser {
    private final Map<String, String> keywords = new HashMap<>();
    private int line = 1;

    public Parser() {
        keywords.put("and", "AND");
        keywords.put("class", "CLASS");
        keywords.put("else", "ELSE");
        keywords.put("false", "FALSE");
        keywords.put("for", "FOR");
        keywords.put("fun", "FUN");
        keywords.put("if", "IF");
        keywords.put("nil", "NIL");
        keywords.put("or", "OR");
        keywords.put("print", "PRINT");
        keywords.put("return", "RETURN");
        keywords.put("super", "SUPER");
        keywords.put("this", "THIS");
        keywords.put("true", "TRUE");
        keywords.put("var", "VAR");
        keywords.put("while", "WHILE");
    }

    public boolean tokenize(String source) {
        boolean hasError = false;

        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);

            if (Character.isLetter(c) || c == '_') {
                int start = i;
                while (i < source.length() && (Character.isLetterOrDigit(source.charAt(i)) || source.charAt(i) == '_'))
                    i++;
                String text = source.substring(start, i);
                i--;
                if (keywords.containsKey(text))
                    System.out.println(keywords.get(text) + " " + text + " null");
                else
                    System.out.println("IDENTIFIER " + text + " null");
                continue;
            }

            switch (c) {
                case '\n': line++; break;
                case ' ':
                case '\r':
                case '\t': break;
                case '!':
                    if (i + 1 < source.length() && source.charAt(i + 1) == '=') {
                        System.out.println("BANG_EQUAL != null"); i++;
                    } else {
                        System.out.println("BANG ! null");
                    }
                    break;
                case '=':
                    if (i + 1 < source.length() && source.charAt(i + 1) == '=') {
                        System.out.println("EQUAL_EQUAL == null"); i++;
                    } else {
                        System.out.println("EQUAL = null");
                    }
                    break;
                case '>':
                    if (i + 1 < source.length() && source.charAt(i + 1) == '=') {
                        System.out.println("GREATER_EQUAL >= null"); i++;
                    } else {
                        System.out.println("GREATER > null");
                    }
                    break;
                case '<':
                    if (i + 1 < source.length() && source.charAt(i + 1) == '=') {
                        System.out.println("LESS_EQUAL <= null"); i++;
                    } else {
                        System.out.println("LESS < null");
                    }
                    break;
                case '"': {
                    int start = i + 1;
                    int j = start;
                    while (j < source.length() && source.charAt(j) != '"' && source.charAt(j) != '\n')
                        j++;
                    if (j >= source.length() || source.charAt(j) == '\n') {
                        System.err.println("[line " + line + "] Error: Unterminated string.");
                        hasError = true;
                        i = j - 1;
                        break;
                    }
                    String value = source.substring(start, j);
                    System.out.println("STRING \"" + value + "\" " + value);
                    i = j;
                    break;
                }
                case '(': System.out.println("LEFT_PAREN ( null"); break;
                case ')': System.out.println("RIGHT_PAREN ) null"); break;
                case '{': System.out.println("LEFT_BRACE { null"); break;
                case '}': System.out.println("RIGHT_BRACE } null"); break;
                case '*': System.out.println("STAR * null"); break;
                case '.': System.out.println("DOT . null"); break;
                case ',': System.out.println("COMMA , null"); break;
                case '+': System.out.println("PLUS + null"); break;
                case '-': System.out.println("MINUS - null"); break;
                case ';': System.out.println("SEMICOLON ; null"); break;
                case '/':
                    if (i + 1 < source.length() && source.charAt(i + 1) == '/') {
                        while (i < source.length() && source.charAt(i) != '\n') {
                            i++;
                        }
                        if (i < source.length() && source.charAt(i) == '\n') {
                            line++;
                        }
                    } else {
                        System.out.println("SLASH / null");
                    }
                    break;
                case '$': hasError = error("Unexpected character: $"); break;
                case '#': hasError = error("Unexpected character: #"); break;
                case '@': hasError = error("Unexpected character: @"); break;
                case '%': hasError = error("Unexpected character: %"); break;
                default:
                    if (Character.isDigit(c)) {
                        int start = i;
                        while (i < source.length() && Character.isDigit(source.charAt(i))) {
                            i++;
                        }
                        if (i < source.length() && source.charAt(i) == '.' &&
                                i + 1 < source.length() && Character.isDigit(source.charAt(i + 1))) {
                            i++;
                            while (i < source.length() && Character.isDigit(source.charAt(i))) {
                                i++;
                            }
                        }
                        String num = source.substring(start, i);
                        double literalnum = Double.parseDouble(num);
                        System.out.println("NUMBER " + num + " " + literalnum);
                        i--;
                    }
                    break;
            }
        }
        return hasError;
    }
    private boolean error(String message) {
        System.err.println("[line " + line + "] Error: " + message);
        return true;
    }
}
