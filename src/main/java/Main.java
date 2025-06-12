import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.HashMap;
public class Main {
  private static final Map<String, String> keywords = new HashMap<>();
  static {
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
  public static void main(String[] args) {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    System.err.println("Logs from your program will appear here!");

    if (args.length < 2) {
      System.err.println("Usage: ./your_program.sh tokenize <filename>");
      System.exit(1);
    }

    String command = args[0];
    String filename = args[1];

    if (!command.equals("tokenize")) {
      System.err.println("Unknown command: " + command);
      System.exit(1);
    }

    String fileContents = "";
    try {
      fileContents = Files.readString(Path.of(filename));
    } catch (IOException e) {
      System.err.println("Error reading file: " + e.getMessage());
      System.exit(1);
    }
    
    // Uncomment this block to pass the first stage
      boolean hasError = false;
      int line = 1;
      for (int i = 0; i < fileContents.length(); i++) {
        char c = fileContents.charAt(i);
        if(Character.isLetter(c) || c == '_')
        {
          int start = i;
          while(i < fileContents.length() && (Character.isLetterOrDigit(fileContents.charAt(i)) || fileContents.charAt(i) == '_'))
            i++;
          String text = fileContents.substring(start, i);
          i--;
          if(keywords.containsKey(text))
            System.out.println(keywords.get(text) + " " + text + " null");
          else
            System.out.println("IDENTIFIER " + text + " null");
          continue;
        }
        switch (c) { 
          case '\n':
            line++;
            break;
          case ' ':
          case '\r':
          case '\t':
                break;
          case '!':
              if( i+1 < fileContents.length() && fileContents.charAt(i+1) == '='){
                  System.out.println("BANG_EQUAL != null");
                  i++;
              }
              else
                  System.out.println("BANG ! null");
              break;
          case '=':
              if( i+1 < fileContents.length() && fileContents.charAt(i+1) == '='){
                  System.out.println("EQUAL_EQUAL == null");
                  i++;
              }
              else
                  System.out.println("EQUAL = null");
              break;
          case '>':
              if( i+1 < fileContents.length() && fileContents.charAt(i+1) == '='){
                  System.out.println("GREATER_EQUAL >= null");
                  i++;
              }
              else
                  System.out.println("GREATER > null");
              break;
          case '<':
              if( i+1 < fileContents.length() && fileContents.charAt(i+1) == '='){
                  System.out.println("LESS_EQUAL <= null");
                  i++;
              }
              else
                  System.out.println("LESS < null");
              break;
          case '"':{
              int start = i+1;
              int j = start;
              while( j < fileContents.length() && fileContents.charAt(j) != '"' && fileContents.charAt(j) != '\n')
                  j++;
              if( j >= fileContents.length() || fileContents.charAt(j) == '\n'){
                    System.err.println("[line " +line+ "] Error: Unterminated string.");
                    hasError = true;
                    i = j - 1;
                    break;
              }
              String value = fileContents.substring(start, j); 
              System.out.println("STRING \"" + value + "\" " + value);
              i = j;
              break;
            }
          case '(': 
              System.out.println("LEFT_PAREN ( null"); 
              break;
          case ')': 
              System.out.println("RIGHT_PAREN ) null"); 
              break;
          case '{': 
              System.out.println("LEFT_BRACE { null"); 
              break;
          case '}': 
              System.out.println("RIGHT_BRACE } null"); 
              break;
          case '*': 
              System.out.println("STAR * null"); 
              break;
          case '.': 
              System.out.println("DOT . null"); 
              break;
          case ',': 
              System.out.println("COMMA , null"); 
              break;
          case '+': 
              System.out.println("PLUS + null"); 
              break;
          case '-': 
              System.out.println("MINUS - null"); 
              break;
          case ';': 
              System.out.println("SEMICOLON ; null"); 
              break;
          case '/': 
              if( i+1 < fileContents.length() && fileContents.charAt(i+1) == '/'){
                  while(i < fileContents.length() && fileContents.charAt(i) != '\n'){
                    i++;
                  }
                if (i < fileContents.length() && fileContents.charAt(i) == '\n') {
                    line++; // Count the newline at the end of comment
                    }
              }
              else
                System.out.println("SLASH / null"); 
              break;
          case '$': 
              System.err.println("[line " +line+ "] Error: Unexpected character: $");
              hasError = true; 
              break;
          case '#': 
              System.err.println("[line " +line+ "] Error: Unexpected character: #"); 
              hasError = true;
              break;
          case '@': 
              System.err.println("[line " +line+ "] Error: Unexpected character: @"); 
              hasError = true;
              break;
          case '%': 
              System.err.println("[line " +line+ "] Error: Unexpected character: %"); 
              hasError = true;
              break;
        case '0':
        case '1':
        case '2':
        case '3':
        case '4':
        case '5':
        case '6':
        case '7':
        case '8':
        case '9':{
              int start = i;
              while (i < fileContents.length() && Character.isDigit(fileContents.charAt(i))) {
                i++;
              }
              if( i<fileContents.length() && fileContents.charAt(i)=='.' && i+1 <fileContents.length() && Character.isDigit(fileContents.charAt(i+1))){
                i++;
                while (i < fileContents.length() && Character.isDigit(fileContents.charAt(i))) {
                    i++;
                }
              }
              String num = fileContents.substring(start, i);
              double literalnum = Double.parseDouble(num);
              System.out.println("NUMBER "+ num +" "+ literalnum);
              i--;
              break;
            }
          default:
              // Ignore or handle any other characters as needed
              break;
        }
      }
    
    System.out.println("EOF  null");

      if(hasError)
        System.exit(65);
      else 
        System.exit(0);
  }
}
