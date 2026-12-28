package io;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import model.Pixel;

/**
 * Formats that Java supports out of the box, such as PNG, JPG and BMP.
 */
public class StandardFormat implements ImageFormat {
  private final String extension;

  /**
   * Creates the format.
   *
   * @param extension the file extension without the dot
   */
  public StandardFormat(String extension) {
    this.extension = extension;
  }

  @Override
  public int[][] read(File file) throws IOException {
    BufferedImage image = ImageIO.read(file);
    if (image == null) {
      throw new IOException("Not a supported image file: " + file.getName());
    }
    return ImageConverter.toMatrix(image);
  }

  @Override
  public void write(Pixel[][] pixels, File file) throws IOException {
    // ImageIO reports an unknown format by returning false, not by throwing.
    if (!ImageIO.write(ImageConverter.toBufferedImage(pixels), extension, file)) {
      throw new IOException("Unsupported image format: " + extension);
    }
  }
}
