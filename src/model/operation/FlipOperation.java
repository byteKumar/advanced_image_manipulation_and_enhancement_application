package model.operation;

import model.ImagePixel;

/**
 * Mirrors an image.
 */
public enum FlipOperation implements ImageOperation {
  /** Swaps left and right. */
  HORIZONTAL,
  /** Swaps top and bottom. */
  VERTICAL;

  @Override
  public ImagePixel[][] apply(ImagePixel[][] source) {
    int width = source.length;
    int height = source[0].length;
    ImagePixel[][] result = new ImagePixel[width][height];
    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        result[x][y] = this == HORIZONTAL
                ? source[width - 1 - x][y] : source[x][height - 1 - y];
      }
    }
    return result;
  }
}
