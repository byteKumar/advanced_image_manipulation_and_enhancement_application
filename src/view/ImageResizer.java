package view;

import java.awt.image.BufferedImage;

/**
 * The `ImageResizer` class provides a method to resize a given `BufferedImage` to a specified
 * width and height
 * using bilinear interpolation.
 *
 * <p>This class is responsible for:
 * <ul>
 *   <li>Resizing the source image to the target dimensions.</li>
 *   <li>Performing bilinear interpolation to calculate the color values of the resized image.</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * {@code
 * BufferedImage resizedImage = ImageResizer.resize(sourceImage, targetWidth, targetHeight);
 * }
 * </pre>
 *
 * @see java.awt.image.BufferedImage
 */
public class ImageResizer {

  /**
   * Resizes the specified source image to the target width and height using bilinear interpolation.
   *
   * @param source       the source image to resize.
   * @param targetWidth  the target width of the resized image.
   * @param targetHeight the target height of the resized image.
   * @return the resized image.
   */
  public static BufferedImage resize(BufferedImage source, int targetWidth, int targetHeight) {
    int sourceWidth = source.getWidth();
    int sourceHeight = source.getHeight();
    BufferedImage target = new BufferedImage(targetWidth, targetHeight, source.getType());

    for (int y = 0; y < targetHeight; y++) {
      for (int x = 0; x < targetWidth; x++) {
        float xRatio = (float) x / targetWidth * sourceWidth;
        float yRatio = (float) y / targetHeight * sourceHeight;

        int xFloor = (int) Math.floor(xRatio);
        int yFloor = (int) Math.floor(yRatio);
        int xCeil = Math.min(xFloor + 1, sourceWidth - 1);
        int yCeil = Math.min(yFloor + 1, sourceHeight - 1);

        int cA = source.getRGB(xFloor, yFloor);
        int cB = source.getRGB(xCeil, yFloor);
        int cC = source.getRGB(xFloor, yCeil);
        int cD = source.getRGB(xCeil, yCeil);

        float xDiff = xRatio - xFloor;
        float yDiff = yRatio - yFloor;

        int red = bilinearInterpolate(
                (cA >> 16) & 0xff, (cB >> 16) & 0xff, (cC >> 16) & 0xff,
                (cD >> 16) & 0xff, xDiff, yDiff);
        int green = bilinearInterpolate(
                (cA >> 8) & 0xff, (cB >> 8) & 0xff, (cC >> 8) & 0xff,
                (cD >> 8) & 0xff, xDiff, yDiff);
        int blue = bilinearInterpolate(
                cA & 0xff, cB & 0xff, cC & 0xff, cD & 0xff, xDiff, yDiff);

        int rgb = (red << 16) | (green << 8) | blue;
        target.setRGB(x, y, rgb);
      }
    }

    return target;
  }

  /**
   * Performs bilinear interpolation to calculate the color value at the specified point.
   *
   * @param cA    the color value at the top-left corner.
   * @param cB    the color value at the top-right corner.
   * @param cC    the color value at the bottom-left corner.
   * @param cD    the color value at the bottom-right corner.
   * @param xDiff the x-coordinate difference from the top-left corner.
   * @param yDiff the y-coordinate difference from the top-left corner.
   * @return the interpolated color value.
   */
  private static int bilinearInterpolate(int cA, int cB, int cC, int cD,
                                         float xDiff, float yDiff) {
    float m = cB * xDiff + cA * (1 - xDiff);
    float n = cD * xDiff + cC * (1 - xDiff);
    return Math.round(n * yDiff + m * (1 - yDiff));
  }
}