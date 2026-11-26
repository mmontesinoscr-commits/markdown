package org.example;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;

public class MarkdownConverter {
    private enum TipoLista { UL, OL }

    private static class EstadoLista {
        final TipoLista tipo;
        int contador;

        EstadoLista(TipoLista tipo) {
            this.tipo = tipo;
            this.contador = 0;
        }
    }

    private final URL baseUrl;
    private final StringBuilder out = new StringBuilder();
    private final Deque<EstadoLista> pilaListas = new ArrayDeque<>();

    private int nivelIgnorado = 0;
    private boolean enPre = false;
    private boolean enCode = false;
    private boolean enBlockquote = false;
    private String hrefActual = null;
    private final StringBuilder textoEnlace = new StringBuilder();
    private boolean enEnlace = false;
    private boolean enItemLista = false;
    private boolean necesitaPrefijoItem = false;

    public MarkdownConverter(URL baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void onStartTag(String tag, MutableAttributeSet attrs) {
        if ("script".equals(tag) || "style".equals(tag)) {
            nivelIgnorado++;
            return;
        }
        if (nivelIgnorado > 0) {
            return;
        }

        switch (tag) {
            case "h1":
            case "h2":
            case "h3":
            case "h4":
            case "h5":
            case "h6": {
                asegurarLineaEnBlanco();
                int nivel = Integer.parseInt(tag.substring(1));
                out.append("#".repeat(nivel)).append(" ");
                break;
            }
            case "p":
                asegurarLineaEnBlanco();
                break;
            case "strong":
            case "b":
                if (!enPre && !enCode) {
                    appendDestino("**");
                }
                break;
            case "em":
            case "i":
                if (!enPre && !enCode) {
                    appendDestino("*");
                }
                break;
            case "code":
                enCode = true;
                if (!enPre) {
                    appendDestino("`");
                }
                break;
            case "pre":
                enPre = true;
                asegurarLineaEnBlanco();
                out.append("```\n");
                break;
            case "blockquote":
                enBlockquote = true;
                asegurarLineaEnBlanco();
                out.append("> ");
                break;
            case "ul":
                if (pilaListas.isEmpty()) {
                    asegurarLineaEnBlanco();
                } else if (enItemLista) {
                    out.append("\n");
                }
                pilaListas.push(new EstadoLista(TipoLista.UL));
                break;
            case "ol":
                if (pilaListas.isEmpty()) {
                    asegurarLineaEnBlanco();
                } else if (enItemLista) {
                    out.append("\n");
                }
                pilaListas.push(new EstadoLista(TipoLista.OL));
                break;
            case "li":
                enItemLista = true;
                necesitaPrefijoItem = true;
                break;
            case "a": {
                Object href = attrs != null ? attrs.getAttribute(HTML.Attribute.HREF) : null;
                hrefActual = href != null ? resolverUrl(href.toString()) : "";
                textoEnlace.setLength(0);
                enEnlace = true;
                break;
            }
            default:
                break;
        }
    }

    public void onEndTag(String tag) {
        if ("script".equals(tag) || "style".equals(tag)) {
            if (nivelIgnorado > 0) {
                nivelIgnorado--;
            }
            return;
        }
        if (nivelIgnorado > 0) {
            return;
        }

        switch (tag) {
            case "h1":
            case "h2":
            case "h3":
            case "h4":
            case "h5":
            case "h6":
            case "p":
                asegurarLineaEnBlanco();
                break;
            case "strong":
            case "b":
                if (!enPre && !enCode) {
                    appendDestino("**");
                }
                break;
            case "em":
            case "i":
                if (!enPre && !enCode) {
                    appendDestino("*");
                }
                break;
            case "code":
                if (!enPre) {
                    appendDestino("`");
                }
                enCode = false;
                break;
            case "pre":
                enPre = false;
                if (!out.toString().endsWith("\n")) {
                    out.append("\n");
                }
                out.append("```\n\n");
                break;
            case "blockquote":
                enBlockquote = false;
                asegurarLineaEnBlanco();
                break;
            case "li":
                enItemLista = false;
                necesitaPrefijoItem = false;
                if (!out.toString().endsWith("\n")) {
                    out.append("\n");
                }
                break;
            case "ul":
            case "ol":
                if (!pilaListas.isEmpty()) {
                    pilaListas.pop();
                }
                if (pilaListas.isEmpty()) {
                    asegurarLineaEnBlanco();
                }
                break;
            case "a":
                if (enEnlace) {
                    String texto = textoEnlace.toString().trim();
                    if (texto.isEmpty()) {
                        texto = hrefActual;
                    }
                    out.append("[").append(texto).append("](").append(hrefActual).append(")");
                    enEnlace = false;
                    hrefActual = null;
                    textoEnlace.setLength(0);
                }
                break;
            default:
                break;
        }
    }

    public void onSimpleTag(String tag, MutableAttributeSet attrs) {
        if (nivelIgnorado > 0) {
            return;
        }

        switch (tag) {
            case "br":
                appendDestino("  \n");
                break;
            case "hr":
                asegurarLineaEnBlanco();
                out.append("---\n\n");
                break;
            case "img": {
                Object src = attrs != null ? attrs.getAttribute(HTML.Attribute.SRC) : null;
                Object alt = attrs != null ? attrs.getAttribute(HTML.Attribute.ALT) : null;
                String urlResuelta = src != null ? resolverUrl(src.toString()) : "";
                String textoAlt = alt != null ? escaparBasico(alt.toString().trim()) : "";
                appendDestino("![" + textoAlt + "](" + urlResuelta + ")");
                break;
            }
            default:
                break;
        }
    }

    public void onText(String texto) {
        if (nivelIgnorado > 0 || texto == null || texto.isEmpty()) {
            return;
        }

        if (enPre) {
            out.append(texto);
            return;
        }

        String limpio = texto.replaceAll("[\\r\\n\\t ]+", " ");
        if (limpio.isBlank() && !enEnlace) {
            return;
        }

        if (!pilaListas.isEmpty() && necesitaPrefijoItem && !limpio.isBlank()) {
            escribirPrefijoLista();
            necesitaPrefijoItem = false;
        }

        String procesado = enCode ? limpio : escaparMarkdown(limpio.trim().isEmpty() ? " " : limpio);
        if (enBlockquote && !enEnlace) {
            procesado = procesado.replace("\n", "\n> ");
        }

        appendDestino(procesado);
    }

    private void escribirPrefijoLista() {
        int profundidad = pilaListas.size();
        String indent = "  ".repeat(Math.max(0, profundidad - 1));
        EstadoLista actual = pilaListas.peek();
        if (actual == null) {
            return;
        }
        actual.contador++;
        if (actual.tipo == TipoLista.UL) {
            out.append(indent).append("- ");
        } else {
            out.append(indent).append(actual.contador).append(". ");
        }
    }

    private void appendDestino(String s) {
        if (enEnlace) {
            textoEnlace.append(s);
        } else {
            out.append(s);
        }
    }

    private void asegurarLineaEnBlanco() {
        if (out.length() == 0) {
            return;
        }
        String actual = out.toString();
        if (actual.endsWith("\n\n")) {
            return;
        }
        if (actual.endsWith("\n")) {
            out.append("\n");
        } else {
            out.append("\n\n");
        }
    }

    private String resolverUrl(String referencia) {
        if (referencia == null || referencia.isBlank()) {
            return "";
        }
        String refLimpia = referencia.trim();
        if (baseUrl == null) {
            return refLimpia;
        }
        try {
            URL resuelta = new URL(baseUrl, refLimpia);
            return resuelta.toString();
        } catch (MalformedURLException e) {
            return refLimpia;
        }
    }

    private String escaparMarkdown(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace("*", "\\*")
                .replace("_", "\\_")
                .replace("`", "\\`");
    }

    private String escaparBasico(String texto) {
        return texto.replace("[", "\\[").replace("]", "\\]");
    }

    public String obtenerMarkdown() {
        return out.toString().replaceAll("\\n{3,}", "\n\n").trim() + "\n";
    }
}
