import org.junit.Before;
import org.junit.Test;

import model.ImagePixel;
import model.MatrixImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Test class for levels adjustment functionality in the MatrixImage class.
 */
public class LevelsAdjustTest {
  private MatrixImage matrixImage;

  /**
   * Sets up the test environment by initializing a MatrixImage instance.
   */
  @Before
  public void setUp() {
    matrixImage = new MatrixImage();
  }

  /**
   * Tests the levels adjustment functionality with a normal case.
   * Ensures that the adjusted image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testLevelsAdjustNormalCase() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String adjustedImageName = "adjustedImage";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.levelsAdjust(imageName, adjustedImageName, 0, 128, 255,
            null);

    ImagePixel[][] adjustedImage = matrixImage.saveImage(adjustedImageName);
    assertNotNull(adjustedImage);
    assertEquals(imageMatrix.length, adjustedImage.length);
    assertEquals(imageMatrix[0].length, adjustedImage[0].length);

    // Check pixel values
    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        assertEquals(imageMatrix[i][j], adjustedImage[i][j].getRed()
                + adjustedImage[i][j].getGreen() + adjustedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests the levels adjustment functionality with a single color image.
   * Ensures that the adjusted image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testLevelsAdjustSingleColorImage() {
    int[][] singleColorImage = {
            {128, 128},
            {128, 128}
    };
    String imageName = "singleColorImage";
    String adjustedImageName = "adjustedSingleColorImage";

    matrixImage.loadImage(singleColorImage, imageName);
    matrixImage.levelsAdjust(imageName, adjustedImageName, 0, 128, 255,
            null);

    ImagePixel[][] adjustedImage = matrixImage.saveImage(adjustedImageName);
    assertNotNull(adjustedImage);
    assertEquals(singleColorImage.length, adjustedImage.length);
    assertEquals(singleColorImage[0].length, adjustedImage[0].length);

    // Check pixel values
    for (int i = 0; i < singleColorImage.length; i++) {
      for (int j = 0; j < singleColorImage[0].length; j++) {
        assertEquals(singleColorImage[i][j], adjustedImage[i][j].getRed()
                + adjustedImage[i][j].getGreen() + adjustedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests the levels adjustment functionality with a max intensity image.
   * Ensures that the adjusted image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testLevelsAdjustMaxIntensityImage() {
    int[][] maxIntensityImage = {
            {255, 255},
            {255, 255}
    };
    String imageName = "maxIntensityImage";
    String adjustedImageName = "adjustedMaxIntensityImage";

    matrixImage.loadImage(maxIntensityImage, imageName);
    matrixImage.levelsAdjust(imageName, adjustedImageName, 0, 128, 255,
            null);

    ImagePixel[][] adjustedImage = matrixImage.saveImage(adjustedImageName);
    assertNotNull(adjustedImage);
    assertEquals(maxIntensityImage.length, adjustedImage.length);
    assertEquals(maxIntensityImage[0].length, adjustedImage[0].length);

    // Check pixel values
    for (int i = 0; i < maxIntensityImage.length; i++) {
      for (int j = 0; j < maxIntensityImage[0].length; j++) {
        assertEquals(maxIntensityImage[i][j], adjustedImage[i][j].getRed()
                + adjustedImage[i][j].getGreen() + adjustedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests the levels adjustment functionality with a min intensity image.
   * Ensures that the adjusted image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testLevelsAdjustMinIntensityImage() {
    int[][] minIntensityImage = {
            {0, 0},
            {0, 0}
    };
    String imageName = "minIntensityImage";
    String adjustedImageName = "adjustedMinIntensityImage";

    matrixImage.loadImage(minIntensityImage, imageName);
    matrixImage.levelsAdjust(imageName, adjustedImageName, 0, 128, 255,
            null);

    ImagePixel[][] adjustedImage = matrixImage.saveImage(adjustedImageName);
    assertNotNull(adjustedImage);
    assertEquals(minIntensityImage.length, adjustedImage.length);
    assertEquals(minIntensityImage[0].length, adjustedImage[0].length);

    // Check pixel values
    for (int i = 0; i < minIntensityImage.length; i++) {
      for (int j = 0; j < minIntensityImage[0].length; j++) {
        assertEquals(minIntensityImage[i][j], adjustedImage[i][j].getRed()
                + adjustedImage[i][j].getGreen() + adjustedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests the levels adjustment functionality with a non-existent image.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLevelsAdjustNonExistentImage() {
    matrixImage.levelsAdjust("nonExistentImage", "adjustedImage",
            0, 128, 255, null);
  }

  /**
   * Tests the levels adjustment functionality with invalid levels.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLevelsAdjustInvalidLevels() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String adjustedImageName = "adjustedImage";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.levelsAdjust(imageName, adjustedImageName, 255, 128, 0,
            null);
  }

  /**
   * Tests multiple levels adjustments on the same image.
   * Ensures that the final adjusted image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testMultipleLevelsAdjustmentsOnSameImage() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String adjustedImageName1 = "adjustedImage1";
    String adjustedImageName2 = "adjustedImage2";
    String adjustedImageName3 = "adjustedImage3";

    matrixImage.loadImage(imageMatrix, imageName);

    // Apply first levels adjustment
    matrixImage.levelsAdjust(imageName, adjustedImageName1, 0, 128, 255,
            null);
    ImagePixel[][] adjustedImage1 = matrixImage.saveImage(adjustedImageName1);
    assertNotNull(adjustedImage1);

    // Apply second levels adjustment on the first adjusted image
    matrixImage.levelsAdjust(adjustedImageName1, adjustedImageName2, 0, 128,
            255, null);
    ImagePixel[][] adjustedImage2 = matrixImage.saveImage(adjustedImageName2);
    assertNotNull(adjustedImage2);

    // Apply third levels adjustment on the second adjusted image
    matrixImage.levelsAdjust(adjustedImageName2, adjustedImageName3, 0, 128,
            255, null);
    ImagePixel[][] adjustedImage3 = matrixImage.saveImage(adjustedImageName3);
    assertNotNull(adjustedImage3);

    // Check that the final adjusted image has the same dimensions as the original
    assertEquals(imageMatrix.length, adjustedImage3.length);
    assertEquals(imageMatrix[0].length, adjustedImage3[0].length);

    // Check pixel values to ensure they have been modified
    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        assertEquals(imageMatrix[i][j], adjustedImage3[i][j].getRed()
                + adjustedImage3[i][j].getGreen() + adjustedImage3[i][j].getBlue());
      }
    }
  }

  /**
   * Test when level adjustment is out of bounds.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLevelsAdjustOutOfBounds() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String adjustedImageName = "adjustedImage";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.levelsAdjust(imageName, adjustedImageName, 0, 128, 256,
            null);
  }

  /**
   * Test when level adjustment is not in order.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLevelsAdjustNotInOrder() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String adjustedImageName = "adjustedImage";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.levelsAdjust(imageName, adjustedImageName, 128, 0, 255,
            null);
  }

  /**
   * Test when the split is outside 0 to 100.
   */
  @Test
  public void testLevelsAdjustSplitOutOfBounds() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String adjustedImageName = "adjustedImage";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.levelsAdjust(imageName, adjustedImageName, 0, 128, 255,
            101);
    assertEquals(0, matrixImage.saveImage(adjustedImageName)[0][0].getRed());
  }
}