package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;

import controller.ImageController;
import io.ImageConverter;
import model.Pixel;

/**
 * Swing window. Holds no image logic: every button sends a command to the controller and then
 * redraws the current image and its histogram.
 */
public class ImageGUIView implements GuiView {
  private static final String HISTOGRAM_NAME = "current-histogram";
  private static final Dimension BUTTON_SIZE = new Dimension(150, 50);

  private final ImageController controller;
  // Buttons that only make sense once an image is loaded.
  private final List<JButton> imageButtons = new ArrayList<>();
  private final JFileChooser fileChooser = new JFileChooser(System.getProperty("user.dir"));
  private final JLabel imageLabel = new JLabel("", JLabel.CENTER);
  private final JLabel histogramLabel = new JLabel("", JLabel.CENTER);
  private JFrame frame;
  private String currentImageName;

  /**
   * Creates the view.
   *
   * @param controller the controller that runs the commands
   */
  public ImageGUIView(ImageController controller) {
    this.controller = controller;
  }

  @Override
  public void showGUI() {
    frame = new JFrame("Graphical Image Manipulation and Enhancement Tool");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(1200, 800);
    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    frame.setLayout(new BorderLayout());
    addImagePanel();
    addFilePanel();
    addOperationPanel();
    imageButtons.forEach(button -> button.setEnabled(false));
    frame.setVisible(true);
  }

