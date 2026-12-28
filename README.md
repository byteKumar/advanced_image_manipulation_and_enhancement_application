# README

## Overview

This project performs various image processing operations on images. The application supports both command-line and graphical user interface (GUI) modes for user interaction.

## Web version

PhotoBench is the same program with a web page in front of it. Run it on your computer:

```bash
mvn package
java -jar target/Program.jar -web
```

Then open http://localhost:8080.

- **Model:** the image classes in `src/model`, unchanged for the web.
- **View:** the page in `web/` (HTML, CSS and JavaScript). It draws; it never edits pixels itself.
- **Controller:** `src/web` checks each request, then runs the same command classes the text and GUI versions use.

The page sends the photo and its list of edits to `POST /api/edit?steps=sepia;brighten:20`, and the server sends back the edited photo. Nothing is stored on the server, so undo is just a shorter list of edits. Photos can be up to 1200 pixels on each side.

`Dockerfile` and `render.yaml` put the server on Render. `.github/workflows/pages.yml` puts the page on GitHub Pages.

## Completed Features

### Part I: Basic Image Operations

1. **Loading and Saving Images**
    - Load an image from a file path.
    - Save an image to a file path.

2. **Image Manipulation**
    - Apply red, green, and blue components to an image.
    - Flip an image horizontally and vertically.
    - Adjust the brightness of an image.
    - Split an image into its RGB components.
    - Combine RGB components into a single image.
    - Apply blur, sharpen, and sepia effects to an image.

3. **Script Execution**
    - Execute a script file containing multiple commands.

### Part II: Advanced Image Operations

1. **Image Compression**
    - Implemented Haar Wavelet Transform and its inverse.
    - Added a script command `compress percentage image-name dest-image-name`.

2. **Image Histograms**
    - Implemented histogram generation for each color channel.
    - Added a script command `histogram image-name dest-image-name`.

3. **Color Correction**
    - Implemented color correction by aligning histogram peaks.
    - Added a script command `color-correct image-name dest-image-name`.

4. **Levels Adjustment**
    - Implemented levels adjustment using a quadratic curve.
    - Added a script command `levels-adjust b m w image-name dest-image-name`.

5. **Split View for Operations**
    - Implemented split view for blur, sharpen, sepia, greyscale, color correction, and levels adjustment.
    - Added script commands with an optional parameter for the split line.

6. **Script File Execution**
    - Supported command-line option `-file resources/scriptFiles/script.txt` for script execution.
    - Allowed interactive entry of script commands if no file is provided.

7. **Retained Previous Operations**
    - Ensured all previous operations and script commands are still functional.

### Part III: GUI, Mask Image, and Downscale

1. **Graphical User Interface (GUI)**
    - Implemented a GUI for visual interaction with image processing features.
    - Added buttons and input fields for each supported operation.

2. **Mask Image**
    - Added a script command `mask-image image-name width height mask-image-name`.
    - Creates a mask image with the specified width and height.

3. **Downscale**
    - Added a script command `downscale image-name new-image-name new-width new-height`.
    - Downscales the specified image to the given width and height.

# Design

See [INTERVIEW.md](INTERVIEW.md) for a walkthrough of the design and how to demo it.

```mermaid
flowchart LR
  Main --> Parser[ImageCommandParser]
  GUI[ImageGUIView] -->|ImageController| Parser
  Parser --> Command
  Command --> Facade[MatrixImage]
  Command --> Format[ImageFormat]
  Facade --> Mask[MaskedOperation]
  Facade --> Split[SplitViewOperation]
  Facade --> Op[ImageOperation]
  Mask --> Op
  Split --> Op
```

| Package | Contents |
|---|---|
| `controller` | `ImageCommandParser` splits text into tokens, finds the command and shows the result |
| `controller.command` | One class per kind of command; `AbstractCommand` holds the shared steps |
| `model` | `MatrixImage` stores named images and applies operations; `ImagePixel` is immutable |
| `model.operation` | The algorithms (`KernelOperation`, `HaarCompression`, `LevelsTransform` and others) and the two wrappers for mask and split view |
| `io` | Reading and writing files; `PpmFormat` for PPM, `StandardFormat` for PNG, JPG and others |
| `view` | `ImageConsoleView` for text and `ImageGUIView` for the window |

Images are arrays indexed as `[x][y]`. Operations return a new image and never change their source.

## Usage

### Compile and Run

Needs Java 11 or newer, and Maven to build. Run these from the project folder:

```sh
mvn package
java -jar target/Program.jar                                              # window
java -jar target/Program.jar -text                                        # typed commands
java -jar target/Program.jar -file resources/scriptFiles/demo.txt         # script; writes to output/
```

