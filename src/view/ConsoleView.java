package view;

import java.util.Map;

import model.Pixel;

/**
 * Interface for console view operations.
 * <p>
 * This interface defines methods for displaying messages to the console and getting user input
 * from the console.
 * </p>
 */
public interface ConsoleView {

  /**
   * Displays a message to the console.
   *
   * @param message the message to display.
   */
  void displayMessage(String message);

  /**
   * Gets user input from the console.
   *
   * @return the user input, or null when there is no more input.
   */
  String getUserInput();

  /**
   * Generate an image from the histogram data.
   *
   * @param histogram the histogram data
   * @return the image pixels of the histogram image
   */
  Pixel[][] generateImageFromHistogram(Map<String, int[]> histogram);
}
