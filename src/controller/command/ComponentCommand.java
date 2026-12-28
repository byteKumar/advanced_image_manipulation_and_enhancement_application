package controller.command;

import model.Image;

/**
 * Extracts one colour component. The same class serves red, green, blue, value, luma and
 * intensity; only the action passed in differs.
 */
public class ComponentCommand extends AbstractCommand {
  private final String component;
  private final Action action;

  /**
   * Creates the command.
   *
   * @param model     the model to work on
   * @param component the component name, for example "red"
   * @param action    the model method to call
   */
  public ComponentCommand(Image model, String component, Action action) {
    super(model, component + "-component <source-image> [<mask-image>] <dest-image>", 2, 3);
    this.component = component;
    this.action = action;
  }

  @Override
  protected String run(String[] args) {
    String mask = args.length == 3 ? args[1] : null;
    String destination = args[args.length - 1];
    action.apply(args[0], mask, destination);
    return "Successfully applied " + component + " component to image '" + args[0]
            + "' to create '" + destination + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error applying " + component + " component to image '" + args[0] + "'";
  }

  /**
   * A model method that extracts a component.
   */
  @FunctionalInterface
  public interface Action {
    /**
     * Extracts the component.
     *
     * @param source      the source image name
     * @param mask        the mask image name, or null
     * @param destination the new image name
     */
    void apply(String source, String mask, String destination);
  }
}
