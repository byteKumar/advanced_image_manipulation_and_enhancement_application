package web;

import java.util.Map;

import model.Pixel;
import view.ConsoleView;

/**
 * View for web requests. The browser draws everything, so there is nothing to print or read here.
 */
class SilentView implements ConsoleView {

  @Override
  public void displayMessage(String message) {
    // Results go back in the HTTP response.
  }

  @Override
  public String getUserInput() {
    return null;
  }

  @Override
  public Pixel[][] generateImageFromHistogram(Map<String, int[]> histogram) {
    throw new UnsupportedOperationException("The browser draws the histogram.");
  }
}
