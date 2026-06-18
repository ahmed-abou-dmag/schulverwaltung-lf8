package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class StartseiteHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange austausch) throws IOException {
        String inhalt = "<h1>Willkommen</h1>"
                + "<p style=\"color:#444;margin-bottom:24px\">Verwaltung von Personen, Bereichen, Bildungsgängen und außerunterrichtlichen Tätigkeiten.</p>"
                + "<div style=\"display:grid;grid-template-columns:1fr 1fr;gap:16px\">"
                + "<a href=\"/personen\" style=\"text-decoration:none\"><div class=\"karte\" style=\"cursor:pointer\"><strong style=\"color:#2e7d32\">👤 Personen</strong><p style=\"color:#555;margin-top:6px;font-size:0.9rem\">Alle Lehrkräfte und Mitarbeiter</p></div></a>"
                + "<a href=\"/bereiche\" style=\"text-decoration:none\"><div class=\"karte\" style=\"cursor:pointer\"><strong style=\"color:#2e7d32\">🏢 Bereiche</strong><p style=\"color:#555;margin-top:6px;font-size:0.9rem\">Schulbereiche und Leitungen</p></div></a>"
                + "<a href=\"/bildungsgaenge\" style=\"text-decoration:none\"><div class=\"karte\" style=\"cursor:pointer\"><strong style=\"color:#2e7d32\">📚 Bildungsgänge</strong><p style=\"color:#555;margin-top:6px;font-size:0.9rem\">Ausbildungen und Lehrgänge</p></div></a>"
                + "<a href=\"/taetigkeiten\" style=\"text-decoration:none\"><div class=\"karte\" style=\"cursor:pointer\"><strong style=\"color:#2e7d32\">🎯 Tätigkeiten</strong><p style=\"color:#555;margin-top:6px;font-size:0.9rem\">Außerunterrichtliche Tätigkeiten</p></div></a>"
                + "</div>";
        Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Start", inhalt));
    }
}
