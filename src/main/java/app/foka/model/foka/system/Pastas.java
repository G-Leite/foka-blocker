package app.foka.model.foka.system;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Pastas {
    private Pastas() {}

    public static Path dados() throws IOException {
        String base = System.getenv("LOCALAPPDATA");
        if (base == null) base = System.getProperty("user.home");
        return Files.createDirectories(Path.of(base, "Foka"));
    }
}
