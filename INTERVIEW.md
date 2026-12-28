# Interview guide

How to run this project in front of someone, and how to explain its design.

## Before the interview

You need Java 11 or newer. Maven is only needed to rebuild or run the tests.

```sh
java -version
```

Run `mvn package` once at home so Maven has its downloads. After that it works offline.

## Run it (about 5 minutes)

Run everything from the project folder. The scripts use relative paths.

**1. Build and run all the tests**

```sh
mvn package
```

Look for `BUILD SUCCESS` and `Tests run: 182, Failures: 0, Errors: 0`. Lines starting with `✖` or
stack traces above it come from tests that check error handling.

**2. Run the demo script**

```sh
java -jar target/Program.jar -file resources/scriptFiles/demo.txt
```

It writes 8 images to `output/`. Open them with:

```sh
open output
```

**3. Open the window**

```sh
java -jar target/Program.jar
```

1. Click **Load Image** and choose `resources/images/skylineOriginal.png`.
2. Click **Sepia**, answer **Yes** to the split preview, keep 50, and press OK. The left half changes.
3. Answer **Yes** to keep it. The filter now covers the whole image and the histogram updates.
4. Click **Levels Adjust** and enter 50, 40, 255 to show that bad input gives a clear message.

**4. Type commands (optional)**

```sh
java -jar target/Program.jar -text
```

```
load resources/images/skylineOriginal.png sky
blur sky soft split 50
save output/soft.png soft
blur sky nomask out
exit
```

The fourth line fails on purpose with `Image not found: nomask`, and the program keeps running.

**5. Open the web version (optional)**

```sh
java -jar target/Program.jar -web
```

Open http://localhost:8080 and click **Use the sample**. Press Ctrl+C to stop it.

**If Maven is not available**, use the ready-built `resources/Program.jar` in the same commands, or
compile by hand:

```sh
javac -d out $(find src -name "*.java")
java -cp out Main
```

## Explain it in one minute

> It is an image editor in Java with four ways to use it: a web page, a window, typed
> commands, and scripts.
> It follows MVC. The controller turns text into a command object, the command calls the model, and
> the model runs an image operation and stores the result under a new name. Each algorithm is its
> own class, and mask and split view are wrappers that work with any of them.

What happens on `sepia sky out split 50`:

```
ImageCommandParser -> FilterCommand -> MatrixImage.apply
    -> SplitViewOperation( PixelwiseOperation( sepia ) ) -> stored as "out"
```

## The patterns and where they are

| Pattern | Where | Why it is there |
|---|---|---|
| MVC | `model`, `view`, `controller` | The web page, the window and the text mode share the same model and commands |
| Command | `controller/command` | Each command is an object found in a map, so there is no long if/else |
| Template Method | `AbstractCommand.execute` | Argument checks and error messages are written once |
| Strategy | `ImageOperation`, `PixelTransform`, `Kernel`, `ImageFormat` | Algorithms and file formats can be swapped |
| Decorator | `MaskedOperation`, `SplitViewOperation` | Mask and split work with any operation, alone or together |
| Facade | `MatrixImage` | Callers use image names and never see the operation classes |
| Factory | `ImageFormats`, `PixelTransforms` | Object creation is in one place |

## What was improved, and why

| Before | After |
|---|---|
| `ImageCommandParser` had 869 lines with near-identical handlers | 218 lines, one class per kind of command |
| `MatrixImage` had 1195 lines holding every algorithm | 317 lines; algorithms are separate classes |
| Mask and split loops were copied into each filter | Two decorators |
| The window created its own model and controller | It receives a controller interface |
| Pixels could be changed, so images were deep-copied before each operation | Pixels are immutable and safe to share |

Bugs fixed, each with a test in `RegressionTest`:

- `downscale` and `mask-image` swapped width and height. Square sizes hid it.
- A misspelled mask name was ignored, so the filter hit the whole image.
- Saving to an unknown format said "Successfully saved" but wrote nothing.
- Piped input crashed text mode, because a new `Scanner` was made for every line.
- A split above 100, a mask of the wrong size, or a file that is not an image gave raw Java errors.
- File paths with spaces did not work.

How the refactor was checked: the 156 original tests pass unchanged, and all 55 images made by the
three original scripts are pixel-identical before and after.

## Likely questions

**Add a new filter. What do you change?** Take `invert`:

1. `PixelTransforms`: add
   ```java
   public static PixelTransform invert() {
     return p -> new ImagePixel(255 - p.getRed(), 255 - p.getGreen(), 255 - p.getBlue());
   }
   ```
2. `Image`: declare
   `void invert(String imageName, String maskImageName, String newImageName, Integer splitPercentage);`
3. `MatrixImage`: implement it by copying `sepia` and using `PixelTransforms.invert()`.
4. `ImageCommandParser.registerCommands`: add `registerFilter("invert", model::invert);`

Mask, split view, argument checks and error messages then work with no extra code.

**Is that fully open/closed?** Not quite. The `Image` interface still has a method per operation, so
it grows. One `apply(ImageOperation, ...)` method would fix that. I kept the interface because the
existing tests depend on it.

**Why a decorator and not a `mask` parameter on every filter?** With parameters, each filter repeats
the mask and split loops. With decorators the logic exists once and the two can be combined.

**What is the cost?** `MaskedOperation` runs the filter on the whole image and then puts back the
unmasked pixels, so a small mask does more work than it needs to.

**How would you make it faster?** Store pixels in one `int[]` instead of an object per pixel, and
split the image into strips processed in parallel. Operations never modify their source, so that is
safe. In the window, long operations should also move to a `SwingWorker`.

**How does the web version fit in?** The browser is only a view. It sends the photo and a list of
edits, such as `sepia;brighten:20`. `src/web` checks the list against the allowed names, gives each
request its own model, and runs the same command objects. File commands such as `load` and `save`
are not on that list, so a web request cannot reach them.

**Why is the web server stateless?** Nothing needs cleaning up, no photo is kept, and a restart loses
nothing. The cost is that the photo is sent with every edit, and all edits run again each time.

**How did you make compression faster?** It sorted every value to find one threshold. Quickselect
finds that one value without a full sort, and columns are now processed row by row, which reads
memory in order. It is about 4 times faster on a 1200 pixel photo with identical output.

**How would you add undo?** The web page keeps a list of edits, so undo sends a shorter list. In the
window, every operation already creates a new named image, so the window only
needs a stack of the previous names.
