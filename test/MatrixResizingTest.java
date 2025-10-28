import org.junit.Before;
import org.junit.Test;

import controller.ImageCommandParser;
import model.ImagePixel;
import model.MatrixImage;
import view.ImageConsoleView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * A JUnit test class for the ImageCommandParser class to test the resizeImage method.
 */
public class MatrixResizingTest {
  private ImageCommandParser parser;
  private MatrixImage matrixImageObj;

  @Before
  public void setUp() {
    matrixImageObj = new MatrixImage();
    parser = new ImageCommandParser(matrixImageObj, new ImageConsoleView());
  }

  /**
   * Tests the resizeImage method in the ImageCommandParser class.
   */
  @Test
  public void testResizeImage() {
    String currentImageName = "testImage";
    String newImageName = "resizedImage";
    int newWidth = 100;
    int newHeight = 100;

    // Create a sample image matrix
    int[][] imageMatrix = new int[200][200];
    for (int i = 0; i < 200; i++) {
      for (int j = 0; j < 200; j++) {
        imageMatrix[i][j] = (i + j) % 256; // Sample pixel values
      }
    }

    // Load the image matrix into the model
    matrixImageObj.loadImage(imageMatrix, currentImageName);

    // Call the resizeImage method
    parser.resizeImage(currentImageName, newImageName, newWidth, newHeight);

    // Retrieve the resized image matrix from the model
    ImagePixel[][] resizedImageMatrix = matrixImageObj.saveImage(newImageName);

    // Verify the resized image matrix dimensions
    assertNotNull(resizedImageMatrix);
    assertEquals(newWidth, resizedImageMatrix.length);
    assertEquals(newHeight, resizedImageMatrix[0].length);
  }
}
