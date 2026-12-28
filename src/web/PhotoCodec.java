package web;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

import io.ImageConverter;
import model.Pixel;

/**
 * Turns uploaded bytes into pixels and back.
 */
final class PhotoCodec {
  static final int MAX_SIDE = 1200;
  private static final float JPEG_QUALITY = 0.9f;

  static {
    ImageIO.setUseCache(false);
  }

  private PhotoCodec() {
  }

  /**
   * Decodes a photo. The size is read from the header first, so a small file that claims to be
   * enormous is refused before any memory is set aside for it.
   */
  static int[][] decode(byte[] bytes) throws IOException {
    try (ImageInputStream input = ImageIO.createImageInputStream(
            new ByteArrayInputStream(bytes))) {
      Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
      if (!readers.hasNext()) {
        throw new IllegalArgumentException("This file is not a photo the editor can read.");
      }
      ImageReader reader = readers.next();
      try {
        reader.setInput(input, true, true);
        if (reader.getWidth(0) > MAX_SIDE || reader.getHeight(0) > MAX_SIDE) {
          throw new IllegalArgumentException("Photos can be at most " + MAX_SIDE
                  + " pixels on each side.");
        }
        return ImageConverter.toMatrix(reader.read(0));
      } finally {
        reader.dispose();
      }
    }
  }

  static byte[] encode(Pixel[][] pixels, String format) throws IOException {
    BufferedImage image = ImageConverter.toBufferedImage(pixels);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ImageWriter writer = ImageIO.getImageWritersByFormatName(format).next();
    try (ImageOutputStream output = ImageIO.createImageOutputStream(bytes)) {
      ImageWriteParam param = writer.getDefaultWriteParam();
      if (format.equals("jpeg")) {
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(JPEG_QUALITY);
      }
      writer.setOutput(output);
      writer.write(null, new IIOImage(image, null, null), param);
    } finally {
      writer.dispose();
    }
    return bytes.toByteArray();
  }
}
