package model;

import java.util.HashMap;
import java.util.Map;

import model.operation.ColorComponent;
import model.operation.DownscaleOperation;
import model.operation.FlipOperation;
import model.operation.HaarCompression;
import model.operation.ImageOperation;
import model.operation.KernelOperation;
import model.operation.LevelsTransform;
import model.operation.MaskedOperation;
import model.operation.PixelTransforms;
import model.operation.PixelwiseOperation;
import model.operation.SplitViewOperation;

/**
 * Keeps named images in memory and applies operations to them. This class is a facade: it looks
 * images up by name, picks the right {@link ImageOperation} and stores the result. The image
 * algorithms themselves live in the operation classes. Pixels are indexed as [x][y].
 */
public class MatrixImage implements Image {
  private final Map<String, ImagePixel[][]> images = new HashMap<>();

  @Override
  public void loadImage(int[][] imageMatrix, String imageName) throws IllegalArgumentException {
    requireRectangular(imageMatrix);
    requireName(imageName);
    if (images.containsKey(imageName)) {
      throw new IllegalArgumentException("An Image with: " + imageName + " already exists.");
    }
    ImagePixel[][] pixels = new ImagePixel[imageMatrix.length][imageMatrix[0].length];
    for (int x = 0; x < pixels.length; x++) {
      for (int y = 0; y < pixels[0].length; y++) {
        pixels[x][y] = new ImagePixel(imageMatrix[x][y]);
      }
    }
    images.put(imageName, pixels);
  }

  @Override
  public ImagePixel[][] saveImage(String imageName) throws IllegalArgumentException {
    ImagePixel[][] pixels = find(imageName);
    // Pixels are immutable, so copying the arrays is enough to protect the stored image.
    ImagePixel[][] copy = new ImagePixel[pixels.length][];
    for (int x = 0; x < pixels.length; x++) {
      copy[x] = pixels[x].clone();
    }
    return copy;
  }

  @Override
  public boolean hasImage(String imageName) {
    return images.containsKey(imageName);
  }

  @Override
  public void removeImage(String imageName) throws IllegalArgumentException {
    find(imageName);
    images.remove(imageName);
  }

  @Override
  public void applyRedComponent(String imageName, String maskImageName, String newImageName) {
    applyComponent(ColorComponent.RED, imageName, maskImageName, newImageName);
  }

  @Override
  public void applyGreenComponent(String imageName, String maskImageName, String newImageName) {
    applyComponent(ColorComponent.GREEN, imageName, maskImageName, newImageName);
  }

  @Override
  public void applyBlueComponent(String imageName, String maskImageName, String newImageName) {
    applyComponent(ColorComponent.BLUE, imageName, maskImageName, newImageName);
  }

  @Override
  public void applyValueComponent(String imageName, String maskImageName, String newImageName) {
    applyComponent(ColorComponent.VALUE, imageName, maskImageName, newImageName);
  }

  @Override
  public void applyLumaComponent(String imageName, String maskImageName, String newImageName) {
    applyComponent(ColorComponent.LUMA, imageName, maskImageName, newImageName);
  }

  @Override
  public void applyIntensityComponent(String imageName, String maskImageName,
                                      String newImageName) {
    applyComponent(ColorComponent.INTENSITY, imageName, maskImageName, newImageName);
  }

  @Override
  public void flipHorizontal(String imageName, String newImageName) {
    apply(FlipOperation.HORIZONTAL, imageName, null, newImageName, null);
  }

  @Override
  public void flipVertical(String imageName, String newImageName) {
    apply(FlipOperation.VERTICAL, imageName, null, newImageName, null);
  }

  @Override
  public void adjustBrightness(String imageName, String newImageName, int amount) {
    apply(new PixelwiseOperation(PixelTransforms.shift(amount, amount, amount)), imageName, null,
            newImageName, null);
  }

  @Override
  public void blur(String imageName, String maskImageName, String newImageName,
                   Integer splitPercentage) {
    apply(new KernelOperation(new BlurKernel()), imageName, maskImageName, newImageName,
            splitPercentage);
  }

  @Override
  public void sharpen(String imageName, String maskImageName, String newImageName,
                      Integer splitPercentage) {
    apply(new KernelOperation(new SharpenKernel()), imageName, maskImageName, newImageName,
            splitPercentage);
  }

  @Override
  public void sepia(String imageName, String maskImageName, String newImageName,
                    Integer splitPercentage) {
    apply(new PixelwiseOperation(PixelTransforms.sepia()), imageName, maskImageName, newImageName,
            splitPercentage);
  }

  @Override
  public void greyscale(String imageName, String maskImageName, String newImageName,
                        Integer splitPercentage) {
    apply(new PixelwiseOperation(PixelTransforms.greyscale()), imageName, maskImageName,
            newImageName, splitPercentage);
  }

  @Override
  public void levelsAdjust(String imageName, String newImageName, int b, int m, int w,
                           Integer splitPercentage) {
    apply(new PixelwiseOperation(new LevelsTransform(b, m, w)), imageName, null, newImageName,
            splitPercentage);
  }

  @Override
  public void colorCorrect(String imageName, String newImageName, Integer splitPercentage) {
    Map<String, int[]> histogram = generateHistogram(imageName);
    int redPeak = findPeak(histogram.get("red"));
    int greenPeak = findPeak(histogram.get("green"));
    int bluePeak = findPeak(histogram.get("blue"));
    int average = (redPeak + greenPeak + bluePeak) / 3;
    apply(new PixelwiseOperation(PixelTransforms.shift(average - redPeak, average - greenPeak,
            average - bluePeak)), imageName, null, newImageName, splitPercentage);
  }

