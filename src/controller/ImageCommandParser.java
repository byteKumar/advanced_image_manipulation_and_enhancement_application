package controller;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import model.Image;
import model.ImagePixel;
import view.ImageConsoleView;
import view.ImageGUIView;
import view.ImageResizer;

/**
 * Class to parse and execute commands for an image.
 * <p>
 * This class implements the `CommandParser` interface and provides functionality to parse
 * and execute various image processing commands. It interacts with an `Image` object to
 * perform operations such as loading, saving, and applying different image transformations.
 * </p>
 * <p>
 * The class supports both interactive mode, where commands are entered by the user, and
 * script mode, where commands are read from a script file. It uses an `ImageConsoleView`
 * to display messages and get user input in interactive mode.
 * </p>
 */
public class ImageCommandParser implements CommandParser {
  private Image matrixImageObj;
  private ImageConsoleView imageConsoleView;
  private Map<String, Consumer<String[]>> commandHandlers;
  private ImageGUIView imageGUIView;

  /**
   * Constructor for ImageCommandParser, initializes the matrixImageObj.
   */
  public ImageCommandParser(Image matrixImageObj, ImageConsoleView imageConsoleView) {
    this.matrixImageObj = matrixImageObj;
    this.imageConsoleView = imageConsoleView;
    initializeCommandHandlers();
  }

  /**
   * Constructor for ImageCommandParser, initializes the matrixImageObj with GUI view.
   */
  public ImageCommandParser(Image matrixImageObj, ImageConsoleView imageConsoleView,
                            ImageGUIView imageGUIView) {
    this.matrixImageObj = matrixImageObj;
    this.imageConsoleView = imageConsoleView;
    this.imageGUIView = imageGUIView;
    initializeCommandHandlers();
  }

  /**
   * Method to parse the command and execute the corresponding handler.
   */
  private void initializeCommandHandlers() {
    commandHandlers = new HashMap<>();
    commandHandlers.put("load", this::handleLoad);
    commandHandlers.put("save", this::handleSave);
    commandHandlers.put("red-component", this::handleRedComponent); //
    commandHandlers.put("green-component", this::handleGreenComponent); //
    commandHandlers.put("blue-component", this::handleBlueComponent); //
    commandHandlers.put("value-component", this::handleValueComponent); //
    commandHandlers.put("greyscale", this::handleGreyscale); // // 1
    commandHandlers.put("luma-component", this::handleLumaComponent); //
    commandHandlers.put("intensity-component", this::handleIntensityComponent); //
    commandHandlers.put("horizontal-flip", this::handleHorizontalFlip);
    commandHandlers.put("vertical-flip", this::handleVerticalFlip);
    commandHandlers.put("brighten", this::handleBrighten);
    commandHandlers.put("rgb-split", this::handleRgbSplit);
    commandHandlers.put("rgb-combine", this::handleRgbCombine);
    commandHandlers.put("blur", this::handleBlur); // // 1
    commandHandlers.put("sharpen", this::handleSharpen); // // 1
    commandHandlers.put("sepia", this::handleSepia); // // 1
    commandHandlers.put("run", this::handleRun);
    commandHandlers.put("exit", parts -> handleExit());
    commandHandlers.put("histogram", this::handleHistogram);
    commandHandlers.put("color-correct", this::handleColorCorrect); //->
    commandHandlers.put("levels-adjust", this::handleLevelsAdjust); //->
    commandHandlers.put("compress", this::handleCompress);
    commandHandlers.put("downscale", this::handleDownscale);
    commandHandlers.put("mask-image", this::handleCreateMaskImage);
  }

  /**
   * Method to run the interactive mode.
   */
  public void runInteractiveMode() throws IllegalArgumentException {
    imageConsoleView.displayMessage("Enter commands (type 'exit' to quit):");

    while (true) {
      String input = imageConsoleView.getUserInput();

      if (input.equalsIgnoreCase("exit")) {
        imageConsoleView.displayMessage("✔ Exiting the application...");
        break;
      }

      try {
        parse(input);
      } catch (IllegalArgumentException | UnsupportedOperationException e) {
        imageConsoleView.displayMessage("✖ Error: " + e.getMessage());
      }
    }
  }

