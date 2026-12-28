package model.operation;

import model.ImagePixel;

/**
 * Decorator that limits another operation to the black area of a mask image.
 */
public class MaskedOperation implements ImageOperation {
  private static final int BLACK = 0;
  private final ImageOperation inner;
  private final ImagePixel[][] mask;

  /**
   * Wraps an operation.
   *
   * @param inner the operation to limit
   * @param mask  the mask; the operation applies where it is black
   */
  public MaskedOperation(ImageOperation inner, ImagePixel[][] mask) {
    this.inner = inner;
    this.mask = mask;
  }

  @Override
  public ImagePixel[][] apply(ImagePixel[][] source) {
    if (mask.length != source.length || mask[0].length != source[0].length) {
      throw new IllegalArgumentException("Mask must be the same size as the image.");
    }
    ImagePixel[][] result = inner.apply(source);
    for (int x = 0; x < source.length; x++) {
      for (int y = 0; y < source[0].length; y++) {
        if (mask[x][y].toRGB() != BLACK) {
          result[x][y] = source[x][y];
        }
      }
    }
    return result;
  }
}
