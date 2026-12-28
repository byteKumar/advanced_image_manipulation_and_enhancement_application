package io;

import java.io.File;
import java.io.IOException;

import model.Pixel;

/**
 * Strategy for reading and writing one family of image files. Pixels are indexed as [x][y].
 */
public interface ImageFormat {

  /**
   * Reads an image file.
   *
   * @param file the file to read
   * @return the packed RGB values
   * @throws IOException if the file cannot be read or is not a valid image
   */
  int[][] read(File file) throws IOException;

  /**
   * Writes an image file.
   *
   * @param pixels the image to write
   * @param file   the file to create
   * @throws IOException if the file cannot be written
   */
  void write(Pixel[][] pixels, File file) throws IOException;
}
