package io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.StringTokenizer;

import model.Pixel;

/**
 * Plain-text PPM files (magic number P3).
 */
public class PpmFormat implements ImageFormat {
  private static final int MAX_CHANNEL = 255;

  @Override
  public int[][] read(File file) throws IOException {
    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
      TokenReader tokens = new TokenReader(reader);
      if (!"P3".equals(tokens.next())) {
        throw new IOException("Invalid PPM file: plain RAW file should begin with P3");
      }
      int width = tokens.nextInt();
      int height = tokens.nextInt();
      int max = tokens.nextInt();
      if (width <= 0 || height <= 0 || max <= 0) {
        throw new IOException("Invalid PPM header.");
      }
      int[][] matrix = new int[width][height];
      for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
          int red = tokens.nextInt() * MAX_CHANNEL / max;
          int green = tokens.nextInt() * MAX_CHANNEL / max;
          int blue = tokens.nextInt() * MAX_CHANNEL / max;
          matrix[x][y] = (red << 16) | (green << 8) | blue;
        }
      }
      return matrix;
    }
  }

  @Override
  public void write(Pixel[][] pixels, File file) throws IOException {
    try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(file)))) {
      writer.println("P3");
      writer.println(pixels.length + " " + pixels[0].length);
      writer.println(MAX_CHANNEL);
      for (int y = 0; y < pixels[0].length; y++) {
        for (Pixel[] column : pixels) {
          Pixel pixel = column[y];
          writer.println(pixel.getRed() + " " + pixel.getGreen() + " " + pixel.getBlue());
        }
      }
      if (writer.checkError()) {
        throw new IOException("Could not finish writing " + file.getName());
      }
    }
  }

  /**
   * Reads whitespace-separated values, skipping blank lines and # comments.
   */
  private static class TokenReader {
    private final BufferedReader reader;
    private StringTokenizer line = new StringTokenizer("");

    TokenReader(BufferedReader reader) {
      this.reader = reader;
    }

    String next() throws IOException {
      while (!line.hasMoreTokens()) {
        String text = reader.readLine();
        if (text == null) {
          throw new IOException("PPM file ended too early.");
        }
        int comment = text.indexOf('#');
        line = new StringTokenizer(comment >= 0 ? text.substring(0, comment) : text);
      }
      return line.nextToken();
    }

    int nextInt() throws IOException {
      String token = next();
      try {
        return Integer.parseInt(token);
      } catch (NumberFormatException e) {
        throw new IOException("Expected a number in the PPM file but found: " + token);
      }
    }
  }
}
