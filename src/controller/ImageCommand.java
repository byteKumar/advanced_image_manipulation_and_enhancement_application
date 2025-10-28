package controller;

import model.Image;

/**
 * Interface for handling image commands.
 * <p>
 * This interface defines methods for performing various image processing operations
 * such as loading, saving, and applying different transformations like red, green, blue
 * component extraction, grayscale conversion, flipping, brightness adjustment, RGB splitting
 * and combining, blurring, sharpening, sepia effect, histogram generation, color correction,
 * level adjustment, and compression.
 * </p>
 */
public interface ImageCommand {

  /**
   * Loads an image from the specified file path into the matrix image object.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageFilePath  the file path of the image.
   * @param imageName      the name to assign to the loaded image.
   */
  void load(Image matrixImageObj, String imageFilePath, String imageName)
          throws IllegalArgumentException;

  /**
   * Saves the specified image from the matrix image object to the specified file path.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageFilePath  the file path to save the image to.
   * @param imageName      the name of the image to save.
   */
  void save(Image matrixImageObj, String imageFilePath, String imageName)
          throws IllegalArgumentException;

  /**
   * Applies the red component filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param newImageName   the name to assign to the new image.
   */
  void redComponent(Image matrixImageObj, String imageName, String maskImageName,
                    String newImageName)
          throws IllegalArgumentException;

  /**
   * Applies the green component filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param newImageName   the name to assign to the new image.
   */
  void greenComponent(Image matrixImageObj, String imageName, String maskImageName,
                      String newImageName)
          throws IllegalArgumentException;

  /**
   * Applies the blue component filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param newImageName   the name to assign to the new image.
   */
  void blueComponent(Image matrixImageObj, String imageName, String maskImageName,
                     String newImageName)
          throws IllegalArgumentException;

  /**
   * Applies the value component filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param newImageName   the name to assign to the new image.
   */
  void valueComponent(Image matrixImageObj, String imageName, String maskImageName,
                      String newImageName)
          throws IllegalArgumentException;

  /**
   * Applies the luma component filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param newImageName   the name to assign to the new image.
   */
  void lumaComponent(Image matrixImageObj, String imageName, String maskImageName,
                     String newImageName)
          throws IllegalArgumentException;

  /**
   * Applies the intensity component filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param newImageName   the name to assign to the new image.
   */
  void intensityComponent(Image matrixImageObj, String imageName, String maskImageName,
                          String newImageName)
          throws IllegalArgumentException;

  /**
   * Flips the specified image horizontally and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to flip.
   * @param newImageName   the name to assign to the new image.
   */
  void horizontalFlip(Image matrixImageObj, String imageName, String newImageName)
          throws IllegalArgumentException;

  /**
   * Flips the specified image vertically and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to flip.
   * @param newImageName   the name to assign to the new image.
   */
  void verticalFlip(Image matrixImageObj, String imageName, String newImageName)
          throws IllegalArgumentException;

  /**
   * Adjusts the brightness of the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to adjust.
   * @param newImageName   the name to assign to the new image.
   * @param amount         the amount to adjust the brightness by.
   */
  void adjustBrightness(Image matrixImageObj, String imageName,
                        String newImageName, int amount) throws IllegalArgumentException;

  /**
   * Splits the specified image into its RGB components and saves them as new images.
   *
   * @param matrixImageObj    the matrix image object.
   * @param imageName         the name of the image to split.
   * @param newRedImageName   the name to assign to the new red component image.
   * @param newGreenImageName the name to assign to the new green component image.
   * @param newBlueImageName  the name to assign to the new blue component image.
   */
  void splitRGB(Image matrixImageObj, String imageName, String newRedImageName,
                String newGreenImageName, String newBlueImageName) throws IllegalArgumentException;

  /**
   * Combines the specified RGB component images into a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param redImageName   the name of the red component image.
   * @param greenImageName the name of the green component image.
   * @param blueImageName  the name of the blue component image.
   * @param newImageName   the name to assign to the new combined image.
   */
  void combineRGB(Image matrixImageObj, String redImageName, String greenImageName,
                  String blueImageName, String newImageName) throws IllegalArgumentException;

  /**
   * Applies a blur filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to blur.
   * @param newImageName   the name to assign to the new image.
   */
  void blur(Image matrixImageObj, String imageName, String maskImageName, String newImageName,
            Integer splitPercentage)
          throws IllegalArgumentException;

  /**
   * Applies a grayscale filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj  the matrix image object.
   * @param imageName       the name of the image to apply the filter to.
   * @param newImageName    the name to assign to the new image.
   * @param splitPercentage the percentage to split the image vertically.
   */
  void greyscale(Image matrixImageObj, String imageName, String maskImageName, String newImageName,
                 Integer splitPercentage)
          throws IllegalArgumentException;

  /**
   * Applies a sharpen filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to sharpen.
   * @param newImageName   the name to assign to the new image.
   */
  void sharpen(Image matrixImageObj, String imageName, String maskImageName, String newImageName,
               Integer splitPercentage)
          throws IllegalArgumentException;

  /**
   * Applies a sepia filter to the specified image and saves it as a new image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param newImageName   the name to assign to the new image.
   */
  void sepia(Image matrixImageObj, String imageName, String maskImageName, String newImageName,
             Integer splitPercentage)
          throws IllegalArgumentException;
}