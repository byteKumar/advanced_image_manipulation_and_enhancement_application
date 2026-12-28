package controller.command;

import model.Image;

/**
 * Brightens an image, or darkens it when the amount is negative.
 */
public class BrightenCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public BrightenCommand(Image model) {
    super(model, "brighten <amount> <imageName> <newImageName>", 3);
  }

  @Override
  protected String run(String[] args) {
    int amount = Integer.parseInt(args[0]);
    model.adjustBrightness(args[1], args[2], amount);
    return "Successfully adjusted brightness by " + amount + " for image '" + args[1]
            + "' to create '" + args[2] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error adjusting brightness for image '" + args[1] + "'";
  }
}
