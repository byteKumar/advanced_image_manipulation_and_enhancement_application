package model;

/**
 * Immutable RGB pixel. Channel values outside 0 to 255 are clamped on construction.
 */
public final class ImagePixel implements Pixel {
  private final int red;
  private final int green;
  private final int blue;

  /**
   * Creates a pixel from separate channels.
   *
   * @param red   the red value
   * @param green the green value
   * @param blue  the blue value
   */
  public ImagePixel(int red, int green, int blue) {
    this.red = clamp(red);
    this.green = clamp(green);
    this.blue = clamp(blue);
  }

  /**
   * Creates a pixel from a packed 0xRRGGBB value. Any alpha bits are ignored.
   *
   * @param rgb the packed RGB value
   */
  public ImagePixel(int rgb) {
    this((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
  }

  /**
   * Computes one output pixel of a convolution. Neighbours outside the image are ignored.
   *
   * @param pixels the source image, indexed as [x][y]
   * @param x      the column of the pixel
   * @param y      the row of the pixel
   * @param kernel the kernel weights
   * @return the new pixel
   * @throws IllegalArgumentException if an argument is null or the position is out of range
   */
  public static ImagePixel applyKernel(ImagePixel[][] pixels, int x, int y, double[][] kernel)
          throws IllegalArgumentException {
    if (pixels == null || kernel == null) {
      throw new IllegalArgumentException("Pixels and kernel cannot be null.");
    }
    if (x < 0 || y < 0 || x >= pixels.length || y >= pixels[0].length) {
      throw new IllegalArgumentException("Invalid pixel coordinates.");
    }
    double red = 0;
    double green = 0;
    double blue = 0;
    for (int i = 0; i < kernel.length; i++) {
      for (int j = 0; j < kernel[0].length; j++) {
        int px = x + i - kernel.length / 2;
        int py = y + j - kernel[0].length / 2;
        if (px >= 0 && px < pixels.length && py >= 0 && py < pixels[0].length) {
          red += pixels[px][py].getRed() * kernel[i][j];
          green += pixels[px][py].getGreen() * kernel[i][j];
          blue += pixels[px][py].getBlue() * kernel[i][j];
        }
      }
    }
    return new ImagePixel((int) red, (int) green, (int) blue);
  }

  @Override
  public int getRed() {
    return red;
  }

  @Override
  public int getGreen() {
    return green;
  }

  @Override
  public int getBlue() {
    return blue;
  }

  @Override
  public int toRGB() {
    return (red << 16) | (green << 8) | blue;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof ImagePixel && ((ImagePixel) other).toRGB() == toRGB();
  }

  @Override
  public int hashCode() {
    return toRGB();
  }

  private static int clamp(int value) {
    return Math.max(0, Math.min(255, value));
  }
}
