import java.io.IOException;

import javax.swing.SwingUtilities;

import controller.ImageCommandParser;
import model.MatrixImage;
import view.ImageConsoleView;
import view.ImageGUIView;
import web.WebServer;

/**
 * Entry point. Builds the model, view and controller, connects them and picks a mode.
 */
public class Main {

  /**
   * Starts the program.
   *
   * @param args nothing for the GUI, "-text" for typed commands, "-file path" for a script,
   *             or "-web" for the web version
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
    } else if (args.length == 1 && args[0].equals("-web")) {
      startWeb();
    } else {
      System.err.println("Invalid command-line arguments. Usage:");
      System.err.println("java -jar Program.jar -file path-of-script-file");
      System.err.println("java -jar Program.jar -text");
      System.err.println("java -jar Program.jar -web");
      System.err.println("java -jar Program.jar");
      System.exit(1);
    }
  }

  /** Hosts set PORT and ALLOWED_ORIGINS; on your own computer neither is needed. */
  private static void startWeb() {
    String port = System.getenv().getOrDefault("PORT", "8080");
    try {
      WebServer server = new WebServer(Integer.parseInt(port),
              System.getenv().getOrDefault("ALLOWED_ORIGINS", ""));
      server.start();
      System.out.println("Open http://localhost:" + server.getPort());
    } catch (IOException e) {
      System.err.println("✖ Could not start on port " + port + ": " + e.getMessage());
      System.exit(1);
    }
  }
}
