package controller;

/**
 * Interface for parsing and executing commands.
 * <p>
 * This interface defines methods for parsing command lines and running script files.
 * Implementations of this interface are responsible for interpreting and executing
 * commands related to image processing.
 * </p>
 */
public interface CommandParser {

  /**
   * Method to parse the command line.
   *
   * @param commandLine the command line.
   */
  void parse(String commandLine) throws IllegalArgumentException;

  /**
   * Method to run the script file.
   *
   * @param filePath the file path.
   */
  void runScript(String filePath);

  /**
   * Method to run the interactive GUI mode.
   */
  void runGUIMode();
}