package io;

import java.awt.image.BufferedImage;

import model.Pixel;

/**
 * Converts between the program's pixel arrays and Java's BufferedImage.
 */
public final class ImageConverter {

  private ImageConverter() {
  }

  /**
   * Converts pixels to a BufferedImage.
   *
   * @param pixels the pixels, indexed as [x][y]
   * @return the image
   */
  public static BufferedImage toBufferedImage(Pixel[][] pixels) {
    BufferedImage image = new BufferedImage(pixels.length, pixels[0].length,
            BufferedImage.TYPE_INT_RGB);
    for (int x = 0; x < pixels.length; x++) {
      for (int y = 0; y < pixels[0].length; y++) {
        image.setRGB(x, y, pixels[x][y].toRGB());
      }
    }
    return image;
  }

  /**
   * Converts a BufferedImage to packed RGB values.
   *
   * @param image the image
   * @return the values, indexed as [x][y]
   */
  public static int[][] toMatrix(BufferedImage image) {
    int[][] matrix = new int[image.getWidth()][image.getHeight()];
    for (int x = 0; x < matrix.length; x++) {
      for (int y = 0; y < matrix[0].length; y++) {
        matrix[x][y] = image.getRGB(x, y);
      }
    }
    return matrix;
  }
}
