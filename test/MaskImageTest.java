import org.junit.Before;
import org.junit.Test;

import model.ImagePixel;
import model.MatrixImage;

import static org.junit.Assert.assertEquals;

/**
 * A JUnit test class for the MatrixImage class to test the
 * mask image functionality.
 */
public class MaskImageTest {
  private MatrixImage matrixImage;

  @Before
  public void setUp() {
    matrixImage = new MatrixImage();
  }

  /**
   * Tests the greyscale method with a mask.
   */
  @Test
  public void testGreyScaleWithMask() {
    // Load the source image
    int[][] sourceImage = {
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255}
    };
    matrixImage.loadImage(sourceImage, "sourceImage");

    // Load the mask image
    int[][] maskImage = {
            {0, 0, 0, 0},
            {0, 255, 255, 0},
            {0, 255, 255, 0},
            {0, 0, 0, 0}
    };
    matrixImage.loadImage(maskImage, "maskImage");

    // Apply the blur function with the mask
    matrixImage.greyscale("sourceImage", "maskImage",
            "blurredImage", null);

    // Get the resulting image
    ImagePixel[][] result = matrixImage.saveImage("blurredImage");

    // Define the expected result
    int[][] expectedResult = {
            {87, 87, 87, 87},
            {87, 255, 255, 87},
            {87, 255, 255, 87},
            {87, 87, 87, 87}
    };

    // Verify the result
    for (int i = 0; i < result.length; i++) {
      for (int j = 0; j < result[0].length; j++) {
        assertEquals(expectedResult[i][j], result[i][j].getRed() + result[i][j].getGreen()
                + result[i][j].getBlue());
      }
      System.out.println();
    }
  }

  @Test
  public void testSharpenWithMask() {
    // Load the source image
    int[][] sourceImage = {
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255}
    };
    matrixImage.loadImage(sourceImage, "sourceImage");

    // Load the mask image
    int[][] maskImage = {
            {0, 0, 0, 0},
            {0, 255, 255, 0},
            {0, 255, 255, 0},
            {0, 0, 0, 0}
    };
    matrixImage.loadImage(maskImage, "maskImage");

    // Apply the sharpen function with the mask
    matrixImage.sharpen("sourceImage", "maskImage",
            "sharpenedImage", null);

    // Get the resulting image
    ImagePixel[][] result = matrixImage.saveImage("sharpenedImage");

    // Define the expected result
    int[][] expectedResult = {
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255}
    };

    // Verify the result
    for (int i = 0; i < result.length; i++) {
      for (int j = 0; j < result[0].length; j++) {
        assertEquals(expectedResult[i][j], result[i][j].getRed() + result[i][j].getGreen()
                + result[i][j].getBlue());
      }
    }
  }

  @Test
  public void testSepiaWithMask() {
    // Load the source image
    int[][] sourceImage = {
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255}
    };
    matrixImage.loadImage(sourceImage, "sourceImage");

    // Load the mask image
    int[][] maskImage = {
            {0, 0, 0, 0},
            {0, 255, 255, 0},
            {0, 255, 255, 0},
            {0, 0, 0, 0}
    };
    matrixImage.loadImage(maskImage, "maskImage");

    // Apply the sepia function with the mask
    matrixImage.sepia("sourceImage", "maskImage",
            "sepiaImage", null);

    // Get the resulting image
    ImagePixel[][] result = matrixImage.saveImage("sepiaImage");

    // Define the expected result
    int[][] expectedResult = {
            {123, 123, 123, 123},
            {123, 255, 255, 123},
            {123, 255, 255, 123},
            {123, 123, 123, 123}
    };

    // Verify the result
    for (int i = 0; i < result.length; i++) {
      for (int j = 0; j < result[0].length; j++) {
        assertEquals(expectedResult[i][j], result[i][j].getRed() + result[i][j].getGreen()
                + result[i][j].getBlue());
      }
      System.out.println();
    }
  }

  @Test
  public void testBlurWithMask() {
    // Load the source image
    int[][] sourceImage = {
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255},
            {255, 255, 255, 255}
    };
    matrixImage.loadImage(sourceImage, "sourceImage");

    // Load the mask image
    int[][] maskImage = {
            {0, 0, 0, 0},
            {0, 255, 255, 0},
            {0, 255, 255, 0},
            {0, 0, 0, 0}
    };
    matrixImage.loadImage(maskImage, "maskImage");

    // Apply the blur function with the mask
    matrixImage.blur("sourceImage", "maskImage",
            "blurredImage", null);

    // Get the resulting image
    ImagePixel[][] result = matrixImage.saveImage("blurredImage");

    // Define the expected result
    int[][] expectedResult = {
            {143, 191, 191, 143},
            {191, 255, 255, 191},
            {191, 255, 255, 191},
            {143, 191, 191, 143}
    };

    // Verify the result
    for (int i = 0; i < result.length; i++) {
      for (int j = 0; j < result[0].length; j++) {
        assertEquals(expectedResult[i][j], result[i][j].getRed() + result[i][j].getGreen()
                + result[i][j].getBlue());
      }
      System.out.println();
    }
  }
}