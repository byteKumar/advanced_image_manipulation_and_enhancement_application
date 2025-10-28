package model;

/**
 * Class to represent a pixel and the operations that can be performed on a pixel.
 * <p>
 * This class implements the `Pixel` interface and provides methods to manipulate
 * the color components of a pixel, adjust brightness, apply color transformations
 * like sepia, and apply convolution kernels for image processing.
 * </p>
 */
public class ImagePixel implements Pixel {
  private int red;
  private int green;
  private int blue;

  /**
   * Constructor for an ImagePixel.
   *
   * @param red   the red component
   * @param green the green component
   * @param blue  the blue component
   */
  public ImagePixel(int red, int green, int blue) {
    this.red = clamp(red);
    this.green = clamp(green);
    this.blue = clamp(blue);
  }

  /**
   * Constructor for an ImagePixel.
   *
   * @param rgb the RGB value
   */
  public ImagePixel(int rgb) {
    this.red = (rgb >> 16) & 0xFF;
    this.green = (rgb >> 8) & 0xFF;
    this.blue = rgb & 0xFF;
  }

  /**
   * Apply a kernel to the image.
   *
   * @param pixels the pixels of the image
   * @param x      the x-coordinate of the pixel
   * @param y      the y-coordinate of the pixel
   * @param kernel the kernel to apply
   * @return the new pixel value
   */
  public static ImagePixel applyKernel(ImagePixel[][] pixels, int x, int y, double[][] kernel)
          throws IllegalArgumentException {
    if (pixels == null || kernel == null) {
      throw new IllegalArgumentException("Pixels and kernel cannot be null.");
    }
    if (x < 0 || y < 0 || x >= pixels.length || y >= pixels[0].length) {
      throw new IllegalArgumentException("Invalid pixel coordinates.");
    }

    double redSum = 0;
    double greenSum = 0;
    double blueSum = 0;
    int kernelWidth = kernel.length;
    int kernelHeight = kernel[0].length;
    int halfKernelWidth = kernelWidth / 2;
    int halfKernelHeight = kernelHeight / 2;

    for (int i = 0; i < kernelWidth; i++) {
      for (int j = 0; j < kernelHeight; j++) {
        int pixelX = x + i - halfKernelWidth;
        int pixelY = y + j - halfKernelHeight;

        if (pixelX >= 0 && pixelX < pixels.length && pixelY >= 0 && pixelY < pixels[0].length) {
          ImagePixel p = pixels[pixelX][pixelY];
          redSum += p.getRed() * kernel[i][j];
          greenSum += p.getGreen() * kernel[i][j];
          blueSum += p.getBlue() * kernel[i][j];
        }
      }
    }

    return new ImagePixel((int) redSum, (int) greenSum, (int) blueSum);
  }

  @Override
  public int getRed() {
    return red;
  }

  @Override
  public void setRed(int red) {
    this.red = clamp(red);
  }

  @Override
  public int getGreen() {
    return green;
  }

  @Override
  public void setGreen(int green) {
    this.green = clamp(green);
  }

  @Override
  public int getBlue() {
    return blue;
  }

  @Override
  public void setBlue(int blue) {
    this.blue = clamp(blue);
  }

  @Override
  public void adjustBrightness(int increment) {
    this.red = clamp(this.red + increment);
    this.green = clamp(this.green + increment);
    this.blue = clamp(this.blue + increment);
  }

  @Override
  public void applyComponent(String component) {
    int value = 0;
    switch (component.toLowerCase()) {
      case "red":
        value = this.red;
        break;
      case "green":
        value = this.green;
        break;
      case "blue":
        value = this.blue;
        break;
      case "intensity":
        value = (this.red + this.green + this.blue) / 3;
        break;
      case "luma":
        value = (int) (0.2126 * this.red + 0.7152 * this.green + 0.0722 * this.blue);
        break;
      case "value":
        value = Math.max(Math.max(this.red, this.green), this.blue);
        break;
      default:
        throw new IllegalArgumentException("Unknown component: " + component);
    }
    this.red = value;
    this.green = value;
    this.blue = value;
  }

  @Override
  public void applySepia() {
    int newRed = clamp((int) (0.393 * red + 0.769 * green + 0.189 * blue));
    int newGreen = clamp((int) (0.349 * red + 0.686 * green + 0.168 * blue));
    int newBlue = clamp((int) (0.272 * red + 0.534 * green + 0.131 * blue));
    this.red = newRed;
    this.green = newGreen;
    this.blue = newBlue;
  }

  @Override
  public int toRGB() {
    return (red << 16) | (green << 8) | blue;
  }

  /**
   * Clamp a value between 0 and 255.
   *
   * @param value the value to clamp
   * @return the clamped value
   */
  private int clamp(int value) {
    return Math.max(0, Math.min(255, value));
  }

  /**
   * Adjusts the color of the pixel based on the given offsets.
   *
   * @param redOffset   the offset for the red component
   * @param greenOffset the offset for the green component
   * @param blueOffset  the offset for the blue component
   */
  public void adjustColor(int redOffset, int greenOffset, int blueOffset) {
    this.red = clamp(this.red + redOffset);
    this.green = clamp(this.green + greenOffset);
    this.blue = clamp(this.blue + blueOffset);
  }

  /**
   * Gets the value of the specified channel.
   *
   * @param channel the channel index (0 for red, 1 for green, 2 for blue)
   * @return the value of the specified channel
   * @throws IllegalArgumentException if the channel index is invalid
   */
  public int getChannelValue(int channel) {
    switch (channel) {
      case 0:
        return getRed();
      case 1:
        return getGreen();
      case 2:
        return getBlue();
      default:
        throw new IllegalArgumentException("Invalid channel index: " + channel);
    }
  }

  /**
   * Sets the value of the specified channel.
   *
   * @param channel the channel index (0 for red, 1 for green, 2 for blue)
   * @param value   the value to set
   * @throws IllegalArgumentException if the channel index is invalid
   */
  public void setChannelValue(int channel, int value) {
    switch (channel) {
      case 0:
        setRed(value);
        break;
      case 1:
        setGreen(value);
        break;
      case 2:
        setBlue(value);
        break;
      default:
        throw new IllegalArgumentException("Invalid channel index: " + channel);
    }
  }
}