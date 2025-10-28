# README

## Overview

This project performs various image processing operations on images. The application supports both command-line and graphical user interface (GUI) modes for user interaction.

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
    - Supported command-line option `run resources\scriptFiles\script.txt` for script execution.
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

# Classes and Interfaces


### `ImageCommandParser`

- **Purpose**: Parses user commands and manages the interaction between the model and the view. It interprets user inputs for various image operations and executes the corresponding methods in the `MatrixImage` class.
- **Key Methods**:
   - `handleRgbCombine(String[] parts)`: Combines RGB components from different images into a new image.
   - `handleBlur(String[] parts)`: Applies a blur effect to an image.
   - `handleSharpen(String[] parts)`: Applies a sharpen effect to an image.
   - `handleSepia(String[] parts)`: Applies a sepia effect to an image.
   - `handleRun(String[] parts)`: Executes a script file containing multiple commands.
   - `handleExit()`: Exits the application.
   - `handleLoad(String[] parts)`: Loads an image from a file path.
   - `handleSave(String[] parts)`: Saves an image to a file path.
   - `handleRedComponent(String[] parts)`: Applies the red component to an image.
   - `handleGreenComponent(String[] parts)`: Applies the green component to an image.
   - `handleBlueComponent(String[] parts)`: Applies the blue component to an image.
   - `handleValueComponent(String[] parts)`: Applies the value component to an image.
   - `handleLumaComponent(String[] parts)`: Applies the luma component to an image.
   - `handleIntensityComponent(String[] parts)`: Applies the intensity component to an image.
   - `handleHorizontalFlip(String[] parts)`: Flips an image horizontally.
   - `handleVerticalFlip(String[] parts)`: Flips an image vertically.
   - `handleAdjustBrightness(String[] parts)`: Adjusts the brightness of an image.
   - `handleSplitRGB(String[] parts)`: Splits an image into its RGB components.
   - `handleCombineRGB(String[] parts)`: Combines RGB components into a single image.
   - `handleGenerateHistogram(String[] parts)`: Generates a histogram for an image.
   - `handleColorCorrect(String[] parts)`: Applies color correction to an image.
   - `handleLevelsAdjust(String[] parts)`: Adjusts the levels of an image.
   - `handleCompress(String[] parts)`: Compresses an image.
   - `handleDownscale(String[] parts)`: Downscales an image.
   - `handleCreateMaskImage(String[] parts)`: Creates a mask image.


### `MatrixImageCommand`

