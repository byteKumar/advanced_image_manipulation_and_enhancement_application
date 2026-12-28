package controller.command;

import model.Image;

/**
 * Compresses an image by a percentage.
 */
public class CompressCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public CompressCommand(Image model) {
    super(model, "compress <percentage> <imageName> <newImageName>", 3);
  }

  @Override
  protected String run(String[] args) {
    model.compressImage(args[0], args[1], args[2]);
    return "Successfully compressed image '" + args[1] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error compressing image '" + args[1] + "'";
  }
}
