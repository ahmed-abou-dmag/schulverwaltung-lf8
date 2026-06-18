package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Liest GET-Parameter aus der URL und POST-Parameter aus dem
 * Anfragekörper. Java bringt dafür kein fertiges Werkzeug mit, wenn
 * man nur den eingebauten HttpServer nutzt, also einmal selbst
 * geschrieben.
 */
public class Anfrageparameter {

    public static Map<String, String> ausQuery(HttpExchange austausch) {
        return zerlegen(austausch.getRequestURI().getQuery());
    }

    public static Map<String, String> ausFormular(HttpExchange austausch) throws IOException {
        StringBuilder rumpf = new StringBuilder();
        try (BufferedReader leser = new BufferedReader(
                new InputStreamReader(austausch.getRequestBody(), StandardCharsets.UTF_8))) {
            String zeile;
            while ((zeile = leser.readLine()) != null) {
                rumpf.append(zeile);
            }
        }
        return zerlegen(rumpf.toString());
    }

    private static Map<String, String> zerlegen(String rohdaten) {
        Map<String, String> parameter = new HashMap<>();
        if (rohdaten == null || rohdaten.isBlank()) {
            return parameter;
        }
        for (String paar : rohdaten.split("&")) {
            String[] teile = paar.split("=", 2);
            String schluessel = URLDecoder.decode(teile[0], StandardCharsets.UTF_8);
            String wert = teile.length > 1 ? URLDecoder.decode(teile[1], StandardCharsets.UTF_8) : "";
            parameter.put(schluessel, wert);
        }
        return parameter;
    }
}
