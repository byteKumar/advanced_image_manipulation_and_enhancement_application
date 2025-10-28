package model;

/**
 * Interface to represent a kernel and the operations that can be performed on a kernel.
 * <p>
 * This interface defines methods for obtaining the kernel matrix, which is used in various
 * image processing operations such as blurring, sharpening, and edge detection.
 * </p>
 */
public interface Kernel {

  /**
   * Gets the kernel matrix.
   *
   * @return a 2D array representing the kernel matrix
   */
  double[][] getKernelMatrix();
}