  @Override
  public void compressImage(String compressionPercentage, String imageName,
                            String newImageName) {
    if (compressionPercentage == null || compressionPercentage.isEmpty()) {
      throw new IllegalArgumentException("Compression percentage cannot be null or empty.");
    }
    apply(new HaarCompression(Integer.parseInt(compressionPercentage)), imageName, null,
            newImageName, null);
  }

  @Override
  public void downscale(String imageName, String newImageName, int newWidth, int newHeight) {
    apply(new DownscaleOperation(newWidth, newHeight), imageName, null, newImageName, null);
  }

  @Override
  public void splitRGB(String imageName, String newRedImageName, String newGreenImageName,
                       String newBlueImageName) {
    // Check every name first so a bad one cannot leave the split half done.
    requireName(newRedImageName);
    requireName(newGreenImageName);
    requireName(newBlueImageName);
    ImagePixel[][] source = find(imageName);
    images.put(newRedImageName, new PixelwiseOperation(ColorComponent.RED).apply(source));
    images.put(newGreenImageName, new PixelwiseOperation(ColorComponent.GREEN).apply(source));
    images.put(newBlueImageName, new PixelwiseOperation(ColorComponent.BLUE).apply(source));
  }

  @Override
  public void combineRGB(String redImageName, String greenImageName, String blueImageName,
                         String newImageName) {
    requireName(newImageName);
    ImagePixel[][] red = find(redImageName);
    ImagePixel[][] green = find(greenImageName);
    ImagePixel[][] blue = find(blueImageName);
    if (!sameSize(red, green) || !sameSize(red, blue)) {
      throw new IllegalArgumentException("Images expected to be combined do not have "
              + "the same dimensions.");
    }
    ImagePixel[][] result = new ImagePixel[red.length][red[0].length];
    for (int x = 0; x < result.length; x++) {
      for (int y = 0; y < result[0].length; y++) {
        result[x][y] = new ImagePixel(red[x][y].getRed(), green[x][y].getGreen(),
                blue[x][y].getBlue());
      }
    }
    images.put(newImageName, result);
  }

  @Override
  public Map<String, int[]> generateHistogram(String imageName) {
    int[] red = new int[256];
    int[] green = new int[256];
    int[] blue = new int[256];
    for (ImagePixel[] column : find(imageName)) {
      for (ImagePixel pixel : column) {
        red[pixel.getRed()]++;
        green[pixel.getGreen()]++;
        blue[pixel.getBlue()]++;
      }
    }
    Map<String, int[]> histogram = new HashMap<>();
    histogram.put("red", red);
    histogram.put("green", green);
    histogram.put("blue", blue);
    return histogram;
  }

  @Override
  public void saveHistogramAsImage(Pixel[][] imagePixels, String imageName) {
    requireName(imageName);
    ImagePixel[][] pixels = new ImagePixel[imagePixels.length][imagePixels[0].length];
    for (int x = 0; x < pixels.length; x++) {
      for (int y = 0; y < pixels[0].length; y++) {
        pixels[x][y] = new ImagePixel(imagePixels[x][y].toRGB());
      }
    }
    images.put(imageName, pixels);
  }

  @Override
  public void createMaskImage(String imageName, int width, int height, String maskImageName) {
    requireName(maskImageName);
    ImagePixel[][] source = find(imageName);
    if (width <= 0 || height <= 0 || width > source.length || height > source[0].length) {
      throw new IllegalArgumentException("Width and height must be positive integers and "
              + "within the original image dimensions.");
    }
    ImagePixel black = new ImagePixel(0, 0, 0);
    ImagePixel white = new ImagePixel(255, 255, 255);
    ImagePixel[][] mask = new ImagePixel[source.length][source[0].length];
    for (int x = 0; x < mask.length; x++) {
      for (int y = 0; y < mask[0].length; y++) {
        mask[x][y] = x < width && y < height ? black : white;
      }
    }
    images.put(maskImageName, mask);
  }

  private void applyComponent(ColorComponent component, String imageName, String maskImageName,
                              String newImageName) {
    apply(new PixelwiseOperation(component), imageName, maskImageName, newImageName, null);
  }

  /**
   * The one path every operation takes: look up, decorate with mask and split view, run, store.
   */
  private void apply(ImageOperation operation, String imageName, String maskImageName,
                     String newImageName, Integer splitPercentage) {
    requireName(newImageName);
    ImagePixel[][] source = find(imageName);
    ImageOperation decorated = operation;
    if (maskImageName != null) {
      decorated = new MaskedOperation(decorated, find(maskImageName));
    }
    if (splitPercentage != null) {
      decorated = new SplitViewOperation(decorated, splitPercentage);
    }
    images.put(newImageName, decorated.apply(source));
  }

  private ImagePixel[][] find(String imageName) {
    requireName(imageName);
    ImagePixel[][] pixels = images.get(imageName);
    if (pixels == null) {
      throw new IllegalArgumentException("Image not found: " + imageName);
    }
    return pixels;
  }

  private void requireName(String imageName) {
    if (imageName == null || imageName.isEmpty()) {
      throw new IllegalArgumentException("Image name cannot be null or empty.");
    }
  }

  private void requireRectangular(int[][] matrix) {
    if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
      throw new IllegalArgumentException("Image matrix cannot be null or empty.");
    }
    for (int[] column : matrix) {
      if (column.length != matrix[0].length) {
        throw new IllegalArgumentException("Image matrix is not rectangular.");
      }
    }
  }

  private boolean sameSize(ImagePixel[][] first, ImagePixel[][] second) {
    return first.length == second.length && first[0].length == second[0].length;
  }

  private int findPeak(int[] counts) {
    int peak = 0;
    for (int i = 1; i < counts.length; i++) {
      if (counts[i] > counts[peak]) {
        peak = i;
      }
    }
    return peak;
  }
}
