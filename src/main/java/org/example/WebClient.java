package org.example;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WebClient {
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final int MAX_BYTES = 5 * 1024 * 1024; // 5 MB

    public String descargarHTML(URL url) throws IOException {
        if (url == null) {
            throw new IllegalArgumentException("La URL no puede ser nula.");
        }
        String protocolo = url.getProtocol().toLowerCase(Locale.ROOT);
        if (!protocolo.equals("http") && !protocolo.equals("https")) {
            throw new IOException("Protocolo no soportado: " + protocolo);
        }

        URLConnection conn = url.openConnection();
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setRequestProperty("User-Agent", "HTML2Markdown-JavaClient/1.0");

        HttpURLConnection httpConn = null;
        if (conn instanceof HttpURLConnection) {
            httpConn = (HttpURLConnection) conn;
            httpConn.setInstanceFollowRedirects(true);
            int status = httpConn.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Respuesta HTTP no exitosa. Código: " + status);
            }
        }

        String contentType = conn.getContentType();
        if (contentType != null && !contentType.toLowerCase(Locale.ROOT).contains("text/html")
                && !contentType.toLowerCase(Locale.ROOT).contains("xhtml")) {
            throw new IOException("El contenido no es HTML. Content-Type: " + contentType);
        }

        Charset charset = extraerCharset(contentType);
        StringBuilder html = new StringBuilder();
        int bytesLeidos = 0;

        try (InputStream in = conn.getInputStream();
             InputStreamReader isr = new InputStreamReader(in, charset);
             BufferedReader reader = new BufferedReader(isr)) {

            char[] buffer = new char[4096];
            int leidos;
            while ((leidos = reader.read(buffer)) != -1) {
                bytesLeidos += new String(buffer, 0, leidos).getBytes(charset).length;
                if (bytesLeidos > MAX_BYTES) {
                    throw new IOException("El documento HTML excede el límite permitido de " + MAX_BYTES + " bytes.");
                }
                html.append(buffer, 0, leidos);
            }
        } finally {
            if (httpConn != null) {
                httpConn.disconnect();
            }
        }

        return html.toString();
    }

    private Charset extraerCharset(String contentType) {
        if (contentType == null) {
            return StandardCharsets.UTF_8;
        }
        Matcher m = Pattern.compile("charset=([^;\\s]+)", Pattern.CASE_INSENSITIVE).matcher(contentType);
        if (m.find()) {
            String nombreCharset = m.group(1).trim().replace("\"", "");
            try {
                if (Charset.isSupported(nombreCharset)) {
                    return Charset.forName(nombreCharset);
                }
            } catch (Exception ignored) {
                // Caer en UTF-8 por defecto
            }
        }
        return StandardCharsets.UTF_8;
    }
}
