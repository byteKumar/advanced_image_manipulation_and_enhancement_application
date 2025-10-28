import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import model.ImagePixel;
import model.MatrixImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Test class for image compression functionality in the MatrixImage class.
 */
public class CompressionTest {

  private MatrixImage matrixImage;

  /**
   * Applies the 2D Haar transform to the given channel.
   *
   * @param channel the 2D array representing the image channel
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
   * Applies the Haar transform to the given array.
   *
   * @param s      the array to transform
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
   * Applies a threshold to the given channel based on the compression percentage.
   *
   * @param channel               the 2D array representing the image channel
   * @param compressionPercentage the percentage of compression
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
   * Sets up the test environment by initializing a MatrixImage instance.
   */
  @Before
  public void setUp() {
    matrixImage = new MatrixImage();
  }

  /**
   * Tests the image compression functionality with a valid compression percentage.
   * Ensures that the compressed image has the same dimensions as the original
   * and that the pixel values are modified according to the compression percentage.
   */
  @Test
  public void testCompressImageValidPercentage() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String compressedImageName = "compressedImage";
    String compressionPercentage = "30";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.compressImage(compressionPercentage, imageName, compressedImageName);

    ImagePixel[][] compressedImage = matrixImage.saveImage(compressedImageName);

    // convert the compressed image to a 2D array
    int height = compressedImage.length;
    int width = compressedImage[0].length;
    double[][] redChannel = new double[height][width];
    double[][] greenChannel = new double[height][width];
    double[][] blueChannel = new double[height][width];

    for (int i = 0; i < compressedImage.length; i++) {
      for (int j = 0; j < compressedImage[0].length; j++) {
        redChannel[i][j] = compressedImage[i][j].getRed();
      }
    }

    for (int i = 0; i < compressedImage.length; i++) {
      for (int j = 0; j < compressedImage[0].length; j++) {
        greenChannel[i][j] = compressedImage[i][j].getGreen();
      }
    }

    for (int i = 0; i < compressedImage.length; i++) {
      for (int j = 0; j < compressedImage[0].length; j++) {
        blueChannel[i][j] = compressedImage[i][j].getBlue();
      }
    }

    haar2D(redChannel, compressedImage.length);
    haar2D(greenChannel, compressedImage.length);
    haar2D(blueChannel, compressedImage.length);

    applyThreshold(redChannel, Integer.parseInt(compressionPercentage));
    applyThreshold(greenChannel, Integer.parseInt(compressionPercentage));
    applyThreshold(blueChannel, Integer.parseInt(compressionPercentage));

    assertNotNull(compressedImage);
    assertEquals(imageMatrix.length, compressedImage.length);
    assertEquals(imageMatrix[0].length, compressedImage[0].length);

    int expectedZeroCount = imageMatrix.length * imageMatrix[0].length
            * Integer.parseInt(compressionPercentage) / 100;

    int acutalZeros = 0;

    for (int i = 0; i < redChannel.length; i++) {
      for (int j = 0; j < redChannel[0].length; j++) {
        if (Math.abs(redChannel[i][j] + greenChannel[i][j] + blueChannel[i][j]) == 0) {
          acutalZeros++;
        }
      }
    }

