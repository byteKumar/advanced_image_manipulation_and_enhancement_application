import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import model.ImagePixel;
import model.MatrixImage;
import view.ImageConsoleView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Test class for histogram generation functionality in the MatrixImage class.
 */
public class HistogramTest {
  private MatrixImage matrixImage;
  private ImageConsoleView imageConsoleView;

  /**
   * Sets up the test environment by initializing a MatrixImage instance.
   */
  @Before
  public void setUp() {
    matrixImage = new MatrixImage();
    imageConsoleView = new ImageConsoleView();
  }

  /**
   * Tests the histogram generation functionality with a simple 2x2 image.
   * Ensures that the histogram data is generated correctly and contains the expected values.
   */
  @Test
  public void testGenerateHistogram() {
    // Create a simple 2x2 image with known pixel values
    int[][] imageMatrix = {
            {0, 255},
            {128, 128}
    };
    String imageName = "testImage";

    // Load the image into the MatrixImage object
    matrixImage.loadImage(imageMatrix, imageName);

    // Generate the histogram
    Map<String, int[]> histogram = matrixImage.generateHistogram(imageName);
    matrixImage.saveHistogramAsImage(imageConsoleView.generateImageFromHistogram(histogram),
            "histogram");
    ImagePixel[][] image = matrixImage.saveImage(imageName);

    // Verify the histogram data
    assertNotNull(histogram);
    assertTrue(histogram.containsKey("red"));
    assertTrue(histogram.containsKey("green"));
    assertTrue(histogram.containsKey("blue"));

    int[] blueHistogram = histogram.get("blue");

    // Verify the histogram values
    assertEquals(1, blueHistogram[0]);
    assertEquals(2, blueHistogram[128]);
    assertEquals(1, blueHistogram[255]);
  }

  /**
   * Tests the histogram generation functionality with a non-existent image.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testGenerateHistogramImageNotFound() {
    // Attempt to generate a histogram for a non-existent image
    matrixImage.generateHistogram("nonExistentImage");
  }

  /**
   * Tests the histogram generation functionality with a null image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testGenerateHistogramNullImageName() {
    // Attempt to generate a histogram with a null image name
    matrixImage.generateHistogram(null);
  }

  /**
   * Tests the histogram generation functionality with an empty image name.
   * Expects an IllegalArgumentException to be thrown.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testGenerateHistogramEmptyImageName() {
    // Attempt to generate a histogram with an empty image name
    matrixImage.generateHistogram("");
  }

  /**
   * Tests the histogram generation functionality with a random noise image.
   * Ensures that the histogram data is generated correctly and contains the expected values.
   */
  @Test
  public void testGenerateHistogramRandomNoiseImage() {
    int[][] randomNoiseImage = {
            {23, 45},
            {67, 89}
    };
    String imageName = "randomNoiseImage";
    matrixImage.loadImage(randomNoiseImage, imageName);
    Map<String, int[]> histogram = matrixImage.generateHistogram(imageName);
    assertNotNull(histogram);
    assertTrue(histogram.containsKey("blue"));
    int[] blueHistogram = histogram.get("blue");
    assertEquals(1, blueHistogram[23]);
    assertEquals(1, blueHistogram[45]);
    assertEquals(1, blueHistogram[67]);
    assertEquals(1, blueHistogram[89]);
  }

  /**
   * Tests multiple histogram generations on the same image.
   * Ensures that the histogram data is generated correctly and contains the expected values
   * for each generation.
   */
  @Test
  public void testMultipleHistogramGenerationsOnSameImage() {
    int[][] imageMatrix = {
            {255, 128, 64, 32},
            {16, 8, 4, 2},
            {1, 0, 255, 128},
            {64, 32, 16, 8}
    };
    String imageName = "testImage";
    String histogramName1 = "histogram1";
    String histogramName2 = "histogram2";
    String histogramName3 = "histogram3";

    matrixImage.loadImage(imageMatrix, imageName);

    // Generate first histogram
    Map<String, int[]> histogram1 = matrixImage.generateHistogram(imageName);
    matrixImage.saveHistogramAsImage(imageConsoleView.generateImageFromHistogram(histogram1),
            histogramName1);
    assertNotNull(histogram1);

    // Generate second histogram
    Map<String, int[]> histogram2 = matrixImage.generateHistogram(imageName);
    matrixImage.saveHistogramAsImage(imageConsoleView.generateImageFromHistogram(histogram2),
            histogramName2);
    assertNotNull(histogram2);

    // Generate third histogram
    Map<String, int[]> histogram3 = matrixImage.generateHistogram(imageName);
    matrixImage.saveHistogramAsImage(imageConsoleView.generateImageFromHistogram(histogram3),
            histogramName3);
    assertNotNull(histogram3);

    // Verify that histograms are generated correctly
    assertTrue(histogram1.containsKey("red"));
    assertTrue(histogram1.containsKey("green"));
    assertTrue(histogram1.containsKey("blue"));

    assertTrue(histogram2.containsKey("red"));
    assertTrue(histogram2.containsKey("green"));
    assertTrue(histogram2.containsKey("blue"));

    assertTrue(histogram3.containsKey("red"));
    assertTrue(histogram3.containsKey("green"));
    assertTrue(histogram3.containsKey("blue"));

    // Verify histogram values for the first histogram
    int[] redHistogram1 = histogram1.get("red");
    int[] greenHistogram1 = histogram1.get("green");
    int[] blueHistogram1 = histogram1.get("blue");

    assertEquals(2, blueHistogram1[255]);
    assertEquals(2, blueHistogram1[128]);
    assertEquals(2, blueHistogram1[64]);

    // Verify histogram values for the second histogram
    int[] redHistogram2 = histogram2.get("red");
    int[] greenHistogram2 = histogram2.get("green");
    int[] blueHistogram2 = histogram2.get("blue");

    assertEquals(2, blueHistogram2[255]);
    assertEquals(2, blueHistogram2[128]);
    assertEquals(2, blueHistogram2[64]);

    // Verify histogram values for the third histogram
    int[] redHistogram3 = histogram3.get("red");
    int[] greenHistogram3 = histogram3.get("green");
    int[] blueHistogram3 = histogram3.get("blue");

    assertEquals(2, blueHistogram3[255]);
    assertEquals(2, blueHistogram3[128]);
    assertEquals(2, blueHistogram3[64]);
  }

}