  private void addImagePanel() {
    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            new JScrollPane(imageLabel), new JScrollPane(histogramLabel));
    frame.add(splitPane, BorderLayout.CENTER);
    frame.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        splitPane.setDividerLocation(0.7);
      }
    });
  }

  private void addFilePanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
    panel.add(Box.createHorizontalGlue());
    JButton loadButton = new JButton("Load Image");
    loadButton.addActionListener(e -> loadImage());
    panel.add(loadButton);
    addImageButton(panel, "Save Image", () -> saveImage(currentImageName));
    addImageButton(panel, "Save Histogram", () -> saveImage(HISTOGRAM_NAME));
    for (Component component : panel.getComponents()) {
      if (component instanceof JButton) {
        component.setPreferredSize(BUTTON_SIZE);
      }
    }
    panel.add(Box.createHorizontalGlue());
    frame.add(panel, BorderLayout.SOUTH);
    blinkUntilImageLoaded(loadButton);
  }

  private void blinkUntilImageLoaded(JButton button) {
    Color normal = button.getBackground();
    Timer timer = new Timer(500, null);
    timer.addActionListener(e -> {
      if (currentImageName != null) {
        button.setBackground(normal);
        timer.stop();
      } else {
        button.setBackground(button.getBackground() == Color.YELLOW ? normal : Color.YELLOW);
      }
    });
    timer.start();
  }

  private void addOperationPanel() {
    JPanel panel = new JPanel(new GridLayout(0, 1));
    addImageButton(panel, "Flip Horizontal", () -> apply("flipped_horizontal",
            "horizontal-flip"));
    addImageButton(panel, "Flip Vertical", () -> apply("flipped_vertical", "vertical-flip"));
    addImageButton(panel, "Adjust Brightness", this::adjustBrightness);
    addImageButton(panel, "Preview Red Component", () -> previewComponent("red"));
    addImageButton(panel, "Preview Green Component", () -> previewComponent("green"));
    addImageButton(panel, "Preview Blue Component", () -> previewComponent("blue"));
    addImageButton(panel, "Blur", () -> applyWithPreview("Blur", "blurred", "blur"));
    addImageButton(panel, "Sharpen", () -> applyWithPreview("Sharpen", "sharpened", "sharpen"));
    addImageButton(panel, "Sepia", () -> applyWithPreview("Sepia", "sepia", "sepia"));
    addImageButton(panel, "Greyscale", () -> applyWithPreview("Greyscale", "greyscale",
            "greyscale"));
    addImageButton(panel, "Color Correct", () -> applyWithPreview("Color correction",
            "color_corrected", "color-correct"));
    addImageButton(panel, "Levels Adjust", this::adjustLevels);
    addImageButton(panel, "Compress", this::compress);
    addImageButton(panel, "Downscale Image", this::downscale);
    frame.add(panel, BorderLayout.WEST);
  }

  /**
   * Adds a button that needs a loaded image. Any command failure is shown in one place, here.
   */
  private void addImageButton(JPanel panel, String text, Runnable action) {
    JButton button = new JButton(text);
    button.addActionListener(e -> runSafely(action));
    imageButtons.add(button);
    panel.add(button);
  }

  private void runSafely(Runnable action) {
    try {
      action.run();
    } catch (IllegalArgumentException e) {
      JOptionPane.showMessageDialog(frame, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void loadImage() {
    if (fileChooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) {
      return;
    }
    File file = fileChooser.getSelectedFile();
    runSafely(() -> {
      String name = uniqueName(file.getName());
      controller.execute("load", file.getAbsolutePath(), name);
      showAsCurrent(name);
      imageButtons.forEach(button -> button.setEnabled(true));
    });
  }

  private String uniqueName(String fileName) {
    int dot = fileName.lastIndexOf('.');
    String base = dot > 0 ? fileName.substring(0, dot) : fileName;
    String name = base;
    for (int i = 2; controller.hasImage(name); i++) {
      name = base + "_" + i;
    }
    return name;
  }

  private void saveImage(String imageName) {
    if (fileChooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
      controller.execute("save", fileChooser.getSelectedFile().getAbsolutePath(), imageName);
      showInfo("Image saved successfully!");
    }
  }

  /** Runs a "command... source destination" command and makes the result the current image. */
  private void apply(String suffix, String... command) {
    String result = currentImageName + "_" + suffix;
    controller.execute(append(command, currentImageName, result));
    showAsCurrent(result);
  }

  /** Like apply, but offers a split view and lets the user discard the result. */
  private void applyWithPreview(String label, String suffix, String... command) {
    String result = currentImageName + "_" + suffix;
    String preview = result + "_preview";
    Integer split = null;
    if (confirm("Do you want a split preview?", "Split Preview")) {
      split = askForNumber("Split Percentage", "Enter split percentage (0-100):", 50, 0, 100);
      if (split == null) {
        return;
      }
    }
    controller.execute(append(command, currentImageName, result));
    if (split != null) {
      controller.execute(append(command, currentImageName, preview, "split",
              String.valueOf(split)));
    }
    showImage(split != null ? preview : result);
    showHistogram(result);
    boolean keep = confirm("Do you want to keep the changes?", "Keep Changes");
    if (split != null) {
      controller.removeImage(preview);
    }
    if (keep) {
      showAsCurrent(result);
      showInfo(label + " applied successfully!");
    } else {
      controller.removeImage(result);
      showAsCurrent(currentImageName);
    }
  }

  private void previewComponent(String component) {
    String preview = currentImageName + "_" + component;
    controller.execute(component + "-component", currentImageName, preview);
    showImage(preview);
    showHistogram(preview);
    showInfo("Showing the " + component + " component. Close this to go back to the image.");
    controller.removeImage(preview);
    showAsCurrent(currentImageName);
  }

  private void adjustBrightness() {
    Integer amount = askForNumber("Adjust Brightness", "Enter brightness (-255 to 255):", 0, -255,
            255);
    if (amount != null) {
      apply("brightness_" + amount, "brighten", String.valueOf(amount));
    }
  }

  private void adjustLevels() {
    JSpinner black = spinner(0, 0, 255);
    JSpinner mid = spinner(128, 0, 255);
    JSpinner white = spinner(255, 0, 255);
    if (showForm("Levels Adjust", new String[]{"Black point:", "Mid point:", "White point:"},
            black, mid, white)) {
      applyWithPreview("Levels adjustment", "levels_adjusted", "levels-adjust",
              black.getValue().toString(), mid.getValue().toString(),
              white.getValue().toString());
    }
  }

  private void compress() {
    Integer percentage = askForNumber("Compress Image", "Enter compression percentage:", 50, 1,
            99);
    if (percentage != null) {
      apply("compressed_" + percentage, "compress", String.valueOf(percentage));
    }
  }

  private void downscale() {
    Pixel[][] pixels = controller.getImagePixels(currentImageName);
    JSpinner width = spinner(pixels.length, 1, pixels.length);
    JSpinner height = spinner(pixels[0].length, 1, pixels[0].length);
    if (showForm("Downscale Image", new String[]{"New width:", "New height:"}, width, height)) {
      String result = currentImageName + "_" + width.getValue() + "x" + height.getValue();
      controller.execute("downscale", currentImageName, result, width.getValue().toString(),
              height.getValue().toString());
      showAsCurrent(result);
    }
  }

  private void showAsCurrent(String imageName) {
    currentImageName = imageName;
    showImage(imageName);
    showHistogram(imageName);
  }

  private void showImage(String imageName) {
    imageLabel.setIcon(iconOf(imageName));
  }

  private void showHistogram(String imageName) {
    controller.execute("histogram", imageName, HISTOGRAM_NAME);
    histogramLabel.setIcon(iconOf(HISTOGRAM_NAME));
  }

  private ImageIcon iconOf(String imageName) {
    return new ImageIcon(ImageConverter.toBufferedImage(controller.getImagePixels(imageName)));
  }

  private Integer askForNumber(String title, String prompt, int initial, int min, int max) {
    JSpinner spinner = spinner(initial, min, max);
    return showForm(title, new String[]{prompt}, spinner) ? (Integer) spinner.getValue() : null;
  }

  private JSpinner spinner(int initial, int min, int max) {
    return new JSpinner(new SpinnerNumberModel(initial, min, max, 1));
  }

  private boolean showForm(String title, String[] labels, JSpinner... fields) {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    for (int i = 0; i < fields.length; i++) {
      panel.add(new JLabel(labels[i]));
      panel.add(fields[i]);
    }
    return JOptionPane.showConfirmDialog(frame, panel, title, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
  }

  private boolean confirm(String question, String title) {
    return JOptionPane.showConfirmDialog(frame, question, title, JOptionPane.YES_NO_OPTION)
            == JOptionPane.YES_OPTION;
  }

  private void showInfo(String message) {
    JOptionPane.showMessageDialog(frame, message, "Success", JOptionPane.INFORMATION_MESSAGE);
  }

  private static String[] append(String[] command, String... more) {
    String[] all = Arrays.copyOf(command, command.length + more.length);
    System.arraycopy(more, 0, all, command.length, more.length);
    return all;
  }
}