    // check the zeros
    assertEquals(expectedZeroCount, acutalZeros);
  }

  /**
   * Tests the image compression functionality with a 20% compression percentage.
   * Ensures that the compressed image has the same dimensions as the original
   * and that the pixel values are modified according to the compression percentage.
   */
  @Test
  public void testCompressImageWith20Percent() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String compressedImageName = "compressedImage20";
    String compressionPercentage = "20";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.compressImage(compressionPercentage, imageName, compressedImageName);

    ImagePixel[][] compressedImage = matrixImage.saveImage(compressedImageName);

    // Convert the compressed image to a 2D array
    int height = compressedImage.length;
    int width = compressedImage[0].length;
    double[][] redChannel = new double[height][width];
    double[][] greenChannel = new double[height][width];
    double[][] blueChannel = new double[height][width];

    for (int i = 0; i < compressedImage.length; i++) {
      for (int j = 0; j < compressedImage[0].length; j++) {
        redChannel[i][j] = compressedImage[i][j].getRed();
        greenChannel[i][j] = compressedImage[i][j].getGreen();
        blueChannel[i][j] = compressedImage[i][j].getBlue();
      }
    }

    haar2D(redChannel, compressedImage.length);
    haar2D(greenChannel, compressedImage.length);
    haar2D(blueChannel, compressedImage.length);

    applyThreshold(redChannel, Integer.parseInt(compressionPercentage));
    applyThreshold(greenChannel, Integer.parseInt(compressionPercentage));
    applyThreshold(blueChannel, Integer.parseInt(compressionPercentage));

    assertNotNull(compressedImage);
    assertEquals(imageMatrix.length, compressedImage.length);
    assertEquals(imageMatrix[0].length, compressedImage[0].length);

    int expectedZeroCount = imageMatrix.length * imageMatrix[0].length
            * Integer.parseInt(compressionPercentage) / 100;
    int actualZeroCount = 0;

    for (int i = 0; i < redChannel.length; i++) {
      for (int j = 0; j < redChannel[0].length; j++) {
        if (Math.abs(redChannel[i][j] + greenChannel[i][j] + blueChannel[i][j]) == 0) {
          actualZeroCount++;
        }
      }
    }

    assertEquals(expectedZeroCount, actualZeroCount);
  }

  /**
   * Tests the image compression functionality with a 50% compression percentage.
   * Ensures that the compressed image has the same dimensions as the original
   * and that the pixel values are modified according to the compression percentage.
   */
  @Test
  public void testCompressImageWith50Percent() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String compressedImageName = "compressedImage50";
    String compressionPercentage = "50";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.compressImage(compressionPercentage, imageName, compressedImageName);

    ImagePixel[][] compressedImage = matrixImage.saveImage(compressedImageName);

    // Convert the compressed image to a 2D array
    int height = compressedImage.length;
    int width = compressedImage[0].length;
    double[][] redChannel = new double[height][width];
    double[][] greenChannel = new double[height][width];
    double[][] blueChannel = new double[height][width];

    for (int i = 0; i < compressedImage.length; i++) {
      for (int j = 0; j < compressedImage[0].length; j++) {
        redChannel[i][j] = compressedImage[i][j].getRed();
        greenChannel[i][j] = compressedImage[i][j].getGreen();
        blueChannel[i][j] = compressedImage[i][j].getBlue();
      }
    }

    haar2D(redChannel, compressedImage.length);
    haar2D(greenChannel, compressedImage.length);
    haar2D(blueChannel, compressedImage.length);

    applyThreshold(redChannel, Integer.parseInt(compressionPercentage));
    applyThreshold(greenChannel, Integer.parseInt(compressionPercentage));
    applyThreshold(blueChannel, Integer.parseInt(compressionPercentage));

    assertNotNull(compressedImage);
    assertEquals(imageMatrix.length, compressedImage.length);
    assertEquals(imageMatrix[0].length, compressedImage[0].length);

    int expectedZeroCount = imageMatrix.length * imageMatrix[0].length
            * Integer.parseInt(compressionPercentage) / 100;
    int actualZeroCount = 0;

    for (int i = 0; i < redChannel.length; i++) {
      for (int j = 0; j < redChannel[0].length; j++) {
        if (Math.abs(redChannel[i][j] + greenChannel[i][j] + blueChannel[i][j]) == 0) {
          actualZeroCount++;
        }
      }
    }

    assertEquals(expectedZeroCount, actualZeroCount);
  }

  /**
   * Tests the image compression functionality with a 90% compression percentage.
   * Ensures that the compressed image has the same dimensions as the original
   * and that the pixel values are modified according to the compression percentage.
   */
  @Test
  public void testCompressImageWith90Percent() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String compressedImageName = "compressedImage90";
    String compressionPercentage = "94";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.compressImage(compressionPercentage, imageName, compressedImageName);

    ImagePixel[][] compressedImage = matrixImage.saveImage(compressedImageName);

    // Convert the compressed image to a 2D array
    int height = compressedImage.length;
    int width = compressedImage[0].length;
    double[][] redChannel = new double[height][width];
    double[][] greenChannel = new double[height][width];
    double[][] blueChannel = new double[height][width];

    for (int i = 0; i < compressedImage.length; i++) {
      for (int j = 0; j < compressedImage[0].length; j++) {
        redChannel[i][j] = compressedImage[i][j].getRed();
        greenChannel[i][j] = compressedImage[i][j].getGreen();
        blueChannel[i][j] = compressedImage[i][j].getBlue();
      }
    }

    haar2D(redChannel, compressedImage.length);
    haar2D(greenChannel, compressedImage.length);
    haar2D(blueChannel, compressedImage.length);

    applyThreshold(redChannel, Integer.parseInt(compressionPercentage));
    applyThreshold(greenChannel, Integer.parseInt(compressionPercentage));
    applyThreshold(blueChannel, Integer.parseInt(compressionPercentage));

    assertNotNull(compressedImage);
    assertEquals(imageMatrix.length, compressedImage.length);
    assertEquals(imageMatrix[0].length, compressedImage[0].length);

    int expectedZeroCount = imageMatrix.length * imageMatrix[0].length
            * Integer.parseInt(compressionPercentage) / 100;
    int actualZeroCount = 0;

    for (int i = 0; i < redChannel.length; i++) {
      for (int j = 0; j < redChannel[0].length; j++) {
        if (Math.abs(redChannel[i][j] + greenChannel[i][j] + blueChannel[i][j]) == 0) {
          actualZeroCount++;
        }
      }
    }

    assertEquals(expectedZeroCount, actualZeroCount);
  }

  /**
   * Tests multiple compressions on the same image.
   * Ensures that the final compressed image has the same dimensions as the original
   * and that the pixel values are modified according to the compression percentages.
   */
  @Test
  public void testMultipleCompressionsOnSameImage() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String compressedImageName20 = "compressedImage20";
    String compressedImageName50 = "compressedImage50";
    String compressedImageName90 = "compressedImage90";

    matrixImage.loadImage(imageMatrix, imageName);

    // Apply 20% compression
    matrixImage.compressImage("20", imageName, compressedImageName20);
    ImagePixel[][] compressedImage20 = matrixImage.saveImage(compressedImageName20);
    assertNotNull(compressedImage20);

    // Apply 50% compression on the 20% compressed image
    matrixImage.compressImage("50", compressedImageName20
            , compressedImageName50);
    ImagePixel[][] compressedImage50 = matrixImage.saveImage(compressedImageName50);
    assertNotNull(compressedImage50);

    // Apply 90% compression on the 50% compressed image
    matrixImage.compressImage("95", compressedImageName50
            , compressedImageName90);
    ImagePixel[][] compressedImage90 = matrixImage.saveImage(compressedImageName90);
    assertNotNull(compressedImage90);

    // Convert the final compressed image to a 2D array
    int height = compressedImage90.length;
    int width = compressedImage90[0].length;
    double[][] redChannel = new double[height][width];
    double[][] greenChannel = new double[height][width];
    double[][] blueChannel = new double[height][width];

    for (int i = 0; i < compressedImage90.length; i++) {
      for (int j = 0; j < compressedImage90[0].length; j++) {
        redChannel[i][j] = compressedImage90[i][j].getRed();
        greenChannel[i][j] = compressedImage90[i][j].getGreen();
        blueChannel[i][j] = compressedImage90[i][j].getBlue();
      }
    }

    haar2D(redChannel, compressedImage90.length);
    haar2D(greenChannel, compressedImage90.length);
    haar2D(blueChannel, compressedImage90.length);

    applyThreshold(redChannel, 95);
    applyThreshold(greenChannel, 95);
    applyThreshold(blueChannel, 95);

    int expectedZeroCount = imageMatrix.length * imageMatrix[0].length * 95 / 100;
    int actualZeroCount = 0;

    for (int i = 0; i < redChannel.length; i++) {
      for (int j = 0; j < redChannel[0].length; j++) {
        if (Math.abs(redChannel[i][j] + greenChannel[i][j] + blueChannel[i][j]) == 0) {
          actualZeroCount++;
        }
      }
    }

    assertEquals(expectedZeroCount, actualZeroCount);
  }

  /**
   * Test when compression value is below 0.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testCompressImageBelowZero() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String compressedImageName = "compressedImage";
    String compressionPercentage = "-10";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.compressImage(compressionPercentage, imageName, compressedImageName);
  }

  /**
   * Test when compression value is above 100.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testCompressImageAbove100() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String compressedImageName = "compressedImage";
    String compressionPercentage = "110";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.compressImage(compressionPercentage, imageName, compressedImageName);
  }
}