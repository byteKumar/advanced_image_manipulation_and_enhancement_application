package model.operation;

import java.util.function.ToIntFunction;

import model.ImagePixel;

/**
 * Lossy compression with the 2D Haar wavelet transform: transform each channel, zero the smallest
 * coefficients, then transform back.
 */
public class HaarCompression implements ImageOperation {
  private static final double ROOT_2 = Math.sqrt(2);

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
    // One channel at a time, keeping only the packed result, because the work arrays are large.
    int[][] packed = new int[source.length][source[0].length];
    addChannel(source, ImagePixel::getRed, 16, packed);
    addChannel(source, ImagePixel::getGreen, 8, packed);
    addChannel(source, ImagePixel::getBlue, 0, packed);
    ImagePixel[][] result = new ImagePixel[source.length][source[0].length];
    for (int x = 0; x < source.length; x++) {
      for (int y = 0; y < source[0].length; y++) {
        result[x][y] = new ImagePixel(packed[x][y]);
      }
    }
    return result;
  }

  private void addChannel(ImagePixel[][] source, ToIntFunction<ImagePixel> channelOf, int shift,
                          int[][] packed) {
    int size = nextPowerOf2(Math.max(source.length, source[0].length));
    // The transform needs a square with a power-of-2 side; the extra area stays 0.
    double[][] channel = new double[size][size];
    for (int x = 0; x < source.length; x++) {
      for (int y = 0; y < source[0].length; y++) {
        channel[x][y] = channelOf.applyAsInt(source[x][y]);
      }
    }
    double[][] scratch = new double[size][size];
    transform(channel, scratch);
    dropSmallest(channel, scratch);
    invert(channel, scratch);
    for (int x = 0; x < source.length; x++) {
      for (int y = 0; y < source[0].length; y++) {
        packed[x][y] |= Math.max(0, Math.min(255, (int) channel[x][y])) << shift;
      }
    }
  }

  private int nextPowerOf2(int n) {
    int power = 1;
    while (power < n) {
      power *= 2;
    }
    return power;
  }

  private void dropSmallest(double[][] channel, double[][] scratch) {
    int size = channel.length;
    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        scratch[i][j] = Math.abs(channel[i][j]);
      }
    }
    double threshold = findSmallest(scratch, (int) ((long) size * size * percentage / 100.0));
    for (double[] row : channel) {
      for (int i = 0; i < size; i++) {
        if (Math.abs(row[i]) < threshold) {
          row[i] = 0;
        }
      }
    }
  }

  /**
   * Finds the value that would be at the given position if all values were sorted. This is
   * quickselect: it narrows the search each round, so it avoids sorting everything.
   *
   * @param values   a square table, which is reordered
   * @param position the position to look up, from 0
   * @return the value at that position
   */
  private double findSmallest(double[][] values, int position) {
    int size = values.length;
    int low = 0;
    int high = size * size - 1;
    while (low < high) {
      int middle = low + (high - low) / 2;
      double pivot = values[middle / size][middle % size];
      int left = low;
      int right = high;
      while (left <= right) {
        while (values[left / size][left % size] < pivot) {
          left++;
        }
        while (values[right / size][right % size] > pivot) {
          right--;
        }
        if (left <= right) {
          double swapped = values[left / size][left % size];
          values[left / size][left % size] = values[right / size][right % size];
          values[right / size][right % size] = swapped;
          left++;
          right--;
        }
      }
      if (position <= right) {
        high = right;
      } else if (position >= left) {
        low = left;
      } else {
        break;
      }
    }
    return values[position / size][position % size];
  }

  private void transform(double[][] channel, double[][] scratch) {
    for (int size = channel.length; size > 1; size /= 2) {
      int half = size / 2;
      for (int i = 0; i < size; i++) {
        double[] row = channel[i];
        double[] result = scratch[i];
        for (int j = 0; j < half; j++) {
          result[j] = (row[2 * j] + row[2 * j + 1]) / ROOT_2;
          result[j + half] = (row[2 * j] - row[2 * j + 1]) / ROOT_2;
        }
      }
      // Columns are handled a whole row at a time, which is much faster to read from memory.
      for (int i = 0; i < half; i++) {
        double[] first = scratch[2 * i];
        double[] second = scratch[2 * i + 1];
        double[] average = channel[i];
        double[] difference = channel[i + half];
        for (int j = 0; j < size; j++) {
          average[j] = (first[j] + second[j]) / ROOT_2;
          difference[j] = (first[j] - second[j]) / ROOT_2;
        }
      }
    }
  }

  private void invert(double[][] channel, double[][] scratch) {
    for (int size = 2; size <= channel.length; size *= 2) {
      int half = size / 2;
      for (int i = 0; i < half; i++) {
        double[] average = channel[i];
        double[] difference = channel[i + half];
        double[] first = scratch[2 * i];
        double[] second = scratch[2 * i + 1];
        for (int j = 0; j < size; j++) {
          first[j] = Math.round((average[j] + difference[j]) / ROOT_2);
          second[j] = Math.round((average[j] - difference[j]) / ROOT_2);
        }
      }
      for (int i = 0; i < size; i++) {
        double[] row = scratch[i];
        double[] result = channel[i];
        for (int j = 0; j < half; j++) {
          result[2 * j] = Math.round((row[j] + row[j + half]) / ROOT_2);
          result[2 * j + 1] = Math.round((row[j] - row[j + half]) / ROOT_2);
        }
      }
    }
  }
}
