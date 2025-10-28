package view;


import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JOptionPane;
import javax.swing.JFileChooser;
import javax.swing.Timer;
import javax.swing.JDialog;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.ImageIcon;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;


import controller.ImageCommandParser;
import model.ImagePixel;
import model.MatrixImage;

/**
 * The `ImageGUIView` class represents the graphical user interface (GUI) for the image
 * manipulation tool.
 * It provides a window with controls for loading, saving, and manipulating images.
 *
 * <p>This class is responsible for:
 * <ul>
 *   <li>Initializing the main application window.</li>
 *   <li>Providing buttons for various image operations.</li>
 *   <li>Displaying the loaded image and its histogram.</li>
 *   <li>Handling user interactions and delegating commands to the `ImageCommandParser`.</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * {@code
 * ImageGUIView view = new ImageGUIView();
 * view.showGUI();
 * }
 * </pre>
 *
 * @see javax.swing.JFrame
 * @see controller.ImageCommandParser
 * @see model.MatrixImage
 */
public class ImageGUIView {
  private JFrame frame;
  private JLabel imageLabel;
  private JLabel histogramLabel;
  private JScrollPane scrollPane;
  private ImageCommandParser parser;
  private JButton[] operationButtons;
  private JButton saveButton;
  private JButton saveHistogramButton;
  private String currentImageName;
  private JSplitPane splitPane;
  private String currentHistogramImageName;

  public ImageGUIView() {
    MatrixImage matrixImageObj = new MatrixImage();
    parser = new ImageCommandParser(matrixImageObj, new ImageConsoleView());
  }

  private void initialize() {
    frame = new JFrame("Graphical Image Manipulation and Enhancement Tool");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    frame.setResizable(true);
    frame.setLayout(new BorderLayout());

    setupImagePanel();
    setupLoadSavePanel();
    setupOperationPanel();
    setupFrameResizeListener();

    frame.setVisible(true);
  }

