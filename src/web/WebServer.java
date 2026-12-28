package web;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import model.ImagePixel;
import model.Pixel;

/**
 * The web version of the program: one page and one editing endpoint, on Java's built-in server.
 */
public final class WebServer {
  private static final int THREADS = 16;
  private static final int WARM_UP_SIDE = 200;

  private final HttpServer server;
  private final ExecutorService threads = Executors.newFixedThreadPool(THREADS);

  /**
   * Creates the server.
   *
   * @param port           the port to listen on, or 0 for any free one
   * @param allowedOrigins sites on other addresses that may call the API, separated by commas
   * @throws IOException if the port is taken
   */
  public WebServer(int port, String allowedOrigins) throws IOException {
    // Drops clients that send or read too slowly, so they cannot hold every thread.
    System.setProperty("sun.net.httpserver.maxReqTime", "60");
    System.setProperty("sun.net.httpserver.maxRspTime", "120");
    server = HttpServer.create(new InetSocketAddress(port), 0);
    server.setExecutor(threads);
    server.createContext("/api/edit", new EditHandler(Set.of(allowedOrigins.split(","))));
    server.createContext("/api/health", exchange -> {
      try {
        // Holds nothing private, so any page may use it to wake the server.
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(204, -1);
      } finally {
        exchange.close();
      }
    });
    server.createContext("/", new StaticHandler());
  }

  /**
   * Starts listening, then edits a blank photo so the first visitor does not wait for Java to
   * load and compile the editing code.
   */
  public void start() {
    server.start();
    threads.execute(() -> {
      Pixel[][] blank = new Pixel[WARM_UP_SIDE][WARM_UP_SIDE];
      for (Pixel[] column : blank) {
        Arrays.fill(column, new ImagePixel(90, 120, 150));
      }
      try {
        new PhotoEditor().edit(PhotoCodec.encode(blank, "jpeg"),
                EditStep.parseAll("sepia;blur;brighten:5;compress:50"), "jpeg");
      } catch (IOException e) {
        System.err.println("Warm-up failed: " + e.getMessage());
      }
    });
  }

  /**
   * Stops the server.
   */
  public void stop() {
    server.stop(0);
    threads.shutdownNow();
  }

  /**
   * Gets the port in use.
   *
   * @return the port
   */
  public int getPort() {
    return server.getAddress().getPort();
  }
}
