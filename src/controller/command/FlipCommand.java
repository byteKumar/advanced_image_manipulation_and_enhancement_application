package controller.command;

import model.Image;

/**
 * Flips an image horizontally or vertically.
 */
public class FlipCommand extends AbstractCommand {
  private final boolean horizontal;

  /**
   * Creates the command.
   *
   * @param model      the model to work on
   * @param horizontal true to flip left to right, false to flip top to bottom
   */
  public FlipCommand(Image model, boolean horizontal) {
    super(model, (horizontal ? "horizontal" : "vertical") + "-flip <imageName> <newImageName>", 2);
    this.horizontal = horizontal;
  }

  @Override
  protected String run(String[] args) {
    if (horizontal) {
      model.flipHorizontal(args[0], args[1]);
    } else {
      model.flipVertical(args[0], args[1]);
    }
    return "Successfully flipped image '" + args[0] + "' " + direction() + " to create '" + args[1]
            + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error flipping image '" + args[0] + "' " + direction();
  }

  private String direction() {
    return horizontal ? "horizontally" : "vertically";
  }
}
