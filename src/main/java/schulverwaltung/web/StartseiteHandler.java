package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class StartseiteHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange austausch) throws IOException {
        String inhalt = "<h1>Übersicht</h1>"
                + "<div class=\"grid\">"
                + "<a href=\"/personen\" class=\"tile\"><div class=\"tile-icon\">👤</div>"
                + "<div class=\"tile-title\">Personen</div>"
                + "<div class=\"tile-sub\">Lehrkräfte & Mitarbeiter</div></a>"
                + "<a href=\"/bereiche\" class=\"tile\"><div class=\"tile-icon\">🏢</div>"
                + "<div class=\"tile-title\">Bereiche</div>"
                + "<div class=\"tile-sub\">Schulbereiche & Leitungen</div></a>"
                + "<a href=\"/bildungsgaenge\" class=\"tile\"><div class=\"tile-icon\">📚</div>"
                + "<div class=\"tile-title\">Bildungsgänge</div>"
                + "<div class=\"tile-sub\">Ausbildungen & Lehrgänge</div></a>"
                + "<a href=\"/taetigkeiten\" class=\"tile\"><div class=\"tile-icon\">🎯</div>"
                + "<div class=\"tile-title\">Tätigkeiten</div>"
                + "<div class=\"tile-sub\">Außerunterrichtliche Tätigkeiten</div></a>"
                + "</div>";
        Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Start", inhalt));
    }
}
