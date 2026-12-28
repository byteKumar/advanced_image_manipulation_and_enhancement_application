package controller.command;

import model.Image;

/**
 * Creates a mask with a black rectangle in the top-left corner.
 */
public class MaskImageCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public MaskImageCommand(Image model) {
    super(model, "mask-image <imageName> <width> <height> <maskImageName>", 4);
  }

  @Override
  protected String run(String[] args) {
    model.createMaskImage(args[0], Integer.parseInt(args[1]), Integer.parseInt(args[2]), args[3]);
    return "Successfully created mask image '" + args[3] + "' for image '" + args[0] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error creating mask image for '" + args[0] + "'";
  }
}
