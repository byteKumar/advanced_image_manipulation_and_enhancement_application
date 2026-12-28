package controller.command;

import java.io.IOException;
import java.util.Arrays;

import model.Image;

/**
 * Template for all commands. {@link #execute} fixes the order of the steps (check the argument
 * count, run, explain any failure) and subclasses fill in the parts that differ.
 */
public abstract class AbstractCommand implements Command {
  protected final Image model;
  private final String usage;
  private final int[] argumentCounts;

  /**
   * Creates a command.
   *
   * @param model          the model to work on
   * @param usage          the usage text, starting with the command name
   * @param argumentCounts the accepted numbers of arguments, not counting the command name
   */
  protected AbstractCommand(Image model, String usage, int... argumentCounts) {
    this.model = model;
    this.usage = usage;
    this.argumentCounts = argumentCounts;
  }

  @Override
  public final String execute(String[] tokens) throws IllegalArgumentException {
    String[] args = Arrays.copyOfRange(tokens, 1, tokens.length);
    if (Arrays.stream(argumentCounts).noneMatch(count -> count == args.length)) {
      throw usageError();
    }
    try {
      return run(args);
    } catch (NumberFormatException e) {
      throw new NumberFormatException(describeFailure(args) + ": " + e.getMessage());
    } catch (IOException | RuntimeException e) {
      throw new IllegalArgumentException(describeFailure(args) + ": " + e.getMessage(), e);
    }
  }

  /**
   * Does the work.
   *
   * @param args the arguments, without the command name
   * @return the success message
   * @throws IOException if a file cannot be read or written
   */
  protected abstract String run(String[] args) throws IOException;

  /**
   * Describes what was being attempted, for error messages.
   *
   * @param args the arguments, without the command name
   * @return for example "Error loading image from path 'a.png'"
   */
  protected abstract String describeFailure(String[] args);

  /**
   * Reads an optional trailing "split percentage" pair.
   *
   * @param args  the arguments
   * @param index where the word "split" should be
   * @return the percentage, or null if the arguments end before index
   */
  protected Integer parseSplit(String[] args, int index) {
    if (args.length <= index) {
      return null;
    }
    if (!"split".equals(args[index])) {
      throw usageError();
    }
    int percentage = Integer.parseInt(args[index + 1]);
    if (percentage < 0 || percentage > 100) {
      throw new IllegalArgumentException("Split percentage must be between 0 and 100.");
    }
    return percentage;
  }

  private IllegalArgumentException usageError() {
    return new IllegalArgumentException("Invalid " + usage.split(" ")[0] + " command. Usage: "
            + usage);
  }
}
