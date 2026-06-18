package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import schulverwaltung.daten.Bereich;
import schulverwaltung.daten.Bildungsgang;
import schulverwaltung.daten.Leitungszeitraum;
import schulverwaltung.datenbank.Bereichsuebersicht;
import schulverwaltung.datenbank.Bildungsgangregister;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class BildungsgaengeHandler implements HttpHandler {

    private final Bildungsgangregister bildungsgangregister = new Bildungsgangregister();
    private final Bereichsuebersicht bereichsuebersicht = new Bereichsuebersicht();

    @Override
    public void handle(HttpExchange austausch) throws IOException {
        try {
            if ("POST".equalsIgnoreCase(austausch.getRequestMethod())) {
                neuesAnlegen(austausch);
                return;
            }
            Map<String, String> query = Anfrageparameter.ausQuery(austausch);
            if (query.containsKey("id")) {
                detailseite(austausch, Integer.parseInt(query.get("id")));
            } else {
                listenseite(austausch);
            }
        } catch (SQLException fehler) {
            throw new IOException("Datenbankfehler in BildungsgaengeHandler", fehler);
        }
    }

    private void listenseite(HttpExchange austausch) throws SQLException, IOException {
        List<Bildungsgang> bildungsgaenge = bildungsgangregister.alleLaden();
        StringBuilder inhalt = new StringBuilder("<h1>Bildungsgänge</h1>");
        inhalt.append("<div class=\"card\"><table><tr><th>Bezeichnung</th><th>Beschreibung</th><th></th></tr>");
        for (Bildungsgang biga : bildungsgaenge) {
            inhalt.append("<tr><td>").append(biga.getBezeichnung()).append("</td><td>")
                    .append(Seitenlayout.leerFalls(biga.getBeschreibung())).append("</td><td>")
                    .append("<a class=\"detail\" href=\"/bildungsgaenge?id=").append(biga.getIdBiGa())
                    .append("\">Details →</a></td></tr>");
        }
        inhalt.append("</table></div>");
        inhalt.append(neuFormular(bereichsuebersicht.alleLaden()));
        Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Bildungsgänge", inhalt.toString()));
    }

    private void detailseite(HttpExchange austausch, int idBiGa) throws SQLException, IOException {
        Bildungsgang biga = bildungsgangregister.ladeNachId(idBiGa);
        if (biga == null) {
            Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Nicht gefunden", "<p>Bildungsgang nicht gefunden.</p>"));
            return;
        }

        Bereich bereich = bereichsuebersicht.ladeNachId(biga.getIdBereich());

        StringBuilder inhalt = new StringBuilder("<h1>").append(biga.getBezeichnung()).append("</h1>");
        inhalt.append("<p>").append(Seitenlayout.leerFalls(biga.getBeschreibung())).append("</p>");
        inhalt.append("<p>Bereich: ");
        if (bereich != null) {
            inhalt.append("<a href=\"/bereiche?id=").append(bereich.getIdBereich()).append("\">")
                    .append(bereich.getBezeichnung()).append("</a>");
        } else {
            inhalt.append("-");
        }
        inhalt.append("</p>");

        inhalt.append(leitungstabelle("Leitungshistorie", bildungsgangregister.leitungshistorie(idBiGa)));
        inhalt.append(leitungstabelle("Stellvertretung", bildungsgangregister.stellvertretungshistorie(idBiGa)));

        Antwortschreiber.sende(austausch, Seitenlayout.rahmen(biga.getBezeichnung(), inhalt.toString()));
    }

    private String leitungstabelle(String ueberschrift, List<Leitungszeitraum> zeitraeume) {
        StringBuilder html = new StringBuilder("<h2>").append(ueberschrift).append("</h2>");
        if (zeitraeume.isEmpty()) {
            html.append("<p>Keine Einträge.</p>");
            return html.toString();
        }
        html.append("<table><tr><th>Person</th><th>Von</th><th>Bis</th><th>Jahresstunden</th></tr>");
        for (Leitungszeitraum zeitraum : zeitraeume) {
            html.append("<tr><td>").append(zeitraum.getBezeichnungDesGeleiteten()).append("</td><td>")
                    .append(zeitraum.getVon()).append("</td><td>")
                    .append(zeitraum.istAktuell() ? "läuft noch" : zeitraum.getBis()).append("</td><td>")
                    .append(zeitraum.getJahresstunden() == null ? "-" : zeitraum.getJahresstunden())
                    .append("</td></tr>");
        }
        html.append("</table>");
        return html.toString();
    }

    private String neuFormular(List<Bereich> bereiche) {
        StringBuilder html = new StringBuilder("<h2>Neuen Bildungsgang anlegen</h2><div class=\"formular\">");
        html.append("<form method=\"post\" action=\"/bildungsgaenge\">");
        html.append("<label>Bezeichnung<input name=\"bezeichnung\" required></label>");
        html.append("<label>Beschreibung<textarea name=\"beschreibung\"></textarea></label>");
        html.append("<label>Bereich<select name=\"idBereich\">");
        for (Bereich bereich : bereiche) {
            html.append("<option value=\"").append(bereich.getIdBereich()).append("\">")
                    .append(bereich.getBezeichnung()).append("</option>");
        }
        html.append("</select></label>");
        html.append("<button type=\"submit\">Anlegen</button></form></div>");
        return html.toString();
    }

    private void neuesAnlegen(HttpExchange austausch) throws IOException, SQLException {
        Map<String, String> formular = Anfrageparameter.ausFormular(austausch);
        bildungsgangregister.neuAnlegen(formular.get("bezeichnung"), formular.get("beschreibung"),
                Integer.parseInt(formular.get("idBereich")));
        Antwortschreiber.weiterleiten(austausch, "/bildungsgaenge");
    }
}
