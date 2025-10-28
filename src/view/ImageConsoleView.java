package view;


import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Scanner;

import model.ImagePixel;
import model.Pixel;

/**
 * Class to represent an image console view.
 * <p>
 * This class implements the `ConsoleView` interface and provides methods to display
 * messages to the console and get user input from the console.
 * </p>
 */
public class ImageConsoleView implements ConsoleView {
  @Override
  public void displayMessage(String message) {
    System.out.println(message);
  }

  @Override
  public String getUserInput() {
    Scanner scanner = new Scanner(System.in);
    System.out.print("> ");
    return scanner.nextLine().trim();
  }

  @Override
  public Pixel[][] generateImageFromHistogram(Map<String, int[]> histogram) {
    int width = 256;
    int height = 256;
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = image.createGraphics();

    // Set background to white
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, width, height);

    // Draw the histogram for each color component
    drawHistogram(g, histogram.get("red"), Color.RED, width, height);
    drawHistogram(g, histogram.get("green"), Color.GREEN, width, height);
    drawHistogram(g, histogram.get("blue"), Color.BLUE, width, height);

    g.dispose();

    // Convert BufferedImage to ImagePixel matrix
    ImagePixel[][] imagePixels = convertBufferedImageToImagePixels(image);

    return imagePixels;
  }

  /**
   * Draws the histogram data onto the graphics context.
   *
   * @param g      the graphics context
   * @param data   the histogram data
   * @param color  the color to draw the histogram
   * @param width  the width of the image
   * @param height the height of the image
   */
  private void drawHistogram(Graphics2D g, int[] data, Color color, int width, int height) {
    g.setColor(color);
    int max = 0;
    for (int value : data) {
      if (value > max) {
        max = value;
      }
    }

    // Draw gridlines
    g.setColor(Color.LIGHT_GRAY);
    for (int i = 0; i <= width; i += 20) {
      g.drawLine(i, 0, i, height);
    }
    for (int i = 0; i <= height; i += 20) {
      g.drawLine(0, i, width, i);
    }

    // Draw the outermost line for the histogram
    g.setColor(color);
    for (int i = 0; i < data.length - 1; i++) {
      int value1 = data[i];
      int value2 = data[i + 1];
      int barHeight1 = (int) ((double) value1 / max * height);
      int barHeight2 = (int) ((double) value2 / max * height);
      g.drawLine(i, height - barHeight1, i + 1, height - barHeight2);
    }
  }

  /**
   * Converts a BufferedImage to a 2D array of ImagePixels.
   *
   * @param image the BufferedImage
   * @return the 2D array of ImagePixels
   */
  private ImagePixel[][] convertBufferedImageToImagePixels(BufferedImage image) {
    int width = image.getWidth();
    int height = image.getHeight();
    ImagePixel[][] imagePixels = new ImagePixel[width][height];
    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        int rgb = image.getRGB(x, y);
        Color color = new Color(rgb);
        imagePixels[x][y] = new ImagePixel(color.getRed(), color.getGreen(), color.getBlue());
      }
    }
    return imagePixels;
  }
}