- **Purpose**: Executes image processing commands using the `MatrixImage` class.
- **Key Methods**:
   - `load(MatrixImage matrixImageObj, String imageFilePath, String imageName)`: Loads an image from a file path.
   - `save(MatrixImage matrixImageObj, String imageFilePath, String imageName)`: Saves an image to a file path.
   - `redComponent(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies the red component to an image.
   - `greenComponent(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies the green component to an image.
   - `blueComponent(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies the blue component to an image.
   - `valueComponent(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies the value component to an image.
   - `lumaComponent(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies the luma component to an image.
   - `intensityComponent(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies the intensity component to an image.
   - `horizontalFlip(MatrixImage matrixImageObj, String imageName, String newImageName)`: Flips an image horizontally.
   - `verticalFlip(MatrixImage matrixImageObj, String imageName, String newImageName)`: Flips an image vertically.
   - `adjustBrightness(MatrixImage matrixImageObj, String imageName, String newImageName, int amount)`: Adjusts the brightness of an image.
   - `splitRGB(MatrixImage matrixImageObj, String imageName, String newRedImageName, String newGreenImageName, String newBlueImageName)`: Splits an image into its RGB components.
   - `combineRGB(MatrixImage matrixImageObj, String redImageName, String greenImageName, String blueImageName, String newImageName)`: Combines RGB components into a single image.
   - `blur(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies a blur effect to an image.
   - `sharpen(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies a sharpen effect to an image.
   - `sepia(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies a sepia effect to an image.
   - `generateHistogram(MatrixImage matrixImageObj, String imageName, String newImageName)`: Generates a histogram for the specified image.
   - `colorCorrect(MatrixImage matrixImageObj, String imageName, String newImageName)`: Applies color correction to the specified image.
   - `levelsAdjust(MatrixImage matrixImageObj, int blackPoint, int midPoint, int whitePoint, String imageName, String newImageName)`: Adjusts the levels of the specified image.
   - `compress(MatrixImage matrixImageObj, int percentage, String imageName, String newImageName)`: Compresses the specified image by the given percentage.
   - `downscale(MatrixImage matrixImageObj, String imageName, String newImageName, int newWidth, int newHeight)`: Downscales the specified image to the given width and height.
   - `createMaskImage(MatrixImage matrixImageObj, String imageName, int width, int height, String maskImageName)`: Creates a mask image with the specified width and height.

### `MatrixImage`

- **Purpose**: Represents an image as a matrix. This class allows loading images, saving images, applying image operations (like flipping and adjusting brightness), and applying filters (like blur and sharpen). Images are stored in a map with their names as keys.
- **Key Methods**:
   - `loadImage(int[][] imageMatrix, String imageName)`: Loads an image from a matrix of pixel values.
   - `saveImage(String imageName)`: Saves the current state of the image.
   - `applyRedComponent(String sourceImageName, String targetImageName)`: Applies the red component to an image.
   - `flipHorizontal(String sourceImageName, String targetImageName)`: Flips an image horizontally.
   - `flipVertical(String sourceImageName, String targetImageName)`: Flips an image vertically.
   - `adjustBrightness(String sourceImageName, String targetImageName, int value)`: Adjusts the brightness of an image.
   - `splitRGB(String sourceImageName, String redImageName, String greenImageName, String blueImageName)`: Splits an image into its RGB components.
   - `combineRGB(String redImageName, String greenImageName, String blueImageName, String targetImageName)`: Combines RGB components into a single image.
   - `blur(String sourceImageName, String targetImageName)`: Applies a blur effect to an image.
   - `sharpen(String sourceImageName, String targetImageName)`: Applies a sharpen effect to an image.
   - `sepia(String sourceImageName, String targetImageName)`: Applies a sepia effect to an image.
   - `generateHistogram(String sourceImageName, String targetImageName)`: Generates a histogram for the specified image.
   - `colorCorrect(String sourceImageName, String targetImageName)`: Applies color correction to the specified image.
   - `levelsAdjust(int blackPoint, int midPoint, int whitePoint, String sourceImageName, String targetImageName)`: Adjusts the levels of the specified image.
   - `compress(int percentage, String sourceImageName, String targetImageName)`: Compresses the specified image by the given percentage.
   - `downscale(String sourceImageName, String targetImageName, int newWidth, int newHeight)`: Downscales the specified image to the given width and height.
   - `createMaskImage(String sourceImageName, int width, int height, String maskImageName)`: Creates a mask image with the specified width and height.


### `ImagePixel`

- **Purpose**: Represents a single pixel in an image, with red, green, and blue components.
- **Key Methods**:
   - `getRed()`: Returns the red component of the pixel.
   - `getGreen()`: Returns the green component of the pixel.
   - `getBlue()`: Returns the blue component of the pixel.
   - `setRed(int red)`: Sets the red component of the pixel.
   - `setGreen(int green)`: Sets the green component of the pixel.
   - `setBlue(int blue)`: Sets the blue component of the pixel.
   - `toString()`: Returns a string representation of the pixel.
   - `adjustBrightness(int increment)`: Adjusts the brightness of the pixel.
   - `applyComponent(String component)`: Applies a specific color component to the pixel.
   - `applySepia()`: Applies a sepia filter to the pixel.
   - `toRGB()`: Converts the pixel to an RGB integer value.
   - `adjustColor(int redOffset, int greenOffset, int blueOffset)`: Adjusts the color of the pixel based on the given offsets.
   - `getChannelValue(int channel)`: Gets the value of the specified channel.
   - `setChannelValue(int channel, int value)`: Sets the value of the specified channel.
   - `applyKernel(ImagePixel[][] pixels, int x, int y, double[][] kernel)`: Applies a kernel to the image.
   - 
### `ImageConsoleView`

- **Purpose**: Implements the `ConsoleView` interface to provide a simple console-based interface for interacting with the user. It displays messages and retrieves user input through the console.
- **Key Methods**:
   - `displayMessage(String message)`: Displays a message to the user.
   - `getUserInput()`: Reads user input from the console.
   - `displayImage(BufferedImage image)`: Displays the given image.
   - `displayHistogram(BufferedImage histogram)`: Displays the histogram image.
   - `showSplitView(BufferedImage original, BufferedImage transformed, int splitPercentage)`: Displays a split view of the original and transformed images.

## Design Changes and Justifications

1. **Haar Wavelet Transform and Inverse**
    - Added methods `haarTransform` and `inverseHaarTransform` to the `MatrixImage` class to support image compression.
    - **Justification**: These methods are essential for implementing the compression feature and fit well within the `MatrixImage` class, which handles image data manipulation.

2. **Histogram Generation**
    - Added a method `generateHistogram` to the `MatrixImage` class to create histograms for images.
    - **Justification**: Histogram generation is a data analysis operation on images, making `MatrixImage` the appropriate class for this functionality.

3. **Color Correction**
    - Added a method `colorCorrect` to the `MatrixImage` class to adjust image colors based on histogram peaks.
    - **Justification**: Color correction is a direct manipulation of image data, aligning with the responsibilities of the `MatrixImage` class.

4. **Levels Adjustment**
    - Added a method `levelsAdjust` to the `MatrixImage` class to adjust image levels using a quadratic curve.
    - **Justification**: Levels adjustment modifies pixel values, which is a core function of the `MatrixImage` class.

5. **Split View for Operations**
    - Added a method `applySplitView` to the `MatrixImage` class to support split view for specified operations.
    - **Justification**: Split view operations involve partial image transformations, which are best handled within the `MatrixImage` class.

6. **Script File Execution**
    - Modified the `Main` class to support command-line option for script file execution and interactive mode.
    - **Justification**: The `Main` class is responsible for initializing and running the application, making it the appropriate place to handle script file execution.

7. **Graphical User Interface (GUI)**
    - Added a new `ImageProcessorGUI` class to handle the graphical user interface.
    - **Justification**: A separate class for the GUI ensures a clear separation of concerns, keeping the user interface logic distinct from the core image processing logic.

8. **Mask Image**
    - Added a method `createMaskImage` to the `MatrixImage` class to create mask images.
    - **Justification**: Mask image creation is a specific image manipulation task, making `MatrixImage` the appropriate class for this functionality.

9. **Downscale**
    - Added a method `downscaleImage` to the `MatrixImage` class to downscale images.
    - **Justification**: Downscaling is a direct manipulation of image data, aligning with the responsibilities of the `MatrixImage` class.

## Usage

### Compile and Run

Compile the project and run the `Main` class. You can provide a script file as a command-line argument to execute a sequence of commands automatically, or you can enter commands interactively in the console.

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

To launch the GUI, simply run the application without any command-line arguments:



### `Class Diagram`
<img src="classDiagram.png" alt="Class Diagram" width="600" height="1200">

## Image Citation

The image used in this project is sourced from Unsplash. Here are the details for proper attribution:

- **Photographer**: Zoshua Colah
- **Image Title**: A view of a city from a boat on the water
- **Source**: Unsplash
- **Usage License**: This image is available under the Unsplash License, which allows for free use, including commercial use, without needing permission or giving credit to the artist (though credit is appreciated).

You can access the image and view the terms of use at the following link: [View Image on Unsplash](https://unsplash.com/photos/a-view-of-a-city-from-a-boat-on-the-water-Cr0JB6dsWKY?utm_content=creditShareLink&utm_medium=referral&utm_source=unsplash).

## Running the Program

Type this script when the program runs:
```run resources/scriptFiles/script3.txt```


## Graphical User Interface (GUI)

The application also supports a graphical user interface (GUI) for users who prefer a visual interaction with the image processing features. The GUI provides an intuitive way to load, edit, and save images using the supported commands.

To launch the GUI, simply run the application without any command-line arguments:

```sh
java -jar Program.jar
java -jar Program.jar -file path-of-script-file 
java -jar Program.jar -text 