A ready-built copy is in `resources/Program.jar`. Put quotes around file paths that contain spaces.

### Commands

The application supports various image operations such as loading images, applying filters, and manipulating pixel values. Refer to the command parser documentation for the complete list of commands.

#### Command List

- `load image-path image-name`: Load an image from the specified path and refer to it henceforth in the program by the given image name.
- `save image-path image-name`: Save the image with the given name to the specified path which should include the name of the file.
- `red-component image-name dest-image-name`: Create an image with the red component of the image with the given name, and refer to it henceforth in the program by the given destination name. Similar commands for green, blue, value, luma, and intensity components should be supported. Note that the images for value, luma, and intensity will be greyscale images.
- `horizontal-flip image-name dest-image-name`: Flip an image horizontally to create a new image, referred to henceforth by the given destination name.
- `vertical-flip image-name dest-image-name`: Flip an image vertically to create a new image, referred to henceforth by the given destination name.
- `brighten increment image-name dest-image-name`: Brighten the image by the given increment to create a new image, referred to henceforth by the given destination name. The increment may be positive (brightening) or negative (darkening).
- `rgb-split image-name dest-image-name-red dest-image-name-green dest-image-name-blue`: Split the given image into three images containing its red, green, and blue components respectively. These would be the same images that would be individually produced with the red-component, green-component, and blue-component commands.
- `rgb-combine image-name red-image green-image blue-image`: Combine the three images that are individually red, green, and blue into a single image that gets its red, green, and blue components from the three images respectively.
- `blur image-name dest-image-name`: Blur the given image and store the result in another image with the given name.
- `sharpen image-name dest-image-name`: Sharpen the given image and store the result in another image with the given name.
- `sepia image-name dest-image-name`: Produce a sepia-toned version of the given image and store the result in another image with the given name.
- `run script-file`: Load and run the script commands in the specified file.
- `mask-image image-name width height mask-image-name`: Create a mask image with the specified width and height.
- `downscale image-name new-image-name new-width new-height`: Downscale the specified image to the given width and height.


# Image Processing Operations

This project performs various image processing operations on an image of a skyline. Below are the actions applied to the original image and their respective outputs.

## 1. **Component Extraction**
- **Red Component**: Extracts the red channel from the image.
   - **Output**: `skylineOriginalRedComponent.png`
- **Green Component**: Extracts the green channel from the image.
   - **Output**: `skylineOriginalGreenComponent.png`
- **Blue Component**: Extracts the blue channel from the image.
   - **Output**: `skylineOriginalBlueComponent.png`
- **Value Component**: Extracts the value (brightness) component of the image.
   - **Output**: `skylineOriginalValueComponent.png`
- **Luma Component**: Extracts the luminance (light intensity) component of the image.
   - **Output**: `skylineOriginalLumaComponent.png`
- **Intensity Component**: Extracts the intensity of light in the image.
   - **Output**: `skylineOriginalIntensityComponent.png`

## 2. **Flipping the Image**
- **Horizontal Flip**: Flips the image horizontally.
   - **Output**: `skylineOriginalHorizontalFlip.png`
- **Vertical Flip**: Flips the image vertically.
   - **Output**: `skylineOriginalVerticalFlip.png`

## 3. **Brightness Adjustment**
- **Brighten**: Increases the brightness of the image by 50.
   - **Output**: `skylineOriginalBrighten.png`
- **Darken**: Decreases the brightness of the image by 50.
   - **Output**: `skylineOriginalDarken.png`

## 4. **RGB Split**
- **Red Split**: Extracts the red component of the image separately.
   - **Output**: `skylineOriginalRGBSplitRed.png`
- **Green Split**: Extracts the green component of the image separately.
   - **Output**: `skylineOriginalRGBSplitGreen.png`
- **Blue Split**: Extracts the blue component of the image separately.
   - **Output**: `skylineOriginalRGBSplitBlue.png`

## 5. **RGB Merge**
- **Merge RGB Components**: Merges the previously split RGB components back together.
   - **Output**: `skylineOriginalRGBMerge.png`

## 6. **Blur and Sharpen**
- **Blur**: Applies a blur effect to the image.
   - **Output**: `skylineOriginalBlur.png`
- **Sharpen**: Applies a sharpening effect to the image.
   - **Output**: `skylineOriginalSharpen.png`

## 7. **Sepia Effect**
- **Sepia**: Applies a sepia filter to give the image a warm, brownish tone.
   - **Output**: `skylineOriginalSepia.png`

