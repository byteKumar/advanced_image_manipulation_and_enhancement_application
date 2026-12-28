import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import javax.imageio.ImageIO;

import web.WebServer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests the web version over real HTTP, with a 4 by 2 photo of one colour.
 */
public class WebServerTest {
  private static final int COLOR = 0x204060;
  private WebServer server;
  private byte[] photo;

  /**
   * Starts a server on a free port.
   */
  @Before
  public void setUp() throws IOException {
    server = new WebServer(0, "https://one.test,https://two.test");
    server.start();
    photo = png(4, 2);
  }

  /**
   * Stops the server.
   */
  @After
  public void tearDown() {
    server.stop();
  }

  private byte[] png(int width, int height) throws IOException {
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        image.setRGB(x, y, COLOR);
      }
    }
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ImageIO.write(image, "png", bytes);
    return bytes.toByteArray();
  }

  private HttpResponse<byte[]> send(HttpRequest.Builder request) throws Exception {
    return HttpClient.newHttpClient().send(request.build(),
            HttpResponse.BodyHandlers.ofByteArray());
  }

  private HttpRequest.Builder at(String path) {
    return HttpRequest.newBuilder(URI.create("http://localhost:" + server.getPort() + path));
  }

  private HttpResponse<byte[]> edit(String steps, byte[] body) throws Exception {
    return send(at("/api/edit?format=png&steps=" + steps)
            .POST(HttpRequest.BodyPublishers.ofByteArray(body)));
  }

  private BufferedImage edited(String steps) throws Exception {
    HttpResponse<byte[]> response = edit(steps, photo);
    assertEquals(new String(response.body()), 200, response.statusCode());
    return ImageIO.read(new ByteArrayInputStream(response.body()));
  }

  private int rgb(BufferedImage image, int x, int y) {
    return image.getRGB(x, y) & 0xFFFFFF;
  }

  @Test
  public void noStepsReturnsThePhotoAndItsHistogram() throws Exception {
    HttpResponse<byte[]> response = edit("", photo);
    assertEquals(200, response.statusCode());
    String histogram = response.headers().firstValue("X-Histogram").orElse("");
    assertEquals(3 * 256 * 2, histogram.length());
    assertEquals("ff", histogram.substring(0x20 * 2, 0x20 * 2 + 2));
    assertEquals(COLOR, rgb(edited(""), 0, 0));
  }

  @Test
  public void stepsRunInOrder() throws Exception {
    assertEquals(0x305070, rgb(edited("brighten:16"), 0, 0));
    assertEquals(0x303030, rgb(edited("brighten:16;red-component"), 0, 0));
  }

  @Test
  public void everyEditWorks() throws Exception {
    for (String step : new String[]{"sepia", "greyscale", "blur", "sharpen", "green-component",
        "blue-component", "value-component", "luma-component", "intensity-component",
        "horizontal-flip", "vertical-flip", "color-correct", "compress:50",
        "levels-adjust:10,120,250"}) {
      assertEquals(step, 4, edited(step).getWidth());
    }
    assertEquals(3, edited("downscale:3,1").getWidth());
  }

  @Test
  public void anAreaLimitsAFilter() throws Exception {
    BufferedImage image = edited("red-component@1,0,2,1");
    assertEquals(COLOR, rgb(image, 0, 0));
    assertEquals(0x202020, rgb(image, 1, 0));
    assertEquals(0x202020, rgb(image, 2, 0));
    assertEquals(COLOR, rgb(image, 3, 0));
    assertEquals(COLOR, rgb(image, 1, 1));
  }

  @Test
  public void fileCommandsCannotBeReached() throws Exception {
    for (String step : new String[]{"load:1", "save", "run", "exit", "mask-image", "histogram"}) {
      HttpResponse<byte[]> response = edit(step, photo);
      assertEquals(step, 400, response.statusCode());
      assertTrue(new String(response.body()).startsWith("Unknown edit"));
    }
  }

  @Test
  public void badRequestsAreRefused() throws Exception {
    assertEquals(400, edit("brighten:x", photo).statusCode());
    assertEquals(400, edit("brighten", photo).statusCode());
    assertEquals(400, edit("compress:50@0,0,1,1", photo).statusCode());
    assertEquals(400, edit("levels-adjust:200,100,50", photo).statusCode());
    assertEquals(400, edit("sepia;".repeat(13), photo).statusCode());
    assertEquals(400, edit("sepia", "hello".getBytes()).statusCode());
    assertEquals(400, edit("sepia", new byte[0]).statusCode());
    assertEquals(400, edit("sepia", png(1201, 1)).statusCode());
    assertEquals(413, edit("sepia", new byte[9 * 1024 * 1024]).statusCode());
    assertEquals(405, send(at("/api/edit")).statusCode());
  }

  @Test
  public void onlyTheConfiguredSitesAreAllowed() throws Exception {
    assertEquals("https://one.test", allowedFor("https://one.test"));
    assertEquals("https://two.test", allowedFor("https://two.test"));
    assertEquals("", allowedFor("https://other.test"));
    assertEquals(204, send(at("/api/health")).statusCode());
  }

  private String allowedFor(String origin) throws Exception {
    return send(at("/api/edit").header("Origin", origin)
            .method("OPTIONS", HttpRequest.BodyPublishers.noBody())).headers()
            .firstValue("Access-Control-Allow-Origin").orElse("");
  }

  @Test
  public void servesThePageAndNothingElse() throws Exception {
    assertEquals(200, send(at("/")).statusCode());
    assertEquals(404, send(at("/../pom.xml")).statusCode());
    assertEquals(404, send(at("/%2e%2e/Main.class")).statusCode());
    assertFalse(new String(send(at("/nope.html")).body()).contains("Exception"));
  }
}
