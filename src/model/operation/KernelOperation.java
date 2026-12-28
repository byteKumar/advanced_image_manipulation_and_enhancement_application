package model.operation;

import model.ImagePixel;
import model.Kernel;

/**
 * Convolves an image with a {@link Kernel}. Blur and sharpen differ only in the kernel they pass.
 */
public class KernelOperation implements ImageOperation {
  private final double[][] kernel;

  /**
   * Creates the operation.
   *
   * @param kernel the kernel to convolve with
   */
  public KernelOperation(Kernel kernel) {
    this.kernel = kernel.getKernelMatrix();
  }

  @Override
  public ImagePixel[][] apply(ImagePixel[][] source) {
    ImagePixel[][] result = new ImagePixel[source.length][source[0].length];
    for (int x = 0; x < source.length; x++) {
      for (int y = 0; y < source[0].length; y++) {
        result[x][y] = ImagePixel.applyKernel(source, x, y, kernel);
      }
    }
    return result;
  }
}
