package org.example;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

public class HTML2Markdown {
    public static void main(String[] args) {
        if (args.length == 0 || args[0].isBlank()) {
            mostrarUso();
            System.exit(1);
        }

        String urlTexto = args[0].trim();
        URL url;
        try {
            url = new URL(urlTexto);
            String proto = url.getProtocol().toLowerCase();
            if (!proto.equals("http") && !proto.equals("https")) {
                System.err.println("Error: La URL debe utilizar el protocolo HTTP o HTTPS.");
                System.exit(1);
            }
        } catch (MalformedURLException e) {
            System.err.println("Error: URL inválida -> " + e.getMessage());
            System.exit(1);
            return;
        }

        Path rutaSalida = (args.length >= 2 && !args[1].isBlank())
                ? Path.of(args[1].trim())
                : generarRutaPredeterminada(url);

        System.out.println("HTML2Markdown");
        System.out.println("----------------------------------------");
        System.out.println("URL: " + url);
        System.out.println();

        try {
            System.out.println("Conectando con el servidor...");
            WebClient client = new WebClient();
            String html = client.descargarHTML(url);
            System.out.println("Respuesta HTTP: 200 (OK)");

            System.out.println("Analizando HTML...");
            HtmlParser parser = new HtmlParser();
            System.out.println("Convirtiendo a Markdown...");
            String markdown = parser.parsearYConvertir(html, url);

            MarkdownWriter writer = new MarkdownWriter();
            writer.guardar(rutaSalida, markdown);

            long tamanoBytes = Files.size(rutaSalida);
            System.out.println();
            System.out.println("Archivo generado: " + rutaSalida);
            System.out.println("Tamaño: " + tamanoBytes + " bytes");
            System.out.println();
            System.out.println("Conversión finalizada.");
        } catch (IOException e) {
            System.err.println("Error durante el proceso: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Path generarRutaPredeterminada(URL url) {
        String path = url.getPath();
        if (path == null || path.isEmpty() || path.equals("/")) {
            return Path.of("index.md");
        }
        String ultimoSegmento = path.substring(path.lastIndexOf('/') + 1);
        if (ultimoSegmento.isEmpty()) {
            return Path.of("index.md");
        }
        int punto = ultimoSegmento.lastIndexOf('.');
        String nombreBase = (punto > 0) ? ultimoSegmento.substring(0, punto) : ultimoSegmento;
        return Path.of(nombreBase + ".md");
    }

    private static void mostrarUso() {
        System.out.println("Uso: java HTML2Markdown <url-http-o-https> [archivo-salida.md]");
        System.out.println("Ejemplo: java HTML2Markdown https://ejemplo.org/articulo.html salida.md");
    }
}
