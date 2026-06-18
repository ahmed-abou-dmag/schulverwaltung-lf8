package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import schulverwaltung.daten.Bereich;
import schulverwaltung.daten.Bildungsgang;
import schulverwaltung.daten.Leitungszeitraum;
import schulverwaltung.datenbank.Bereichsuebersicht;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class BereicheHandler implements HttpHandler {

    private final Bereichsuebersicht bereichsuebersicht = new Bereichsuebersicht();

    @Override
    public void handle(HttpExchange austausch) throws IOException {
        try {
            if ("POST".equalsIgnoreCase(austausch.getRequestMethod())) {
                Map<String, String> formular = Anfrageparameter.ausFormular(austausch);
                bereichsuebersicht.neuAnlegen(formular.get("bezeichnung"));
                Antwortschreiber.weiterleiten(austausch, "/bereiche");
                return;
            }
            Map<String, String> query = Anfrageparameter.ausQuery(austausch);
            if (query.containsKey("id")) {
                detailseite(austausch, Integer.parseInt(query.get("id")));
            } else {
                listenseite(austausch);
            }
        } catch (SQLException fehler) {
            throw new IOException("Datenbankfehler in BereicheHandler", fehler);
        }
    }

    private void listenseite(HttpExchange austausch) throws SQLException, IOException {
        List<Bereich> bereiche = bereichsuebersicht.alleLaden();
        StringBuilder inhalt = new StringBuilder("<h1>Bereiche</h1><div class=\"card\"><table><tr><th>Bezeichnung</th><th></th></tr>");
        for (Bereich bereich : bereiche) {
            inhalt.append("<tr><td>").append(bereich.getBezeichnung()).append("</td><td>")
                    .append("<a class=\"detail\" href=\"/bereiche?id=").append(bereich.getIdBereich())
                    .append("\">Details →</a></td></tr>");
        }
        inhalt.append("</table></div>");
        inhalt.append("<h2>Neuen Bereich anlegen</h2><div class=\"formular\"><form method=\"post\" action=\"/bereiche\">"
                + "<label>Bezeichnung<input name=\"bezeichnung\" required></label>"
                + "<button type=\"submit\">Anlegen</button></form></div>");
        Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Bereiche", inhalt.toString()));
    }

    private void detailseite(HttpExchange austausch, int idBereich) throws SQLException, IOException {
        Bereich bereich = bereichsuebersicht.ladeNachId(idBereich);
        if (bereich == null) {
            Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Nicht gefunden", "<p>Bereich nicht gefunden.</p>"));
            return;
        }

        StringBuilder inhalt = new StringBuilder("<h1>").append(bereich.getBezeichnung()).append("</h1>");

        List<Leitungszeitraum> leitung = bereichsuebersicht.leitungshistorie(idBereich);
        inhalt.append("<h2>Leitungshistorie</h2>");
        if (leitung.isEmpty()) {
            inhalt.append("<p>Keine Einträge.</p>");
        } else {
            inhalt.append("<table><tr><th>Person</th><th>Von</th><th>Bis</th><th>Jahresstunden</th></tr>");
            for (Leitungszeitraum zeitraum : leitung) {
                inhalt.append("<tr><td>").append(zeitraum.getBezeichnungDesGeleiteten()).append("</td><td>")
                        .append(zeitraum.getVon()).append("</td><td>")
                        .append(zeitraum.istAktuell() ? "läuft noch" : zeitraum.getBis()).append("</td><td>")
                        .append(zeitraum.getJahresstunden() == null ? "-" : zeitraum.getJahresstunden())
                        .append("</td></tr>");
            }
            inhalt.append("</table>");
        }

        List<Bildungsgang> bildungsgaenge = bereichsuebersicht.zugehoerigeBildungsgaenge(idBereich);
        inhalt.append("<h2>Zugeordnete Bildungsgänge</h2>");
        if (bildungsgaenge.isEmpty()) {
            inhalt.append("<p>Keine zugeordneten Bildungsgänge.</p>");
        } else {
            inhalt.append("<ul>");
            for (Bildungsgang biga : bildungsgaenge) {
                inhalt.append("<li><a href=\"/bildungsgaenge?id=").append(biga.getIdBiGa()).append("\">")
                        .append(biga.getBezeichnung()).append("</a></li>");
            }
            inhalt.append("</ul>");
        }

        Antwortschreiber.sende(austausch, Seitenlayout.rahmen(bereich.getBezeichnung(), inhalt.toString()));
    }
}
