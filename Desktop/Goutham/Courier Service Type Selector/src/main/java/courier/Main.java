package courier;

import java.io.IOException;

/**
 * Entry point for the Courier Service Type Selector.
 *
 * <p>Run from the project folder:</p>
 * <pre>
 *   java -cp out courier.Main
 *   java -cp out courier.Main 9090   (optional custom port)
 * </pre>
 *
 * <p>When the PORT environment variable is set (as free cloud hosts such as Render,
 * Railway or Koyeb do automatically), the server uses that port and listens on all
 * network interfaces so the public internet can reach it. Without PORT it stays on
 * 127.0.0.1 so a normal local run never triggers a firewall prompt.</p>
 */
public final class Main {

    private static final int DEFAULT_PORT = 8081;
    private static final String LOCAL_BIND = "127.0.0.1";
    private static final String CLOUD_BIND = "0.0.0.0";
    private static final String PORT_ENV = "PORT";

    private Main() {
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        String bindAddress = LOCAL_BIND;

        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0].trim());
            } catch (NumberFormatException exception) {
                System.err.println("Port must be a number, for example: java -cp out courier.Main 8081");
                return;
            }
        } else {
            String environmentPort = System.getenv(PORT_ENV);
            if (environmentPort != null && !environmentPort.isBlank()) {
                Integer hostPort = parsePort(environmentPort);
                if (hostPort == null) {
                    // Some developer shells export PORT=0 for unrelated tools. Ignore it rather
                    // than refusing to start, so a normal local run still uses the default.
                    System.err.println("Ignoring " + PORT_ENV + "=\"" + environmentPort
                            + "\" because it is not a usable port; using " + DEFAULT_PORT + " instead.");
                } else {
                    port = hostPort;
                    bindAddress = CLOUD_BIND;
                }
            }
        }

        if (port < 1 || port > 65535) {
            System.err.println("Port must be between 1 and 65535.");
            return;
        }

        if (!ResourceFiles.exists("style.css") || !ResourceFiles.exists("quote.html")) {
            System.err.println("Could not find the 'resources' folder in " + System.getProperty("user.dir"));
            System.err.println("Start the server from the project root, for example:");
            System.err.println("  cd CourierServiceSelector");
            System.err.println("  java -cp out courier.Main");
            return;
        }

        try {
            CourierServer server = new CourierServer(bindAddress, port);
            server.start();
            System.out.println();
            System.out.println("  Parcelis - Courier Service Type Selector");
            System.out.println("  Server running at http://" + bindAddress + ":" + port);
            System.out.println("  Press Ctrl + C to stop.");
            System.out.println();
        } catch (IOException exception) {
            System.err.println("Could not start the server on port " + port + ": " + exception.getMessage());
            System.err.println("Another program may already be using that port. Try: java -cp out courier.Main 9090");
        }
    }

    /** @return the port number, or null when the text is not a usable TCP port */
    private static Integer parsePort(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return (value >= 1 && value <= 65535) ? value : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
