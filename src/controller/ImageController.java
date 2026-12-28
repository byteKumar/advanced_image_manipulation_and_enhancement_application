package controller;

import model.Pixel;

/**
 * What a graphical view may ask of the controller.
 */
public interface ImageController {

  /**
   * Runs one command. Arguments are passed separately, so file paths may contain spaces.
   *
   * @param tokens the command name followed by its arguments
   * @throws IllegalArgumentException if the command is unknown or fails
   */
  void execute(String... tokens) throws IllegalArgumentException;

  /**
   * Gets a copy of an image for display.
   *
   * @param imageName the image name
   * @return the pixels, indexed as [x][y]
   * @throws IllegalArgumentException if there is no such image
   */
  Pixel[][] getImagePixels(String imageName) throws IllegalArgumentException;

  /**
   * Checks whether an image is loaded.
   *
   * @param imageName the image name
   * @return true if it exists
   */
  boolean hasImage(String imageName);

  /**
   * Removes an image from memory.
   *
   * @param imageName the image name
   * @throws IllegalArgumentException if there is no such image
   */
  void removeImage(String imageName) throws IllegalArgumentException;
}
