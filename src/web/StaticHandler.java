package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Serves the web page from inside the jar.
 */
final class StaticHandler implements HttpHandler {
  private static final Map<String, String> TYPES = Map.of("html", "text/html; charset=utf-8",
          "css", "text/css; charset=utf-8", "js", "text/javascript; charset=utf-8",
          "svg", "image/svg+xml", "jpg", "image/jpeg", "png", "image/png");

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    try {
      String path = exchange.getRequestURI().getPath();
      String name = path.equals("/") ? "index.html" : path.substring(1);
      String type = TYPES.get(name.substring(name.lastIndexOf('.') + 1));
      // Plain names only, so a path can never climb out of the page's folder.
      boolean plain = name.matches("[A-Za-z0-9_-]+\\.[a-z]+");
      try (InputStream file = plain && type != null
              ? StaticHandler.class.getResourceAsStream("/static/" + name) : null) {
        if (file == null) {
          exchange.sendResponseHeaders(404, -1);
          return;
        }
        byte[] body = file.readAllBytes();
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        boolean headOnly = exchange.getRequestMethod().equals("HEAD");
        exchange.sendResponseHeaders(200, headOnly ? -1 : body.length);
        if (!headOnly) {
          exchange.getResponseBody().write(body);
        }
      }
    } finally {
      exchange.close();
    }
  }
}
