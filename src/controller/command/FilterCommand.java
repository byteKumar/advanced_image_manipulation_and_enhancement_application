package controller.command;

import model.Image;

/**
 * Applies a filter with an optional mask and split view. The same class serves blur, sharpen,
 * sepia and greyscale; only the action passed in differs.
 */
public class FilterCommand extends AbstractCommand {
  private final String filter;
  private final Action action;

  /**
   * Creates the command.
   *
   * @param model  the model to work on
   * @param filter the filter name, for example "blur"
   * @param action the model method to call
   */
  public FilterCommand(Image model, String filter, Action action) {
    super(model, filter + " <source-image> [<mask-image>] <dest-image> [split <percentage>]",
            2, 3, 4, 5);
    this.filter = filter;
    this.action = action;
  }

  @Override
  protected String run(String[] args) {
    // An odd number of arguments means a mask was given: source mask dest [split percentage].
    boolean masked = args.length % 2 == 1;
    String mask = masked ? args[1] : null;
    int destinationIndex = masked ? 2 : 1;
    String destination = args[destinationIndex];
    action.apply(args[0], mask, destination, parseSplit(args, destinationIndex + 1));
    return "Successfully applied " + filter + " to image '" + args[0] + "' to create '"
            + destination + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error applying " + filter + " to image '" + args[0] + "'";
  }

  /**
   * A model method that applies a filter.
   */
  @FunctionalInterface
  public interface Action {
    /**
     * Applies the filter.
     *
     * @param source          the source image name
     * @param mask            the mask image name, or null
     * @param destination     the new image name
     * @param splitPercentage the split percentage, or null for the whole image
     */
    void apply(String source, String mask, String destination, Integer splitPercentage);
  }
}
