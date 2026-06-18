package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class StartseiteHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange austausch) throws IOException {
        String inhalt = "<h1>Schulverwaltung</h1>"
                + "<p>Verwaltung von Personen, Bereichen, Bildungsgängen und außerunterrichtlichen Tätigkeiten.</p>"
                + "<ul>"
                + "<li><a href=\"/personen\">Personen</a></li>"
                + "<li><a href=\"/bereiche\">Bereiche</a></li>"
                + "<li><a href=\"/bildungsgaenge\">Bildungsgänge</a></li>"
                + "<li><a href=\"/taetigkeiten\">Außerunterrichtliche Tätigkeiten</a></li>"
                + "</ul>";
        Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Start", inhalt));
    }
}