  private void setupImagePanel() {
    imageLabel = new JLabel();
    imageLabel.setHorizontalAlignment(JLabel.CENTER);
    scrollPane = new JScrollPane(imageLabel);

    histogramLabel = new JLabel();
    histogramLabel.setHorizontalAlignment(JLabel.CENTER);
    JScrollPane histogramScrollPane = new JScrollPane(histogramLabel);

    splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollPane, histogramScrollPane);
    frame.add(splitPane, BorderLayout.CENTER);
  }

  private void setupLoadSavePanel() {
    JPanel loadSavePanel = new JPanel();
    loadSavePanel.setLayout(new BoxLayout(loadSavePanel, BoxLayout.X_AXIS));
    loadSavePanel.add(Box.createHorizontalGlue());

    JButton loadImageButton = addButton(loadSavePanel, "Load Image", e -> loadImage());
    loadImageButton.setBackground(Color.BLUE);
    loadImageButton.setPreferredSize(new Dimension(150, 50));

    saveButton = addButton(loadSavePanel, "Save Image", e -> saveImage(currentImageName));
    saveButton.setPreferredSize(new Dimension(150, 50));
    saveButton.setEnabled(false);

    saveHistogramButton = addButton(loadSavePanel, "Save Histogram", e ->
            saveImage(currentHistogramImageName));
    saveHistogramButton.setPreferredSize(new Dimension(150, 50));
    saveHistogramButton.setEnabled(false);

    loadSavePanel.add(Box.createHorizontalGlue());
    frame.add(loadSavePanel, BorderLayout.SOUTH);

    setupLoadImageButtonTimer(loadImageButton);
  }

  private void setupLoadImageButtonTimer(JButton loadImageButton) {
    Timer timer = new Timer(500, new ActionListener() {
      private boolean highlight = true;

      @Override
      public void actionPerformed(ActionEvent e) {
        loadImageButton.setBackground(highlight ? Color.YELLOW : Color.BLUE);
        highlight = !highlight;
      }
    });
    timer.setInitialDelay(0);
    timer.start();
  }

  private void setupOperationPanel() {
    JPanel operationPanel = new JPanel();
    operationPanel.setLayout(new GridLayout(0, 1));

    operationButtons = new JButton[]{
            addButton(operationPanel, "Flip Horizontal", e -> flipHorizontal()),
            addButton(operationPanel, "Flip Vertical", e -> flipVertical()),
            addButton(operationPanel, "Adjust Brightness", e -> adjustBrightness()),
            addButton(operationPanel, "Preview Red Component", e -> seeRedComponent()),
            addButton(operationPanel, "Preview Green Component", e -> seeGreenComponent()),
            addButton(operationPanel, "Preview Blue Component", e -> seeBlueComponent()),
            addButton(operationPanel, "Blur", e -> blur()),
            addButton(operationPanel, "Sharpen", e -> sharpen()),
            addButton(operationPanel, "Sepia", e -> sepia()),
            addButton(operationPanel, "Greyscale", e -> greyscale()),
            addButton(operationPanel, "Color Correct", e -> colorCorrect()),
            addButton(operationPanel, "Levels Adjust", e -> levelsAdjust()),
            addButton(operationPanel, "Compress", e -> compressImage()),
            addButton(operationPanel, "Downscale Image", e -> resizeImage())
    };

    for (JButton button : operationButtons) {
      button.setEnabled(false);
    }
    frame.add(operationPanel, BorderLayout.WEST);
  }

  private void setupFrameResizeListener() {
    frame.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        Dimension frameSize = frame.getSize();
        int width = (int) (frameSize.width * 0.7);
        int height = (int) (frameSize.height * 0.7);
        scrollPane.setPreferredSize(new Dimension(width, height));
        splitPane.setDividerLocation(0.7);
      }
    });
  }

  private JButton addButton(JPanel panel, String text, ActionListener actionListener) {
    JButton button = new JButton(text);
    button.addActionListener(actionListener);
    panel.add(button);
    return button;
  }

  public void showGUI() {
    initialize();
    frame.setVisible(true);
  }

  private void loadImage() {
    JFileChooser fileChooser = new JFileChooser();
    int returnValue = fileChooser.showOpenDialog(frame);
    if (returnValue == JFileChooser.APPROVE_OPTION) {
      File selectedFile = fileChooser.getSelectedFile();
      String imagePath = selectedFile.getAbsolutePath();
      String fileName = selectedFile.getName();
      currentImageName = extractImageName(fileName);
      String command = "load " + imagePath + " " + currentImageName;
      try {
        parser.parse(command);
        if (fileName.toLowerCase().endsWith(".ppm")) {
          BufferedImage bufferedImage = readPPMImage(imagePath);
          displayLoadedImage(bufferedImage);
        } else {
          displayLoadedImage(imagePath);
        }
        enableButtons();
        showHistogram(currentImageName);
      } catch (IllegalArgumentException e) {
        showErrorDialog("Error loading image: " + e.getMessage());
      }
    }
  }

  private BufferedImage readPPMImage(String imagePath) throws IllegalArgumentException {
    try (Scanner scanner = new Scanner(new File(imagePath))) {
      String format = scanner.next();
      if (!format.equals("P3")) {
        throw new IllegalArgumentException("Unsupported PPM format: " + format);
      }
      int width = scanner.nextInt();
      int height = scanner.nextInt();
      BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
      for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
          int r = scanner.nextInt();
          int g = scanner.nextInt();
          int b = scanner.nextInt();
          int rgb = (r << 16) | (g << 8) | b;
          image.setRGB(x, y, rgb);
        }
      }
      return image;
    } catch (IOException e) {
      throw new IllegalArgumentException("Error reading PPM image: " + e.getMessage());
    }
  }

  private void displayLoadedImage(BufferedImage image) {
    imageLabel.setIcon(new ImageIcon(image));
    imageLabel.revalidate();
    imageLabel.repaint();
  }

  private void displayLoadedImage(String imagePath) {
    imageLabel.setIcon(new ImageIcon(imagePath));
    imageLabel.revalidate();
    imageLabel.repaint();
  }

  private String extractImageName(String fileName) {
    return fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf('.'))
            : fileName;
  }
  
  private void enableButtons() {
    for (JButton button : operationButtons) {
      button.setEnabled(true);
    }
    saveButton.setEnabled(true);
    saveHistogramButton.setEnabled(true);
  }

  private void showErrorDialog(String message) {
    JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  private void saveImage(String imageName) {
    JFileChooser fileChooser = new JFileChooser();
    int returnValue = fileChooser.showSaveDialog(frame);
    if (returnValue == JFileChooser.APPROVE_OPTION) {
      File selectedFile = fileChooser.getSelectedFile();
      String imagePath = selectedFile.getAbsolutePath();
      String command = "save " + imagePath + " " + imageName;
      executeSaveCommand(command);
    }
  }

  private void executeSaveCommand(String command) {
    try {
      parser.parse(command);
      showSuccessDialog("Image saved successfully!");
    } catch (IllegalArgumentException e) {
      showErrorDialog("Error saving image: " + e.getMessage());
    }
  }

  private void flipHorizontal() {
    String newImageName = generateNewImageName("_flipped_horizontal");
    String command = "horizontal-flip " + currentImageName + " " + newImageName.trim();
    executeImageCommand(command, newImageName, "Image flipped horizontally "
            + "successfully!");
  }

  private String generateNewImageName(String suffix) {
    return currentImageName + suffix;
  }

  private void executeImageCommand(String command, String newImageName, String successMessage) {
    try {
      parser.parse(command);
      currentImageName = newImageName;
      reRenderImage();
      showHistogram(currentImageName);
      showSuccessDialog(successMessage);
    } catch (IllegalArgumentException e) {
      showErrorDialog("Error: " + e.getMessage());
    }
  }

  private void flipVertical() {
    String newImageName = generateNewImageName("_flipped_vertical");
    String command = "vertical-flip " + currentImageName + " " + newImageName.trim();
    executeImageCommand(command, newImageName, "Image flipped vertically "
            + "successfully!");
  }

  private void adjustBrightness() {
    String input = JOptionPane.showInputDialog(frame, "Enter brightness value "
            + "(-255 to 255):", "Adjust Brightness", JOptionPane.PLAIN_MESSAGE);
    if (input != null) {
      try {
        int brightnessValue = parseBrightnessValue(input);
        String newImageName = currentImageName + "_brightness_" + brightnessValue;
        applyBrightnessAdjustment(brightnessValue, newImageName);
        currentImageName = newImageName;
        reRenderImage();
        showHistogram(currentImageName);
        showSuccessDialog("Brightness adjusted successfully!");
      } catch (NumberFormatException e) {
        showErrorDialog("Invalid input. Please enter a whole number between -255 and 255.");
      } catch (IllegalArgumentException e) {
        showErrorDialog("Error adjusting brightness: " + e.getMessage());
      }
    }
  }

  private int parseBrightnessValue(String input) throws NumberFormatException {
    int brightnessValue = Integer.parseInt(input);
    if (brightnessValue < -255 || brightnessValue > 255) {
      throw new NumberFormatException("Value out of range");
    }
    return brightnessValue;
  }

  private void applyBrightnessAdjustment(int brightnessValue, String newImageName) {
    String command = "brighten " + brightnessValue + " " + currentImageName + " " + newImageName;
    parser.parse(command);
  }

  private void showSuccessDialog(String message) {
    JOptionPane optionPane = new JOptionPane(message, JOptionPane.INFORMATION_MESSAGE);
    JDialog dialog = optionPane.createDialog(frame, "Success");
    dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
    dialog.setVisible(true);
  }

  private void blur() {
    String newImageName = generateNewImageName("_blurred");
    String command = "blur " + currentImageName + " " + newImageName.trim();

    if (askForSplitPreview()) {
      try {
        int splitPercentage = promptForSplitPercentage();
        command += " split " + splitPercentage;
        executeAdditionalCommand("blur " + currentImageName + " " + newImageName
                + "_split100 split 100");
      } catch (IllegalArgumentException e) {
        showErrorDialog(e.getMessage());
        return;
      }
    }

    applyCommand(command, newImageName);
  }

  private int promptForSplitPercentage() {
    JSpinner splitSpinner = new JSpinner(new SpinnerNumberModel(50, 0,
            100, 1));
    JPanel panel = new JPanel(new GridLayout(1, 2));
    panel.add(new JLabel("Enter split percentage (0-100):"));
    panel.add(splitSpinner);

    int result = JOptionPane.showConfirmDialog(frame, panel, "Split Percentage",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      return (int) splitSpinner.getValue();
    } else {
      throw new IllegalArgumentException("Split percentage input cancelled.");
    }
  }

  private void executeAdditionalCommand(String command) {
    parser.parse(command);
  }

  private void sharpen() {
    String newImageName = generateNewImageName("_sharpened");
    String command = "sharpen " + currentImageName + " " + newImageName.trim();

    if (askForSplitPreview()) {
      try {
        int splitPercentage = promptForSplitPercentage();
        command += " split " + splitPercentage;
        executeAdditionalCommand("sharpen " + currentImageName + " " + newImageName
                + "_split100 split 100");
      } catch (IllegalArgumentException e) {
        showErrorDialog(e.getMessage());
        return;
      }
    }

    applyCommand(command, newImageName);
  }

  private void sepia() {
    String newImageName = generateNewImageName("_sepia");
    String command = "sepia " + currentImageName + " " + newImageName.trim();

    if (askForSplitPreview()) {
      try {
        int splitPercentage = promptForSplitPercentage();
        command += " split " + splitPercentage;
        executeAdditionalCommand("sepia " + currentImageName + " " + newImageName
                + "_split100 split 100");
      } catch (IllegalArgumentException e) {
        showErrorDialog(e.getMessage());
        return;
      }
    }

    applyCommand(command, newImageName);
  }

  private void greyscale() {
    String newImageName = generateNewImageName("_greyscale");
    String command = "greyscale " + currentImageName + " " + newImageName.trim();

    if (askForSplitPreview()) {
      try {
        int splitPercentage = promptForSplitPercentage();
        command += " split " + splitPercentage;
        executeAdditionalCommand("greyscale " + currentImageName + " " + newImageName
                + "_split100 split 100");
      } catch (IllegalArgumentException e) {
        showErrorDialog(e.getMessage());
        return;
      }
    }

    applyCommand(command, newImageName);
  }

  private boolean askForSplitPreview() {
    JOptionPane optionPane = new JOptionPane("Do you want a split preview?",
            JOptionPane.QUESTION_MESSAGE, JOptionPane.YES_NO_OPTION);
    JDialog dialog = optionPane.createDialog(frame, "Split Preview");
    dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
    dialog.setVisible(true);
    int response = (int) optionPane.getValue();
    return response == JOptionPane.YES_OPTION;
  }

  private void applyCommand(String command, String newImageName) {
    String originalImageName = currentImageName;
    boolean splitPreview = command.contains("split");

    try {
      parser.parse(command);
      currentImageName = newImageName;
      reRenderImage();
      if (splitPreview) {
        currentImageName = newImageName + "_split100";
      }
      showHistogram(currentImageName);

      boolean keepChanges = confirmChanges(newImageName);
      if (!keepChanges) {
        currentImageName = originalImageName;
      }
      reRenderImage();
      showHistogram(currentImageName);

      if (!keepChanges) {
        JOptionPane.showMessageDialog(frame, "Image changes discarded.",
                "Changes Discarded", JOptionPane.INFORMATION_MESSAGE);
      } else {
        JOptionPane.showMessageDialog(frame, "Image sepia applied successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
      }
    } catch (IllegalArgumentException e) {
      JOptionPane.showMessageDialog(frame, "Error applying sepia: " + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private boolean confirmChanges(String newImageName) {
    JOptionPane optionPane = new JOptionPane("Do you want to keep the changes?",
            JOptionPane.QUESTION_MESSAGE, JOptionPane.YES_NO_OPTION);
    JDialog dialog = optionPane.createDialog(frame, "Keep Changes");
    dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
    dialog.setVisible(true);
    int keepChanges = (int) optionPane.getValue();
    if (keepChanges == JOptionPane.NO_OPTION) {
      parser.removeImage(newImageName);
      if (newImageName.contains("_split100")) {
        parser.removeImage(newImageName + "_split100");
      }
      return false;
    }
    return true;
  }

  private void colorCorrect() {
    String newImageName = currentImageName + "_color_corrected";
    String command = "color-correct " + currentImageName + " " + newImageName.trim();

    if (askForSplitPreview()) {
      try {
        int splitPercentage = promptForSplitPercentage();
        command += " split " + splitPercentage;
        executeAdditionalCommand("color-correct " + currentImageName + " " + newImageName
                + "_split100 split 100");
      } catch (IllegalArgumentException e) {
        showErrorDialog(e.getMessage());
        return;
      }
    }

    applyCommand(command, newImageName);
  }

  private void levelsAdjust() {
    String blackPointStr = promptForPoint("Enter black point (0-255):");
    String midPointStr = promptForPoint("Enter mid point (0-255):");
    String whitePointStr = promptForPoint("Enter white point (0-255):");

    if (blackPointStr != null && midPointStr != null && whitePointStr != null) {
      try {
        int blackPoint = parsePoint(blackPointStr);
        int midPoint = parsePoint(midPointStr);
        int whitePoint = parsePoint(whitePointStr);

        validatePoints(blackPoint, midPoint, whitePoint);

        String command = createLevelsAdjustCommand(blackPoint, midPoint, whitePoint);
        applyCommand(command, currentImageName + "_levels_adjusted");
      } catch (NumberFormatException e) {
        showErrorDialog("Invalid input. Please enter whole numbers between 0 and 255.");
      } catch (IllegalArgumentException e) {
        showErrorDialog("Error adjusting levels: " + e.getMessage());
      }
    }
  }

  private String createLevelsAdjustCommand(int blackPoint, int midPoint, int whitePoint) {
    String newImageName = currentImageName + "_levels_adjusted";
    String command = "levels-adjust " + blackPoint + " " + midPoint + " " + whitePoint + " "
            + currentImageName + " " + newImageName;

    if (askForSplitPreview()) {
      try {
        int splitPercentage = promptForSplitPercentage();
        command += " split " + splitPercentage;
        executeAdditionalCommand("levels-adjust " + blackPoint + " " + midPoint + " " + whitePoint
                + " " + currentImageName + " " + newImageName + "_split100 split 100");
      } catch (IllegalArgumentException e) {
        showErrorDialog(e.getMessage());
      }
    }

    return command;
  }

  private String promptForPoint(String message) {
    return JOptionPane.showInputDialog(frame, message, "Levels Adjust",
            JOptionPane.PLAIN_MESSAGE);
  }

  private int parsePoint(String pointStr) throws NumberFormatException {
    return Integer.parseInt(pointStr);
  }

  private void validatePoints(int blackPoint, int midPoint, int whitePoint) {
    if (blackPoint < 0 || blackPoint > 255 || midPoint < 0 || midPoint > 255 || whitePoint < 0
            || whitePoint > 255) {
      throw new NumberFormatException("Values out of range");
    }

    if (!(blackPoint < midPoint && midPoint < whitePoint)) {
      throw new IllegalArgumentException("Values must be in ascending order: black < mid < white");
    }
  }

  private void compressImage() {
    JSpinner compressionSpinner = new JSpinner(new SpinnerNumberModel(50, 1,
            99, 1));
    JPanel panel = new JPanel(new GridLayout(1, 2));
    panel.add(new JLabel("Enter compression percentage:"));
    panel.add(compressionSpinner);

    int result = JOptionPane.showConfirmDialog(frame, panel, "Compress Image",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      int compressionPercentage = (int) compressionSpinner.getValue();
      String newImageName = generateNewImageName("_compressed_" + compressionPercentage);
      String command = createCompressCommand(compressionPercentage, newImageName);
      executeImageCommand(command, newImageName, "Image compressed successfully!");
    }
  }

  private String createCompressCommand(int compressionPercentage, String newImageName) {
    return "compress " + compressionPercentage + " " + currentImageName + " " + newImageName;
  }

  private void reRenderImage() {
    try {
      ImagePixel[][] imageMatrix = parser.getImagePixels(currentImageName);
      BufferedImage bufferedImage = convertToBufferedImage(imageMatrix);
      imageLabel.setIcon(new ImageIcon(bufferedImage));
      imageLabel.revalidate();
      imageLabel.repaint();
    } catch (IllegalArgumentException e) {
      JOptionPane.showMessageDialog(frame, "Error rendering image: " + e.getMessage(),
              "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private BufferedImage convertToBufferedImage(ImagePixel[][] imageMatrix) {
    int width = imageMatrix.length;
    int height = imageMatrix[0].length;
    BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        bufferedImage.setRGB(i, j, imageMatrix[i][j].toRGB());
      }
    }
    return bufferedImage;
  }

  private void showHistogram(String imageName) {
    String histogramImageName = imageName + "_histogram";
    String command = "histogram " + imageName + " " + histogramImageName;
    try {
      parser.parse(command);
      currentHistogramImageName = histogramImageName;
      ImagePixel[][] histogramMatrix = parser.getImagePixels(histogramImageName);
      BufferedImage histogramImage = convertToBufferedImage(histogramMatrix);
      histogramLabel.setIcon(new ImageIcon(histogramImage));
      histogramLabel.revalidate();
      histogramLabel.repaint();
    } catch (IllegalArgumentException e) {
      JOptionPane.showMessageDialog(frame, "Error generating histogram: "
              + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void seeRedComponent() {
    String newImageName = currentImageName + "_red";
    String command = "red-component " + currentImageName + " " + newImageName;
    try {
      parser.parse(command);
      String originalImageName = currentImageName;
      currentImageName = newImageName;
      reRenderImage();
      showHistogram(currentImageName);
      showSuccessDialog("Red component applied successfully!");
      currentImageName = originalImageName;
    } catch (IllegalArgumentException e) {
      showErrorDialog("Error applying red component: " + e.getMessage());
    }
  }

  private void seeGreenComponent() {
    String newImageName = currentImageName + "_green";
    String command = "green-component " + currentImageName + " " + newImageName;
    try {
      parser.parse(command);
      String originalImageName = currentImageName;
      currentImageName = newImageName;
      reRenderImage();
      showHistogram(currentImageName);
      showSuccessDialog("Green component applied successfully!");
      currentImageName = originalImageName;
    } catch (IllegalArgumentException e) {
      showErrorDialog("Error applying red component: " + e.getMessage());
    }
  }

  private void seeBlueComponent() {
    String newImageName = currentImageName + "_blue";
    String command = "blue-component " + currentImageName + " " + newImageName;
    try {
      parser.parse(command);
      String originalImageName = currentImageName;
      currentImageName = newImageName;
      reRenderImage();
      showHistogram(currentImageName);
      showSuccessDialog("Blue component applied successfully!");
      currentImageName = originalImageName;
    } catch (IllegalArgumentException e) {
      showErrorDialog("Error applying red component: " + e.getMessage());
    }
  }

  private void resizeImage() {
    ImagePixel[][] imageMatrix = parser.getImagePixels(currentImageName);
    int maxWidth = imageMatrix.length;
    int maxHeight = imageMatrix[0].length;

    JSpinner widthSpinner = new JSpinner(new SpinnerNumberModel(maxWidth, 1,
            maxWidth, 1));
    JSpinner heightSpinner = new JSpinner(new SpinnerNumberModel(maxHeight, 1,
            maxHeight, 1));

    JPanel panel = new JPanel(new GridLayout(2, 2));
    panel.add(new JLabel("Enter new width:"));
    panel.add(widthSpinner);
    panel.add(new JLabel("Enter new height:"));
    panel.add(heightSpinner);

    int result = JOptionPane.showConfirmDialog(frame, panel, "Resize Image",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      int newWidth = (int) widthSpinner.getValue();
      int newHeight = (int) heightSpinner.getValue();

      String newImageName = generateNewImageName("_resized_" + newWidth + "x" + newHeight);
      try {
        parser.resizeImage(currentImageName, newImageName, newWidth, newHeight);
        currentImageName = newImageName;
        reRenderImage();
        showHistogram(currentImageName);
        showSuccessDialog("Image resized successfully!");
      } catch (IllegalArgumentException e) {
        showErrorDialog("Error resizing image: " + e.getMessage());
      }
    }
  }
}