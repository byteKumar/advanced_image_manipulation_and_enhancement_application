package controller;

import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;
import java.util.Scanner;

import javax.imageio.ImageIO;

import model.Image;
import model.ImagePixel;
import view.ConsoleView;

/**
 * Class to represent the commands that can be performed on an image.
 * <p>
 * This class implements the `ImageCommand` interface and provides methods to perform various
 * image processing operations such as loading, saving, and applying different transformations
 * like red, green, blue component extraction, grayscale conversion, flipping,
 * brightness adjustment,
 * RGB splitting and combining, blurring, sharpening, sepia effect, histogram generation,
 * color correction,
 * level adjustment, and compression.
 * </p>
 */
public class MatrixImageCommand implements ImageCommand {
  @Override
  public void load(Image matrixImageObj, String imageFilePath, String imageName)
          throws IllegalArgumentException {
    if (imageFilePath.endsWith(".ppm")) {
      int[][] pixelMatrix = readPPM(imageFilePath);
      matrixImageObj.loadImage(pixelMatrix, imageName);
      return;
    }
    // get buffered image from the file path
    BufferedImage image = getBufferedImage(imageFilePath);

    // get the matrix of the image
    int[][] pixelMatrix = getMatrixOfImageOfBufferedImage(image);

    // call the loadImage method of the model
    matrixImageObj.loadImage(pixelMatrix, imageName);
  }

  /**
   * Read an image file in the PPM format and convert it to a pixel matrix.
   *
   * @param filename the path of the file.
   * @return the matrix of pixels as an int array.
   */
  private int[][] readPPM(String filename) {
    Scanner sc;

    try {
      sc = new Scanner(new FileInputStream(filename));
    } catch (FileNotFoundException e) {
      throw new IllegalArgumentException("File " + filename + " not found!", e);
    }

    StringBuilder builder = new StringBuilder();
    while (sc.hasNextLine()) {
      String s = sc.nextLine();
      if (s.charAt(0) != '#') {
        builder.append(s).append(System.lineSeparator());
      }
    }

    sc = new Scanner(builder.toString());

    String token = sc.next();
    if (!token.equals("P3")) {
      throw new IllegalArgumentException("Invalid PPM file: plain RAW file should begin with P3");
    }

    int width = sc.nextInt();
    int height = sc.nextInt();
    int maxValue = sc.nextInt();

    int[][] pixelMatrix = new int[width][height];

    for (int i = 0; i < height; i++) {
      for (int j = 0; j < width; j++) {
        int r = sc.nextInt();
        int g = sc.nextInt();
        int b = sc.nextInt();
        int rgb = (r << 16) | (g << 8) | b;  // Combine RGB into a single int value
        pixelMatrix[j][i] = rgb;
      }
    }

    return pixelMatrix;
  }

  @Override
  public void save(Image matrixImageObj, String imageFilePath, String imageName)
          throws IllegalArgumentException {
    try {
      if (imageFilePath.endsWith(".ppm")) {
        ImagePixel[][] pixels = (ImagePixel[][]) matrixImageObj.saveImage(imageName);
        savePPM(pixels, imageFilePath);  // Save in PPM format
      } else {
        BufferedImage bufferedImage =
                createBufferedImageFromPixels((ImagePixel[][]) matrixImageObj.saveImage(imageName));
        ImageIO.write(bufferedImage, getFileExtension(imageFilePath), new File(imageFilePath));
      }
    } catch (IOException e) {
      throw new IllegalArgumentException("Error saving image to " + imageFilePath, e);
    }
  }

