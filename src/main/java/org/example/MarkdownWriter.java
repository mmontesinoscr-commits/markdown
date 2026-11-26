package org.example;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MarkdownWriter {
    public void guardar(Path destino, String contenido) throws IOException {
        if (destino == null) {
            throw new IllegalArgumentException("La ruta de destino no puede ser nula.");
        }
        Path padre = destino.getParent();
        if (padre != null && !Files.exists(padre)) {
            Files.createDirectories(padre);
        }
        Files.writeString(destino, contenido, StandardCharsets.UTF_8);
    }
}
