import controller.ImageCommandParser;
import model.MatrixImage;
import view.ImageConsoleView;
import view.ImageGUIView;

/**
 * Main class to run the program.
 */
public class Main {
  /**
   * Main method to run the program.
   *
   * @param args the command line arguments.
   */
  public static void main(String[] args) {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser;

    if (args.length == 2 && args[0].equals("-file")) {
      String scriptFile = args[1];
      parser = new ImageCommandParser(matrixImageObj, view);
      parser.runScript(scriptFile);
    } else if (args.length == 1 && args[0].equals("-text")) {
      parser = new ImageCommandParser(matrixImageObj, view);
      parser.runInteractiveMode();
    } else if (args.length == 0) {
      ImageGUIView guiView = new ImageGUIView();
      parser = new ImageCommandParser(matrixImageObj, view, guiView);
      parser.runGUIMode();
    } else {
      System.out.println("Invalid command-line arguments. Usage:");
      System.out.println("java -jar Program.jar -file path-of-script-file");
      System.out.println("java -jar Program.jar -text");
      System.out.println("java -jar Program.jar");
    }
  }
}