package model;

/**
 * A read-only RGB pixel. Pixels never change after creation, so images can safely share them.
 */
public interface Pixel {

  /**
   * Gets the red channel.
   *
   * @return the red value, 0 to 255
   */
  int getRed();

  /**
   * Gets the green channel.
   *
   * @return the green value, 0 to 255
   */
  int getGreen();

  /**
   * Gets the blue channel.
   *
   * @return the blue value, 0 to 255
   */
  int getBlue();

  /**
   * Packs the pixel into a single integer in 0xRRGGBB form.
   *
   * @return the packed RGB value
   */
  int toRGB();
}
