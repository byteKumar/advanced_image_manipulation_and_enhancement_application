package web;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Handles POST /api/edit?steps=...&amp;format=... with the photo as the request body.
 */
final class EditHandler implements HttpHandler {
  private static final int MAX_BYTES = 8 * 1024 * 1024;
  private static final int MAX_WAIT_SECONDS = 25;

  private final PhotoEditor editor = new PhotoEditor();
  // Photos are large in memory, so they are edited one at a time.
  private final Semaphore turn = new Semaphore(1, true);
  private final Set<String> allowedOrigins;

  EditHandler(Set<String> allowedOrigins) {
    this.allowedOrigins = allowedOrigins;
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    try {
      allowOrigin(exchange);
      if (exchange.getRequestMethod().equals("OPTIONS")) {
        exchange.sendResponseHeaders(204, -1);
      } else if (!exchange.getRequestMethod().equals("POST")) {
        sendText(exchange, 405, "Use POST.");
      } else {
        edit(exchange);
      }
    } finally {
      exchange.close();
    }
  }

  private void allowOrigin(HttpExchange exchange) {
    Headers headers = exchange.getResponseHeaders();
    headers.set("Vary", "Origin");
    String origin = exchange.getRequestHeaders().getFirst("Origin");
    if (origin == null || !allowedOrigins.contains(origin)) {
      return;
    }
    headers.set("Access-Control-Allow-Origin", origin);
    headers.set("Access-Control-Allow-Methods", "POST");
    headers.set("Access-Control-Allow-Headers", "Content-Type");
    headers.set("Access-Control-Expose-Headers", "X-Histogram");
    headers.set("Access-Control-Max-Age", "86400");
  }

  private void edit(HttpExchange exchange) throws IOException {
    boolean hasTurn = false;
    try {
      Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
      List<EditStep> steps = EditStep.parseAll(query.get("steps"));
      String format = "png".equals(query.get("format")) ? "png" : "jpeg";
      byte[] photo = exchange.getRequestBody().readNBytes(MAX_BYTES + 1);
      if (photo.length > MAX_BYTES) {
        sendText(exchange, 413, "This photo is larger than 8 MB.");
        return;
      }
      hasTurn = turn.tryAcquire(MAX_WAIT_SECONDS, TimeUnit.SECONDS);
      if (!hasTurn) {
        sendText(exchange, 503, "The editor is busy. Try again in a moment.");
        return;
      }
      PhotoEditor.Result result = editor.edit(photo, steps, format);
      exchange.getResponseHeaders().set("X-Histogram", result.histogram);
      send(exchange, 200, "image/" + format, result.photo);
    } catch (IllegalArgumentException e) {
      sendText(exchange, 400, e.getMessage());
    } catch (javax.imageio.IIOException e) {
      sendText(exchange, 400, "This photo is damaged and could not be read.");
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      sendText(exchange, 503, "The editor is restarting. Try again in a moment.");
    } catch (RuntimeException | OutOfMemoryError e) {
      e.printStackTrace();
      sendText(exchange, 500, "Something went wrong while editing this photo.");
    } finally {
      if (hasTurn) {
        turn.release();
      }
    }
  }

  private Map<String, String> parseQuery(String query) {
    Map<String, String> values = new HashMap<>();
    if (query != null) {
      for (String pair : query.split("&")) {
        String[] parts = pair.split("=", 2);
        values.put(parts[0], parts.length == 2
                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "");
      }
    }
    return values;
  }

  private void sendText(HttpExchange exchange, int status, String text) throws IOException {
    send(exchange, status, "text/plain; charset=utf-8", text.getBytes(StandardCharsets.UTF_8));
  }

  private void send(HttpExchange exchange, int status, String type, byte[] body)
          throws IOException {
    exchange.getResponseHeaders().set("Content-Type", type);
    exchange.getResponseHeaders().set("Cache-Control", "no-store");
    exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
    exchange.sendResponseHeaders(status, body.length);
    exchange.getResponseBody().write(body);
  }
}
