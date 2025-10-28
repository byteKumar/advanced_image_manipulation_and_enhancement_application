package model;

/**
 * Class to represent a sharpen kernel.
 */
public class SharpenKernel implements Kernel {
  public static final double[][] SHARPEN = {
          {-1 / 8.0, -1 / 8.0, -1 / 8.0},
          {-1 / 8.0, 2.0, -1 / 8.0},
          {-1 / 8.0, -1 / 8.0, -1 / 8.0}
  };

  @Override
  public double[][] getKernelMatrix() {
    return SHARPEN;
  }
}