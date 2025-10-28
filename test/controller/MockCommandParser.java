package controller;

import java.util.HashSet;
import java.util.Set;

/**
 * A mock implementation of the CommandParser interface for testing purposes.
 */
public class MockCommandParser implements CommandParser {
  private static final Set<String> VALID_COMMANDS = new HashSet<>();

  static {
    VALID_COMMANDS.add("load");
    VALID_COMMANDS.add("save");
    VALID_COMMANDS.add("red-component");
    VALID_COMMANDS.add("green-component");
    VALID_COMMANDS.add("blue-component");
    VALID_COMMANDS.add("value-component");
    VALID_COMMANDS.add("greyscale");
    VALID_COMMANDS.add("luma-component");
    VALID_COMMANDS.add("intensity-component");
    VALID_COMMANDS.add("horizontal-flip");
    VALID_COMMANDS.add("vertical-flip");
    VALID_COMMANDS.add("brighten");
    VALID_COMMANDS.add("rgb-split");
    VALID_COMMANDS.add("rgb-combine");
    VALID_COMMANDS.add("blur");
    VALID_COMMANDS.add("sharpen");
    VALID_COMMANDS.add("sepia");
    VALID_COMMANDS.add("run");
    VALID_COMMANDS.add("exit");
    VALID_COMMANDS.add("histogram");
    VALID_COMMANDS.add("color-correct");
    VALID_COMMANDS.add("levels-adjust");
    VALID_COMMANDS.add("compress");
  }

  private String lastCommand;
  private String lastFilePath;

  @Override
  public void parse(String commandLine) throws IllegalArgumentException {
    if (commandLine == null || commandLine.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    String[] parts = commandLine.trim().split("\\s+");
    String command = parts[0];

    if (!VALID_COMMANDS.contains(command)) {
      throw new IllegalArgumentException("Invalid command: " + command);
    }

    this.lastCommand = commandLine;
  }

  @Override
  public void runScript(String filePath) {
    this.lastFilePath = filePath;
  }

  @Override
  public void runGUIMode() {
    // Do nothing
  }

  /**
   * Returns the last command parsed by the parser.
   *
   * @return the last command parsed by the parser
   */
  public String getLastCommand() {
    return lastCommand;
  }

  /**
   * Returns the last file path used by the parser.
   *
   * @return the last file path used by the parser
   */
  public String getLastFilePath() {
    return lastFilePath;
  }
}