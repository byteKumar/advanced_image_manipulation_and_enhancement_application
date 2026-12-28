package view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Scanner;

import io.ImageConverter;
import model.ImagePixel;
import model.Pixel;

/**
 * Text view. Prints messages, reads commands and draws histograms.
 */
public class ImageConsoleView implements ConsoleView {
  private static final int HISTOGRAM_SIZE = 256;
  private static final int GRID_SPACING = 20;
  // One scanner for the whole session: a new one per line would lose input it had buffered.
  private Scanner scanner;

  @Override
  public void displayMessage(String message) {
    System.out.println(message);
  }

  @Override
  public String getUserInput() {
    if (scanner == null) {
      scanner = new Scanner(System.in);
    }
    System.out.print("> ");
    return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
  }

  @Override
  public Pixel[][] generateImageFromHistogram(Map<String, int[]> histogram) {
    BufferedImage image = new BufferedImage(HISTOGRAM_SIZE, HISTOGRAM_SIZE,
            BufferedImage.TYPE_INT_RGB);
    Graphics2D g = image.createGraphics();
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, HISTOGRAM_SIZE, HISTOGRAM_SIZE);
    drawChannel(g, histogram.get("red"), Color.RED);
    drawChannel(g, histogram.get("green"), Color.GREEN);
    drawChannel(g, histogram.get("blue"), Color.BLUE);
    g.dispose();

    int[][] matrix = ImageConverter.toMatrix(image);
    Pixel[][] pixels = new Pixel[HISTOGRAM_SIZE][HISTOGRAM_SIZE];
    for (int x = 0; x < HISTOGRAM_SIZE; x++) {
      for (int y = 0; y < HISTOGRAM_SIZE; y++) {
        pixels[x][y] = new ImagePixel(matrix[x][y]);
      }
    }
    return pixels;
  }

  private void drawChannel(Graphics2D g, int[] counts, Color color) {
    g.setColor(Color.LIGHT_GRAY);
    for (int i = 0; i <= HISTOGRAM_SIZE; i += GRID_SPACING) {
      g.drawLine(i, 0, i, HISTOGRAM_SIZE);
      g.drawLine(0, i, HISTOGRAM_SIZE, i);
    }
    int max = 0;
    for (int count : counts) {
      max = Math.max(max, count);
    }
    g.setColor(color);
    for (int i = 0; i < counts.length - 1; i++) {
      int start = (int) ((double) counts[i] / max * HISTOGRAM_SIZE);
      int end = (int) ((double) counts[i + 1] / max * HISTOGRAM_SIZE);
      g.drawLine(i, HISTOGRAM_SIZE - start, i + 1, HISTOGRAM_SIZE - end);
    }
  }
}
