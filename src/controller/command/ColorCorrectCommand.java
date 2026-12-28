package controller.command;

import model.Image;

/**
 * Lines up the histogram peaks of the three channels.
 */
public class ColorCorrectCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public ColorCorrectCommand(Image model) {
    super(model, "color-correct <imageName> <newImageName> [split <percentage>]", 2, 4);
  }

  @Override
  protected String run(String[] args) {
    model.colorCorrect(args[0], args[1], parseSplit(args, 2));
    return "Successfully applied color correction to image '" + args[0] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error applying color correction to image '" + args[0] + "'";
  }
}
