package model.operation;

import model.ImagePixel;

/**
 * Decorator that applies another operation only to the left part of the image, so the result can
 * be compared with the original side by side.
 */
public class SplitViewOperation implements ImageOperation {
  private final ImageOperation inner;
  private final int percentage;

  /**
   * Wraps an operation.
   *
   * @param inner      the operation to limit
   * @param percentage how much of the width to process; clamped to 0 to 100
   */
  public SplitViewOperation(ImageOperation inner, int percentage) {
    this.inner = inner;
    this.percentage = Math.max(0, Math.min(100, percentage));
  }

  @Override
  public ImagePixel[][] apply(ImagePixel[][] source) {
    ImagePixel[][] result = inner.apply(source);
    for (int x = source.length * percentage / 100; x < source.length; x++) {
      result[x] = source[x].clone();
    }
    return result;
  }
}