  @Override
  public void parse(String commandLine) throws IllegalArgumentException {
    String[] parts = commandLine.trim().split("\\s+");
    String command = parts[0];
    Consumer<String[]> handler = commandHandlers.get(command);
    if (handler != null) {
      handler.accept(parts);
    } else {
      throw new IllegalArgumentException("Invalid command: " + command);
    }
  }

  private void handleDownscale(String[] parts) throws IllegalArgumentException {
    if (parts.length != 5) {
      throw new IllegalArgumentException("Invalid downscale command. Usage: downscale <imageName> "
              + "<newImageName> <newWidth> <newHeight>");
    }
    String imageName = parts[1];
    String newImageName = parts[2];
    int newWidth = Integer.parseInt(parts[3]);
    int newHeight = Integer.parseInt(parts[4]);
    try {
      new MatrixImageCommand().downscale(matrixImageObj, imageName, newImageName, newWidth,
              newHeight);
    } catch (Exception e) {
      System.out.println("✖ Error downscaling image '" + imageName + "': " + e.getMessage());
      throw new IllegalArgumentException("Error downscaling image '" + imageName + "': "
              + e.getMessage());
    }
  }

  private void handleCreateMaskImage(String[] parts) throws IllegalArgumentException {
    if (parts.length != 5) {
      throw new IllegalArgumentException("Invalid create-mask-image command. Usage: "
              + "create-mask-image <imageName> <width> <height> <maskImageName>");
    }
    String imageName = parts[1];
    int width = Integer.parseInt(parts[2]);
    int height = Integer.parseInt(parts[3]);
    String maskImageName = parts[4];
    try {
      new MatrixImageCommand().createMaskImage(matrixImageObj, imageName, width, height,
              maskImageName);
      System.out.println("✔ Successfully created mask image '" + maskImageName
              + "' for image '" + imageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error creating mask image for '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error creating mask image for '" + imageName
              + "': " + e.getMessage());
    }
  }

  /**
   * Method to check if the file path is valid.
   *
   * @param filePath the file path to check.
   * @return true if the file exists and is readable, false otherwise.
   */
  private boolean isValidFilePath(String filePath) {
    File file = new File(filePath);
    return file.exists() && file.canRead();
  }

  private void handleLoad(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3) {
      throw new IllegalArgumentException("Invalid load command. Usage: load "
              + "<imageFilePath> <imageName>");
    }
    String imageFilePath = parts[1];
    String imageName = parts[2];

    if (!isValidFilePath(imageFilePath)) {
      throw new IllegalArgumentException("Invalid file path: " + imageFilePath);
    }

