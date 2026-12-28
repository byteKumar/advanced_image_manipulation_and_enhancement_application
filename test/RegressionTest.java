import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

import controller.ImageCommandParser;
import model.ImagePixel;
import model.MatrixImage;
import view.ImageConsoleView;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Tests for bugs that the original version had, each on a small image 4 wide and 2 high.
 */
public class RegressionTest {
  @Rule
  public TemporaryFolder folder = new TemporaryFolder();

  private MatrixImage model;
  private ImageCommandParser parser;

  /**
   * Loads the sample image.
   */
  @Before
  public void setUp() {
    model = new MatrixImage();
    parser = new ImageCommandParser(model, new ImageConsoleView());
    model.loadImage(new int[][]{{0x102030, 0x405060}, {0x708090, 0xA0B0C0},
        {0x112233, 0x445566}, {0x778899, 0xAABBCC}}, "a");
  }

  private String failureOf(String command) {
    return assertThrows(IllegalArgumentException.class, () -> parser.parse(command))
            .getMessage();
  }

  @Test
  public void downscaleKeepsWidthAndHeightInOrder() {
    parser.parse("downscale a b 3 1");
    assertEquals(3, model.saveImage("b").length);
    assertEquals(1, model.saveImage("b")[0].length);
  }

  @Test
  public void downscaleRejectsBadSizes() {
    assertTrue(failureOf("downscale a b 0 1").contains("must be positive"));
    assertTrue(failureOf("downscale a b 5 1").contains("larger than the original"));
  }

  @Test
  public void maskUsesWidthThenHeight() {
    parser.parse("mask-image a 3 1 m");
    ImagePixel[][] mask = model.saveImage("m");
    assertEquals(0x000000, mask[2][0].toRGB());
    assertEquals(0xFFFFFF, mask[3][0].toRGB());
    assertEquals(0xFFFFFF, mask[0][1].toRGB());
  }

  @Test
  public void missingMaskIsAnError() {
    assertTrue(failureOf("blur a nomask b").contains("Image not found: nomask"));
    assertFalse(model.hasImage("b"));
  }

  @Test
  public void maskOfAnotherSizeIsAnError() {
    parser.parse("downscale a m 1 1");
    assertTrue(failureOf("sepia a m b").contains("same size"));
  }

  @Test
  public void splitIsValidated() {
    assertTrue(failureOf("blur a b split 150").contains("between 0 and 100"));
    assertTrue(failureOf("blur a b split -1").contains("between 0 and 100"));
    assertTrue(failureOf("color-correct a b banana 50").contains("Usage"));
  }

  @Test
  public void splitChangesOnlyTheLeftPart() {
    parser.parse("greyscale a full");
    parser.parse("greyscale a half split 50");
    ImagePixel[][] half = model.saveImage("half");
    assertArrayEquals(model.saveImage("full")[1], half[1]);
    assertArrayEquals(model.saveImage("a")[2], half[2]);
  }

  @Test
  public void maskAndSplitWorkTogether() {
    parser.parse("mask-image a 4 1 m");
    parser.parse("greyscale a m b split 50");
    ImagePixel[][] source = model.saveImage("a");
    ImagePixel[][] result = model.saveImage("b");
    assertFalse(source[0][0].equals(result[0][0]));
    assertEquals(source[0][1], result[0][1]);
    assertEquals(source[3][0], result[3][0]);
  }

  @Test
  public void compressMissingImageHasAClearMessage() {
    assertTrue(failureOf("compress 50 zzz b").contains("Image not found: zzz"));
  }

  @Test
  public void quotedPathsMayContainSpaces() throws IOException {
    String path = new File(folder.newFolder("my pics"), "a b.png").getPath();
    parser.parse("save \"" + path + "\" a");
    parser.parse("load \"" + path + "\" copy");
    assertArrayEquals(model.saveImage("a"), model.saveImage("copy"));
  }

  @Test
  public void ppmRoundTripKeepsEveryPixel() throws IOException {
    String path = new File(folder.getRoot(), "a.ppm").getPath();
    parser.parse("save " + path + " a");
    parser.parse("load " + path + " copy");
    assertArrayEquals(model.saveImage("a"), model.saveImage("copy"));
  }

  @Test
  public void ppmAllowsBlankLinesCommentsAndOtherMaximums() throws IOException {
    File file = folder.newFile("small.ppm");
    Files.writeString(file.toPath(), "P3\n\n# comment\n1 1 # size\n15\n15 0 15\n");
    parser.parse("load " + file.getPath() + " p");
    assertEquals(0xFF00FF, model.saveImage("p")[0][0].toRGB());
  }

  @Test
  public void badFilesHaveClearMessages() throws IOException {
    File fake = folder.newFile("fake.png");
    Files.writeString(fake.toPath(), "hello");
    assertTrue(failureOf("load " + fake.getPath() + " x").contains("Not a supported image"));
    File shortPpm = folder.newFile("short.ppm");
    Files.writeString(shortPpm.toPath(), "P3 2 2 255 1 2 3");
    assertTrue(failureOf("load " + shortPpm.getPath() + " x").contains("ended too early"));
  }

  @Test
  public void savingAnUnknownFormatIsAnError() {
    File file = new File(folder.getRoot(), "a.xyz");
    assertTrue(failureOf("save " + file.getPath() + " a").contains("Unsupported image format"));
  }

  @Test
  public void scriptErrorsNameTheLine() throws IOException {
    File script = folder.newFile("script.txt");
    Files.writeString(script.toPath(), "# comment\nblur a b\nblur nope c\n");
    String message = assertThrows(IllegalArgumentException.class,
        () -> parser.runScript(script.getPath())).getMessage();
    assertTrue(message.contains("line 3"));
    assertTrue(message.contains("Image not found: nope"));
  }

  @Test
  public void missingScriptIsAnError() {
    assertThrows(IllegalArgumentException.class, () -> parser.runScript("nope.txt"));
  }

  @Test
  public void interactiveModeReadsPipedInputAndStopsAtTheEnd() {
    InputStream original = System.in;
    try {
      System.setIn(new ByteArrayInputStream("sepia a b\nnope\n\nblur b c".getBytes()));
      parser.runInteractiveMode();
    } finally {
      System.setIn(original);
    }
    assertTrue(model.hasImage("c"));
  }

  @Test
  public void changingASavedCopyDoesNotChangeTheImage() {
    ImagePixel[][] copy = model.saveImage("a");
    copy[0][0] = new ImagePixel(1, 2, 3);
    assertEquals(0x102030, model.saveImage("a")[0][0].toRGB());
  }
}
