package web;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import controller.ImageCommandParser;
import model.Image;
import model.MatrixImage;
import model.Pixel;

/**
 * Runs the edits of one web request. Each call has its own model, so nothing about a photo is kept
 * once the call returns.
 */
final class PhotoEditor {
  private static final String MASK = "mask";

  /**
   * Applies the steps in order.
   *
   * @param photo  the uploaded file
   * @param steps  the edits
   * @param format "jpeg" or "png"
   * @return the edited photo and its histogram
   * @throws IOException if the photo cannot be decoded or encoded
   */
  Result edit(byte[] photo, List<EditStep> steps, String format) throws IOException {
    Image model = new MatrixImage();
    ImageCommandParser controller = new ImageCommandParser(model, new SilentView());
    String current = "photo0";
    model.loadImage(PhotoCodec.decode(photo), current);

    for (int i = 0; i < steps.size(); i++) {
      EditStep step = steps.get(i);
      String next = "photo" + (i + 1);
      Pixel[][] pixels = controller.getImagePixels(current);
      int[][] mask = step.createMask(pixels.length, pixels[0].length);
      if (mask != null) {
        model.loadImage(mask, MASK);
      }
      controller.execute(step.toCommand(current, MASK, next));
      if (mask != null) {
        model.removeImage(MASK);
      }
      model.removeImage(current);
      current = next;
    }

    return new Result(PhotoCodec.encode(model.saveImage(current), format),
            packHistogram(model.generateHistogram(current)));
  }

  /** Scales each channel to 0-255 and writes it as hex, small enough for a response header. */
  private String packHistogram(Map<String, int[]> histogram) {
    StringBuilder packed = new StringBuilder();
    for (String channel : new String[]{"red", "green", "blue"}) {
      int[] counts = histogram.get(channel);
      int max = 1;
      for (int count : counts) {
        max = Math.max(max, count);
      }
      for (int count : counts) {
        packed.append(String.format("%02x", (int) (255L * count / max)));
      }
    }
    return packed.toString();
  }

  /**
   * An edited photo.
   */
  static final class Result {
    final byte[] photo;
    final String histogram;

    Result(byte[] photo, String histogram) {
      this.photo = photo;
      this.histogram = histogram;
    }
  }
}
