package controller.command;

import model.Image;

/**
 * Splits an image into its red, green and blue components.
 */
public class RgbSplitCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public RgbSplitCommand(Image model) {
    super(model, "rgb-split <imageName> <newRedImageName> <newGreenImageName> "
            + "<newBlueImageName>", 4);
  }

  @Override
  protected String run(String[] args) {
    model.splitRGB(args[0], args[1], args[2], args[3]);
    return "Successfully split image '" + args[0] + "' into RGB components to create '" + args[1]
            + "', '" + args[2] + "', and '" + args[3] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error splitting RGB components for image '" + args[0] + "'";
  }
}
