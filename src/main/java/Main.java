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

    if (fileContents.length() > 0) {
      boolean hasError = false;
      int line = 0;
       for (char c : fileContents.toCharArray()) {
        if (c == '\n') {
            line++;
            continue; 
          }
        switch (c) { 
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
              System.out.println("SLASH / null"); 
              break;
          case '$': 
              System.out.println("[line " +line+ "] Error: Unexpected character: $");
              hasError = true; 
              break;
          case '#': 
              System.out.println("[line " +line+ "] Error: Unexpected character: #"); 
              hasError = true;
              break;
          case '@': 
              System.out.println("[line " +line+ "] Error: Unexpected character: @"); 
              hasError = true;
              break;
          case '%': 
              System.out.println("[line " +line+ "] Error: Unexpected character: %"); 
              hasError = true;
              break;
          default:
              // Ignore or handle any other characters as needed
              break;
        }
      }
      
      if(hasError)
        System.exit(65);
      else 
        System.exit(0);
        
      System.out.println("EOF  null");

      
    }
    else {
      System.out.println("EOF  null"); // Placeholder, replace this line when implementing the scanner
    }
  }
}
