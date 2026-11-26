package org.example;

import java.io.IOException;
import java.io.StringReader;
import java.net.URL;
import java.util.Locale;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;

public class HtmlParser {
    public String parsearYConvertir(String html, URL baseUrl) throws IOException {
        MarkdownConverter converter = new MarkdownConverter(baseUrl);
        ParserDelegator delegator = new ParserDelegator();

        HTMLEditorKit.ParserCallback callback = new HTMLEditorKit.ParserCallback() {
            @Override
            public void handleStartTag(HTML.Tag t, MutableAttributeSet a, int pos) {
                converter.onStartTag(nombreEtiqueta(t), a);
            }

            @Override
            public void handleEndTag(HTML.Tag t, int pos) {
                converter.onEndTag(nombreEtiqueta(t));
            }

            @Override
            public void handleSimpleTag(HTML.Tag t, MutableAttributeSet a, int pos) {
                converter.onSimpleTag(nombreEtiqueta(t), a);
            }

            @Override
            public void handleText(char[] data, int pos) {
                converter.onText(new String(data));
            }
        };

        delegator.parse(new StringReader(html), callback, false);
        return converter.obtenerMarkdown();
    }

    private String nombreEtiqueta(HTML.Tag t) {
        return t == null ? "" : t.toString().toLowerCase(Locale.ROOT);
    }}
