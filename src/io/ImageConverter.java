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
    int[] row = new int[pixels.length];
    for (int y = 0; y < pixels[0].length; y++) {
      for (int x = 0; x < pixels.length; x++) {
        row[x] = pixels[x][y].toRGB();
      }
      image.setRGB(0, y, row.length, 1, row, 0, row.length);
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
    int[] row = new int[matrix.length];
    for (int y = 0; y < matrix[0].length; y++) {
      image.getRGB(0, y, row.length, 1, row, 0, row.length);
      for (int x = 0; x < matrix.length; x++) {
        matrix[x][y] = row[x];
      }
    }
    return matrix;
  }
}
