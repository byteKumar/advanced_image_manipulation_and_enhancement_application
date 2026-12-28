package model;

import java.io.IOException;
import java.util.Map;

/**
 * Interface to represent an image and the operations that can be performed on an image.
 * <p>
 * This interface defines methods for loading, saving, and applying various transformations
 * to an image, such as component extraction, flipping, brightness adjustment, RGB splitting
 * and combining, blurring, sharpening, sepia effect, histogram generation, color correction,
 * level adjustment, and compression.
 * </p>
 */
public interface Image {

  /**
   * Loads an image given a matix and an image name.
   *
   * @param imageMatix the matrix representing the image
   * @param imageName  the name to assign to the loaded image
   */
  void loadImage(int[][] imageMatix, String imageName) throws IllegalArgumentException;

  /**
   * Returns the image matrix of the image given an image name.
   *
   * @param imageName the name of the image to save
   * @return the image matrix of the image
   */
  Pixel[][] saveImage(String imageName) throws IllegalArgumentException;

  /**
   * Applies the red component to the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to apply the red component to
   * @param newImageName the name of the new image after applying the red component
   */
  void applyRedComponent(String imageName, String maskImageName, String newImageName);

  /**
   * Applies the green component to the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to apply the green component to
   * @param newImageName the name of the new image after applying the green component
   */
  void applyGreenComponent(String imageName, String maskImageName, String newImageName);

  /**
   * Applies the blue component to the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to apply the blue component to
   * @param newImageName the name of the new image after applying the blue component
   */
  void applyBlueComponent(String imageName, String maskImageName, String newImageName);

  /**
   * Applies the value component to the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to apply the value component to
   * @param newImageName the name of the new image after applying the value component
   */
  void applyValueComponent(String imageName, String maskImageName, String newImageName);

  /**
   * Applies the luma component to the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to apply the luma component to
   * @param newImageName the name of the new image after applying the luma component
   */
  void applyLumaComponent(String imageName, String maskImageName, String newImageName);

  /**
   * Applies the intensity component to the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to apply the intensity component to
   * @param newImageName the name of the new image after applying the intensity component
   */
  void applyIntensityComponent(String imageName, String maskImageName, String newImageName);

  /**
   * Performs a horizontal flip on the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to flip horizontally
   * @param newImageName the name of the new image after the horizontal flip
   */
  void flipHorizontal(String imageName, String newImageName) throws IllegalArgumentException;

  /**
   * Performs a vertical flip on the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to flip vertically
   * @param newImageName the name of the new image after the vertical flip
   */
  void flipVertical(String imageName, String newImageName) throws IllegalArgumentException;

  /**
   * Adjusts the brightness of the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to adjust the brightness of
   * @param newImageName the name of the new image after adjusting the brightness
   * @param amount       the amount to adjust the brightness by
   */
  void adjustBrightness(String imageName, String newImageName, int amount)
          throws IllegalArgumentException;

  /**
   * Splits the image into RGB components, given the image name and
   * the three new image names for each component.
   *
   * @param imageName         the name of the image to split into RGB components
   * @param newRedImageName   the name of the new image for the red component
   * @param newGreenImageName the name of the new image for the green component
   * @param newBlueImageName  the name of the new image for the blue component
   */
  void splitRGB(String imageName, String newRedImageName, String newGreenImageName,
                String newBlueImageName) throws IllegalArgumentException;

  /**
   * Combines the three RGB images into one image, given the three image names
   * and the new image name after the operation.
   *
   * @param redImageName   the name of the red component image
   * @param greenImageName the name of the green component image
   * @param blueImageName  the name of the blue component image
   * @param newImageName   the name of the new image after combining the RGB components
   */
  void combineRGB(String redImageName, String greenImageName, String blueImageName,
                  String newImageName) throws IllegalArgumentException;

  /**
   * Performs a blur operation on the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to blur
   * @param newImageName the name of the new image after the blur operation
   */
  void blur(String imageName, String maskImageName, String newImageName, Integer splitPercentage);

