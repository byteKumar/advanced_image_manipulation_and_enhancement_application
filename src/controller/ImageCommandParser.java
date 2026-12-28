package controller;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import controller.command.BrightenCommand;
import controller.command.ColorCorrectCommand;
import controller.command.Command;
import controller.command.ComponentCommand;
import controller.command.CompressCommand;
import controller.command.DownscaleCommand;
import controller.command.FilterCommand;
import controller.command.FlipCommand;
import controller.command.HistogramCommand;
import controller.command.LevelsAdjustCommand;
import controller.command.LoadCommand;
import controller.command.MaskImageCommand;
import controller.command.RgbCombineCommand;
import controller.command.RgbSplitCommand;
import controller.command.SaveCommand;
import model.Image;
import model.Pixel;
import view.ConsoleView;
import view.GuiView;

/**
 * The controller. Turns text into tokens, finds the matching {@link Command} and shows its result
 * through the view. To add a command, write a Command class and register it here.
 */
public class ImageCommandParser implements CommandParser, ImageController {
  // A token is either "text in quotes" or a run of characters without spaces.
  private static final Pattern TOKEN = Pattern.compile("\"([^\"]*)\"|(\\S+)");

  private final Image model;
  private final ConsoleView view;
  private final Map<String, Command> commands = new HashMap<>();
  private GuiView guiView;
  private boolean exitRequested;

  /**
   * Creates the controller.
   *
   * @param model the model to work on
   * @param view  the view that shows messages and reads input
   */
  public ImageCommandParser(Image model, ConsoleView view) {
    this.model = model;
    this.view = view;
    registerCommands();
  }

  private void registerCommands() {
    commands.put("load", new LoadCommand(model));
    commands.put("save", new SaveCommand(model));
    registerComponent("red", model::applyRedComponent);
    registerComponent("green", model::applyGreenComponent);
    registerComponent("blue", model::applyBlueComponent);
    registerComponent("value", model::applyValueComponent);
    registerComponent("luma", model::applyLumaComponent);
    registerComponent("intensity", model::applyIntensityComponent);
    registerFilter("blur", model::blur);
    registerFilter("sharpen", model::sharpen);
    registerFilter("sepia", model::sepia);
    registerFilter("greyscale", model::greyscale);
    commands.put("horizontal-flip", new FlipCommand(model, true));
    commands.put("vertical-flip", new FlipCommand(model, false));
    commands.put("brighten", new BrightenCommand(model));
    commands.put("rgb-split", new RgbSplitCommand(model));
    commands.put("rgb-combine", new RgbCombineCommand(model));
    commands.put("histogram", new HistogramCommand(model, view));
    commands.put("color-correct", new ColorCorrectCommand(model));
    commands.put("levels-adjust", new LevelsAdjustCommand(model));
    commands.put("compress", new CompressCommand(model));
    commands.put("downscale", new DownscaleCommand(model));
    commands.put("mask-image", new MaskImageCommand(model));
    commands.put("run", this::run);
    commands.put("exit", tokens -> {
      exitRequested = true;
      return "Exiting the application...";
    });
  }

  private void registerComponent(String name, ComponentCommand.Action action) {
    commands.put(name + "-component", new ComponentCommand(model, name, action));
  }

  private void registerFilter(String name, FilterCommand.Action action) {
    commands.put(name, new FilterCommand(model, name, action));
  }

  /**
   * Connects the graphical view that {@link #runGUIMode()} opens.
   *
   * @param guiView the view to open
   */
  public void setGuiView(GuiView guiView) {
    this.guiView = guiView;
  }

  /**
   * Reads commands from the user until "exit" or the end of the input.
   */
  public void runInteractiveMode() {
    view.displayMessage("Enter commands (type 'exit' to quit):");
    while (!exitRequested) {
      String input = view.getUserInput();
      if (input == null) {
        return;
      }
      if (input.isEmpty()) {
        continue;
      }
      try {
        parse(input);
      } catch (IllegalArgumentException e) {
        view.displayMessage("✖ " + e.getMessage());
      }
    }
  }

  @Override
  public void parse(String commandLine) throws IllegalArgumentException {
    List<String> tokens = new ArrayList<>();
    Matcher matcher = TOKEN.matcher(commandLine);
    while (matcher.find()) {
      tokens.add(matcher.group(1) != null ? matcher.group(1) : matcher.group(2));
    }
    execute(tokens.toArray(new String[0]));
  }

  @Override
  public void execute(String... tokens) throws IllegalArgumentException {
    String name = tokens.length == 0 ? "" : tokens[0];
    Command command = commands.get(name);
    if (command == null) {
      throw new IllegalArgumentException("Invalid command: " + name);
    }
    view.displayMessage("✔ " + command.execute(tokens));
  }

  private String run(String[] tokens) {
    if (tokens.length != 2) {
      throw new IllegalArgumentException("Invalid run command. Usage: run <scriptFilePath>");
    }
    runScript(tokens[1]);
    return "Finished script: " + tokens[1];
  }

  /**
   * Runs a script. Stops at the first line that fails and reports its line number.
   *
   * @param filePath the script file
   * @throws IllegalArgumentException if the file cannot be read or a line fails
   */
  @Override
  public void runScript(String filePath) throws IllegalArgumentException {
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      String line;
      for (int number = 1; !exitRequested && (line = reader.readLine()) != null; number++) {
        String command = line.trim();
        if (command.isEmpty() || command.startsWith("#")) {
          continue;
        }
        try {
          parse(command);
        } catch (IllegalArgumentException e) {
          throw new IllegalArgumentException(filePath + " line " + number + ": " + e.getMessage(),
                  e);
        }
      }
    } catch (IOException e) {
      throw new IllegalArgumentException("Error reading script file '" + filePath + "': "
              + e.getMessage(), e);
    }
  }

  @Override
  public void runGUIMode() {
    if (guiView == null) {
      throw new IllegalStateException("No graphical view has been set.");
    }
    guiView.showGUI();
  }

  /**
   * Shrinks an image.
   *
   * @param imageName    the source image name
   * @param newImageName the new image name
   * @param newWidth     the target width
   * @param newHeight    the target height
   */
  public void resizeImage(String imageName, String newImageName, int newWidth, int newHeight) {
    model.downscale(imageName, newImageName, newWidth, newHeight);
  }

  @Override
  public Pixel[][] getImagePixels(String imageName) {
    return model.saveImage(imageName);
  }

  @Override
  public boolean hasImage(String imageName) {
    return model.hasImage(imageName);
  }

  @Override
  public void removeImage(String imageName) {
    model.removeImage(imageName);
  }
}
