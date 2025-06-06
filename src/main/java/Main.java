import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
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
          case '"':
              int start = i+1;
              int j = start;
              while( j < fileContents.length() && fileContents.charAt(j) != '"' && fileContents.charAt(j) != '\n')
                  j++;
              if( j >= fileContents.length() || fileContents.charAt(j) == '\n'){
                    System.err.println("[line " +line+ "] Error: Unterminated string.");
                    hasError = true;
                    break;
              }
              String value = fileContents.substring(start, j); // exclude the quotes
              System.out.println("STRING \"" + value + "\" " + value);
              i = j;
              break;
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
