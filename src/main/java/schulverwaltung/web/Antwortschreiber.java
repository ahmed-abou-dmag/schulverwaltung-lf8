package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Schreibt eine HTML-Antwort raus. Ohne das müsste in jedem Handler
 * derselbe Block mit Header setzen, Bytes schreiben, Stream schließen
 * wiederholt werden.
 */
public class Antwortschreiber {

    public static void sende(HttpExchange austausch, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        austausch.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        austausch.sendResponseHeaders(200, bytes.length);
        try (OutputStream ausgabe = austausch.getResponseBody()) {
            ausgabe.write(bytes);
        }
    }

    public static void weiterleiten(HttpExchange austausch, String ziel) throws IOException {
        austausch.getResponseHeaders().set("Location", ziel);
        austausch.sendResponseHeaders(302, -1);
        austausch.close();
    }
}
