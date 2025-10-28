import org.junit.Before;
import org.junit.Test;

import model.ImagePixel;
import model.MatrixImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * This class contains unit tests for the MatixImage class.
 */
public class MatrixImageTest {
  private MatrixImage matrixImage;

  /**
   * Sets up the test environment by initializing the MatixImage object.
   */
  @Before
  public void setUp() {
    matrixImage = new MatrixImage();
  }

  /**
   * Test for loading two images with the same name.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testDuplicateImageLoading() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.loadImage(imageMatrix, "testImage");
  }

  /**
   * Tests loading a null image.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLoadNullImage() {
    matrixImage.loadImage(null,
            "testImage");
  }

  /**
   * Tests loading an empty image.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLoadEmptyImage() {
    int[][] imageMatrix = {};
    matrixImage.loadImage(imageMatrix, "testImage");
    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);
    assertEquals(0, loadedImage.length);
  }

  /**
   * Test if the image name is empty.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testEmptyImageName() {
    int[][] imageMatrix = {
            {255, 128},
            {64, 32}
    };
    matrixImage.loadImage(imageMatrix, "");
  }

  /**
   * Tests loading an image with boundary values.
   */
  @Test
  public void testBoundaryValues() {
    int[][] imageMatrix = {
            {0, 255},
            {255, 0}
    };
    matrixImage.loadImage(imageMatrix, "testImage");

    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);
    assertEquals(0, loadedImage[0][0].getRed()
            + loadedImage[0][0].getGreen() + loadedImage[0][0].getBlue());
    assertEquals(255, loadedImage[0][1].getRed()
            + loadedImage[0][1].getGreen() + loadedImage[0][1].getBlue());
    assertEquals(255, loadedImage[1][0].getRed()
            + loadedImage[1][0].getGreen() + loadedImage[1][0].getBlue());
    assertEquals(0, loadedImage[1][1].getRed()
            + loadedImage[1][1].getGreen() + loadedImage[1][1].getBlue());
  }

  /**
   * Tests loading a large image.
   */
  @Test
  public void testLargeImage() {
    int size = 1000;
    int[][] imageMatrix = new int[size][size];
    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        imageMatrix[i][j] = (i + j) % 256;
      }
    }
    matrixImage.loadImage(imageMatrix, "testImage");
    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);
    assertEquals(size, loadedImage.length);
    assertEquals(size, loadedImage[0].length);
  }

  /**
   * Tests loading an image and verifying its pixel values.
   */
  @Test
  public void testLoadImage() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");

    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);
    assertEquals(255, loadedImage[0][0].getRed()
            + loadedImage[0][0].getGreen() + loadedImage[0][0].getBlue());
    assertEquals(128, loadedImage[0][1].getRed()
            + loadedImage[0][1].getGreen() + loadedImage[0][1].getBlue());
    assertEquals(64, loadedImage[0][2].getRed()
            + loadedImage[0][2].getGreen() + loadedImage[0][2].getBlue());
    assertEquals(32, loadedImage[1][0].getRed()
            + loadedImage[1][0].getGreen() + loadedImage[1][0].getBlue());
    assertEquals(16, loadedImage[1][1].getRed()
            + loadedImage[1][1].getGreen() + loadedImage[1][1].getBlue());
    assertEquals(8, loadedImage[1][2].getRed()
            + loadedImage[1][2].getGreen() + loadedImage[1][2].getBlue());
  }

  /**
   * Tests loading an image with non-rectangular matrix.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLoadNonRectangularMatrix() {
    int[][] imageMatrix = {
            {255, 128},
            {64}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
  }

  /**
   * Tests loading an image with negative pixel values.
   */
  @Test
  public void testLoadNegativePixelValues() {
    int[][] imageMatrix = {
            {-1, -128},
            {64, 32}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);
  }

  /**
   * Test loading an image with all negative pixel values.
   */
  @Test
  public void testLoadAllNegativePixelValues() {
    int[][] imageMatrix = {
            {-1, -128},
            {-64, -32}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);
  }

  /**
   * Tests loading an image with pixel values exceeding maximum intensity.
   */
  @Test
  public void testLoadExceedingMaxIntensity() {
    int[][] imageMatrix = {
            {256, 128},
            {64, 32}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);
  }

  /**
   * Test the matrix of an image after saving it.
   */
  @Test
  public void testImageMatrixOnSave() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");

    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);

    for (int i = 0; i < loadedImage.length; i++) {

      for (int j = 0; j < loadedImage[0].length; j++) {

        assertEquals(imageMatrix[i][j], loadedImage[i][j].getRed()
                + loadedImage[i][j].getGreen()
                + loadedImage[i][j].getBlue());

      }

    }
  }

  /**
   * Tests saving an image with an invalid image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testInvalidSaveImage() {
    matrixImage.saveImage("invalidImageName");
  }

  /**
   * Tests saving an image with a null image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testNullSaveImage() {
    matrixImage.saveImage(null);
  }

  /**
   * Tests saving an image with a valid image name.
   */
  @Test
  public void testSaveImage() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");

    ImagePixel[][] loadedImage = matrixImage.saveImage("testImage");
    assertNotNull(loadedImage);
  }


  /**
   * Tests applying the red component to an image.
   */
  @Test
  public void testApplyRedComponent() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");

    matrixImage.applyRedComponent("testImage", null, "redImage");

    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    assertNotNull(redImage);

    for (int i = 0; i < redImage.length; i++) {

      for (int j = 0; j < redImage[0].length; j++) {

        assertEquals(redImage[i][j].getRed(), redImage[i][j].getGreen());
        assertEquals(redImage[i][j].getRed(), redImage[i][j].getBlue());

      }

    }
  }

  /**
   * Tests applying the red component to a non-existent image.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testApplyRedComponentNonExistentImage() {
    matrixImage.applyRedComponent("nonExistentImage", null, "redImage");
  }

  /**
   * Tests applying the red component with a null image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testApplyRedComponentNullImageName() {
    matrixImage.applyRedComponent(null , null, "redImage");
  }

  /**
   * Tests applying the red component with an empty image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testApplyRedComponentEmptyImageName() {
    matrixImage.applyRedComponent("", null, "redImage");
  }

  /**
   * Tests applying the red component to an image with all zero pixel values.
   */
  @Test
  public void testApplyRedComponentAllZeroPixelValues() {
    int[][] imageMatrix = {
            {0, 0, 0},
            {0, 0, 0}
    };
    matrixImage.loadImage(imageMatrix, "testImage");

    matrixImage.applyRedComponent("testImage", null, "redImage");

    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    assertNotNull(redImage);

    for (int i = 0; i < redImage.length; i++) {
      for (int j = 0; j < redImage[0].length; j++) {
        assertEquals(0, redImage[i][j].getRed());
        assertEquals(0, redImage[i][j].getGreen());
        assertEquals(0, redImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests applying the red component to an image with maximum intensity values.
   */
  @Test
  public void testApplyRedComponentMaxIntensityValues() {
    int[][] imageMatrix = {
            {255, 255, 255},
            {255, 255, 255}
    };
    matrixImage.loadImage(imageMatrix, "testImage");

    matrixImage.applyRedComponent("testImage", null, "redImage");

    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    ImagePixel[][] imageMatrixPixel = matrixImage.saveImage("testImage");
    assertNotNull(redImage);

    for (int i = 0; i < redImage.length; i++) {
      for (int j = 0; j < redImage[0].length; j++) {
        assertEquals(imageMatrixPixel[i][j].getRed(), redImage[i][j].getRed());
        assertEquals(imageMatrixPixel[i][j].getRed(), redImage[i][j].getGreen());
        assertEquals(imageMatrixPixel[i][j].getRed(), redImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests flipping an image horizontally.
   */
  @Test
  public void testFlipHorizontal() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.flipHorizontal("testImage", "flippedImage");

    ImagePixel[][] flippedImage = matrixImage.saveImage("flippedImage");
    assertNotNull(flippedImage);
    assertEquals(32, flippedImage[0][0].getRed()
            + flippedImage[0][0].getGreen() + flippedImage[0][0].getBlue());
    assertEquals(16, flippedImage[0][1].getRed()
            + flippedImage[0][1].getGreen() + flippedImage[0][1].getBlue());
    assertEquals(8, flippedImage[0][2].getRed()
            + flippedImage[0][2].getGreen() + flippedImage[0][2].getBlue());
  }

  /**
   * Tests flipping a single pixel image.
   */
  @Test
  public void testFlipHorizontalSinglePixel() {
    int[][] imageMatrix = {
            {255}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.flipHorizontal("testImage", "flippedImage");

    ImagePixel[][] flippedImage = matrixImage.saveImage("flippedImage");
    assertNotNull(flippedImage);
    assertEquals(255, flippedImage[0][0].getRed()
            + flippedImage[0][0].getGreen() + flippedImage[0][0].getBlue());
  }

  /**
   * Tests flipping an image vertically.
   */
  @Test
  public void testFlipVertical() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.flipVertical("testImage", "flippedImage");

    ImagePixel[][] flippedImage = matrixImage.saveImage("flippedImage");
    assertNotNull(flippedImage);
    assertEquals(64, flippedImage[0][0].getRed()
            + flippedImage[0][0].getGreen() + flippedImage[0][0].getBlue());
    assertEquals(128, flippedImage[0][1].getRed()
            + flippedImage[0][1].getGreen() + flippedImage[0][1].getBlue());
    assertEquals(255, flippedImage[0][2].getRed()
            + flippedImage[0][2].getGreen() + flippedImage[0][2].getBlue());
  }

  /**
   * Tests flipping a non-square image.
   */
  @Test
  public void testFlipHorizontalNonSquare() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.flipHorizontal("testImage", "flippedImage");

    ImagePixel[][] flippedImage = matrixImage.saveImage("flippedImage");
    assertNotNull(flippedImage);
    assertEquals(32, flippedImage[0][0].getRed()
            + flippedImage[0][0].getGreen() + flippedImage[0][0].getBlue());
    assertEquals(16, flippedImage[0][1].getRed()
            + flippedImage[0][1].getGreen() + flippedImage[0][1].getBlue());
    assertEquals(8, flippedImage[0][2].getRed()
            + flippedImage[0][2].getGreen() + flippedImage[0][2].getBlue());
    assertEquals(255, flippedImage[1][0].getRed()
            + flippedImage[1][0].getGreen() + flippedImage[1][0].getBlue());
    assertEquals(128, flippedImage[1][1].getRed()
            + flippedImage[1][1].getGreen() + flippedImage[1][1].getBlue());
    assertEquals(64, flippedImage[1][2].getRed()
            + flippedImage[1][2].getGreen() + flippedImage[1][2].getBlue());
  }


  /**
   * Tests flipping an image with all zero pixel values.
   */
  @Test
  public void testFlipHorizontalAllZeroPixelValues() {
    int[][] imageMatrix = {
            {0, 0, 0},
            {0, 0, 0}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.flipHorizontal("testImage", "flippedImage");

    ImagePixel[][] flippedImage = matrixImage.saveImage("flippedImage");
    assertNotNull(flippedImage);

    for (int i = 0; i < flippedImage.length; i++) {
      for (int j = 0; j < flippedImage[0].length; j++) {
        assertEquals(0, flippedImage[i][j].getRed());
        assertEquals(0, flippedImage[i][j].getGreen());
        assertEquals(0, flippedImage[i][j].getBlue());
      }
    }
  }


  /**
   * Tests flipping an image with maximum intensity values.
   */
  @Test
  public void testFlipHorizontalMaxIntensityValues() {
    int[][] imageMatrix = {
            {255, 255, 255},
            {255, 255, 255}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.flipHorizontal("testImage", "flippedImage");

    ImagePixel[][] flippedImage = matrixImage.saveImage("flippedImage");
    assertNotNull(flippedImage);

    for (int i = 0; i < flippedImage.length; i++) {
      for (int j = 0; j < flippedImage[0].length; j++) {
        assertEquals(255, flippedImage[i][j].getRed()
                + flippedImage[i][j].getGreen()
                + flippedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests adjusting the brightness of an image with a positive value.
   */
  @Test
  public void testPositiveBrightness() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.adjustBrightness("testImage", "brightImage", 10);

    ImagePixel[][] brightImage = matrixImage.saveImage("brightImage");

    ImagePixel[][] imageMatrixPixel = matrixImage.saveImage("testImage");

    assertNotNull(brightImage);
    assertEquals(Math.min(imageMatrixPixel[0][0].getRed() + 10, 255)
                    + Math.min(imageMatrixPixel[0][0].getGreen() + 10, 255)
                    + Math.min(imageMatrixPixel[0][0].getBlue() + 10, 255),
            brightImage[0][0].getRed()
                    + brightImage[0][0].getGreen() + brightImage[0][0].getBlue());
    assertEquals(Math.min(imageMatrixPixel[0][1].getRed() + 10, 255)
                    + Math.min(imageMatrixPixel[0][1].getGreen() + 10, 255)
                    + Math.min(imageMatrixPixel[0][1].getBlue() + 10, 255),
            brightImage[0][1].getRed()
                    + brightImage[0][1].getGreen() + brightImage[0][1].getBlue());
    assertEquals(Math.min(imageMatrixPixel[0][2].getRed() + 10, 255)
                    + Math.min(imageMatrixPixel[0][2].getGreen() + 10, 255)
                    + Math.min(imageMatrixPixel[0][2].getBlue() + 10, 255),
            brightImage[0][2].getRed() + brightImage[0][2].getGreen()
                    + brightImage[0][2].getBlue());
  }

  /**
   * Tests adjusting the brightness of an image with a negative value.
   */
  @Test
  public void testNegativeBrightness() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.adjustBrightness("testImage", "brightImage",
            -10);

    ImagePixel[][] brightImage = matrixImage.saveImage("brightImage");

    ImagePixel[][] imageMatrixPixel = matrixImage.saveImage("testImage");

    assertNotNull(brightImage);
    assertEquals(Math.max(imageMatrixPixel[0][0].getRed() - 10, 0)
                    + Math.max(imageMatrixPixel[0][0].getGreen() - 10, 0)
                    + Math.max(imageMatrixPixel[0][0].getBlue() - 10, 0),
            brightImage[0][0].getRed()
                    + brightImage[0][0].getGreen() + brightImage[0][0].getBlue());
    assertEquals(Math.max(imageMatrixPixel[0][1].getRed() - 10, 0)
                    + Math.max(imageMatrixPixel[0][1].getGreen() - 10, 0)
                    + Math.max(imageMatrixPixel[0][1].getBlue() - 10, 0),
            brightImage[0][1].getRed() + brightImage[0][1].getGreen()
                    + brightImage[0][1].getBlue());
    assertEquals(Math.max(imageMatrixPixel[0][2].getRed() - 10, 0)
                    + Math.max(imageMatrixPixel[0][2].getGreen() - 10, 0)
                    + Math.max(imageMatrixPixel[0][2].getBlue() - 10, 0),
            brightImage[0][2].getRed()
                    + brightImage[0][2].getGreen() + brightImage[0][2].getBlue());
  }

  /**
   * Tests brightening an image with zero brightness change.
   */
  @Test
  public void testZeroBrightnessChange() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.adjustBrightness("testImage",
            "brightImage", 0);

    ImagePixel[][] brightImage = matrixImage.saveImage("brightImage");
    ImagePixel[][] imageMatrixPixel = matrixImage.saveImage("testImage");

    assertNotNull(brightImage);
    for (int i = 0; i < brightImage.length; i++) {
      for (int j = 0; j < brightImage[0].length; j++) {
        assertEquals(imageMatrixPixel[i][j].getRed(), brightImage[i][j].getRed());
        assertEquals(imageMatrixPixel[i][j].getGreen(), brightImage[i][j].getGreen());
        assertEquals(imageMatrixPixel[i][j].getBlue(), brightImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests brightening an image with maximum positive brightness.
   */
  @Test
  public void testMaxPositiveBrightness() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.adjustBrightness("testImage",
            "brightImage", 1000);

    ImagePixel[][] brightImage = matrixImage.saveImage("brightImage");

    assertNotNull(brightImage);
    for (int i = 0; i < brightImage.length; i++) {
      for (int j = 0; j < brightImage[0].length; j++) {
        assertEquals(255, brightImage[i][j].getRed());
        assertEquals(255, brightImage[i][j].getGreen());
        assertEquals(255, brightImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests brightening an image with maximum negative brightness.
   */
  @Test
  public void testMaxNegativeBrightness() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.adjustBrightness("testImage",
            "brightImage", -255);

    ImagePixel[][] brightImage = matrixImage.saveImage("brightImage");

    assertNotNull(brightImage);
    for (int i = 0; i < brightImage.length; i++) {
      for (int j = 0; j < brightImage[0].length; j++) {
        assertEquals(0, brightImage[i][j].getRed());
        assertEquals(0, brightImage[i][j].getGreen());
        assertEquals(0, brightImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests brightening an image with mixed pixel values.
   */
  @Test
  public void testMixedPixelValuesBrightness() {
    int[][] imageMatrix = {
            {0, 128, 255},
            {64, 192, 32}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.adjustBrightness("testImage",
            "brightImage", 50);

    ImagePixel[][] brightImage = matrixImage.saveImage("brightImage");
    ImagePixel[][] imageMatrixPixel = matrixImage.saveImage("testImage");

    assertNotNull(brightImage);
    for (int i = 0; i < brightImage.length; i++) {
      for (int j = 0; j < brightImage[0].length; j++) {
        assertEquals(Math.min(imageMatrixPixel[i][j].getRed() + 50, 255),
                brightImage[i][j].getRed());
        assertEquals(Math.min(imageMatrixPixel[i][j].getGreen() + 50, 255),
                brightImage[i][j].getGreen());
        assertEquals(Math.min(imageMatrixPixel[i][j].getBlue() + 50, 255),
                brightImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests brightening a non-existent image.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testBrightenNonExistentImage() {
    matrixImage.adjustBrightness("nonExistentImage",
            "brightImage", 10);
  }

  /**
   * Tests brightening an image with a null image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testBrightenNullImageName() {
    matrixImage.adjustBrightness(null,
            "brightImage", 10);
  }

  /**
   * Tests brightening an image with an empty image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testBrightenEmptyImageName() {
    matrixImage.adjustBrightness("",
            "brightImage", 10);
  }

  /**
   * Tests splitting an image into its RGB components.
   */
  @Test
  public void testSplitRGB() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.splitRGB("testImage", "redImage",
            "greenImage", "blueImage");

    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    ImagePixel[][] greenImage = matrixImage.saveImage("greenImage");
    ImagePixel[][] blueImage = matrixImage.saveImage("blueImage");

    assertNotNull(redImage);
    assertNotNull(greenImage);
    assertNotNull(blueImage);

    // traverse the image and check the values for red component
    for (int i = 0; i < redImage.length; i++) {

      for (int j = 0; j < redImage[0].length; j++) {

        assertEquals(redImage[i][j].getRed(), redImage[i][j].getGreen());
        assertEquals(redImage[i][j].getRed(), redImage[i][j].getBlue());

      }

    }

    // traverse the image and check the values for green component
    for (int i = 0; i < greenImage.length; i++) {

      for (int j = 0; j < greenImage[0].length; j++) {

        assertEquals(greenImage[i][j].getGreen(), greenImage[i][j].getRed());
        assertEquals(greenImage[i][j].getGreen(), greenImage[i][j].getBlue());

      }
    }

    // traverse the image and check the values for blue component
    for (int i = 0; i < blueImage.length; i++) {

      for (int j = 0; j < blueImage[0].length; j++) {

        assertEquals(blueImage[i][j].getBlue(), blueImage[i][j].getGreen());
        assertEquals(blueImage[i][j].getBlue(), blueImage[i][j].getRed());

      }
    }
  }

  /**
   * Tests splitting an image with all zero pixel values.
   */
  @Test
  public void testSplitRGBAllZeroPixelValues() {
    int[][] imageMatrix = {
            {0, 0, 0},
            {0, 0, 0}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.splitRGB("testImage", "redImage",
            "greenImage", "blueImage");

    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    ImagePixel[][] greenImage = matrixImage.saveImage("greenImage");
    ImagePixel[][] blueImage = matrixImage.saveImage("blueImage");

    assertNotNull(redImage);
    assertNotNull(greenImage);
    assertNotNull(blueImage);

    for (int i = 0; i < redImage.length; i++) {
      for (int j = 0; j < redImage[0].length; j++) {
        assertEquals(0, redImage[i][j].getRed());
        assertEquals(0, greenImage[i][j].getGreen());
        assertEquals(0, blueImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests splitting an image with maximum intensity values.
   */
  @Test
  public void testSplitRGBMaxIntensityValues() {
    int[][] imageMatrix = {
            {255, 255, 255},
            {255, 255, 255}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.splitRGB("testImage", "redImage",
            "greenImage", "blueImage");

    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    ImagePixel[][] greenImage = matrixImage.saveImage("greenImage");
    ImagePixel[][] blueImage = matrixImage.saveImage("blueImage");
    ImagePixel[][] imageMatrixPixel = matrixImage.saveImage("testImage");

    assertNotNull(redImage);
    assertNotNull(greenImage);
    assertNotNull(blueImage);

    for (int i = 0; i < redImage.length; i++) {
      for (int j = 0; j < redImage[0].length; j++) {
        assertEquals(imageMatrixPixel[i][j].getRed(), redImage[i][j].getRed());
        assertEquals(imageMatrixPixel[i][j].getGreen(), greenImage[i][j].getGreen());
        assertEquals(imageMatrixPixel[i][j].getBlue(), blueImage[i][j].getBlue());
      }
    }
  }


  /**
   * Tests splitting a non-existent image.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testSplitRGBNonExistentImage() {
    matrixImage.splitRGB("nonExistentImage", "redImage",
            "greenImage", "blueImage");
  }

  /**
   * Tests splitting an image with a null image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testSplitRGBNullImageName() {
    matrixImage.splitRGB(null, "redImage",
            "greenImage", "blueImage");
  }

  /**
   * Tests splitting an image with an empty image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testSplitRGBEmptyImageName() {
    matrixImage.splitRGB("", "redImage",
            "greenImage", "blueImage");
  }

  /**
   * Tests splitting an image with mixed intensity values.
   */
  @Test
  public void testSplitRGBMixedIntensityValues() {
    int[][] imageMatrix = {
            {0, 128, 255},
            {64, 192, 32}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.splitRGB("testImage", "redImage",
            "greenImage", "blueImage");

    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    ImagePixel[][] greenImage = matrixImage.saveImage("greenImage");
    ImagePixel[][] blueImage = matrixImage.saveImage("blueImage");

    assertNotNull(redImage);
    assertNotNull(greenImage);
    assertNotNull(blueImage);

    for (int i = 0; i < redImage.length; i++) {
      for (int j = 0; j < redImage[0].length; j++) {
        assertEquals(redImage[i][j].getRed(), redImage[i][j].getGreen());
        assertEquals(redImage[i][j].getRed(), redImage[i][j].getBlue());
      }
    }

    for (int i = 0; i < greenImage.length; i++) {
      for (int j = 0; j < greenImage[0].length; j++) {
        assertEquals(greenImage[i][j].getGreen(), greenImage[i][j].getRed());
        assertEquals(greenImage[i][j].getGreen(), greenImage[i][j].getBlue());
      }
    }

    for (int i = 0; i < blueImage.length; i++) {
      for (int j = 0; j < blueImage[0].length; j++) {
        assertEquals(blueImage[i][j].getBlue(), blueImage[i][j].getGreen());
        assertEquals(blueImage[i][j].getBlue(), blueImage[i][j].getRed());
      }
    }
  }

  /**
   * Tests splitting a single pixel image.
   */
  @Test
  public void testSplitRGBSinglePixel() {
    int[][] imageMatrix = {
            {255}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.splitRGB("testImage", "redImage",
            "greenImage", "blueImage");

    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    ImagePixel[][] greenImage = matrixImage.saveImage("greenImage");
    ImagePixel[][] blueImage = matrixImage.saveImage("blueImage");
    ImagePixel[][] imageMatrixPixel = matrixImage.saveImage("testImage");

    assertNotNull(redImage);
    assertNotNull(greenImage);
    assertNotNull(blueImage);

    assertEquals(imageMatrixPixel[0][0].getRed(), redImage[0][0].getRed());
    assertEquals(imageMatrixPixel[0][0].getGreen(), greenImage[0][0].getGreen());
    assertEquals(imageMatrixPixel[0][0].getBlue(), blueImage[0][0].getBlue());
  }

  /**
   * Test RGB combined image.
   */
  @Test
  public void testRGBCombinedImage() {
    int[][] redImageMatrix = {
            {255, 0},
            {0, 255}
    };

    int[][] greenImageMatrix = {
            {0, 255},
            {255, 0}
    };

    int[][] blueImageMatrix = {
            {0, 0},
            {0, 0}
    };

    int[][] expectedImageMatrix = new int[2][2];


    matrixImage.loadImage(redImageMatrix, "redImage");
    matrixImage.loadImage(greenImageMatrix, "greenImage");
    matrixImage.loadImage(blueImageMatrix, "blueImage");

    matrixImage.combineRGB("redImage", "greenImage",
            "blueImage", "combinedImage");

    ImagePixel[][] combinedImage = matrixImage.saveImage("combinedImage");
    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    ImagePixel[][] greenImage = matrixImage.saveImage("greenImage");
    ImagePixel[][] blueImage = matrixImage.saveImage("blueImage");

    for (int i = 0; i < expectedImageMatrix.length; i++) {
      for (int j = 0; j < expectedImageMatrix[0].length; j++) {
        expectedImageMatrix[i][j] += redImage[i][j].getRed();
        expectedImageMatrix[i][j] += greenImage[i][j].getGreen();
        expectedImageMatrix[i][j] += blueImage[i][j].getBlue();
      }
    }

    assertNotNull(combinedImage);

    for (int i = 0; i < combinedImage.length; i++) {
      for (int j = 0; j < combinedImage[0].length; j++) {
        assertEquals(expectedImageMatrix[i][j], combinedImage[i][j].getRed()
                + combinedImage[i][j].getGreen()
                + combinedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests combining images with all zero pixel values.
   */
  @Test
  public void testCombineRGBAllZeroPixelValues() {
    int[][] redImageMatrix = {
            {0, 0},
            {0, 0}
    };

    int[][] greenImageMatrix = {
            {0, 0},
            {0, 0}
    };

    int[][] blueImageMatrix = {
            {0, 0},
            {0, 0}
    };

    matrixImage.loadImage(redImageMatrix, "redImage");
    matrixImage.loadImage(greenImageMatrix, "greenImage");
    matrixImage.loadImage(blueImageMatrix, "blueImage");

    matrixImage.combineRGB("redImage",
            "greenImage", "blueImage", "combinedImage");

    ImagePixel[][] combinedImage = matrixImage.saveImage("combinedImage");

    assertNotNull(combinedImage);
    for (int i = 0; i < combinedImage.length; i++) {
      for (int j = 0; j < combinedImage[0].length; j++) {
        assertEquals(0, combinedImage[i][j].getRed());
        assertEquals(0, combinedImage[i][j].getGreen());
        assertEquals(0, combinedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests combining images with maximum intensity values.
   */
  @Test
  public void testCombineRGBMaxIntensityValues() {
    int[][] redImageMatrix = {
            {255, 255},
            {255, 255}
    };

    int[][] greenImageMatrix = {
            {255, 255},
            {255, 255}
    };

    int[][] blueImageMatrix = {
            {255, 255},
            {255, 255}
    };


    matrixImage.loadImage(redImageMatrix, "redImage");
    matrixImage.loadImage(greenImageMatrix, "greenImage");
    matrixImage.loadImage(blueImageMatrix, "blueImage");

    matrixImage.combineRGB("redImage",
            "greenImage", "blueImage", "combinedImage");

    ImagePixel[][] combinedImage = matrixImage.saveImage("combinedImage");
    ImagePixel[][] redImage = matrixImage.saveImage("redImage");
    ImagePixel[][] greenImage = matrixImage.saveImage("greenImage");
    ImagePixel[][] blueImage = matrixImage.saveImage("blueImage");

    int[][] expectedImageMatrix = new int[2][2];

    for (int i = 0; i < expectedImageMatrix.length; i++) {
      for (int j = 0; j < expectedImageMatrix[0].length; j++) {
        expectedImageMatrix[i][j] += redImage[i][j].getRed();
        expectedImageMatrix[i][j] += greenImage[i][j].getGreen();
        expectedImageMatrix[i][j] += blueImage[i][j].getBlue();
      }
    }

    assertNotNull(combinedImage);

    for (int i = 0; i < combinedImage.length; i++) {
      for (int j = 0; j < combinedImage[0].length; j++) {
        assertEquals(expectedImageMatrix[i][j],
                combinedImage[i][j].getRed() + combinedImage[i][j].getGreen()
                        + combinedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests combining non-existent images.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testCombineRGBNonExistentImages() {
    matrixImage.combineRGB("nonExistentRedImage",
            "nonExistentGreenImage",
            "nonExistentBlueImage", "combinedImage");
  }

  /**
   * Tests combining images with null image names.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testCombineRGBNullImageNames() {
    matrixImage.combineRGB(null, null,
            null, "combinedImage");
  }

  /**
   * Tests combining images with empty image names.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testCombineRGBEmptyImageNames() {
    matrixImage.combineRGB("", "",
            "", "combinedImage");
  }

  /**
   * Tests applying the red component to an image with an invalid image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testInvalidImageName() {
    matrixImage.applyRedComponent("invalidImageName", null, "newImage");
  }

  /**
   * Tests applying the red component to an image with a null image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testNullImageName() {
    matrixImage.applyRedComponent(null, null,
            "newImage");
  }

  /**
   * Tests loading and verifying an image with maximum intensity values.
   */
  @Test
  public void testMaxIntensityValues() {
    int[][] imageMatrix = {
            {255, 255, 255},
            {255, 255, 255}
    };
    matrixImage.loadImage(imageMatrix, "maxIntensityImage");

    ImagePixel[][] loadedImage = matrixImage.saveImage("maxIntensityImage");
    assertNotNull(loadedImage);

    for (ImagePixel[] row : loadedImage) {

      for (ImagePixel pixel : row) {

        assertEquals(255, pixel.getRed() + pixel.getGreen() + pixel.getBlue());

      }

    }
  }

  /**
   * Tests loading and verifying an image with minimum intensity values.
   */
  @Test
  public void testMinIntensityValues() {
    int[][] imageMatrix = {
            {0, 0, 0},
            {0, 0, 0}
    };
    matrixImage.loadImage(imageMatrix, "minIntensityImage");

    ImagePixel[][] loadedImage = matrixImage.saveImage("minIntensityImage");
    assertNotNull(loadedImage);

    for (ImagePixel[] row : loadedImage) {

      for (ImagePixel pixel : row) {

        assertEquals(0, pixel.getRed());
        assertEquals(0, pixel.getGreen());
        assertEquals(0, pixel.getBlue());

      }

    }

  }

  /**
   * Test blur filter.
   */
  @Test
  public void testBlurFilter() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.blur("testImage", null, "blurredImage", null);

    ImagePixel[][] blurredImage = matrixImage.saveImage("blurredImage");

    assertNotNull(blurredImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    double[][] kernel = {
            {1 / 16.0, 1 / 8.0, 1 / 16.0},
            {1 / 8.0, 1 / 4.0, 1 / 8.0},
            {1 / 16.0, 1 / 8.0, 1 / 16.0}
    };

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        newPixels[i][j] = ImagePixel.applyKernel(imagePixels, i, j, kernel);
      }
    }

    for (int i = 0; i < blurredImage.length; i++) {
      for (int j = 0; j < blurredImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), blurredImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), blurredImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), blurredImage[i][j].getBlue());
      }
    }
  }

  /**
   * Test blur with all zero pixel values.
   */
  @Test
  public void testBlurWithAllZero() {
    int[][] imageMatrix = {
            {0, 0, 0},
            {0, 0, 0}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.blur("testImage", null, "blurredImage", null);

    ImagePixel[][] blurredImage = matrixImage.saveImage("blurredImage");

    assertNotNull(blurredImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    double[][] kernel = {
            {1 / 16.0, 1 / 8.0, 1 / 16.0},
            {1 / 8.0, 1 / 4.0, 1 / 8.0},
            {1 / 16.0, 1 / 8.0, 1 / 16.0}
    };

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        newPixels[i][j] = ImagePixel.applyKernel(imagePixels, i, j, kernel);
      }
    }

    for (int i = 0; i < blurredImage.length; i++) {
      for (int j = 0; j < blurredImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), blurredImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), blurredImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), blurredImage[i][j].getBlue());
      }
    }
  }

  /**
   * Test blur with all max value pixel values.
   */
  @Test
  public void testBlurWithAllMaxValue() {
    int[][] imageMatrix = {
            {255, 255, 255},
            {255, 255, 255}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.blur("testImage", null, "blurredImage", null);

    ImagePixel[][] blurredImage = matrixImage.saveImage("blurredImage");

    assertNotNull(blurredImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    double[][] kernel = {
            {1 / 16.0, 1 / 8.0, 1 / 16.0},
            {1 / 8.0, 1 / 4.0, 1 / 8.0},
            {1 / 16.0, 1 / 8.0, 1 / 16.0}
    };

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        newPixels[i][j] = ImagePixel.applyKernel(imagePixels, i, j, kernel);
      }
    }

    for (int i = 0; i < blurredImage.length; i++) {
      for (int j = 0; j < blurredImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), blurredImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), blurredImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), blurredImage[i][j].getBlue());
      }
    }
  }

  /**
   * Test sharpen filter.
   */
  @Test
  public void testSharpenFilter() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.sharpen("testImage", null, "sharpenedImage", null);

    ImagePixel[][] sharpenedImage = matrixImage.saveImage("sharpenedImage");

    assertNotNull(sharpenedImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    double[][] kernel = {
            {-1 / 8.0, -1 / 8.0, -1 / 8.0},
            {-1 / 8.0, 2.0, -1 / 8.0},
            {-1 / 8.0, -1 / 8.0, -1 / 8.0}
    };

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        newPixels[i][j] = ImagePixel.applyKernel(imagePixels, i, j, kernel);
      }
    }

    for (int i = 0; i < sharpenedImage.length; i++) {
      for (int j = 0; j < sharpenedImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), sharpenedImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), sharpenedImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), sharpenedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Test sharpen with all zero pixel values.
   */
  @Test
  public void testSharpenWithAllZero() {
    int[][] imageMatrix = {
            {0, 0, 0},
            {0, 0, 0}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.sharpen("testImage", null, "sharpenedImage", null);

    ImagePixel[][] sharpenedImage = matrixImage.saveImage("sharpenedImage");

    assertNotNull(sharpenedImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    double[][] kernel = {
            {-1 / 8.0, -1 / 8.0, -1 / 8.0},
            {-1 / 8.0, 2.0, -1 / 8.0},
            {-1 / 8.0, -1 / 8.0, -1 / 8.0}
    };

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        newPixels[i][j] = ImagePixel.applyKernel(imagePixels, i, j, kernel);
      }
    }

    for (int i = 0; i < sharpenedImage.length; i++) {
      for (int j = 0; j < sharpenedImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), sharpenedImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), sharpenedImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), sharpenedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Test sharpen with all max value pixel values.
   */
  @Test
  public void testSharpenWithAllMaxValue() {
    int[][] imageMatrix = {
            {255, 255, 255},
            {255, 255, 255}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.sharpen("testImage", null, "sharpenedImage", null);

    ImagePixel[][] sharpenedImage = matrixImage.saveImage("sharpenedImage");

    assertNotNull(sharpenedImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    double[][] kernel = {
            {-1 / 8.0, -1 / 8.0, -1 / 8.0},
            {-1 / 8.0, 2.0, -1 / 8.0},
            {-1 / 8.0, -1 / 8.0, -1 / 8.0}
    };

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        newPixels[i][j] = ImagePixel.applyKernel(imagePixels, i, j, kernel);
      }
    }

    for (int i = 0; i < sharpenedImage.length; i++) {
      for (int j = 0; j < sharpenedImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), sharpenedImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), sharpenedImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), sharpenedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Test sepia filter with mixed values.
   */
  @Test
  public void testSepiaFilter() {
    int[][] imageMatrix = {
            {255, 128, 64},
            {32, 16, 8}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.sepia("testImage", null, "sepiaImage", null);

    ImagePixel[][] sepiaImage = matrixImage.saveImage("sepiaImage");

    assertNotNull(sepiaImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        int red = imagePixels[i][j].getRed();
        int green = imagePixels[i][j].getGreen();
        int blue = imagePixels[i][j].getBlue();
        int newRed = Math.max(0, Math.min(255,
                (int) (0.393 * red + 0.769 * green + 0.189 * blue)));
        int newGreen = Math.max(0, Math.min(255,
                (int) (0.349 * red + 0.686 * green + 0.168 * blue)));
        int newBlue = Math.max(0, Math.min(255,
                (int) (0.272 * red + 0.534 * green + 0.131 * blue)));
        newPixels[i][j] = new ImagePixel(newRed, newGreen, newBlue);
      }
    }

    for (int i = 0; i < sepiaImage.length; i++) {
      for (int j = 0; j < sepiaImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), sepiaImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), sepiaImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), sepiaImage[i][j].getBlue());
      }
    }
  }

  /**
   * Test sepia filter with all zero pixel values.
   */
  @Test
  public void testSepiaWithAllZero() {
    int[][] imageMatrix = {
            {0, 0, 0},
            {0, 0, 0}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.sepia("testImage", null, "sepiaImage", null);

    ImagePixel[][] sepiaImage = matrixImage.saveImage("sepiaImage");

    assertNotNull(sepiaImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        int red = imagePixels[i][j].getRed();
        int green = imagePixels[i][j].getGreen();
        int blue = imagePixels[i][j].getBlue();
        int newRed = Math.max(0, Math.min(255,
                (int) (0.393 * red + 0.769 * green + 0.189 * blue)));
        int newGreen = Math.max(0, Math.min(255,
                (int) (0.349 * red + 0.686 * green + 0.168 * blue)));
        int newBlue = Math.max(0, Math.min(255,
                (int) (0.272 * red + 0.534 * green + 0.131 * blue)));
        newPixels[i][j] = new ImagePixel(newRed, newGreen, newBlue);
      }
    }

    for (int i = 0; i < sepiaImage.length; i++) {
      for (int j = 0; j < sepiaImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), sepiaImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), sepiaImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), sepiaImage[i][j].getBlue());
      }
    }
  }

  /**
   * Test sepia filter with all max value pixel values.
   */
  @Test
  public void testSepiaWithAllMaxValue() {
    int[][] imageMatrix = {
            {255, 255, 255},
            {255, 255, 255}
    };
    matrixImage.loadImage(imageMatrix, "testImage");
    matrixImage.sepia("testImage", null, "sepiaImage", null);

    ImagePixel[][] sepiaImage = matrixImage.saveImage("sepiaImage");

    assertNotNull(sepiaImage);
    ImagePixel[][] newPixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    ImagePixel[][] imagePixels = matrixImage.saveImage("testImage");

    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        int red = imagePixels[i][j].getRed();
        int green = imagePixels[i][j].getGreen();
        int blue = imagePixels[i][j].getBlue();
        int newRed = Math.max(0, Math.min(255,
                (int) (0.393 * red + 0.769 * green + 0.189 * blue)));
        int newGreen = Math.max(0, Math.min(255,
                (int) (0.349 * red + 0.686 * green + 0.168 * blue)));
        int newBlue = Math.max(0, Math.min(255,
                (int) (0.272 * red + 0.534 * green + 0.131 * blue)));
        newPixels[i][j] = new ImagePixel(newRed, newGreen, newBlue);
      }
    }

    for (int i = 0; i < sepiaImage.length; i++) {
      for (int j = 0; j < sepiaImage[0].length; j++) {
        assertEquals(newPixels[i][j].getRed(), sepiaImage[i][j].getRed());
        assertEquals(newPixels[i][j].getGreen(), sepiaImage[i][j].getGreen());
        assertEquals(newPixels[i][j].getBlue(), sepiaImage[i][j].getBlue());
      }
    }
  }

  /**
   * test RGB combine with three images having different dimensions.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testRGBCombineDifferentDimensions() {
    int[][] redImageMatrix = {
            {255, 0},
            {0, 255}
    };

    int[][] greenImageMatrix = {
            {0, 255},
            {255, 0}
    };

    int[][] blueImageMatrix = {
            {0, 0},
            {0, 0},
            {0, 0}
    };

    matrixImage.loadImage(redImageMatrix, "redImage");
    matrixImage.loadImage(greenImageMatrix, "greenImage");
    matrixImage.loadImage(blueImageMatrix, "blueImage");

    matrixImage.combineRGB("redImage", "greenImage",
            "blueImage", "combinedImage");
  }

}