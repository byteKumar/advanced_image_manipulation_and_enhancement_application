package model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Class to represent an image as a matrix.
 * <p>
 * This class implements the `Image` interface and provides methods to manipulate
 * an image represented as a matrix of pixels. It supports various image processing
 * operations such as loading, saving, applying color components, flipping, adjusting
 * brightness, splitting and combining RGB channels, blurring, sharpening, applying
 * sepia tone, generating histograms, color correction, level adjustment, and compression.
 * </p>
 */
public class MatrixImage implements Image {
  // Store the image as a 2D array of pixels in a map where the key is the image name.
  Map<String, ImagePixel[][]> imageMap;

  /**
   * Constructor to create a MatixImage object.
   */
  public MatrixImage() {
    // Initialize the image map.
    imageMap = new HashMap<>();
  }

  @Override
  public void loadImage(int[][] imageMatrix, String imageName) throws IllegalArgumentException {
    isValidMatrix(imageMatrix);
    isValidImageName(imageName);
    doesImageNameExists(imageName);
    isMatrixRectangular(imageMatrix);

    // Convert the 2D array of integers to a 2D array of ImagePixels.
    ImagePixel[][] imagePixelMatrix = convertToImagePixels(imageMatrix);

    // Add the image to the map.
    imageMap.put(imageName, imagePixelMatrix);
  }

  @Override
  public ImagePixel[][] saveImage(String imageName) throws IllegalArgumentException {
    isValidImageName(imageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map.
    ImagePixel[][] imagePixelMatrix = deepCopyImagePixels(imageMap.get(imageName));

    return imagePixelMatrix;
  }

  @Override
  public void applyRedComponent(String imageName, String maskImageName, String newImageName)
          throws IllegalArgumentException {
    // Apply the red component to the image.
    applyComponent(imageName, maskImageName, "red", newImageName);
  }

  @Override
  public void applyGreenComponent(String imageName, String maskImageName, String newImageName)
          throws IllegalArgumentException {
    applyComponent(imageName, maskImageName, "green", newImageName);
  }

  @Override
  public void applyBlueComponent(String imageName, String maskImageName, String newImageName)
          throws IllegalArgumentException {
    applyComponent(imageName, maskImageName, "blue", newImageName);
  }

  @Override
  public void applyValueComponent(String imageName, String maskImageName, String newImageName)
          throws IllegalArgumentException {
    applyComponent(imageName, maskImageName, "value", newImageName);
  }

  @Override
  public void greyscale(String imageName, String maskImageName, String newImageName,
                        Integer splitPercentage)
          throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map
    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    ImagePixel[][] maskPixels = maskImageName != null
            ? deepCopyImagePixels(imageMap.get(maskImageName)) : null;

    int width = imagePixels[0].length;
    int height = imagePixels.length;
    int splitIndex = splitPercentage != null ? (height * splitPercentage / 100) : height;
    ImagePixel[][] newPixels = new ImagePixel[height][width];

    // Convert the pixel values to grayscale
    convertToGrayscale(imagePixels, maskPixels, newPixels, width, splitIndex, height);

    // Store the grayscale image as a new image in the map
    imageMap.put(newImageName, newPixels);
  }

  @Override
  public void applyLumaComponent(String imageName, String maskImageName, String newImageName)
          throws IllegalArgumentException {
    applyComponent(imageName, maskImageName, "luma", newImageName);
  }

  @Override
  public void applyIntensityComponent(String imageName, String maskImageName, String newImageName)
          throws IllegalArgumentException {
    applyComponent(imageName, maskImageName, "intensity", newImageName);
  }

  @Override
  public void flipHorizontal(String imageName, String newImageName)
          throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map.
    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    // Create a new image pixel matrix to store the flipped image.
    ImagePixel[][] newImagePixels = new ImagePixel[imagePixels.length][imagePixels[0].length];

    // Flip the image horizontally.
    for (int i = 0; i < imagePixels.length; i++) {
      for (int j = 0; j < imagePixels[0].length; j++) {
        newImagePixels[i][j] = imagePixels[imagePixels.length - 1 - i][j];
      }
    }

