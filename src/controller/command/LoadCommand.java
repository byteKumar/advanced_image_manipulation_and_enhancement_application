package controller.command;

import java.io.File;
import java.io.IOException;

import io.ImageFormats;
import model.Image;

/**
 * Loads an image file into memory.
 */
public class LoadCommand extends AbstractCommand {

  /**
   * Creates the command.
   *
   * @param model the model to work on
   */
  public LoadCommand(Image model) {
    super(model, "load <imageFilePath> <imageName>", 2);
  }

  @Override
  protected String run(String[] args) throws IOException {
    File file = new File(args[0]);
    if (!file.isFile() || !file.canRead()) {
      throw new IllegalArgumentException("Invalid file path: " + args[0]);
    }
    model.loadImage(ImageFormats.forPath(args[0]).read(file), args[1]);
    return "Successfully loaded image '" + args[1] + "' from path: " + args[0];
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error loading image from path '" + args[0] + "'";
  }
}
