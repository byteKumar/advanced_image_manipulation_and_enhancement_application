import org.junit.Test;

import controller.ImageCommandParser;
import model.ImagePixel;
import model.MatrixImage;
import view.ImageConsoleView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * This class contains unit tests for the ImageCommandParser class.
 */
public class ImageCommandParserTest {

  /**
   * Tests the image load command.
   */
  @Test
  public void testImageLoad() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage("testSkyLineOriginal");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests loading an image with a non-existent file path.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLoadNonExistentFilePath() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "load non/existent/path.png testImage";
    parser.parse(command);
  }

  /**
   * Tests loading an image with a null file path.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLoadNullFilePath() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "load null testImage";
    parser.parse(command);
  }

  /**
   * Tests loading an image with an empty file path.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testLoadEmptyFilePath() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "load  testImage";
    parser.parse(command);
  }

  /**
   * Tests the image save command.
   */
  @Test
  public void testImageSave() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "save resources/testImages/testSkyLineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage("testSkyLineOriginal");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Test saving a file that doesn't exist.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testSaveNonExistentFilePath() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "save non/existent/path.png testImage";
    parser.parse(command);
  }

  /**
   * Test saving a file with non-existent output path.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testSaveNonExistentOutputPath() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "save non/existent/path/testSkyLineOriginal.png testSkyLineOriginal";
    parser.parse(command);
  }

  /**
   * Test saving a file with empty output path.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testSaveEmptyOutputPath() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "save  testSkyLineOriginal";
    parser.parse(command);
  }

  /**
   * Tests the red-component command.
   */
  @Test
  public void testRedComponent() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "red-component testSkyLineOriginal testSkyLineOriginalRed";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage("testSkyLineOriginalRed");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Test red component with a non-existent image name.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testRedComponentNonExistentImageName() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "red-component nonExistentImage testSkyLineOriginalRed";
    parser.parse(command);
  }

  /**
   * Test red component with a null image name.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testRedComponentNullImageName() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "red-component null testSkyLineOriginalRed";
    parser.parse(command);
  }

  /**
   * Test red component with an empty image name.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testRedComponentEmptyImageName() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "red-component  testSkyLineOriginalRed";
    parser.parse(command);
  }


  /**
   * Tests the horizontal-flip command.
   */
  @Test
  public void testHorizontalFlip() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "horizontal-flip testSkyLineOriginal testSkyLineOriginalHorizontalFlip";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage(
              "testSkyLineOriginalHorizontalFlip");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests the vertical-flip command.
   */
  @Test
  public void testVerticalFlip() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "vertical-flip testSkyLineOriginal testSkyLineOriginalVerticalFlip";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage(
              "testSkyLineOriginalVerticalFlip");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests horizontal flip on a non-existent image.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testHorizontalFlipNonExistentImage() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "horizontal-flip nonExistentImage testImageHorizontalFlip";
    parser.parse(command);
  }

  /**
   * Tests vertical flip on a non-existent image.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testVerticalFlipNonExistentImage() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "vertical-flip nonExistentImage testImageVerticalFlip";
    parser.parse(command);
  }

  /**
   * Tests the brighten command with a positive value.
   */
  @Test
  public void testImagePositiveBrighten() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "brighten 100 testSkyLineOriginal testSkyLineOriginalBrighten";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage(
              "testSkyLineOriginalBrighten");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests the brighten command with a negative value.
   */
  @Test
  public void testImageNegativeBrighten() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "brighten -100 testSkyLineOriginal testSkyLineOriginalBrighten";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage(
              "testSkyLineOriginalBrighten");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests the rgb-split command.
   */
  @Test
  public void testRGBsplit() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "rgb-split testSkyLineOriginal testSkyLineOriginalRedSplit "
              + "testSkyLineOriginalGreenSplit testSkyLineOriginalBlueSplit";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage(
              "testSkyLineOriginalRedSplit");
      assertNotNull(loadedImage);

      loadedImage = matrixImageObj.saveImage("testSkyLineOriginalGreenSplit");
      assertNotNull(loadedImage);

      loadedImage = matrixImageObj.saveImage("testSkyLineOriginalBlueSplit");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests the rgb-combine command.
   */
  @Test
  public void testRGBcombine() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "rgb-split testSkyLineOriginal testSkyLineOriginalRedSplit "
              + "testSkyLineOriginalGreenSplit testSkyLineOriginalBlueSplit";
      parser.parse(command);

      command = "rgb-combine testSkyLineOriginalRGBCombine testSkyLineOriginalRedSplit "
              + "testSkyLineOriginalGreenSplit testSkyLineOriginalBlueSplit";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage(
              "testSkyLineOriginalRGBCombine");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests the blur command.
   */
  @Test
  public void testBlur() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "blur testSkyLineOriginal testSkyLineOriginalBlur";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage("testSkyLineOriginalBlur");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests the sharpen command.
   */
  @Test
  public void testSharpen() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "sharpen testSkyLineOriginal testSkyLineOriginalSharpen";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage(
              "testSkyLineOriginalSharpen");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests the sepia command.
   */
  @Test
  public void testSepia() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "sepia testSkyLineOriginal testSkyLineOriginalSepia";
      parser.parse(command);

      ImagePixel[][] loadedImage = matrixImageObj.saveImage("testSkyLineOriginalSepia");
      assertNotNull(loadedImage);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests the run script command.
   */
  @Test
  public void testRunScript() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String commandFilePath = "run resources/scriptFiles/script.txt";
      parser.parse(commandFilePath);
    } catch (Exception e) {
      fail("Exception thrown");
    }
  }

  /**
   * Tests an invalid command.
   */
  @Test
  public void testInvalidCommand() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "invalidCommand";
      parser.parse(command);
      fail("Exception should be thrown for invalid command");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid command: invalidCommand", e.getMessage());
    }
  }

  /**
   * Tests a command with missing arguments.
   */
  @Test
  public void testMissingArguments() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load";
      parser.parse(command);
      fail("Exception should be thrown for missing arguments");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid load command. Usage: load <imageFilePath> <imageName>",
              e.getMessage());
    }
  }

  /**
   * Tests a command with extra arguments.
   */
  @Test
  public void testExtraArguments() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load path/to/image testImage extraArg";
      parser.parse(command);
      fail("Exception should be thrown for extra arguments");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid load command. Usage: load <imageFilePath> <imageName>",
              e.getMessage());
    }
  }

  /**
   * Tests a command with an invalid file path.
   */
  @Test
  public void testInvalidFilePath() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "load invalid/path testImage";
      parser.parse(command);
      fail("Exception should be thrown for invalid file path");
    } catch (Exception e) {
      assertTrue(e.getMessage().contains("Invalid file path: invalid/path"));
    }
  }

  /**
   * Tests a command with an invalid numeric value.
   */
  @Test
  public void testInvalidNumericValue() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "brighten notANumber testImage newImage";
      parser.parse(command);
      fail("Exception should be thrown for invalid numeric value");
    } catch (NumberFormatException e) {
      assertTrue(e.getMessage().contains("For input string: \"notANumber\""));
    }
  }

  /**
   * Tests an empty command.
   */
  @Test
  public void testEmptyCommand() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "";
      parser.parse(command);
      fail("Exception should be thrown for empty command");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid command: ", e.getMessage());
    }
  }

  /**
   * Tests a command with only whitespace.
   */
  @Test
  public void testWhitespaceCommand() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "   ";
      parser.parse(command);
      fail("Exception should be thrown for whitespace command");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid command: ", e.getMessage());
    }
  }

  /**
   * Tests a command with a large numeric value.
   */
  @Test
  public void testCommandWithLargeNumericValue() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      // load the image
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);
      command = "brighten 1000000 testSkyLineOriginal testSkyLineOriginalBrighten";
      parser.parse(command);
    } catch (Exception e) {
      fail("Exception thrown: " + e.getMessage());
    }
  }

  /**
   * Tests a command with boundary numeric values.
   */
  @Test
  public void testCommandWithBoundaryNumericValue() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      // load the image
      String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
      parser.parse(command);

      command = "brighten 0 testSkyLineOriginal testSkyLineOriginalBrighten";
      parser.parse(command);
    } catch (Exception e) {
      fail("Exception thrown: " + e.getMessage());
    }

    try {
      String command = "brighten -1 testSkyLineOriginal testSkyLineOriginalBrighten";
      parser.parse(command);
    } catch (Exception e) {
      fail("Exception thrown: " + e.getMessage());
    }
  }

  /**
   * Tests a command with a non-existent image name.
   */
  @Test
  public void testCommandWithNonExistentImageName() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "red-component nonExistentImage testSkyLineOriginalRed";
      parser.parse(command);
      fail("Exception should be thrown for non-existent image name");
    } catch (IllegalArgumentException e) {
      assertEquals("Error applying red component to image 'nonExistentImage': "
              + "Image not found: nonExistentImage", e.getMessage());
    }
  }

  /**
   * Tests a command with a non-existent output path.
   */
  @Test
  public void testCommandWithNonExistentOutputPath() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    try {
      String command = "save non/existent/path/testSkyLineOriginal.png testSkyLineOriginal";
      parser.parse(command);
      fail("Exception should be thrown for non-existent output path");
    } catch (Exception e) {
      assertTrue(e.getMessage().contains("Error saving image to path "
              + "'non/existent/path/testSkyLineOriginal.png'"));
    }
  }

  /**
   * Testing unsupported command.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testUnsupportedCommand() {
    ImageConsoleView view = new ImageConsoleView();
    MatrixImage matrixImageObj = new MatrixImage();
    ImageCommandParser parser = new ImageCommandParser(matrixImageObj, view);

    String command = "unsupportedCommand";
    parser.parse(command);
  }
}