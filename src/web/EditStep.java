package web;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * One edit in a web request, written as name[:number,number...][@x,y,width,height]. For example
 * "sepia", "brighten:30" or "blur@10,10,200,150", where the part after @ is the area to change.
 * Only the names listed here are accepted, so a request can never reach load, save or run.
 */
final class EditStep {
  private static final int MAX_STEPS = 12;
  private static final Set<String> FILTERS = Set.of("sepia", "greyscale", "blur", "sharpen",
          "red-component", "green-component", "blue-component", "value-component",
          "luma-component", "intensity-component");
  private static final Map<String, Integer> OTHER_ARGUMENT_COUNTS = Map.of("horizontal-flip", 0,
          "vertical-flip", 0, "color-correct", 0, "brighten", 1, "compress", 1, "downscale", 2,
          "levels-adjust", 3);

  private final String name;
  private final int[] numbers;
  private final int[] area;

  private EditStep(String name, int[] numbers, int[] area) {
    this.name = name;
    this.numbers = numbers;
    this.area = area;
  }

  /**
   * Parses a list of steps separated by semicolons.
   *
   * @param text the steps, or null for none
   * @return the steps in order
   * @throws IllegalArgumentException if any step is unknown or malformed
   */
  static List<EditStep> parseAll(String text) {
    if (text == null || text.isEmpty()) {
      return Collections.emptyList();
    }
    String[] parts = text.split(";");
    if (parts.length > MAX_STEPS) {
      throw new IllegalArgumentException("At most " + MAX_STEPS + " edits can be combined.");
    }
    return Arrays.stream(parts).map(EditStep::parse).collect(Collectors.toList());
  }

  private static EditStep parse(String text) {
    String[] edit = text.split("@", 2);
    String[] call = edit[0].split(":", 2);
    String name = call[0];
    boolean isFilter = FILTERS.contains(name);
    if (!isFilter && !OTHER_ARGUMENT_COUNTS.containsKey(name)) {
      throw new IllegalArgumentException("Unknown edit: " + name);
    }
    int[] numbers = call.length == 2 ? parseNumbers(call[1]) : new int[0];
    if (numbers.length != (isFilter ? 0 : OTHER_ARGUMENT_COUNTS.get(name))) {
      throw new IllegalArgumentException("Wrong number of values for " + name);
    }
    int[] area = edit.length == 2 ? parseNumbers(edit[1]) : null;
    if (area != null && (!isFilter || area.length != 4)) {
      throw new IllegalArgumentException("This edit cannot be limited to that area: " + name);
    }
    return new EditStep(name, numbers, area);
  }

  private static int[] parseNumbers(String text) {
    try {
      return Arrays.stream(text.split(",")).mapToInt(Integer::parseInt).toArray();
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Expected whole numbers but got: " + text);
    }
  }

  /**
   * Builds the command that {@link controller.ImageCommandParser} runs for this step.
   *
   * @param source      the source image name
   * @param mask        the mask image name, used only when this step has an area
   * @param destination the new image name
   * @return the command name and its arguments
   */
  String[] toCommand(String source, String mask, String destination) {
    List<String> tokens = new ArrayList<>();
    tokens.add(name);
    List<String> values = Arrays.stream(numbers).mapToObj(String::valueOf)
            .collect(Collectors.toList());
    if (!name.equals("downscale")) {
      tokens.addAll(values);
    }
    tokens.add(source);
    if (area != null) {
      tokens.add(mask);
    }
    tokens.add(destination);
    if (name.equals("downscale")) {
      tokens.addAll(values);
    }
    return tokens.toArray(new String[0]);
  }

  /**
   * Builds the mask for this step: black inside the area, white elsewhere.
   *
   * @param width  the image width
   * @param height the image height
   * @return the mask as packed RGB values, or null if the step covers the whole image
   */
  int[][] createMask(int width, int height) {
    if (area == null) {
      return null;
    }
    int[][] mask = new int[width][height];
    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        boolean inside = x >= area[0] && x - area[0] < area[2]
                && y >= area[1] && y - area[1] < area[3];
        mask[x][y] = inside ? 0x000000 : 0xFFFFFF;
      }
    }
    return mask;
  }
}
