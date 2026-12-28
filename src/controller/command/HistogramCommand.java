package controller.command;

import java.io.IOException;

import model.Image;
import view.ConsoleView;

/**
 * Draws the histogram of an image as a new image.
 */
public class HistogramCommand extends AbstractCommand {
  private final ConsoleView view;

  /**
   * Creates the command.
   *
   * @param model the model to work on
   * @param view  the view that draws the histogram
   */
  public HistogramCommand(Image model, ConsoleView view) {
    super(model, "histogram <imageName> <newImageName>", 2);
    this.view = view;
  }

  @Override
  protected String run(String[] args) throws IOException {
    model.saveHistogramAsImage(
            view.generateImageFromHistogram(model.generateHistogram(args[0])), args[1]);
    return "Successfully applied histogram to image '" + args[0] + "'";
  }

  @Override
  protected String describeFailure(String[] args) {
    return "Error applying histogram to image '" + args[0] + "'";
  }
}
