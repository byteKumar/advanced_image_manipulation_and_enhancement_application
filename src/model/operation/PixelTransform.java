package model.operation;

import model.ImagePixel;

/**
 * Strategy for a change that depends only on a single pixel's own colour.
 */
@FunctionalInterface
public interface PixelTransform {

  /**
   * Transforms one pixel.
   *
   * @param pixel the original pixel
   * @return the new pixel
   */
  ImagePixel transform(ImagePixel pixel);
}
