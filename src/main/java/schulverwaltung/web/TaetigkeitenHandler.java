package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import schulverwaltung.daten.AusserunterrichtlicheTaetigkeit;
import schulverwaltung.daten.Person;
import schulverwaltung.daten.Taetigkeitstyp;
import schulverwaltung.datenbank.TaetigkeitenKatalog;
import schulverwaltung.datenbank.TaetigkeitstypVerwaltung;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class TaetigkeitenHandler implements HttpHandler {

    private final TaetigkeitenKatalog taetigkeitenKatalog = new TaetigkeitenKatalog();
    private final TaetigkeitstypVerwaltung taetigkeitstypVerwaltung = new TaetigkeitstypVerwaltung();

    @Override
    public void handle(HttpExchange austausch) throws IOException {
        try {
            if ("POST".equalsIgnoreCase(austausch.getRequestMethod())) {
                neueAnlegen(austausch);
                return;
            }
            Map<String, String> query = Anfrageparameter.ausQuery(austausch);
            if (query.containsKey("id")) {
                detailseite(austausch, Integer.parseInt(query.get("id")));
            } else {
                listenseite(austausch);
            }
        } catch (SQLException fehler) {
            throw new IOException("Datenbankfehler in TaetigkeitenHandler", fehler);
        }
    }

    private void listenseite(HttpExchange austausch) throws SQLException, IOException {
        List<AusserunterrichtlicheTaetigkeit> taetigkeiten = taetigkeitenKatalog.alleLaden();
        StringBuilder inhalt = new StringBuilder("<h1>Außerunterrichtliche Tätigkeiten</h1>");
        inhalt.append("<div class=\"card\"><table><tr><th>Bezeichnung</th><th>Art</th><th>Zeitraum</th><th></th></tr>");
        for (AusserunterrichtlicheTaetigkeit taetigkeit : taetigkeiten) {
            inhalt.append("<tr><td>").append(taetigkeit.getBezeichnung()).append("</td><td>")
                    .append(Seitenlayout.leerFalls(taetigkeit.getProjektOderWiederkehrend())).append("</td><td>")
                    .append(Seitenlayout.leerFalls(taetigkeit.getStartdatum())).append(" – ")
                    .append(taetigkeit.istAbgeschlossen() ? taetigkeit.getEnddatum() : "läuft noch")
                    .append("</td><td><a class=\"detail\" href=\"/taetigkeiten?id=")
                    .append(taetigkeit.getIdAt()).append("\">Details →</a></td></tr>");
        }
        inhalt.append("</table></div>");
        inhalt.append(neuFormular(taetigkeitstypVerwaltung.alleLaden()));
        Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Tätigkeiten", inhalt.toString()));
    }

    private void detailseite(HttpExchange austausch, int idAt) throws SQLException, IOException {
        AusserunterrichtlicheTaetigkeit taetigkeit = taetigkeitenKatalog.ladeNachId(idAt);
        if (taetigkeit == null) {
            Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Nicht gefunden", "<p>Tätigkeit nicht gefunden.</p>"));
            return;
        }

        StringBuilder inhalt = new StringBuilder("<h1>").append(taetigkeit.getBezeichnung()).append("</h1>");
        inhalt.append("<div class=\"karte\">");
        inhalt.append("<p>").append(Seitenlayout.leerFalls(taetigkeit.getBeschreibung())).append("</p>");
        inhalt.append("<p>Ziel: ").append(Seitenlayout.leerFalls(taetigkeit.getZiel())).append("</p>");
        inhalt.append("<p>Art: ").append(Seitenlayout.leerFalls(taetigkeit.getProjektOderWiederkehrend())).append("</p>");
        inhalt.append("<p>Zeitaufwand: ").append(Seitenlayout.leerFalls(taetigkeit.getZeitaufwand())).append("</p>");
        inhalt.append("<p>Zeitraum: ").append(Seitenlayout.leerFalls(taetigkeit.getStartdatum())).append(" bis ")
                .append(taetigkeit.istAbgeschlossen() ? taetigkeit.getEnddatum() : "läuft noch").append("</p>");

        if (taetigkeit.getIdJobTyp() != null) {
            Taetigkeitstyp typ = taetigkeitstypVerwaltung.ladeNachId(taetigkeit.getIdJobTyp());
            if (typ != null) {
                inhalt.append("<p>Typ: ").append(typ.getBezeichnung()).append("</p>");
            }
        }
        inhalt.append("</div>");

        inhalt.append(personenListe("Koordiniert von", taetigkeitenKatalog.koordinatoren(idAt)));
        inhalt.append(personenListe("Begleitet von (BL)", taetigkeitenKatalog.begleiter(idAt)));
        inhalt.append(personenListe("Wirken mit", taetigkeitenKatalog.mitwirkende(idAt)));
        inhalt.append(personenListe("Initiiert von", taetigkeitenKatalog.initiatoren(idAt)));

        Antwortschreiber.sende(austausch, Seitenlayout.rahmen(taetigkeit.getBezeichnung(), inhalt.toString()));
    }

    private String personenListe(String ueberschrift, List<Person> personen) {
        if (personen.isEmpty()) {
            return "<h2>" + ueberschrift + "</h2><p>Niemand eingetragen.</p>";
        }
        StringBuilder html = new StringBuilder("<h2>").append(ueberschrift).append("</h2><ul>");
        for (Person person : personen) {
            html.append("<li><a href=\"/personen?id=").append(person.getIdPerson()).append("\">")
                    .append(person.getVollerName()).append("</a></li>");
        }
        html.append("</ul>");
        return html.toString();
    }

    private String neuFormular(List<Taetigkeitstyp> typen) {
        StringBuilder html = new StringBuilder("<h2>Neue Tätigkeit anlegen</h2><div class=\"formular\">");
        html.append("<form method=\"post\" action=\"/taetigkeiten\">");
        html.append("<label>Bezeichnung<input name=\"bezeichnung\" required></label>");
        html.append("<label>Beschreibung<textarea name=\"beschreibung\"></textarea></label>");
        html.append("<label>Ziel<input name=\"ziel\"></label>");
        html.append("<label>Zeitaufwand<input name=\"zeitaufwand\"></label>");
        html.append("<label>Art<select name=\"art\"><option value=\"einmalig\">einmalig</option>"
                + "<option value=\"wiederkehrend\">wiederkehrend</option></select></label>");
        html.append("<label>Startdatum<input type=\"date\" name=\"startdatum\"></label>");
        html.append("<label>Enddatum<input type=\"date\" name=\"enddatum\"></label>");
        html.append("<label>Typ<select name=\"idJobTyp\">");
        for (Taetigkeitstyp typ : typen) {
            html.append("<option value=\"").append(typ.getIdJobTyp()).append("\">").append(typ.getBezeichnung())
                    .append("</option>");
        }
        html.append("</select></label>");
        html.append("<button type=\"submit\">Anlegen</button></form></div>");
        return html.toString();
    }

    private void neueAnlegen(HttpExchange austausch) throws IOException, SQLException {
        Map<String, String> formular = Anfrageparameter.ausFormular(austausch);
        String enddatum = formular.get("enddatum");
        AusserunterrichtlicheTaetigkeit taetigkeit = new AusserunterrichtlicheTaetigkeit(0,
                formular.get("bezeichnung"), formular.get("beschreibung"), formular.get("ziel"),
                formular.get("zeitaufwand"), formular.get("art"), formular.get("startdatum"),
                enddatum == null || enddatum.isBlank() ? null : enddatum,
                Integer.parseInt(formular.get("idJobTyp")));
        taetigkeitenKatalog.neuAnlegen(taetigkeit);
        Antwortschreiber.weiterleiten(austausch, "/taetigkeiten");
    }
}
