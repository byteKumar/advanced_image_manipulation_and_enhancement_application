package controller.command;

import model.Image;

/**
 * Adjusts the black, mid and white points of an image.
 */
public class LevelsAdjustCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public LevelsAdjustCommand(Image model) {
    super(model, "levels-adjust <blackPoint> <midPoint> <whitePoint> <imageName> "
            + "<newImageName> [split <percentage>]", 5, 7);
  }

  @Override
  protected String run(String[] args) {
    model.levelsAdjust(args[3], args[4], Integer.parseInt(args[0]), Integer.parseInt(args[1]),
            Integer.parseInt(args[2]), parseSplit(args, 5));
    return "Successfully adjusted levels for image '" + args[3] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error adjusting levels for image '" + args[3] + "'";
  }
}
