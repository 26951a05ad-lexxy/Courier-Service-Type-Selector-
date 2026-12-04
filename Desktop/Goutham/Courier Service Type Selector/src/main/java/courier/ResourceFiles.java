package courier;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Reads the HTML and CSS files from the {@code resources} folder.
 *
 * <p>The folder is resolved relative to the directory the server is started
 * from, so running <code>java -cp out courier.Main</code> from the project root
 * is all that is needed.</p>
 */
public final class ResourceFiles {

    private static final Path RESOURCE_ROOT = Paths.get("resources");

    private ResourceFiles() {
    }

    public static String read(String fileName) throws IOException {
        Path file = RESOURCE_ROOT.resolve(fileName);
        if (!Files.isRegularFile(file)) {
            throw new IOException("Missing resource file: " + file.toAbsolutePath()
                    + ". Start the server from the project folder that contains 'resources'.");
        }
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    public static boolean exists(String fileName) {
        return Files.isRegularFile(RESOURCE_ROOT.resolve(fileName));
    }
}
