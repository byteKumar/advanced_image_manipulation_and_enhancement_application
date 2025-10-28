import org.junit.Before;
import org.junit.Test;

import model.ImagePixel;
import model.MatrixImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Test class for color correction functionality in the MatrixImage class.
 */
public class ColorCorrectTest {
  private MatrixImage matrixImage;

  /**
   * Sets up the test environment by initializing a MatrixImage instance.
   */
  @Before
  public void setUp() {
    matrixImage = new MatrixImage();
  }

  /**
   * Tests the color correction functionality with a normal case.
   * Ensures that the corrected image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testColorCorrectNormalCase() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 5, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String correctedImageName = "correctedImage";

    matrixImage.loadImage(imageMatrix, imageName);
    matrixImage.colorCorrect(imageName, correctedImageName, null);

    ImagePixel[][] correctedImage = matrixImage.saveImage(correctedImageName);
    assertNotNull(correctedImage);
    assertEquals(imageMatrix.length, correctedImage.length);
    assertEquals(imageMatrix[0].length, correctedImage[0].length);

    //print the color corrected image
    for (int i = 0; i < correctedImage.length; i++) {
      for (int j = 0; j < correctedImage[0].length; j++) {
        System.out.print(correctedImage[i][j].getRed() + correctedImage[i][j].getBlue()
                + correctedImage[i][j].getGreen() + " ");
      }
      System.out.println();
    }

    // Check pixel values
    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        assertNotEquals(imageMatrix[i][j], correctedImage[i][j].getRed()
                + correctedImage[i][j].getGreen() + correctedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests the color correction functionality with a single color image.
   * Ensures that the corrected image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testColorCorrectSingleColorImage() {
    int[][] singleColorImage = {
            {128, 128},
            {128, 128}
    };
    String imageName = "singleColorImage";
    String correctedImageName = "correctedSingleColorImage";

    matrixImage.loadImage(singleColorImage, imageName);
    matrixImage.colorCorrect(imageName, correctedImageName, null);

    ImagePixel[][] correctedImage = matrixImage.saveImage(correctedImageName);
    assertNotNull(correctedImage);
    assertEquals(singleColorImage.length, correctedImage.length);
    assertEquals(singleColorImage[0].length, correctedImage[0].length);

    // Check pixel values
    for (int i = 0; i < singleColorImage.length; i++) {
      for (int j = 0; j < singleColorImage[0].length; j++) {
        assertNotEquals(singleColorImage[i][j], correctedImage[i][j].getRed());
        assertNotEquals(singleColorImage[i][j], correctedImage[i][j].getGreen());
        assertNotEquals(singleColorImage[i][j], correctedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests the color correction functionality with a max intensity image.
   * Ensures that the corrected image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testColorCorrectMaxIntensityImage() {
    int[][] maxIntensityImage = {
            {255, 255},
            {255, 255}
    };
    String imageName = "maxIntensityImage";
    String correctedImageName = "correctedMaxIntensityImage";

    matrixImage.loadImage(maxIntensityImage, imageName);
    matrixImage.colorCorrect(imageName, correctedImageName, null);

    ImagePixel[][] correctedImage = matrixImage.saveImage(correctedImageName);
    assertNotNull(correctedImage);
    assertEquals(maxIntensityImage.length, correctedImage.length);
    assertEquals(maxIntensityImage[0].length, correctedImage[0].length);

    // Check pixel values
    for (int i = 0; i < maxIntensityImage.length; i++) {
      for (int j = 0; j < maxIntensityImage[0].length; j++) {
        assertNotEquals(maxIntensityImage[i][j], correctedImage[i][j].getRed());
        assertNotEquals(maxIntensityImage[i][j], correctedImage[i][j].getGreen());
        assertNotEquals(maxIntensityImage[i][j], correctedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests the color correction functionality with a non-existent image.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testColorCorrectNonExistentImage() {
    matrixImage.colorCorrect("nonExistentImage", "correctedImage",
            null);
  }

  /**
   * Tests multiple color corrections on the same image.
   * Ensures that the final corrected image has the same dimensions as the original
   * and that the pixel values are modified.
   */
  @Test
  public void testMultipleColorCorrectionsOnSameImage() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String correctedImageName1 = "correctedImage1";
    String correctedImageName2 = "correctedImage2";
    String correctedImageName3 = "correctedImage3";

    matrixImage.loadImage(imageMatrix, imageName);

    // Apply first color correction
    matrixImage.colorCorrect(imageName, correctedImageName1, null);
    ImagePixel[][] correctedImage1 = matrixImage.saveImage(correctedImageName1);
    assertNotNull(correctedImage1);

    // Apply second color correction on the first corrected image
    matrixImage.colorCorrect(correctedImageName1, correctedImageName2, null);
    ImagePixel[][] correctedImage2 = matrixImage.saveImage(correctedImageName2);
    assertNotNull(correctedImage2);

    // Apply third color correction on the second corrected image
    matrixImage.colorCorrect(correctedImageName2, correctedImageName3, null);
    ImagePixel[][] correctedImage3 = matrixImage.saveImage(correctedImageName3);
    assertNotNull(correctedImage3);

    // Check that the final corrected image has the same dimensions as the original
    assertEquals(imageMatrix.length, correctedImage3.length);
    assertEquals(imageMatrix[0].length, correctedImage3[0].length);

    // Check pixel values to ensure they have been modified
    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        assertNotEquals(imageMatrix[i][j], correctedImage3[i][j].getRed()
                + correctedImage3[i][j].getGreen() + correctedImage3[i][j].getBlue());
      }
    }
  }
}