import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import model.ImagePixel;
import model.MatrixImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Test class for PPM image operations.
 * <p>
 * This class contains test cases for loading, color correction, compression, histogram generation,
 * and levels adjustment of PPM images.
 * </p>
 */
public class PPMimageTest {
  private static final String IMAGE_FOLDER = "resources/images/ppmFile.ppm";
  private MatrixImage matrixImage;

  /**
   * Sets up the test environment.
   * <p>
   * Initializes the MatrixImage and ImageConsoleView objects before each test.
   * </p>
   */
  @Before
  public void setUp() {
    matrixImage = new MatrixImage();
  }

  /**
   * Loads a PPM image from the specified file path.
   *
   * @param filePath the path to the PPM file
   * @return a 2D array representing the image matrix
   * @throws IOException if an I/O error occurs
   */
  private int[][] loadPPMImage(String filePath) throws IOException {
    List<String> lines = Files.readAllLines(Paths.get(filePath));
    if (!lines.get(0).equals("P3")) {
      throw new IllegalArgumentException("Invalid PPM file: missing P3 header");
    }

    int width = 0;
    int height = 0;
    int maxColorValue = 0;
    int lineIndex = 1;

    // Skip comments and read width, height, and max color value
    while (lines.get(lineIndex).startsWith("#") || lines.get(lineIndex).trim().isEmpty()) {
      lineIndex++;
    }
    String[] dimensions = lines.get(lineIndex++).trim().split("\\s+");
    width = Integer.parseInt(dimensions[0]);
    height = Integer.parseInt(dimensions[1]);

    while (lines.get(lineIndex).startsWith("#") || lines.get(lineIndex).trim().isEmpty()) {
      lineIndex++;
    }
    maxColorValue = Integer.parseInt(lines.get(lineIndex++).trim());

    int[][] imageMatrix = new int[height][width * 3];
    int row = 0;
    int col = 0;

    // Read pixel data
    for (int i = lineIndex; i < lines.size(); i++) {
      String[] pixelValues = lines.get(i).trim().split("\\s+");
      for (String value : pixelValues) {
        if (!value.isEmpty()) {
          imageMatrix[row][col++] = Integer.parseInt(value);
          if (col == width * 3) {
            col = 0;
            row++;
          }
        }
      }
    }

    return imageMatrix;
  }

  /**
   * Tests loading, color correction, compression, histogram generation, and levels adjustment
   * of PPM images.
   *
   * @throws IOException if an I/O error occurs
   */
  @Test
  public void testPPMImages() throws IOException {
    File folder = new File(IMAGE_FOLDER);
    File[] listOfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".ppm"));

    if (listOfFiles != null) {
      for (File file : listOfFiles) {
        if (file.isFile()) {
          String imageName = file.getName();
          int[][] imageMatrix = loadPPMImage(file.getAbsolutePath());

          // Load image
          matrixImage.loadImage(imageMatrix, imageName);

          // Test color correction
          String correctedImageName = "corrected_" + imageName;
          matrixImage.colorCorrect(imageName, correctedImageName, null);
          ImagePixel[][] correctedImage = matrixImage.saveImage(correctedImageName);
          assertNotNull(correctedImage);

          // Test compression
          String compressedImageName = "compressed_" + imageName;
          matrixImage.compressImage("30", imageName, compressedImageName);
          ImagePixel[][] compressedImage = matrixImage.saveImage(compressedImageName);
          assertNotNull(compressedImage);

          // Test histogram generation
          Map<String, int[]> histogram = matrixImage.generateHistogram(imageName);
          assertNotNull(histogram);
          assertTrue(histogram.containsKey("red"));
          assertTrue(histogram.containsKey("green"));
          assertTrue(histogram.containsKey("blue"));

          // Test levels adjustment
          String adjustedImageName = "adjusted_" + imageName;
          matrixImage.levelsAdjust(imageName, adjustedImageName, 0, 128, 255,
                  null);
          ImagePixel[][] adjustedImage = matrixImage.saveImage(adjustedImageName);
          assertNotNull(adjustedImage);
        }
      }
    }
  }

  /**
   * Tests the color correction functionality.
   *
   * @throws IOException if an I/O error occurs
   */
  @Test
  public void testColorCorrection() throws IOException {
    String imageName = "testImage.ppm";
    int[][] imageMatrix = loadPPMImage(IMAGE_FOLDER);
    matrixImage.loadImage(imageMatrix, imageName);

    String correctedImageName = "corrected_" + imageName;
    matrixImage.colorCorrect(imageName, correctedImageName, null);
    ImagePixel[][] correctedImage = matrixImage.saveImage(correctedImageName);

    assertNotNull(correctedImage);

    // Check pixel values
    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        assertEquals(imageMatrix[i][j], correctedImage[i][j].getRed()
                + correctedImage[i][j].getGreen() + correctedImage[i][j].getBlue());
      }
    }
  }

  /**
   * Tests the compression functionality.
   *
   * @throws IOException if an I/O error occurs
   */
  @Test
  public void testCompression() throws IOException {
    String imageName = "testImage.ppm";
    int[][] imageMatrix = loadPPMImage(IMAGE_FOLDER);
    matrixImage.loadImage(imageMatrix, imageName);

    String compressedImageName = "compressed_" + imageName;
    matrixImage.compressImage("30", imageName, compressedImageName);
    ImagePixel[][] compressedImage = matrixImage.saveImage(compressedImageName);

    assertNotNull(compressedImage);

    int count = 0;
    for (int i = 0; i < compressedImage.length; i++) {
      for (int j = 0; j < compressedImage[0].length; j++) {
        if (compressedImage[i][j].getRed() + compressedImage[i][j].getGreen()
                + compressedImage[i][j].getBlue() == 0) {
          count++;
        }
      }
    }

    assertTrue(count > 5);
  }

  /**
   * Tests the histogram generation functionality.
   *
   * @throws IOException if an I/O error occurs
   */
  @Test
  public void testHistogramGeneration() throws IOException {
    String imageName = "testImage.ppm";
    int[][] imageMatrix = loadPPMImage(IMAGE_FOLDER);
    matrixImage.loadImage(imageMatrix, imageName);

    Map<String, int[]> histogram = matrixImage.generateHistogram(imageName);

    assertNotNull(histogram);
    assertTrue(histogram.containsKey("red"));
    assertTrue(histogram.containsKey("green"));
    assertTrue(histogram.containsKey("blue"));

    int[] blueHistogram = histogram.get("blue");

    assertEquals(40, blueHistogram[0]);
    assertEquals(0, blueHistogram[128]);
    assertEquals(0, blueHistogram[255]);
  }

  /**
   * Tests the levels adjustment functionality.
   *
   * @throws IOException if an I/O error occurs
   */
  @Test
  public void testLevelsAdjustment() throws IOException {
    String imageName = "testImage.ppm";
    int[][] imageMatrix = loadPPMImage(IMAGE_FOLDER);
    matrixImage.loadImage(imageMatrix, imageName);

    String adjustedImageName = "adjusted_" + imageName;
    matrixImage.levelsAdjust(imageName, adjustedImageName, 0, 128, 255,
            null);
    ImagePixel[][] adjustedImage = matrixImage.saveImage(adjustedImageName);

    assertNotNull(adjustedImage);

    // check the pixel values, they should be the same
    for (int i = 0; i < imageMatrix.length; i++) {
      for (int j = 0; j < imageMatrix[0].length; j++) {
        assertEquals(imageMatrix[i][j], adjustedImage[i][j].getRed()
                + adjustedImage[i][j].getGreen() + adjustedImage[i][j].getBlue());
      }
    }
  }
}