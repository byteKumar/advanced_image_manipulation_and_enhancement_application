package model.operation;

import model.ImagePixel;

/**
 * Strategy for one image transformation. Pixels are indexed as [x][y].
 * Implementations must return a new image and leave the source untouched.
 */
public interface ImageOperation {

  /**
   * Applies this operation.
   *
   * @param source the image to read
   * @return the transformed image
   */
  ImagePixel[][] apply(ImagePixel[][] source);
}
