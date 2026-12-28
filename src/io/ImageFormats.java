package io;

import java.util.Locale;

/**
 * Factory that picks the {@link ImageFormat} for a file from its extension.
 */
public final class ImageFormats {

  private ImageFormats() {
  }

  /**
   * Finds the format for a path.
   *
   * @param path the image file path
   * @return the matching format
   * @throws IllegalArgumentException if the path has no extension
   */
  public static ImageFormat forPath(String path) {
    int dot = path.lastIndexOf('.');
    if (dot <= Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'))) {
      throw new IllegalArgumentException("File must have an extension.");
    }
    String extension = path.substring(dot + 1).toLowerCase(Locale.ROOT);
    return extension.equals("ppm") ? new PpmFormat() : new StandardFormat(extension);
  }
}