    // Store the flipped image as a new image in the map.
    imageMap.put(newImageName, newImagePixels);
  }

  @Override
  public void flipVertical(String imageName, String newImageName)
          throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map.
    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    // Create a new image pixel matrix to store the flipped image.
    ImagePixel[][] newImagePixels = new ImagePixel[imagePixels.length][imagePixels[0].length];

    // Flip the image vertically.
    for (int i = 0; i < imagePixels.length; i++) {
      for (int j = 0; j < imagePixels[0].length; j++) {
        newImagePixels[i][j] = imagePixels[i][imagePixels[0].length - 1 - j];
      }
    }

    // Store the flipped image as a new image in the map.
    imageMap.put(newImageName, newImagePixels);
  }

  @Override
  public void downscale(String imageName, String newImageName, int newWidth, int newHeight)
          throws IllegalArgumentException {
    if (!imageMap.containsKey(imageName)) {
      throw new IllegalArgumentException("Image not found: " + imageName);
    }

    ImagePixel[][] originalPixels = imageMap.get(imageName);
    int originalWidth = originalPixels[0].length;
    int originalHeight = originalPixels.length;
    ImagePixel[][] downscaledPixels = new ImagePixel[newHeight][newWidth];

    for (int y = 0; y < newHeight; y++) {
      for (int x = 0; x < newWidth; x++) {
        float gx = ((float) x / newWidth) * (originalWidth - 1);
        float gy = ((float) y / newHeight) * (originalHeight - 1);
        int gxi = (int) gx;
        int gyi = (int) gy;
        ImagePixel c00 = originalPixels[gyi][gxi];
        ImagePixel c10 = originalPixels[gyi][Math.min(gxi + 1, originalWidth - 1)];
        ImagePixel c01 = originalPixels[Math.min(gyi + 1, originalHeight - 1)][gxi];
        ImagePixel c11 = originalPixels[Math.min(gyi + 1, originalHeight - 1)]
                [Math.min(gxi + 1, originalWidth - 1)];
        downscaledPixels[y][x] = bilinearInterpolate(gx - gxi, gy - gyi, c00, c10, c01, c11);
      }
    }

    imageMap.put(newImageName, downscaledPixels);
  }

  private ImagePixel bilinearInterpolate(float x, float y, ImagePixel c00, ImagePixel c10,
                                         ImagePixel c01, ImagePixel c11) {
    int r = (int) (c00.getRed() * (1 - x) * (1 - y) + c10.getRed() * x * (1 - y)
            + c01.getRed() * (1 - x) * y + c11.getRed() * x * y);
    int g = (int) (c00.getGreen() * (1 - x) * (1 - y) + c10.getGreen() * x * (1 - y)
            + c01.getGreen() * (1 - x) * y + c11.getGreen() * x * y);
    int b = (int) (c00.getBlue() * (1 - x) * (1 - y) + c10.getBlue() * x * (1 - y)
            + c01.getBlue() * (1 - x) * y + c11.getBlue() * x * y);

    return new ImagePixel(r, g, b);
  }

  @Override
  public void adjustBrightness(String imageName, String newImageName, int amount)
          throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map.
    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    // Adjust the brightness of the image.
    for (Pixel[] row : imagePixels) {
      for (Pixel pixel : row) {
        pixel.adjustBrightness(amount);
      }
    }

    // Store it as a new image in the map.
    imageMap.put(newImageName, imagePixels);
  }

  @Override
  public void splitRGB(String imageName, String newRedImageName, String newGreenImageName,
                       String newBlueImageName) throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newRedImageName);
    isValidImageName(newGreenImageName);
    isValidImageName(newBlueImageName);
    doesImageExists(imageName);

    // Apply the red component to the image.
    applyComponent(imageName, null, "red", newRedImageName);

    // Apply the green component to the image.
    applyComponent(imageName, null, "green", newGreenImageName);

    // Apply the blue component to the image.
    applyComponent(imageName, null, "blue", newBlueImageName);
  }

  @Override
  public void combineRGB(String redImageName, String greenImageName, String blueImageName,
                         String newImageName) throws IllegalArgumentException {
    isValidImageName(redImageName);
    isValidImageName(greenImageName);
    isValidImageName(blueImageName);
    isValidImageName(newImageName);
    doesImageExists(redImageName);
    doesImageExists(greenImageName);
    doesImageExists(blueImageName);

    ImagePixel[][] redImagePixels = deepCopyImagePixels(imageMap.get(redImageName));

    ImagePixel[][] greenImagePixels = deepCopyImagePixels(imageMap.get(greenImageName));

    ImagePixel[][] blueImagePixels = deepCopyImagePixels(imageMap.get(blueImageName));

    ImagePixel[][] newImagePixels =
            new ImagePixel[redImagePixels.length][redImagePixels[0].length];

    checkImageDimensions(redImagePixels, greenImagePixels, blueImagePixels);

    combineRGBImages(redImagePixels, greenImagePixels, blueImagePixels, newImagePixels);

    imageMap.put(newImageName, newImagePixels);
  }

  @Override
  public void blur(String imageName, String maskImageName, String newImageName,
                   Integer splitPercentage) {
    applyKernel(imageName, maskImageName, BlurKernel.BLUR, newImageName, splitPercentage);
  }

  @Override
  public void sharpen(String imageName, String maskImageName, String newImageName,
                      Integer splitPercentage) {
    applyKernel(imageName, maskImageName, SharpenKernel.SHARPEN, newImageName, splitPercentage);
  }

  @Override
  public void sepia(String imageName, String maskImageName, String newImageName,
                    Integer splitPercentage)
          throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map.
    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    ImagePixel[][] maskPixels = maskImageName != null
            ? deepCopyImagePixels(imageMap.get(maskImageName)) : null;

    int width = imagePixels[0].length;
    int height = imagePixels.length;
    int splitIndex = splitPercentage != null ? (height * splitPercentage / 100) : height;
    ImagePixel[][] newPixels = new ImagePixel[height][width];

    applySepiaToPixels(imagePixels, maskPixels, newPixels, width, splitIndex, height);

    // Store it as a new image in the map.
    imageMap.put(newImageName, newPixels);
  }

  @Override
  public Map<String, int[]> generateHistogram(String imageName) throws IllegalArgumentException {
    isValidImageName(imageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map.
    ImagePixel[][] imagePixels = imageMap.get(imageName);

    // Initialize histogram arrays for red, green, and blue components.
    int[] redHistogram = new int[256];
    int[] greenHistogram = new int[256];
    int[] blueHistogram = new int[256];

    // Populate the histogram arrays.
    populateHistogram(imagePixels, redHistogram, greenHistogram, blueHistogram);

    // Create a map to store the histogram data.
    Map<String, int[]> histogram = new HashMap<>();
    histogram.put("red", redHistogram);
    histogram.put("green", greenHistogram);
    histogram.put("blue", blueHistogram);

    return histogram;
  }

  @Override
  public void saveHistogramAsImage(Pixel[][] imagePixels, String imageName) {
    // Store the histogram image in the imageMap
    imageMap.put(imageName, (ImagePixel[][]) imagePixels);
  }

  @Override
  public void colorCorrect(String imageName, String newImageName, Integer splitPercentage)
          throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    Map<String, int[]> histogram = generateHistogram(imageName);
    int[] offsets = calculateOffsets(histogram);

    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    int width = imagePixels[0].length;
    int height = imagePixels.length;
    int splitIndex = splitPercentage != null ? (height * splitPercentage / 100) : height;
    ImagePixel[][] newPixels = new ImagePixel[height][width];

    adjustColorForPixels(imagePixels, newPixels, width, splitIndex, height, offsets[0],
            offsets[1], offsets[2]);

    imageMap.put(newImageName, newPixels);
  }

  @Override
  public void levelsAdjust(String imageName, String newImageName, int b, int m, int w,
                           Integer splitPercentage) throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    validateLevels(b, m, w);
    double[] coeffs = computeQuadraticCoefficients(b, m, w);

    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    int width = imagePixels[0].length;
    int height = imagePixels.length;
    int splitIndex = splitPercentage != null ? (height * splitPercentage / 100) : height;
    ImagePixel[][] newPixels = new ImagePixel[height][width];

    applyLevelsAdjustment(imagePixels, newPixels, width, splitIndex, height, coeffs, b, w);

    imageMap.put(newImageName, newPixels);
  }

  @Override
  public void compressImage(String compressionPercentage, String imageName,
                            String destinationImageName) throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(destinationImageName);
    if (compressionPercentage == null || compressionPercentage.isEmpty()) {
      throw new IllegalArgumentException("Compression percentage cannot be null or empty.");
    }
    int compressionPercentageValue = Integer.parseInt(compressionPercentage);
    if (compressionPercentageValue < 0 || compressionPercentageValue > 99) {
      throw new IllegalArgumentException("Compression percentage must be between 0 and 99.");
    }

    ImagePixel[][] image = imageMap.get(imageName);
    ImagePixel[][] paddedImage = padImageIfNeeded(image);
    int height = paddedImage.length;
    int width = paddedImage[0].length;

    double[][] redChannel = new double[height][width];
    double[][] greenChannel = new double[height][width];
    double[][] blueChannel = new double[height][width];

    separateColorChannels(paddedImage, redChannel, greenChannel, blueChannel);

    applyHaarTransform(redChannel, height, compressionPercentageValue);
    applyHaarTransform(greenChannel, height, compressionPercentageValue);
    applyHaarTransform(blueChannel, height, compressionPercentageValue);

    ImagePixel[][] compressedImage = combineChannels(redChannel, greenChannel,
            blueChannel, image.length, image[0].length);

    imageMap.put(destinationImageName, compressedImage);
  }

  /**
   * Helper method to apply any component to the image.
   *
   * @param imageName    the name of the image to apply the component to
   * @param component    the component to apply
   * @param newImageName the name of the new image after applying the component
   */
  private void applyComponent(String imageName, String maskImageName, String component,
                              String newImageName)
          throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map.
    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    ImagePixel[][] maskPixels = maskImageName != null
            ? deepCopyImagePixels(imageMap.get(maskImageName)) : null;

    // Apply the component to each pixel in the image.
    for (int i = 0; i < imagePixels.length; i++) {
      for (int j = 0; j < imagePixels[0].length; j++) {
        if (maskPixels == null || isMasked(maskPixels[i][j])) {
          imagePixels[i][j].applyComponent(component);
        }
      }
    }

    // Store it as a new image in the map.
    imageMap.put(newImageName, imagePixels);
  }

  /**
   * Helper method to apply a kernel to the image.
   *
   * @param imageName    the name of the image to apply the kernel to
   * @param kernel       the kernel to apply
   *                     (e.g. sharpen, blur, etc.)
   * @param newImageName the name of the new image after applying the kernel
   */
  private void applyKernel(String imageName, String maskImageName, double[][] kernel,
                           String newImageName,
                           Integer splitPercentage) throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(newImageName);
    doesImageExists(imageName);

    // Get the image pixel matrix from the map.
    ImagePixel[][] imagePixels = deepCopyImagePixels(imageMap.get(imageName));
    ImagePixel[][] maskPixels = maskImageName != null
            ? deepCopyImagePixels(imageMap.get(maskImageName)) : null;

    int width = imagePixels[0].length;
    int height = imagePixels.length;
    int splitIndex = splitPercentage != null ? (height * splitPercentage / 100) : height;
    ImagePixel[][] newPixels = new ImagePixel[height][width];

    applyKernelToPixels(imagePixels, maskPixels, newPixels, width, splitIndex, height, kernel);

    // Store the new image as a new image in the map.
    imageMap.put(newImageName, newPixels);
  }

  /**
   * Helper method to apply the sepia tone to the image.
   *
   * @param imageName     the name of the original image
   * @param width         the width of the mask image
   * @param height        the height of the mask image
   * @param maskImageName the name of the new mask image
   * @throws IllegalArgumentException if the image name is invalid.
   */
  public void createMaskImage(String imageName, int width, int height, String maskImageName)
          throws IllegalArgumentException {
    isValidImageName(imageName);
    isValidImageName(maskImageName);
    doesImageExists(imageName);

    // Get the original image pixel matrix from the map.
    ImagePixel[][] originalPixels = imageMap.get(imageName);
    int originalWidth = originalPixels[0].length;
    int originalHeight = originalPixels.length;

    // Validate the width and height
    if (width <= 0 || height <= 0 || width > originalWidth || height > originalHeight) {
      throw new IllegalArgumentException("Width and height must be positive integers and "
              + "within the original image dimensions.");
    }

    // Create the mask image with the specified dimensions
    ImagePixel[][] maskPixels = new ImagePixel[originalHeight][originalWidth];

    // Initialize the mask image with black pixels within the specified width and height,
    // and white pixels elsewhere
    for (int i = 0; i < originalHeight; i++) {
      for (int j = 0; j < originalWidth; j++) {
        if (i < height && j < width) {
          maskPixels[i][j] = new ImagePixel(0, 0, 0); // Black pixel
        } else {
          maskPixels[i][j] = new ImagePixel(255, 255, 255); // White pixel
        }
      }
    }

    // Store the mask image in the map
    imageMap.put(maskImageName, maskPixels);
  }

  /**
   * Deep copy the image pixels.
   *
   * @param original the original image pixels
   * @return the deep copy of the image pixels
   */
  private ImagePixel[][] deepCopyImagePixels(ImagePixel[][] original) {
    if (original == null) {
      return null;
    }

    final ImagePixel[][] result = new ImagePixel[original.length][];
    for (int i = 0; i < original.length; i++) {
      result[i] = new ImagePixel[original[i].length];
      for (int j = 0; j < original[i].length; j++) {
        result[i][j] = new ImagePixel(original[i][j].getRed(), original[i][j].getGreen(),
                original[i][j].getBlue());
      }
    }
    return result;
  }

  /**
   * Finds the peak value in the histogram data.
   *
   * @param data the histogram data
   * @return the value at which the peak occurs
   */
  private int findPeak(int[] data) {
    int peak = 0;
    int max = 0;
    for (int i = 0; i < data.length; i++) {
      if (data[i] > max) {
        max = data[i];
        peak = i;
      }
    }
    return peak;
  }

  /**
   * Populates the histogram arrays for red, green, and blue components.
   *
   * @param n the image pixel matrix
   * @return the histogram arrays for red, green, and blue components
   */
  private boolean isPowerOf2(int n) {
    // A power of 2 in binary has only one '1' bit (e.g., 1, 2, 4, 8, etc.)
    // This bitwise check verifies if n is a power of 2
    return n > 0 && (n & (n - 1)) == 0;
  }

  /**
   * Helper method to pad the image if needed.
   *
   * @param original the original image pixels
   * @param width    the width of the image
   * @param height   the height of the image
   * @return the padded image pixels
   */
  private ImagePixel[][] padArrayToSquare(ImagePixel[][] original, int width, int height) {
    // Determine the size to pad to (next power of 2 for the larger dimension)
    int paddedSize = nextPowerOf2(Math.max(width, height));

    // Create a new square ImagePixel array with dimensions paddedSize x paddedSize
    ImagePixel[][] paddedArray = new ImagePixel[paddedSize][paddedSize];

    // Initialize the padded array with black (0, 0, 0) pixels for the padding area
    for (int y = 0; y < paddedSize; y++) {
      for (int x = 0; x < paddedSize; x++) {
        paddedArray[y][x] = new ImagePixel(0, 0, 0);  // Padding color set to black
      }
    }

    // Copy the original data into the top-left corner of the padded array
    for (int y = 0; y < height; y++) {
      System.arraycopy(original[y], 0, paddedArray[y], 0, width);
    }

    return paddedArray;
  }

  /**
   * Helper method to apply the Haar transform to the image.
   *
   * @param n the image pixel matrix
   * @return the transformed image pixel matrix
   */
  private int nextPowerOf2(int n) {
    int power = 1;
    while (power < n) {
      power *= 2;
    }
    return power;
  }

  /**
   * Applies a threshold to the given channel based on the compression percentage.
   *
   * @param channel               the 2D array representing the color channel
   * @param compressionPercentage the percentage of compression to apply
   */
  private void applyThreshold(double[][] channel, int compressionPercentage) {
    int totalElements = channel.length * channel[0].length;
    int thresholdCount = (int) (totalElements * compressionPercentage / 100.0);

    // Flatten the 2D array to find the threshold value
    double[] flattened = new double[totalElements];
    int index = 0;
    for (double[] row : channel) {
      for (double value : row) {
        flattened[index++] = Math.abs(value);
      }
    }

    // Sort and find the threshold value at the compression percentage
    Arrays.sort(flattened);
    double thresholdValue = flattened[thresholdCount];

    // Set values below threshold to zero
    for (int y = 0; y < channel.length; y++) {
      for (int x = 0; x < channel[0].length; x++) {
        if (Math.abs(channel[y][x]) < thresholdValue) {
          channel[y][x] = 0;
        }
      }
    }
  }

  /**
   * Applies the Haar transform to the given channel.
   *
   * @param channel the 2D array representing the color channel
   * @param size    the size of the channel
   */
  private void haar2D(double[][] channel, int size) {
    int c = size;
    while (c > 1) {
      // Apply Haar transform to each row up to current size `c`
      for (int i = 0; i < c; i++) {
        transformation(channel[i], c); // Transform each row from 1 to c
      }

      // Apply Haar transform to each column up to current size `c`
      for (int j = 0; j < c; j++) {
        double[] column = new double[c];
        for (int i = 0; i < c; i++) {
          column[i] = channel[i][j];
        }
        transformation(column, c); // Transform each column from 1 to c
        for (int i = 0; i < c; i++) {
          channel[i][j] = column[i];
        }
      }

      c /= 2; // Reduce size for next iteration
    }
  }

  /**
   * Applies the inverse Haar transform to the given channel.
   *
   * @param channel the 2D array representing the color channel
   * @param size    the size of the channel
   */
  private void invHaar2D(double[][] channel, int size) {
    int c = 2;
    while (c <= size) {
      // Apply inverse Haar transform to each column up to current size `c`
      for (int j = 0; j < c; j++) {
        double[] column = new double[c];
        for (int i = 0; i < c; i++) {
          column[i] = channel[i][j];
        }
        inverseTransformation(column, c); // Inverse transform each column from 1 to c
        for (int i = 0; i < c; i++) {
          channel[i][j] = column[i];
        }
      }

      // Apply inverse Haar transform to each row up to current size `c`
      for (int i = 0; i < c; i++) {
        inverseTransformation(channel[i], c); // Inverse transform each row from 1 to c
      }

      c *= 2; // Increase size for next iteration
    }
  }

  /**
   * Applies the Haar transformation to a 1D array.
   *
   * @param s      the 1D array to transform
   * @param length the length of the array
   */
  private void transformation(double[] s, int length) {
    int newLength = length / 2;  // Ensure we only process pairs
    double[] avg = new double[newLength];
    double[] diff = new double[newLength];

    for (int i = 0; i < newLength * 2; i += 2) {
      double a = s[i];
      double b = s[i + 1];
      avg[i / 2] = (a + b) / Math.sqrt(2);
      diff[i / 2] = (a - b) / Math.sqrt(2);
    }

    System.arraycopy(avg, 0, s, 0, avg.length);
    System.arraycopy(diff, 0, s, avg.length, diff.length);
  }

  /**
   * Applies the inverse Haar transformation to a 1D array.
   *
   * @param s      the 1D array to transform
   * @param length the length of the array
   */
  private void inverseTransformation(double[] s, int length) {
    int newLength = length / 2;  // Half the length for avg and diff
    double[] original = new double[length];  // To hold the reconstructed values

    for (int i = 0; i < newLength; i++) {
      double avg = s[i];
      double diff = s[i + newLength];

      // Reconstruct original values from avg and diff
      original[2 * i] = Math.round((avg + diff) / Math.sqrt(2));     // a
      original[2 * i + 1] = Math.round((avg - diff) / Math.sqrt(2)); // b
    }

    // Copy reconstructed values back to s
    System.arraycopy(original, 0, s, 0, length);
  }

  /**
   * Checks if the given matrix is valid.
   *
   * @param matrix the matrix to check
   * @throws IllegalArgumentException if the matrix is null or empty
   */
  private void isValidMatrix(int[][] matrix) throws IllegalArgumentException {
    if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
      throw new IllegalArgumentException("Image matrix cannot be null or empty.");
    }
  }

  /**
   * Checks if the given image name is valid.
   *
   * @param imageName the image name to check
   * @throws IllegalArgumentException if the image name is null or empty
   */
  private void isValidImageName(String imageName) throws IllegalArgumentException {
    if (imageName == null || imageName.isEmpty()) {
      throw new IllegalArgumentException("Image name cannot be null or empty.");
    }
  }

  /**
   * Checks if the given image name already exists.
   *
   * @param imageName the image name to check
   * @throws IllegalArgumentException if the image name already exists
   */
  private void doesImageNameExists(String imageName) throws IllegalArgumentException {
    if (imageMap.containsKey(imageName)) {
      throw new IllegalArgumentException("An Image with: " + imageName + " already exists.");
    }
  }

  /**
   * Checks if the given matrix is rectangular.
   *
   * @param matrix the matrix to check
   * @throws IllegalArgumentException if the matrix is not rectangular
   */
  private void isMatrixRectangular(int[][] matrix) throws IllegalArgumentException {
    int length = matrix[0].length;
    for (int[] row : matrix) {
      if (row.length != length) {
        throw new IllegalArgumentException("Image matrix is not rectangular.");
      }
    }
  }

  /**
   * Checks if the given image exists.
   *
   * @param imageName the image name to check
   * @throws IllegalArgumentException if the image does not exist
   */
  private void doesImageExists(String imageName) throws IllegalArgumentException {
    if (!imageMap.containsKey(imageName)) {
      throw new IllegalArgumentException("Image not found: " + imageName);
    }
  }

  /**
   * Converts a 2D array of integers to a 2D array of ImagePixels.
   *
   * @param imageMatrix the 2D array of integers
   * @return the 2D array of ImagePixels
   */
  private ImagePixel[][] convertToImagePixels(int[][] imageMatrix) {
    ImagePixel[][] imagePixelMatrix = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        imagePixelMatrix[i][j] = new ImagePixel(imageMatrix[i][j]);
      }
    }
    return imagePixelMatrix;
  }

  /**
   * Converts the given image pixels to grayscale.
   *
   * @param imagePixels the original image pixels
   * @param newPixels   the new image pixels
   * @param width       the width of the image
   * @param splitIndex  the index to split the image
   * @param height      the height of the image
   */
  private void convertToGrayscale(ImagePixel[][] imagePixels, ImagePixel[][] maskPixels,
                                  ImagePixel[][] newPixels,
                                  int width, int splitIndex, int height) {
    for (int i = 0; i < splitIndex; i++) {
      for (int j = 0; j < width; j++) {
        if (maskPixels == null || isMasked(maskPixels[i][j])) {
          int red = imagePixels[i][j].getRed();
          int green = imagePixels[i][j].getGreen();
          int blue = imagePixels[i][j].getBlue();
          int gray = (int) (0.299 * red + 0.587 * green + 0.114 * blue);
          newPixels[i][j] = new ImagePixel(gray, gray, gray);
        } else {
          newPixels[i][j] = imagePixels[i][j];
        }
      }
    }
    for (int i = splitIndex; i < height; i++) {
      for (int j = 0; j < width; j++) {
        newPixels[i][j] = imagePixels[i][j];
      }
    }
  }

  /**
   * Checks if the dimensions of the given images are the same.
   *
   * @param redImagePixels   the red image pixels
   * @param greenImagePixels the green image pixels
   * @param blueImagePixels  the blue image pixels
   * @throws IllegalArgumentException if the dimensions are not the same
   */
  private void checkImageDimensions(ImagePixel[][] redImagePixels, ImagePixel[][] greenImagePixels,
                                    ImagePixel[][] blueImagePixels) {
    if (redImagePixels.length != greenImagePixels.length
            || redImagePixels.length != blueImagePixels.length
            || redImagePixels[0].length != greenImagePixels[0].length
            || redImagePixels[0].length != blueImagePixels[0].length) {
      throw new IllegalArgumentException("Images expected to be combined do not have "
              + "the same dimensions.");
    }
  }

  /**
   * Combines the given RGB image pixels into a new image.
   *
   * @param redImagePixels   the red image pixels
   * @param greenImagePixels the green image pixels
   * @param blueImagePixels  the blue image pixels
   * @param newImagePixels   the new image pixels
   */
  private void combineRGBImages(ImagePixel[][] redImagePixels, ImagePixel[][] greenImagePixels,
                                ImagePixel[][] blueImagePixels, ImagePixel[][] newImagePixels) {
    for (int i = 0; i < redImagePixels.length; i++) {
      for (int j = 0; j < redImagePixels[0].length; j++) {
        int red = redImagePixels[i][j].getRed();
        int green = greenImagePixels[i][j].getGreen();
        int blue = blueImagePixels[i][j].getBlue();
        newImagePixels[i][j] = new ImagePixel(red, green, blue);
      }
    }
  }

  /**
   * Applies sepia tone to the given image pixels.
   *
   * @param imagePixels the original image pixels
   * @param newPixels   the new image pixels
   * @param width       the width of the image
   * @param splitIndex  the index to split the image
   * @param height      the height of the image
   */

  private void applySepiaToPixels(ImagePixel[][] imagePixels, ImagePixel[][] maskPixels,
                                  ImagePixel[][] newPixels,
                                  int width, int splitIndex, int height) {
    for (int i = 0; i < splitIndex; i++) {
      for (int j = 0; j < width; j++) {
        if (maskPixels == null || isMasked(maskPixels[i][j])) {
          imagePixels[i][j].applySepia();
        }
        newPixels[i][j] = imagePixels[i][j];
      }
    }
    for (int i = splitIndex; i < height; i++) {
      for (int j = 0; j < width; j++) {
        newPixels[i][j] = imagePixels[i][j];
      }
    }
  }

  /**
   * Applies the given kernel to the image pixels.
   *
   * @param imagePixels the original image pixels
   * @param newPixels   the new image pixels
   * @param width       the width of the image
   * @param splitIndex  the index to split the image
   * @param height      the height of the image
   * @param kernel      the kernel to apply
   */
  private void applyKernelToPixels(ImagePixel[][] imagePixels, ImagePixel[][] maskPixels,
                                   ImagePixel[][] newPixels,
                                   int width, int splitIndex, int height, double[][] kernel) {
    for (int i = 0; i < splitIndex; i++) {
      for (int j = 0; j < width; j++) {
        if (maskPixels == null || isMasked(maskPixels[i][j])) {
          newPixels[i][j] = ImagePixel.applyKernel(imagePixels, i, j, kernel);
        } else {
          newPixels[i][j] = imagePixels[i][j];
        }
      }
    }
    for (int i = splitIndex; i < height; i++) {
      for (int j = 0; j < width; j++) {
        newPixels[i][j] = imagePixels[i][j];
      }
    }
  }

  private boolean isMasked(ImagePixel pixel) {
    // Define a specific color value to represent masked pixels, e.g., black (0, 0, 0)
    return pixel.getRed() == 0 && pixel.getGreen() == 0 && pixel.getBlue() == 0;
  }

  /**
   * Populates the histogram arrays for red, green, and blue components.
   *
   * @param imagePixels    the image pixels
   * @param redHistogram   the red histogram array
   * @param greenHistogram the green histogram array
   * @param blueHistogram  the blue histogram array
   */
  private void populateHistogram(ImagePixel[][] imagePixels, int[] redHistogram,
                                 int[] greenHistogram, int[] blueHistogram) {
    for (ImagePixel[] row : imagePixels) {
      for (ImagePixel pixel : row) {
        redHistogram[pixel.getRed()]++;
        greenHistogram[pixel.getGreen()]++;
        blueHistogram[pixel.getBlue()]++;
      }
    }
  }

  /**
   * Adjusts the color of the given image pixels.
   *
   * @param imagePixels the original image pixels
   * @param newPixels   the new image pixels
   * @param width       the width of the image
   * @param splitIndex  the index to split the image
   * @param height      the height of the image
   * @param redOffset   the red offset
   * @param greenOffset the green offset
   * @param blueOffset  the blue offset
   */
  private void adjustColorForPixels(ImagePixel[][] imagePixels, ImagePixel[][] newPixels,
                                    int width, int splitIndex, int height, int redOffset,
                                    int greenOffset, int blueOffset) {
    for (int i = 0; i < splitIndex; i++) {
      for (int j = 0; j < width; j++) {
        imagePixels[i][j].adjustColor(redOffset, greenOffset, blueOffset);
        newPixels[i][j] = imagePixels[i][j];
      }
    }
    for (int i = splitIndex; i < height; i++) {
      for (int j = 0; j < width; j++) {
        newPixels[i][j] = imagePixels[i][j];
      }
    }
  }

  /**
   * Calculates the offsets for color correction based on the histogram.
   *
   * @param histogram the histogram data
   * @return the offsets for red, green, and blue channels
   */
  private int[] calculateOffsets(Map<String, int[]> histogram) {
    int redPeak = findPeak(histogram.get("red"));
    int greenPeak = findPeak(histogram.get("green"));
    int bluePeak = findPeak(histogram.get("blue"));
    int averagePeak = (redPeak + greenPeak + bluePeak) / 3;

    return new int[]{averagePeak - redPeak, averagePeak - greenPeak, averagePeak - bluePeak};
  }

  /**
   * Validates the levels for adjustment.
   *
   * @param b the black point
   * @param m the mid point
   * @param w the white point
   * @throws IllegalArgumentException if the levels are not valid
   */
  private void validateLevels(int b, int m, int w) {
    if (b < 0 || m <= b || w <= m || w > 255) {
      throw new IllegalArgumentException("b, m, and w must be in ascending order and "
              + "within [0, 255].");
    }
  }

  /**
   * Computes the quadratic coefficients for level adjustment.
   *
   * @param b the black point
   * @param m the mid point
   * @param w the white point
   * @return the quadratic coefficients
   */
  private double[] computeQuadraticCoefficients(int b, int m, int w) {
    double quadraticA = b * b * (m - w) - b * (m * m - w * w) + w * m * m - m * w * w;
    double quadraticAa = -b * (128 - 255) + 128 * w - 255 * m;
    double quadraticAb = b * b * (128 - 255) + 255 * m * m - 128 * w * w;
    double quadraticAc = b * b * (255 * m - 128 * w) - b * (255 * m * m - 128 * w * w);

    double firstEle = quadraticAa / quadraticA;
    double secondEle = quadraticAb / quadraticA;
    double thirdEle = quadraticAc / quadraticA;
    return new double[]{firstEle, secondEle, thirdEle};
  }

  /**
   * Applies level adjustment to the given image pixels.
   *
   * @param imagePixels the original image pixels
   * @param newPixels   the new image pixels
   * @param width       the width of the image
   * @param splitIndex  the index to split the image
   * @param height      the height of the image
   * @param coeffs      the quadratic coefficients
   * @param b           the black point
   * @param w           the white point
   */
  private void applyLevelsAdjustment(ImagePixel[][] imagePixels, ImagePixel[][] newPixels,
                                     int width, int splitIndex, int height, double[] coeffs,
                                     int b, int w) {
    for (int i = 0; i < splitIndex; i++) {
      for (int j = 0; j < width; j++) {
        for (int channel = 0; channel < 3; channel++) {
          int pixelValue = imagePixels[i][j].getChannelValue(channel);
          int adjustedValue;

          if (pixelValue <= b) {
            adjustedValue = 0;
          } else if (pixelValue >= w) {
            adjustedValue = 255;
          } else {
            adjustedValue = (int) Math.round(coeffs[0] * pixelValue * pixelValue
                    + coeffs[1] * pixelValue + coeffs[2]);
            adjustedValue = Math.max(0, Math.min(255, adjustedValue));
          }

          imagePixels[i][j].setChannelValue(channel, adjustedValue);
        }
        newPixels[i][j] = imagePixels[i][j];
      }
    }
    for (int i = splitIndex; i < height; i++) {
      for (int j = 0; j < width; j++) {
        newPixels[i][j] = imagePixels[i][j];
      }
    }
  }

  /**
   * Pads the image if needed to make it a square with dimensions that are powers of 2.
   *
   * @param image the original image pixels
   * @return the padded image pixels
   */
  private ImagePixel[][] padImageIfNeeded(ImagePixel[][] image) {
    int height = image.length;
    int width = image[0].length;
    if (!isPowerOf2(width) || !isPowerOf2(height) || width != height) {
      return padArrayToSquare(image, width, height);
    }
    return image;
  }

  /**
   * Separates the color channels of the image.
   *
   * @param image        the original image pixels
   * @param redChannel   the red color channel
   * @param greenChannel the green color channel
   * @param blueChannel  the blue color channel
   */
  private void separateColorChannels(ImagePixel[][] image, double[][] redChannel,
                                     double[][] greenChannel, double[][] blueChannel) {
    int height = image.length;
    int width = image[0].length;
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        redChannel[y][x] = image[y][x].getRed();
        greenChannel[y][x] = image[y][x].getGreen();
        blueChannel[y][x] = image[y][x].getBlue();
      }
    }
  }

  /**
   * Applies the Haar transform to the color channel.
   *
   * @param channel               the color channel
   * @param size                  the size of the channel
   * @param compressionPercentage the compression percentage
   */
  private void applyHaarTransform(double[][] channel, int size, int compressionPercentage) {
    haar2D(channel, size);
    applyThreshold(channel, compressionPercentage);
    invHaar2D(channel, size);
  }

  /**
   * Combines the color channels back into an image.
   *
   * @param redChannel     the red color channel
   * @param greenChannel   the green color channel
   * @param blueChannel    the blue color channel
   * @param originalHeight the original height of the image
   * @param originalWidth  the original width of the image
   * @return the combined image pixels
   */
  private ImagePixel[][] combineChannels(double[][] redChannel, double[][] greenChannel,
                                         double[][] blueChannel, int originalHeight,
                                         int originalWidth) {
    ImagePixel[][] compressedImage = new ImagePixel[originalHeight][originalWidth];
    for (int y = 0; y < originalHeight; y++) {
      for (int x = 0; x < originalWidth; x++) {
        int red = (int) Math.min(255, Math.max(0, redChannel[y][x]));
        int green = (int) Math.min(255, Math.max(0, greenChannel[y][x]));
        int blue = (int) Math.min(255, Math.max(0, blueChannel[y][x]));
        compressedImage[y][x] = new ImagePixel(red, green, blue);
      }
    }
    return compressedImage;
  }

  /**
   * Method to remove the image from the image map.
   *
   * @param imageName the name of the image to remove
   */
  public void removeImage(String imageName) throws IllegalArgumentException {
    isValidImageName(imageName);
    if (!imageMap.containsKey(imageName)) {
      throw new IllegalArgumentException("Image not found: " + imageName);
    }
    imageMap.remove(imageName);
  }
}

