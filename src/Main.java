import javax.swing.SwingUtilities;

import controller.ImageCommandParser;
import model.MatrixImage;
import view.ImageConsoleView;
import view.ImageGUIView;

/**
 * Entry point. Builds the model, view and controller, connects them and picks a mode.
 */
public class Main {

  /**
   * Starts the program.
   *
   * @param args nothing for the GUI, "-text" for typed commands, or "-file path" for a script
   */
  public static void main(String[] args) {
    ImageCommandParser controller = new ImageCommandParser(new MatrixImage(),
            new ImageConsoleView());

    if (args.length == 0) {
      controller.setGuiView(new ImageGUIView(controller));
      SwingUtilities.invokeLater(controller::runGUIMode);
    } else if (args.length == 1 && args[0].equals("-text")) {
      controller.runInteractiveMode();
    } else if (args.length == 2 && args[0].equals("-file")) {
      try {
        controller.runScript(args[1]);
      } catch (IllegalArgumentException e) {
        System.err.println("✖ " + e.getMessage());
        System.exit(1);
      }
    } else {
      System.err.println("Invalid command-line arguments. Usage:");
      System.err.println("java -jar Program.jar -file path-of-script-file");
      System.err.println("java -jar Program.jar -text");
      System.err.println("java -jar Program.jar");
      System.exit(1);
    }
  }
}