  /**
   * Save the image in PPM format (ASCII).
   *
   * @param imagePixels The pixel data of the image.
   * @param filePath    The file path to save the image.
   */
  private void savePPM(ImagePixel[][] imagePixels, String filePath) {
    int width = imagePixels.length;
    int height = imagePixels[0].length;

    try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(filePath)))) {
      // Write the PPM header
      writer.println("P3"); // Magic number for ASCII PPM
      writer.println(width + " " + height); // Width and height
      writer.println(255); // Maximum color value (for RGB)

      // Write the pixel data
      for (int j = 0; j < height; j++) {
        for (int i = 0; i < width; i++) {
          ImagePixel pixel = imagePixels[i][j];
          writer.println(pixel.getRed() + " " + pixel.getGreen() + " " + pixel.getBlue());
        }
      }
    } catch (IOException e) {
      throw new IllegalArgumentException("Error saving PPM image to " + filePath, e);
    }
  }

  @Override
  public void redComponent(Image matrixImageObj, String imageName, String maskImageName,
                           String newImageName)
          throws IllegalArgumentException {
    // call the applyRedComponent method of the model
    matrixImageObj.applyRedComponent(imageName, maskImageName, newImageName);
  }

  @Override
  public void greenComponent(Image matrixImageObj, String imageName, String maskImageName,
                             String newImageName) {
    matrixImageObj.applyGreenComponent(imageName, maskImageName, newImageName);
  }

  @Override
  public void blueComponent(Image matrixImageObj, String imageName, String maskImageName,
                            String newImageName) {
    matrixImageObj.applyBlueComponent(imageName, maskImageName, newImageName);
  }

  @Override
  public void valueComponent(Image matrixImageObj, String imageName, String maskImageName,
                             String newImageName) {
    matrixImageObj.applyValueComponent(imageName, maskImageName, newImageName);
  }

  @Override
  public void lumaComponent(Image matrixImageObj, String imageName, String maskImageName,
                            String newImageName) {
    matrixImageObj.applyLumaComponent(imageName, maskImageName, newImageName);
  }

  @Override
  public void intensityComponent(Image matrixImageObj, String imageName, String maskImageName,
                                 String newImageName) {
    matrixImageObj.applyIntensityComponent(imageName, maskImageName, newImageName);
  }

  @Override
  public void horizontalFlip(Image matrixImageObj, String imageName, String newImageName)
          throws IllegalArgumentException {
    // call the flipHorizontal method of the model
    matrixImageObj.flipHorizontal(imageName, newImageName);
  }

  /**
   * Method to downscale an image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param newImageName   the name to assign to the new image.
   * @param newWidth       the new width of the image.
   * @param newHeight      the new height of the image.
   * @throws IllegalArgumentException if an error occurs while downscaling the image.
   */
  public void downscale(Image matrixImageObj, String imageName, String newImageName, int newWidth,
                        int newHeight) throws IllegalArgumentException {
    try {
      matrixImageObj.downscale(imageName, newImageName, newWidth, newHeight);
    } catch (Exception e) {
      System.out.println("✖ Error downscaling image '" + imageName + "': " + e.getMessage());
      throw new IllegalArgumentException("Error downscaling image '" + imageName + "': "
              + e.getMessage());
    }
  }

  /**
   * Method to create a mask image.
   *
   * @param matrixImageObj the matrix image object.
   * @param imageName      the name of the image to apply the filter to.
   * @param width          the width of the mask image.
   * @param height         the height of the mask image.
   * @param maskImageName  the name to assign to the new mask image.
   * @throws IllegalArgumentException if an error occurs while creating the mask image.
   */
  public void createMaskImage(Image matrixImageObj, String imageName, int width, int height,
                              String maskImageName) throws IllegalArgumentException {
    try {
      matrixImageObj.createMaskImage(imageName, width, height, maskImageName);
    } catch (Exception e) {
      System.out.println("✖ Error creating mask image for '" + imageName + "': " + e.getMessage());
      throw new IllegalArgumentException("Error creating mask image for '" + imageName + "': "
              + e.getMessage());
    }
  }

  @Override
  public void verticalFlip(Image matrixImageObj, String imageName, String newImageName)
          throws IllegalArgumentException {
    // call the flipVertical method of the model
    matrixImageObj.flipVertical(imageName, newImageName);
  }

  @Override
  public void adjustBrightness(Image matrixImageObj, String imageName, String newImageName,
                               int amount) throws IllegalArgumentException {
    // call the adjustBrightness method of the model
    matrixImageObj.adjustBrightness(imageName, newImageName, amount);
  }

  @Override
  public void splitRGB(Image matrixImageObj, String imageName, String newRedImageName,
                       String newGreenImageName, String newBlueImageName)
          throws IllegalArgumentException {
    // call the splitRGB method of the model
    matrixImageObj.splitRGB(imageName, newRedImageName, newGreenImageName, newBlueImageName);
  }

  @Override
  public void combineRGB(Image matrixImageObj, String redImageName, String greenImageName,
                         String blueImageName, String newImageName)
          throws IllegalArgumentException {
    // call the combineRGB method of the model
    matrixImageObj.combineRGB(redImageName, greenImageName, blueImageName, newImageName);
  }

  @Override
  public void blur(Image matrixImageObj, String imageName, String maskImageName,
                   String newImageName,
                   Integer splitPercentage)
          throws IllegalArgumentException {
    // call the blur method of the model
    matrixImageObj.blur(imageName, maskImageName, newImageName, splitPercentage);
  }

  @Override
  public void sharpen(Image matrixImageObj, String imageName, String maskImageName,
                      String newImageName,
                      Integer splitPercentage)
          throws IllegalArgumentException {
    // call the sharpen method of the model
    matrixImageObj.sharpen(imageName, maskImageName, newImageName, splitPercentage);
  }

  @Override
  public void greyscale(Image matrixImageObj, String imageName, String maskImageName,
                        String newImageName,
                        Integer splitPercentage)
          throws IllegalArgumentException {
    try {
      matrixImageObj.greyscale(imageName, maskImageName, newImageName, splitPercentage);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Error saving grayscale image to " + newImageName, e);
    }
  }

  @Override
  public void sepia(Image matrixImageObj, String imageName, String maskImageName,
                    String newImageName,
                    Integer splitPercentage)
          throws IllegalArgumentException {
    // call the sepia method of the model
    matrixImageObj.sepia(imageName, maskImageName, newImageName, splitPercentage);
  }

  /**
   * Method to get the file extension.
   *
   * @param filePath the file path.
   * @return the file extension.
   */
  private String getFileExtension(String filePath) {
    int lastDot = filePath.lastIndexOf('.');
    if (lastDot == -1) {
      throw new IllegalArgumentException("File must have an extension.");
    }
    return filePath.substring(lastDot + 1);
  }

  /**
   * Method to create a buffered image from the pixels.
   *
   * @param imagePixels the image pixels.
   * @return the buffered image.
   */
  private BufferedImage createBufferedImageFromPixels(ImagePixel[][] imagePixels) {
    int width = imagePixels.length;
    int height = imagePixels[0].length;
    BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        bufferedImage.setRGB(i, j, imagePixels[i][j].toRGB());
      }
    }
    return bufferedImage;
  }

  /**
   * Method to get the matrix of the image.
   *
   * @param image the image.
   * @return the matrix of the image.
   */
  private int[][] getMatrixOfImageOfBufferedImage(BufferedImage image) {
    int width = image.getWidth();
    int height = image.getHeight();

    int[][] pixelMatrix = new int[width][height];

    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        pixelMatrix[i][j] = image.getRGB(i, j);
      }
    }

    return pixelMatrix;

  }

  /**
   * Method to get a BufferedImage from a file path.
   *
   * @param inputPath the file path.
   * @return the BufferedImage.
   */
  private BufferedImage getBufferedImage(String inputPath) {
    BufferedImage image = null;
    try {
      File inputFile = new File(inputPath);
      image = ImageIO.read(inputFile);
    } catch (IOException e) {
      e.printStackTrace();
    }
    return image;
  }

  /**
   * Method to generate histogram of an image.
   */
  public void histogram(Image matrixImageObj, ConsoleView imageConsoleView, String imageName,
                        String newImageName)
          throws IllegalArgumentException {
    try {
      Map<String, int[]> histogramMap = matrixImageObj.generateHistogram(imageName);
      ImagePixel[][] imagePixels =
              (ImagePixel[][]) imageConsoleView.generateImageFromHistogram(histogramMap);
      matrixImageObj.saveHistogramAsImage(imagePixels, newImageName);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Error saving histogram to " + newImageName, e);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Method to perform color correction on an image.
   */
  public void colorCorrect(Image matrixImageObj, String imageName, String newImageName,
                           Integer splitPercentage)
          throws IllegalArgumentException {
    try {
      matrixImageObj.colorCorrect(imageName, newImageName, splitPercentage);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Error saving color corrected image to "
              + newImageName, e);
    }
  }

  /**
   * Method to perform level-adjustment on an image.
   */
  public void levelAdjust(Image matrixImageObj, int blackPoint, int midPoint, int whitePoint,
                          String imageName, String newImageName, Integer splitPercentage)
          throws IllegalArgumentException {
    try {
      matrixImageObj.levelsAdjust(imageName, newImageName, blackPoint, midPoint, whitePoint,
              splitPercentage);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Error saving level-adjusted image to "
              + newImageName, e);
    }
  }

  /**
   * Method to perform compression on an image.
   */
  public void compress(Image matrixImageObj, String percentage, String imageName,
                       String newImageName)
          throws IllegalArgumentException {
    try {
      matrixImageObj.compressImage(percentage, imageName, newImageName);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Error saving compressed image to " + newImageName, e);
    }
  }
}
