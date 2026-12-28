package model.operation;

import java.util.function.ToIntFunction;

import model.ImagePixel;

/**
 * The components that can be extracted from an image. Each one reduces a pixel to a single value,
 * which is then shown as grey.
 */
public enum ColorComponent implements PixelTransform {
  RED(ImagePixel::getRed),
  GREEN(ImagePixel::getGreen),
  BLUE(ImagePixel::getBlue),
  VALUE(p -> Math.max(Math.max(p.getRed(), p.getGreen()), p.getBlue())),
  INTENSITY(p -> (p.getRed() + p.getGreen() + p.getBlue()) / 3),
  LUMA(p -> (int) (0.2126 * p.getRed() + 0.7152 * p.getGreen() + 0.0722 * p.getBlue()));

  private final ToIntFunction<ImagePixel> extractor;

  ColorComponent(ToIntFunction<ImagePixel> extractor) {
    this.extractor = extractor;
  }

  @Override
  public ImagePixel transform(ImagePixel pixel) {
    int value = extractor.applyAsInt(pixel);
    return new ImagePixel(value, value, value);
  }
}
