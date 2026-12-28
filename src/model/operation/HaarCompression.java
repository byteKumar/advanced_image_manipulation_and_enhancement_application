package model.operation;

import java.util.Arrays;
import java.util.function.ToIntFunction;

import model.ImagePixel;

/**
 * Lossy compression with the 2D Haar wavelet transform: transform each channel, zero the smallest
 * coefficients, then transform back.
 */
public class HaarCompression implements ImageOperation {
  private final int percentage;

  /**
   * Creates the operation.
   *
   * @param percentage the share of coefficients to drop, 0 to 99
   * @throws IllegalArgumentException if the percentage is out of range
   */
  public HaarCompression(int percentage) {
    if (percentage < 0 || percentage > 99) {
      throw new IllegalArgumentException("Compression percentage must be between 0 and 99.");
    }
    this.percentage = percentage;
  }

  @Override
  public ImagePixel[][] apply(ImagePixel[][] source) {
    double[][] red = compress(source, ImagePixel::getRed);
    double[][] green = compress(source, ImagePixel::getGreen);
    double[][] blue = compress(source, ImagePixel::getBlue);
    ImagePixel[][] result = new ImagePixel[source.length][source[0].length];
    for (int x = 0; x < source.length; x++) {
      for (int y = 0; y < source[0].length; y++) {
        result[x][y] = new ImagePixel((int) red[x][y], (int) green[x][y], (int) blue[x][y]);
      }
    }
    return result;
  }

  private double[][] compress(ImagePixel[][] source, ToIntFunction<ImagePixel> channelOf) {
    int size = nextPowerOf2(Math.max(source.length, source[0].length));
    // The transform needs a square with a power-of-2 side; the extra area stays 0.
    double[][] channel = new double[size][size];
    for (int x = 0; x < source.length; x++) {
      for (int y = 0; y < source[0].length; y++) {
        channel[x][y] = channelOf.applyAsInt(source[x][y]);
      }
    }
    transform(channel);
    dropSmallest(channel);
    invert(channel);
    return channel;
  }

  private int nextPowerOf2(int n) {
    int power = 1;
    while (power < n) {
      power *= 2;
    }
    return power;
  }

  private void dropSmallest(double[][] channel) {
    double[] sorted = Arrays.stream(channel).flatMapToDouble(Arrays::stream).map(Math::abs)
            .sorted().toArray();
    double threshold = sorted[(int) (sorted.length * percentage / 100.0)];
    for (double[] row : channel) {
      for (int i = 0; i < row.length; i++) {
        if (Math.abs(row[i]) < threshold) {
          row[i] = 0;
        }
      }
    }
  }

  private void transform(double[][] channel) {
    for (int size = channel.length; size > 1; size /= 2) {
      for (int i = 0; i < size; i++) {
        forwardStep(channel[i], size);
      }
      for (int j = 0; j < size; j++) {
        double[] column = readColumn(channel, j, size);
        forwardStep(column, size);
        writeColumn(channel, j, column);
      }
    }
  }

  private void invert(double[][] channel) {
    for (int size = 2; size <= channel.length; size *= 2) {
      for (int j = 0; j < size; j++) {
        double[] column = readColumn(channel, j, size);
        inverseStep(column, size);
        writeColumn(channel, j, column);
      }
      for (int i = 0; i < size; i++) {
        inverseStep(channel[i], size);
      }
    }
  }

  private double[] readColumn(double[][] channel, int j, int size) {
    double[] column = new double[size];
    for (int i = 0; i < size; i++) {
      column[i] = channel[i][j];
    }
    return column;
  }

  private void writeColumn(double[][] channel, int j, double[] column) {
    for (int i = 0; i < column.length; i++) {
      channel[i][j] = column[i];
    }
  }

  private void forwardStep(double[] values, int length) {
    int half = length / 2;
    double[] result = new double[length];
    for (int i = 0; i < half; i++) {
      result[i] = (values[2 * i] + values[2 * i + 1]) / Math.sqrt(2);
      result[i + half] = (values[2 * i] - values[2 * i + 1]) / Math.sqrt(2);
    }
    System.arraycopy(result, 0, values, 0, length);
  }

  private void inverseStep(double[] values, int length) {
    int half = length / 2;
    double[] result = new double[length];
    for (int i = 0; i < half; i++) {
      result[2 * i] = Math.round((values[i] + values[i + half]) / Math.sqrt(2));
      result[2 * i + 1] = Math.round((values[i] - values[i + half]) / Math.sqrt(2));
    }
    System.arraycopy(result, 0, values, 0, length);
  }
}
