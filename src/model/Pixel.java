package model;

/**
 * Interface to represent a pixel and the operations that can be performed on a pixel.
 * <p>
 * This interface defines methods for getting and setting the color components of a pixel,
 * adjusting brightness, applying grayscale components, applying sepia filter, converting
 * to RGB, adjusting color based on offsets, and getting/setting channel values.
 * </p>
 */
public interface Pixel {

  /**
   * Gets the red component of the pixel.
   *
   * @return the red component value
   */
  int getRed();

  /**
   * Sets the red component of the pixel.
   *
   * @param red the red component value
   */
  void setRed(int red);

  /**
   * Gets the green component of the pixel.
   *
   * @return the green component value
   */
  int getGreen();

  /**
   * Sets the green component of the pixel.
   *
   * @param green the green component value
   */
  void setGreen(int green);

  /**
   * Gets the blue component of the pixel.
   *
   * @return the blue component value
   */
  int getBlue();

  /**
   * Sets the blue component of the pixel.
   *
   * @param blue the blue component value
   */
  void setBlue(int blue);

  /**
   * Adjusts the brightness of the pixel by a given increment.
   *
   * @param increment the amount to adjust the brightness by
   */
  void adjustBrightness(int increment);

  /**
   * Applies a grayscale component to the pixel.
   *
   * @param component the grayscale component to apply (e.g., "red", "green", "blue",
   *                  "intensity", "luma", "value")
   */
  void applyComponent(String component);

  /**
   * Applies a sepia filter to the pixel.
   */
  void applySepia();

  /**
   * Converts the pixel to a packed RGB value.
   *
   * @return the packed RGB value
   */
  int toRGB();

  /**
   * Adjusts the color of the pixel based on the given offsets.
   *
   * @param redOffset   the offset for the red component
   * @param greenOffset the offset for the green component
   * @param blueOffset  the offset for the blue component
   */
  void adjustColor(int redOffset, int greenOffset, int blueOffset);

  /**
   * Gets the value of the specified channel.
   *
   * @param channel the channel index (0 for red, 1 for green, 2 for blue)
   * @return the value of the specified channel
   * @throws IllegalArgumentException if the channel index is invalid
   */
  int getChannelValue(int channel) throws IllegalArgumentException;

  /**
   * Sets the value of the specified channel.
   *
   * @param channel the channel index (0 for red, 1 for green, 2 for blue)
   * @param value   the value to set
   * @throws IllegalArgumentException if the channel index is invalid
   */
  void setChannelValue(int channel, int value) throws IllegalArgumentException;
}