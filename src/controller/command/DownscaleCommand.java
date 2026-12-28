package controller.command;

import model.Image;

/**
 * Shrinks an image to a given width and height.
 */
public class DownscaleCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public DownscaleCommand(Image model) {
    super(model, "downscale <imageName> <newImageName> <newWidth> <newHeight>", 4);
  }

  @Override
  protected String run(String[] args) {
    model.downscale(args[0], args[1], Integer.parseInt(args[2]), Integer.parseInt(args[3]));
    return "Successfully downscaled image '" + args[0] + "' to create '" + args[1] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error downscaling image '" + args[0] + "'";
  }
}