## 8. **Image Compression**
- **Compress**: Compresses the image by 50% to reduce file size.
   - **Output**: `skylineOriginalCompress.png`

## 9. **Histogram Generation**
- **Histogram of Original Image**: Generates a histogram of pixel intensity values for the original image.
   - **Output**: `skylineOriginalHistogram.png`
- **Histogram of Color Corrected Image**: Generates a histogram after color correction.
   - **Output**: `skylineOriginalColorCorrectHistogram.png`
- **Histogram of Level Adjusted Image**: Generates a histogram after applying level adjustments.
   - **Output**: `skylineOriginalLevelAdjustHistogram.png`

## 10. **Color Correction**
- **Color Correct**: Adjusts the color balance of the image.
   - **Output**: `skylineOriginalColorCorrect.png`

## 11. **Level Adjustment**
- **Levels Adjust**: Adjusts the image levels (brightness/contrast) from 0 to 255.
   - **Output**: `skylineOriginalLevelAdjust.png`

## 12. Split View

The following operations now support a split view, where a vertical line can be specified to divide the image into two parts. The image is transformed on one side, while the other side remains unchanged. The parameter `p` specifies the percentage of the image width at which the split line should be placed (e.g., 50 means the split line is at the center).

### Supported Operations with Split View

#### Sepia Split View
Applies a sepia effect on one side of the image, leaving the other side unchanged.

- **Command**: `sepia image-name dest-image-name split p`
- **Example**: `sepia skylineOriginal skylineOriginalSepiaSplit split 50`
- **Output**: `skylineOriginalSepiaSplit.png`

#### Blur Split View
Applies a blur effect to one side of the image, while the other side remains unblurred.

- **Command**: `blur image-name dest-image-name split p`
- **Example**: `blur skylineOriginal skylineOriginalBlurSplit split 50`
- **Output**: `skylineOriginalBlurSplit.png`

#### Sharpen Split View
Applies a sharpen effect to one side of the image, leaving the other side unchanged.

- **Command**: `sharpen image-name dest-image-name split p`
- **Example**: `sharpen skylineOriginal skylineOriginalSharpenSplit split 50`
- **Output**: `skylineOriginalSharpenSplit.png`

#### Greyscale Split View
Converts one side of the image to greyscale, while the other side remains in full color.

- **Command**: `greyscale image-name dest-image-name split p`
- **Example**: `greyscale skylineOriginal skylineOriginalGreyscaleSplit split 50`
- **Output**: `skylineOriginalGreyscaleSplit.png`

#### Color Correction Split View
Applies color correction to one side of the image, leaving the other side unchanged.

- **Command**: `color-correct image-name dest-image-name split p`
- **Example**: `color-correct skylineOriginal skylineOriginalColorCorrectSplit split 50`
- **Output**: `skylineOriginalColorCorrectSplit.png`

#### Levels Adjustment Split View
Adjusts the levels of one side of the image while leaving the other side untouched.

- **Command**: `levels-adjust image-name dest-image-name split p`
- **Example**: `levels-adjust skylineOriginal skylineOriginalLevelAdjustSplit split 50`
- **Output**: `skylineOriginalLevelAdjustSplit.png`

#### Downscale
- **Downscale**: Downscales the image to the specified width and height.
   - **Command**: `downscale image-name new-image-name new-width new-height`
   - **Example**: `downscale skylineOriginal skylineOriginalDownscale 800 600`
   - **Output**: `skylineOriginalDownscale.png`

#### Mask Image
- **Mask Image**: Creates a mask image with the specified width and height.
   - **Command**: `mask-image image-name width height mask-image-name`
   - **Example**: `mask-image skylineOriginal 100 100 skylineOriginalMask`
   - **Output**: `skylineOriginalMask.png`

#### Graphical User Interface (GUI)

The application also supports a graphical user interface (GUI) for users who prefer a visual interaction with the image processing features. The GUI provides an intuitive way to load, edit, and save images using the supported commands.

To launch the GUI, run the application without any command-line arguments.



## Image Citation

The image used in this project is sourced from Unsplash. Here are the details for proper attribution:

- **Photographer**: Zoshua Colah
- **Image Title**: A view of a city from a boat on the water
- **Source**: Unsplash
- **Usage License**: This image is available under the Unsplash License, which allows for free use, including commercial use, without needing permission or giving credit to the artist (though credit is appreciated).

You can access the image and view the terms of use at the following link: [View Image on Unsplash](https://unsplash.com/photos/a-view-of-a-city-from-a-boat-on-the-water-Cr0JB6dsWKY?utm_content=creditShareLink&utm_medium=referral&utm_source=unsplash).