  /**
   * Performs a sharpen operation on the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to sharpen
   * @param newImageName the name of the new image after the sharpen operation
   */
  void sharpen(String imageName, String maskImageName, String newImageName,
               Integer splitPercentage);

  /**
   * Applies sepia tone to the image, given the image name and
   * the new image name after the operation.
   *
   * @param imageName    the name of the image to apply sepia tone to
   * @param newImageName the name of the new image after applying sepia tone
   */
  void sepia(String imageName, String maskImageName, String newImageName,
             Integer splitPercentage)
          throws IllegalArgumentException;

  /**
   * Converts the image to grayscale.
   *
   * @param imageName       the name of the image to convert
   * @param newImageName    the name of the new image after conversion
   * @param splitPercentage the percentage to split the image vertically
   * @throws IllegalArgumentException if the image name is null, empty, or not found
   */
  void greyscale(String imageName, String maskImageName, String newImageName,
                 Integer splitPercentage)
          throws IllegalArgumentException;

  /**
   * Generates a histogram for the specified image.
   *
   * @param imageName the name of the image
   * @return a map containing the histogram data for red, green, and blue components
   * @throws IllegalArgumentException if the image name is null, empty, or not found
   */
  Map<String, int[]> generateHistogram(String imageName) throws IllegalArgumentException;

  /**
   * Saves the histogram as an image.
   *
   * @param imagePixel the pixel data
   * @param imageName  the new image name
   * @throws IOException if an error occurs during writing
   */
  void saveHistogramAsImage(Pixel[][] imagePixel, String imageName) throws IOException;

  /**
   * Performs color correction on the image.
   *
   * @param imageName       the name of the image to correct
   * @param newImageName    the name of the new image after correction
   * @param splitPercentage the percentage to split the image vertically
   * @throws IllegalArgumentException if the image name is null, empty, or not found
   */
  void colorCorrect(String imageName, String newImageName, Integer splitPercentage)
          throws IllegalArgumentException;

  /**
   * Adjusts the levels of the image.
   *
   * @param imageName       the name of the image to adjust
   * @param newImageName    the name of the new image after adjustment
   * @param b               the black point
   * @param m               the mid point
   * @param w               the white point
   * @param splitPercentage the percentage to split the image vertically
   * @throws IllegalArgumentException if the image name is null, empty, or not found
   */
  void levelsAdjust(String imageName, String newImageName, int b, int m, int w,
                    Integer splitPercentage) throws IllegalArgumentException;

  /**
   * Performs compression on an image.
   *
   * @param compressionPercentage the percentage to compress the image
   * @param imageName             the name of the image to compress
   * @param newImageName          the name of the new image after compression
   * @throws IllegalArgumentException if the image name is null, empty, or not found
   */
  void compressImage(String compressionPercentage, String imageName, String newImageName)
          throws IllegalArgumentException;

  /**
   * Downscales the given image to the specified width and height.
   *
   * @param imageName    the name of the image to downscale
   * @param newImageName the name of the new image after downscaling
   * @param newWidth     the new width of the downscaled image
   * @param newHeight    the new height of the downscaled image
   * @throws IllegalArgumentException if the image name is null, empty, or not found
   */
  void downscale(String imageName, String newImageName, int newWidth, int newHeight)
          throws IllegalArgumentException;

  /**
   * Creates a mask image with the specified width and height.
   *
   * @param imageName     the name of the original image
   * @param width         the width of the mask image
   * @param height        the height of the mask image
   * @param maskImageName the name of the new mask image
   * @throws IllegalArgumentException if the image name is invalid.
   */
  void createMaskImage(String imageName, int width, int height, String maskImageName)
          throws IllegalArgumentException;

  /**
   * Method to remove an image from the model.
   *
   * @param imageName the name of the image to remove
   */
  void removeImage(String imageName);

  /**
   * Checks whether an image with the given name is loaded.
   *
   * @param imageName the name to look for
   * @return true if the image exists
   */
  boolean hasImage(String imageName);
}