    try {
      new MatrixImageCommand().load(matrixImageObj, imageFilePath, imageName);
      System.out.println("✔ Successfully loaded image '" + imageName + "' from path: "
              + imageFilePath);
    } catch (Exception e) {
      System.out.println("✖ Error loading image from path '" + imageFilePath + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error loading image from path '" + imageFilePath
              + "': " + e.getMessage());
    }
  }

  private void handleSave(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3) {
      throw new IllegalArgumentException("Invalid save command. Usage: " +
              "save <imageFilePath> <imageName>");
    }
    String imageFilePath = parts[1];
    String imageName = parts[2];
    try {
      new MatrixImageCommand().save(matrixImageObj, imageFilePath, imageName);
      System.out.println("✔ Successfully saved image '" + imageName + "' to path: "
              + imageFilePath);
    } catch (Exception e) {
      System.out.println("✖ Error saving image to path '" + imageFilePath + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error saving image to path '" + imageFilePath
              + "': " + e.getMessage());
    }
  }

  private void handleRedComponent(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4) {
      throw new IllegalArgumentException("Invalid red-component command. Usage: red-component "
              + "<source-image> [<mask-image>] <dest-image>");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
    }

    try {
      new MatrixImageCommand().redComponent(matrixImageObj, imageName, maskImageName,
              newImageName);
      System.out.println("✔ Successfully applied red component to image '" + imageName
              + "' to create '" + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying red component to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying red component to image '"
              + imageName + "': " + e.getMessage());
    }
  }

  private void handleGreenComponent(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4) {
      throw new IllegalArgumentException("Invalid green-component command. Usage: green-component "
              + "<source-image> [<mask-image>] <dest-image>");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
    }

    try {
      new MatrixImageCommand().greenComponent(matrixImageObj, imageName, maskImageName,
              newImageName);
      System.out.println("✔ Successfully applied green component to image '" + imageName
              + "' to create '" + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying green component to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying green component to image '"
              + imageName + "': " + e.getMessage());
    }
  }

  private void handleBlueComponent(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4) {
      throw new IllegalArgumentException("Invalid blue-component command. Usage: "
              + "blue-component <source-image> [<mask-image>] <dest-image>");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
    }

    try {
      new MatrixImageCommand().blueComponent(matrixImageObj, imageName, maskImageName,
              newImageName);
      System.out.println("✔ Successfully applied blue component to image '" + imageName
              + "' to create '" + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying blue component to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying blue component to image '"
              + imageName + "': " + e.getMessage());
    }
  }

  private void handleValueComponent(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4) {
      throw new IllegalArgumentException("Invalid value-component command. Usage: value-component "
              + "<source-image> [<mask-image>] <dest-image>");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
    }

    try {
      new MatrixImageCommand().valueComponent(matrixImageObj, imageName, maskImageName,
              newImageName);
      System.out.println("✔ Successfully applied value component to image '" + imageName
              + "' to create '" + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying value component to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying value component to image '"
              + imageName + "': " + e.getMessage());
    }
  }

  private void handleGreyscale(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4 && parts.length != 5 && parts.length != 6) {
      throw new IllegalArgumentException("Invalid greyscale command. Usage: greyscale "
              + "<source-image> [<mask-image>] <dest-image> [split <percentage>]");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;
    Integer splitPercentage = null;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else if (parts.length == 4) {
      maskImageName = parts[2];
      newImageName = parts[3];
    } else if (parts.length == 5) {
      if ("split".equals(parts[3])) {
        newImageName = parts[2];
        splitPercentage = Integer.parseInt(parts[4]);
      } else {
        throw new IllegalArgumentException("Invalid greyscale command. Usage: greyscale "
                + "<source-image> [<mask-image>] <dest-image> [split <percentage>]");
      }
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
      splitPercentage = Integer.parseInt(parts[5]);
    }

    try {
      new MatrixImageCommand().greyscale(matrixImageObj, imageName, maskImageName,
              newImageName, splitPercentage);
      System.out.println("✔ Successfully applied greyscale to image '" + imageName
              + "' to create '" + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying greyscale to image '" + imageName
              + "': " + e.getMessage());
      throw new IllegalArgumentException("Error applying greyscale to image '"
              + imageName + "': " + e.getMessage());
    }
  }

  private void handleLumaComponent(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4) {
      throw new IllegalArgumentException("Invalid luma-component command. Usage: luma-component "
              + "<source-image> [<mask-image>] <dest-image>");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
    }

    try {
      new MatrixImageCommand().lumaComponent(matrixImageObj, imageName, maskImageName,
              newImageName);
      System.out.println("✔ Successfully applied luma component to image '" + imageName
              + "' to create '" + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying luma component to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying luma component to image '"
              + imageName + "': " + e.getMessage());
    }
  }

  private void handleIntensityComponent(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4) {
      throw new IllegalArgumentException("Invalid intensity-component command. Usage: "
              + "intensity-component <source-image> [<mask-image>] <dest-image>");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
    }

    try {
      new MatrixImageCommand().intensityComponent(matrixImageObj, imageName, maskImageName,
              newImageName);
      System.out.println("✔ Successfully applied intensity component to image '" + imageName
              + "' to create '" + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying intensity component to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying intensity component to image '"
              + imageName + "': " + e.getMessage());
    }
  }

  private void handleHorizontalFlip(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3) {
      throw new IllegalArgumentException("Invalid horizontal-flip command. Usage: "
              + "horizontal-flip <imageName> <newImageName>");
    }
    String imageName = parts[1];
    String newImageName = parts[2];
    try {
      new MatrixImageCommand().horizontalFlip(matrixImageObj, imageName, newImageName);
      System.out.println("✔ Successfully flipped image '" + imageName + "' horizontally "
              + "to create '"
              + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error flipping image '" + imageName + "' horizontally: "
              + e.getMessage());
      throw new IllegalArgumentException("Error flipping image '" + imageName + "' horizontally: "
              + e.getMessage());
    }
  }

  private void handleVerticalFlip(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3) {
      throw new IllegalArgumentException("Invalid vertical-flip command. Usage: "
              + "vertical-flip <imageName> <newImageName>");
    }
    String imageName = parts[1];
    String newImageName = parts[2];
    try {
      new MatrixImageCommand().verticalFlip(matrixImageObj, imageName, newImageName);
      System.out.println("✔ Successfully flipped image '" + imageName + "' vertically to create '"
              + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error flipping image '" + imageName + "' vertically: "
              + e.getMessage());
      throw new IllegalArgumentException("Error flipping image '" + imageName + "' vertically: "
              + e.getMessage());
    }
  }

  private void handleBrighten(String[] parts) throws IllegalArgumentException {
    if (parts.length != 4) {
      throw new IllegalArgumentException("Invalid brighten command. Usage: brighten <amount> "
              + "<imageName> <newImageName>");
    }
    String imageName = parts[2];
    String newImageName = parts[3];
    int amount = Integer.parseInt(parts[1]);
    try {
      new MatrixImageCommand().adjustBrightness(matrixImageObj, imageName, newImageName, amount);
      System.out.println("✔ Successfully adjusted brightness by " + amount + " for image '"
              + imageName + "' to create '" + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error adjusting brightness for image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error adjusting brightness for image '" + imageName
              + "': " + e.getMessage());
    }
  }

  private void handleRgbSplit(String[] parts) throws IllegalArgumentException {
    if (parts.length != 5) {
      throw new IllegalArgumentException("Invalid rgb-split command. Usage: rgb-split "
              + "<imageName> <newRedImageName> <newGreenImageName> <newBlueImageName>");
    }
    String imageName = parts[1];
    String newRedImageName = parts[2];
    String newGreenImageName = parts[3];
    String newBlueImageName = parts[4];
    try {
      new MatrixImageCommand().splitRGB(matrixImageObj, imageName, newRedImageName,
              newGreenImageName, newBlueImageName);
      System.out.println("✔ Successfully split image '" + imageName + "' into RGB "
              + "components to create '" + newRedImageName + "', '" + newGreenImageName
              + "', and '" + newBlueImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error splitting RGB components for image '" + imageName
              + "': " + e.getMessage());
      throw new IllegalArgumentException("Error splitting RGB components for image '"
              + imageName + "': " + e.getMessage());
    }
  }

  private void handleRgbCombine(String[] parts) throws IllegalArgumentException {
    if (parts.length != 5) {
      throw new IllegalArgumentException("Invalid rgb-combine command. Usage: rgb-combine "
              + "<newImageName> <redImageName> <greenImageName> <blueImageName>");
    }
    String newImageName = parts[1];
    String redImageName = parts[2];
    String greenImageName = parts[3];
    String blueImageName = parts[4];
    try {
      new MatrixImageCommand().combineRGB(matrixImageObj, redImageName, greenImageName,
              blueImageName, newImageName);
      System.out.println("✔ Successfully combined RGB components from '" + redImageName + "', '"
              + greenImageName + "', and '" + blueImageName + "' to create '" + newImageName
              + "'");
    } catch (Exception e) {
      System.out.println("✖ Error combining RGB components to create image '" + newImageName
              + "': " + e.getMessage());
      throw new IllegalArgumentException("Error combining RGB components to create image '"
              + newImageName + "': " + e.getMessage());
    }
  }

  private void handleBlur(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4 && parts.length != 5 && parts.length != 6) {
      throw new IllegalArgumentException("Invalid blur command. Usage: blur <source-image> "
              + "[<mask-image>] <dest-image> [split <percentage>]");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;
    Integer splitPercentage = null;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else if (parts.length == 4) {
      maskImageName = parts[2];
      newImageName = parts[3];
    } else if (parts.length == 5) {
      if ("split".equals(parts[3])) {
        newImageName = parts[2];
        splitPercentage = Integer.parseInt(parts[4]);
      } else {
        throw new IllegalArgumentException("Invalid blur command. Usage: blur <source-image> "
                + "[<mask-image>] <dest-image> [split <percentage>]");
      }
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
      splitPercentage = Integer.parseInt(parts[5]);
    }

    try {
      new MatrixImageCommand().blur(matrixImageObj, imageName, maskImageName, newImageName,
              splitPercentage);
      System.out.println("✔ Successfully applied blur to image '" + imageName + "' to create '"
              + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying blur to image '" + imageName + "': " + e.getMessage());
      throw new IllegalArgumentException("Error applying blur to image '" + imageName + "': "
              + e.getMessage());
    }
  }

  private void handleSharpen(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4 && parts.length != 5 && parts.length != 6) {
      throw new IllegalArgumentException("Invalid sharpen command. Usage: sharpen <source-image> "
              + "[<mask-image>] <dest-image> [split <percentage>]");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;
    Integer splitPercentage = null;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else if (parts.length == 4) {
      maskImageName = parts[2];
      newImageName = parts[3];
    } else if (parts.length == 5) {
      if ("split".equals(parts[3])) {
        newImageName = parts[2];
        splitPercentage = Integer.parseInt(parts[4]);
      } else {
        throw new IllegalArgumentException("Invalid sharpen command. Usage: sharpen "
                + "<source-image> "
                + "[<mask-image>] <dest-image> [split <percentage>]");
      }
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
      splitPercentage = Integer.parseInt(parts[5]);
    }

    try {
      new MatrixImageCommand().sharpen(matrixImageObj, imageName, maskImageName, newImageName,
              splitPercentage);
      System.out.println("✔ Successfully applied sharpen to image '" + imageName + "' to create '"
              + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying sharpen to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying sharpen to image '" + imageName + "': "
              + e.getMessage());
    }
  }

  private void handleSepia(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 4 && parts.length != 5 && parts.length != 6) {
      throw new IllegalArgumentException("Invalid sepia command. Usage: sepia <source-image> "
              + "[<mask-image>] <dest-image> [split <percentage>]");
    }

    String imageName = parts[1];
    String maskImageName = null;
    String newImageName;
    Integer splitPercentage = null;

    if (parts.length == 3) {
      newImageName = parts[2];
    } else if (parts.length == 4) {
      maskImageName = parts[2];
      newImageName = parts[3];
    } else if (parts.length == 5) {
      if ("split".equals(parts[3])) {
        newImageName = parts[2];
        splitPercentage = Integer.parseInt(parts[4]);
      } else {
        throw new IllegalArgumentException("Invalid sepia command. Usage: sepia <source-image> "
                + "[<mask-image>] <dest-image> [split <percentage>]");
      }
    } else {
      maskImageName = parts[2];
      newImageName = parts[3];
      splitPercentage = Integer.parseInt(parts[5]);
    }

    try {
      new MatrixImageCommand().sepia(matrixImageObj, imageName, maskImageName, newImageName,
              splitPercentage);
      System.out.println("✔ Successfully applied sepia to image '" + imageName + "' to create '"
              + newImageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying sepia to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying sepia to image '" + imageName + "': "
              + e.getMessage());
    }
  }

  private void handleRun(String[] parts) throws IllegalArgumentException {
    if (parts.length != 2) {
      throw new IllegalArgumentException("Invalid run command. Usage: run <scriptFilePath>");
    }
    String scriptFilePath = parts[1];
    runScript(scriptFilePath);
  }

  private void handleExit() {
    System.out.println("✔ Exiting the application...");
    System.exit(0);
  }

  private void handleHistogram(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3) {
      throw new IllegalArgumentException("Invalid histogram command. Usage: histogram "
              + "<imageName> <newImageName>");
    }
    String imageName = parts[1];
    String newImageName = parts[2];
    try {
      new MatrixImageCommand().histogram(matrixImageObj, imageConsoleView, imageName,
              newImageName);
      System.out.println("✔ Successfully applied histogram to image '" + imageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying histogram to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying histogram to image '" + imageName
              + "': " + e.getMessage());
    }
  }

  private void handleColorCorrect(String[] parts) throws IllegalArgumentException {
    if (parts.length != 3 && parts.length != 5) {
      throw new IllegalArgumentException("Invalid color-correct command. Usage: color-correct "
              + "<imageName> <newImageName>");
    }
    String imageName = parts[1];
    String newImageName = parts[2];
    Integer splitPercentage = parts.length == 5 ? Integer.parseInt(parts[4]) : null;
    try {
      new MatrixImageCommand().colorCorrect(matrixImageObj, imageName, newImageName,
              splitPercentage);
      System.out.println("✔ Successfully applied color correction to image '" + imageName
              + "'");
    } catch (Exception e) {
      System.out.println("✖ Error applying color correction to image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error applying color correction to image '" + imageName
              + "': " + e.getMessage());
    }
  }

  private void handleLevelsAdjust(String[] parts) throws IllegalArgumentException {
    if (parts.length != 6 && parts.length != 8) {
      throw new IllegalArgumentException("Invalid levels-adjust command. Usage: levels-adjust "
              + "<blackPoint> <midPoint> <whitePoint> <imageName> <newImageName>");
    }
    String imageName = parts[4];
    String newImageName = parts[5];
    Integer splitPercentage = parts.length == 8 ? Integer.parseInt(parts[7]) : null;
    int blackPoint = Integer.parseInt(parts[1]);
    int midPoint = Integer.parseInt(parts[2]);
    int whitePoint = Integer.parseInt(parts[3]);
    try {
      new MatrixImageCommand().levelAdjust(matrixImageObj, blackPoint, midPoint, whitePoint,
              imageName, newImageName, splitPercentage);
      System.out.println("✔ Successfully adjusted levels for image '" + imageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error adjusting levels for image '" + imageName + "': "
              + e.getMessage());
      throw new IllegalArgumentException("Error adjusting levels for image '" + imageName
              + "': " + e.getMessage());
    }
  }

  private void handleCompress(String[] parts) throws IllegalArgumentException {
    if (parts.length != 4) {
      throw new IllegalArgumentException("Invalid compress command. Usage: compress <percentage> "
              + "<imageName> <newImageName>");
    }
    String percentage = parts[1];
    String imageName = parts[2];
    String newImageName = parts[3];
    try {
      new MatrixImageCommand().compress(matrixImageObj, percentage, imageName, newImageName);
      System.out.println("✔ Successfully compressed image '" + imageName + "'");
    } catch (Exception e) {
      System.out.println("✖ Error compressing image '" + imageName + "': " + e.getMessage());
      throw new IllegalArgumentException("Error compressing image '" + imageName + "': "
              + e.getMessage());
    }
  }

  @Override
  public void runScript(String filePath) {
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      String line;
      while ((line = reader.readLine()) != null) {
        if (!line.startsWith("#") && !line.trim().isEmpty()) {
          parse(line);
        }
      }
    } catch (IOException e) {
      System.err.println("✖ Error reading script file '" + filePath + "': " + e.getMessage());
    }
  }

  @Override
  public void runGUIMode() {
    imageGUIView.showGUI();
  }

  /**
   * Method to resize an image.
   *
   * @param currentImageName the name of the image to resize.
   * @param newImageName     the name of the resized image.
   * @param newWidth         the new width of the image.
   * @param newHeight        the new height of the image.
   */
  public void resizeImage(String currentImageName, String newImageName, int newWidth,
                          int newHeight) {
    try {
      // Load the current image as a BufferedImage
      ImagePixel[][] imageMatrix = (ImagePixel[][]) matrixImageObj.saveImage(currentImageName);
      BufferedImage sourceImage = convertToBufferedImage(imageMatrix);

      // Resize the image
      BufferedImage resizedImage = ImageResizer.resize(sourceImage, newWidth, newHeight);

      // Save the resized image back to the matrixImageObj
      int[][] resizedImageMatrix = getMatrixOfImageOfBufferedImage(resizedImage);
      matrixImageObj.loadImage(resizedImageMatrix, newImageName);
    } catch (Exception e) {
      throw new IllegalArgumentException("Error resizing image: " + e.getMessage(), e);
    }
  }

  private int[][] getMatrixOfImageOfBufferedImage(BufferedImage image) {
    int width = image.getWidth();
    int height = image.getHeight();

    int[][] pixelMatrix = new int[width][height];

    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        pixelMatrix[i][j] = image.getRGB(i, j);
      }
    }

    return pixelMatrix;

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

  /**
   * Method to remove an image from the matrixImageObj.
   *
   * @param imageName the name of the image to remove.
   * @throws IllegalArgumentException if the image cannot be removed.
   */
  public void removeImage(String imageName) throws IllegalArgumentException {
    try {
      matrixImageObj.removeImage(imageName);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Method to get ImagePixels of an image from the matrixImageObj.
   *
   * @param imageName the name of the image.
   */
  public ImagePixel[][] getImagePixels(String imageName) {
    try {
      return (ImagePixel[][]) matrixImageObj.saveImage(imageName);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
