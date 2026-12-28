package controller.command;

/**
 * One user command, such as "blur" or "load".
 */
public interface Command {

  /**
   * Runs the command.
   *
   * @param tokens the command name followed by its arguments
   * @return a message describing what was done
   * @throws IllegalArgumentException if the arguments are wrong or the command fails
   */
  String execute(String[] tokens) throws IllegalArgumentException;
}
