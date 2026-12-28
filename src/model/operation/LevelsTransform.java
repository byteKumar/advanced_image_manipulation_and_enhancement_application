package model.operation;

import model.ImagePixel;

/**
 * Levels adjustment. Fits a quadratic curve that maps the black point to 0, the mid point to 128
 * and the white point to 255, then applies it to every channel.
 */
public class LevelsTransform implements PixelTransform {
  private final int black;
  private final int white;
  private final double a;
  private final double b;
  private final double c;

  /**
   * Creates the transform.
   *
   * @param black the black point
   * @param mid   the mid point
   * @param white the white point
   * @throws IllegalArgumentException if the points are not ascending within 0 to 255
   */
  public LevelsTransform(int black, int mid, int white) {
    if (black < 0 || mid <= black || white <= mid || white > 255) {
      throw new IllegalArgumentException("b, m, and w must be in ascending order and "
              + "within [0, 255].");
    }
    this.black = black;
    this.white = white;
    double divisor = black * black * (mid - white) - black * (mid * mid - white * white)
            + white * mid * mid - mid * white * white;
    this.a = (-black * (128 - 255) + 128 * white - 255 * mid) / divisor;
    this.b = (black * black * (128 - 255) + 255 * mid * mid - 128 * white * white) / divisor;
    this.c = (black * black * (255 * mid - 128 * white)
            - black * (255 * mid * mid - 128 * white * white)) / divisor;
  }

  @Override
  public ImagePixel transform(ImagePixel pixel) {
    return new ImagePixel(adjust(pixel.getRed()), adjust(pixel.getGreen()),
            adjust(pixel.getBlue()));
  }

  private int adjust(int value) {
    if (value <= black) {
      return 0;
    }
    if (value >= white) {
      return 255;
    }
    return (int) Math.round(a * value * value + b * value + c);
  }
}
