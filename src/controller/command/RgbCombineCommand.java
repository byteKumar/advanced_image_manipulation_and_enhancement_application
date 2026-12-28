package controller.command;

import model.Image;

/**
 * Builds one image from separate red, green and blue images.
 */
public class RgbCombineCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public RgbCombineCommand(Image model) {
    super(model, "rgb-combine <newImageName> <redImageName> <greenImageName> "
            + "<blueImageName>", 4);
  }

  @Override
  protected String run(String[] args) {
    model.combineRGB(args[1], args[2], args[3], args[0]);
    return "Successfully combined RGB components from '" + args[1] + "', '" + args[2] + "', and '"
            + args[3] + "' to create '" + args[0] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error combining RGB components to create image '" + args[0] + "'";
  }
}
