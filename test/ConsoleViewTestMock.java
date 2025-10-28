import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import view.MockConsoleView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Test class for the MockConsoleView class.
 */
public class ConsoleViewTestMock {

  private MockConsoleView mockView;

  @Before
  public void setUp() {
    mockView = new MockConsoleView();
  }

  @Test
  public void testDisplayMessage() {
    String message = "Test message";
    mockView.displayMessage(message);

    assertEquals("Test message", mockView.getLastMessage());
  }

  @Test
  public void testDisplayEmptyMessage() {
    String message = "";
    mockView.displayMessage(message);

    assertEquals("", mockView.getLastMessage());
  }

  @Test
  public void testDisplayNullMessage() {
    mockView.displayMessage(null);

    assertNull(mockView.getLastMessage());
  }

  @Test
  public void testGetUserInput() {
    String input = "User input";
    mockView.setUserInput(input);

    assertEquals("User input", mockView.getUserInput());
  }

  @Test
  public void testGetEmptyUserInput() {
    String input = "";
    mockView.setUserInput(input);

    assertEquals("", mockView.getUserInput());
  }

  @Test
  public void testGetNullUserInput() {
    mockView.setUserInput(null);

    assertNull(mockView.getUserInput());
  }

  @Test
  public void testGenerateImageFromHistogram() {
    Map<String, int[]> histogram = new HashMap<>();
    histogram.put("red", new int[256]);
    histogram.put("green", new int[256]);
    histogram.put("blue", new int[256]);

    mockView.generateImageFromHistogram(histogram);

    assertEquals(histogram, mockView.getLastHistogram());
  }

  @Test
  public void testGenerateImageFromEmptyHistogram() {
    Map<String, int[]> histogram = new HashMap<>();

    mockView.generateImageFromHistogram(histogram);

    assertEquals(histogram, mockView.getLastHistogram());
  }

  @Test
  public void testGenerateImageFromNullHistogram() {
    mockView.generateImageFromHistogram(null);

    assertNull(mockView.getLastHistogram());
  }
}