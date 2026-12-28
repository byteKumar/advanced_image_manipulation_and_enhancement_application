package controller.command;

import java.io.File;
import java.io.IOException;

import io.ImageFormats;
import model.Image;

/**
 * Writes an image from memory to a file.
 */
public class SaveCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public SaveCommand(Image model) {
    super(model, "save <imageFilePath> <imageName>", 2);
  }

  @Override
  protected String run(String[] args) throws IOException {
    ImageFormats.forPath(args[0]).write(model.saveImage(args[1]), new File(args[0]));
    return "Successfully saved image '" + args[1] + "' to path: " + args[0];
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error saving image to path '" + args[0] + "'";
  }
}
