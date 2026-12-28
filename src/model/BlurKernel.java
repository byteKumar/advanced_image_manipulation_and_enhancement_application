package model;

/**
 * Class to represent a blur kernel.
 */
public class BlurKernel implements Kernel {
  private static final double[][] BLUR = {
          {1 / 16.0, 1 / 8.0, 1 / 16.0},
          {1 / 8.0, 1 / 4.0, 1 / 8.0},
          {1 / 16.0, 1 / 8.0, 1 / 16.0}
  };

  @Override
  public double[][] getKernelMatrix() {
    return BLUR;
  }
}