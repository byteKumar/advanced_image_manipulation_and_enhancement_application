package model.operation;

import model.ImagePixel;

/**
 * Factory for the simple per-pixel colour changes.
 */
public final class PixelTransforms {

  private PixelTransforms() {
  }

  /**
   * Converts a pixel to grey.
   *
   * @return the greyscale transform
   */
  public static PixelTransform greyscale() {
    return p -> {
      int grey = (int) (0.299 * p.getRed() + 0.587 * p.getGreen() + 0.114 * p.getBlue());
      return new ImagePixel(grey, grey, grey);
    };
  }

  /**
   * Gives a pixel a sepia tone.
   *
   * @return the sepia transform
   */
  public static PixelTransform sepia() {
    return p -> new ImagePixel(
            (int) (0.393 * p.getRed() + 0.769 * p.getGreen() + 0.189 * p.getBlue()),
            (int) (0.349 * p.getRed() + 0.686 * p.getGreen() + 0.168 * p.getBlue()),
            (int) (0.272 * p.getRed() + 0.534 * p.getGreen() + 0.131 * p.getBlue()));
  }

  /**
   * Adds a separate offset to each channel. Equal offsets change the brightness.
   *
   * @param red   the red offset
   * @param green the green offset
   * @param blue  the blue offset
   * @return the shift transform
   */
  public static PixelTransform shift(int red, int green, int blue) {
    return p -> new ImagePixel(p.getRed() + red, p.getGreen() + green, p.getBlue() + blue);
  }
}
