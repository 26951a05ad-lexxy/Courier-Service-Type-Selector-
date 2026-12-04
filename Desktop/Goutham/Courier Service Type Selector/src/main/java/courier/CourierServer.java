package courier;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * HTTP server for the Courier Service Type Selector.
 *
 * <p>Uses only <code>com.sun.net.httpserver.HttpServer</code> from the JDK. All
 * application logic and every quote calculation happens here, on the server.</p>
 */
public class CourierServer {

    private static final int MAX_FORM_BYTES = 10_000;
    private static final String HTML = "text/html; charset=UTF-8";
    private static final String CSS = "text/css; charset=UTF-8";

    private final HttpServer server;

    public CourierServer(int port) throws IOException {
        this("127.0.0.1", port);
    }

    /**
     * @param bindAddress 127.0.0.1 for local runs, 0.0.0.0 when hosted (reads the PORT variable)
     * @param port        the port to listen on
     */
    public CourierServer(String bindAddress, int port) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(bindAddress, port), 0);
        this.server.createContext("/", this::handle);
        this.server.setExecutor(Executors.newFixedThreadPool(8));
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            route(exchange);
        } catch (Exception exception) {
            System.err.println("Request failed: " + exchange.getRequestURI() + " - " + exception.getMessage());
            try {
                send(exchange, 500, HTML, errorPage());
            } catch (IOException ignored) {
                // The connection is already gone; nothing else to do.
            }
        } finally {
            exchange.close();
        }
    }

    private void route(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        System.out.println(method + " " + path);

        if ("/style.css".equals(path)) {
            send(exchange, 200, CSS, ResourceFiles.read("style.css"));
            return;
        }
        if ("/favicon.ico".equals(path)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        if ("/quote".equals(path) || "/quote.html".equals(path)) {
            if ("POST".equalsIgnoreCase(method)) {
                handleQuotePost(exchange);
            } else if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)) {
                handleQuoteGet(exchange);
            } else {
                send(exchange, 405, HTML, errorPage());
            }
            return;
        }
        if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
            send(exchange, 405, HTML, errorPage());
            return;
        }

        String page;
        switch (path) {
            case "/":
            case "/index.html":
            case "/home":
                page = "index.html";
                break;
            case "/services":
            case "/services.html":
                page = "services.html";
                break;
            case "/how-it-works":
            case "/how-it-works.html":
                page = "how-it-works.html";
                break;
            case "/about":
            case "/about.html":
                page = "about.html";
                break;
            default:
                page = null;
        }

        if (page == null) {
            send(exchange, 404, HTML, PageRenderer.notFoundPage(path));
            return;
        }
        send(exchange, 200, HTML, ResourceFiles.read(page));
    }

    private void handleQuoteGet(HttpExchange exchange) throws IOException {
        String service = queryParam(exchange.getRequestURI().getRawQuery(), "service");
        QuoteRequest request = QuoteRequest.empty(service);
        String template = ResourceFiles.read("quote.html");
        send(exchange, 200, HTML, PageRenderer.quotePage(template, request, null));
    }

    private void handleQuotePost(HttpExchange exchange) throws IOException {
        Map<String, String> form = parseForm(readBody(exchange));
        QuoteRequest request = QuoteRequest.validate(form.get("service"), form.get("weight"), form.get("zone"));
        String template = ResourceFiles.read("quote.html");

        if (request.hasErrors()) {
            send(exchange, 400, HTML, PageRenderer.quotePage(template, request, null));
            return;
        }
        Quote quote = Quote.from(request.getShipment());
        send(exchange, 200, HTML, PageRenderer.quotePage(template, request, quote));
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody();
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] chunk = new byte[1024];
            int total = 0;
            int read;
            while ((read = in.read(chunk)) != -1) {
                total += read;
                if (total > MAX_FORM_BYTES) {
                    throw new IOException("Submitted form is too large.");
                }
                buffer.write(chunk, 0, read);
            }
            return buffer.toString(StandardCharsets.UTF_8);
        }
    }

    private Map<String, String> parseForm(String body) {
        Map<String, String> values = new LinkedHashMap<>();
        if (body == null || body.isEmpty()) {
            return values;
        }
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            if (pair.isEmpty()) {
                continue;
            }
            int separator = pair.indexOf('=');
            String key = separator >= 0 ? pair.substring(0, separator) : pair;
            String value = separator >= 0 ? pair.substring(separator + 1) : "";
            values.put(decode(key), decode(value));
        }
        return values;
    }

    private String queryParam(String rawQuery, String name) {
        if (rawQuery == null || rawQuery.isEmpty()) {
            return "";
        }
        for (String pair : rawQuery.split("&")) {
            int separator = pair.indexOf('=');
            String key = separator >= 0 ? pair.substring(0, separator) : pair;
            if (name.equals(decode(key))) {
                return separator >= 0 ? decode(pair.substring(separator + 1)) : "";
            }
        }
        return "";
    }

    private String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            return value;
        }
    }

    private void send(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("Referrer-Policy", "no-referrer");
        boolean headRequest = "HEAD".equalsIgnoreCase(exchange.getRequestMethod());
        if (headRequest) {
            exchange.getResponseHeaders().set("Content-Length", String.valueOf(bytes.length));
            exchange.sendResponseHeaders(status, -1);
            return;
        }
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private String errorPage() {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Server error - Parcelis</title>
                  <link rel="stylesheet" href="/style.css">
                </head>
                <body>
                  <main class="section">
                    <div class="container narrow">
                      <div class="card pad-lg center">
                        <span class="badge">Server error</span>
                        <h1 class="h2">Something went wrong on our side</h1>
                        <p class="lead">Refresh the page or return home. Check the server console for details.</p>
                        <a class="btn btn-primary" href="/">Back to home</a>
                      </div>
                    </div>
                  </main>
                </body>
                </html>""";
    }
}
