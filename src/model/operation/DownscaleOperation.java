package model.operation;

import model.ImagePixel;

/**
 * Shrinks an image using bilinear interpolation.
 */
public class DownscaleOperation implements ImageOperation {
  private final int newWidth;
  private final int newHeight;

  /**
   * Creates the operation.
   *
   * @param newWidth  the target width
   * @param newHeight the target height
   * @throws IllegalArgumentException if either size is not positive
   */
  public DownscaleOperation(int newWidth, int newHeight) {
    if (newWidth <= 0 || newHeight <= 0) {
      throw new IllegalArgumentException("New width and height must be positive.");
    }
    this.newWidth = newWidth;
    this.newHeight = newHeight;
  }

  @Override
  public ImagePixel[][] apply(ImagePixel[][] source) {
    int width = source.length;
    int height = source[0].length;
    if (newWidth > width || newHeight > height) {
      throw new IllegalArgumentException("New size " + newWidth + "x" + newHeight
              + " is larger than the original " + width + "x" + height + ".");
    }
    ImagePixel[][] result = new ImagePixel[newWidth][newHeight];
    for (int x = 0; x < newWidth; x++) {
      for (int y = 0; y < newHeight; y++) {
        float sourceX = ((float) x / newWidth) * (width - 1);
        float sourceY = ((float) y / newHeight) * (height - 1);
        int left = (int) sourceX;
        int top = (int) sourceY;
        int right = Math.min(left + 1, width - 1);
        int bottom = Math.min(top + 1, height - 1);
        result[x][y] = interpolate(sourceX - left, sourceY - top, source[left][top],
                source[left][bottom], source[right][top], source[right][bottom]);
      }
    }
    return result;
  }

  private ImagePixel interpolate(float dx, float dy, ImagePixel topLeft, ImagePixel bottomLeft,
                                 ImagePixel topRight, ImagePixel bottomRight) {
    return new ImagePixel(
            blend(dx, dy, topLeft.getRed(), bottomLeft.getRed(), topRight.getRed(),
                    bottomRight.getRed()),
            blend(dx, dy, topLeft.getGreen(), bottomLeft.getGreen(), topRight.getGreen(),
                    bottomRight.getGreen()),
            blend(dx, dy, topLeft.getBlue(), bottomLeft.getBlue(), topRight.getBlue(),
                    bottomRight.getBlue()));
  }

  private int blend(float dx, float dy, int topLeft, int bottomLeft, int topRight,
                    int bottomRight) {
    return (int) (topLeft * (1 - dy) * (1 - dx) + bottomLeft * dy * (1 - dx)
            + topRight * (1 - dy) * dx + bottomRight * dy * dx);
  }
}
