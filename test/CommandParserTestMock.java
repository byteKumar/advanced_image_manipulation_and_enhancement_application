import org.junit.Before;
import org.junit.Test;

import controller.MockCommandParser;

import static org.junit.Assert.assertEquals;

/**
 * Test class for the MockCommandParser class.
 */
public class CommandParserTestMock {

  private MockCommandParser mockParser;

  @Before
  public void setUp() {
    mockParser = new MockCommandParser();
  }

  @Test
  public void testParseCommand() {
    String command = "load resources/images/skylineOriginal.png testSkyLineOriginal";
    mockParser.parse(command);

    assertEquals("load resources/images/skylineOriginal.png testSkyLineOriginal",
            mockParser.getLastCommand());
  }

  @Test
  public void testRunScript() {
    String filePath = "scripts/testScript.txt";
    mockParser.runScript(filePath);

    assertEquals("scripts/testScript.txt", mockParser.getLastFilePath());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidCommand() {
    mockParser.parse("invalidCommand");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEmptyCommand() {
    mockParser.parse("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullCommand() {
    mockParser.parse(null);
  }

  @Test
  public void testValidSaveCommand() {
    String command = "save resources/images/skylineEdited.png testSkyLineEdited";
    mockParser.parse(command);

    assertEquals("save resources/images/skylineEdited.png testSkyLineEdited",
            mockParser.getLastCommand());
  }

  @Test
  public void testValidRedComponentCommand() {
    String command = "red-component testSkyLineOriginal testSkyLineRed";
    mockParser.parse(command);

    assertEquals("red-component testSkyLineOriginal testSkyLineRed",
            mockParser.getLastCommand());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidComponentCommand() {
    String command = "red-componentttt";
    mockParser.parse(command);
  }

  @Test
  public void testValidExitCommand() {
    String command = "exit";
    mockParser.parse(command);

    assertEquals("exit", mockParser.getLastCommand());
  }
}