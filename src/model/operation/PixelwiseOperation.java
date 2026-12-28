package model.operation;

import model.ImagePixel;

/**
 * Runs a {@link PixelTransform} over every pixel of an image.
 */
public class PixelwiseOperation implements ImageOperation {
  private final PixelTransform transform;

  /**
   * Creates the operation.
   *
   * @param transform the change to make to each pixel
   */
  public PixelwiseOperation(PixelTransform transform) {
    this.transform = transform;
  }

  @Override
  public ImagePixel[][] apply(ImagePixel[][] source) {
    ImagePixel[][] result = new ImagePixel[source.length][source[0].length];
    for (int x = 0; x < source.length; x++) {
      for (int y = 0; y < source[0].length; y++) {
        result[x][y] = transform.transform(source[x][y]);
      }
    }
    return result;
  }
}
