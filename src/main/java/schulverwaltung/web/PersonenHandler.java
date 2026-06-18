package schulverwaltung.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import schulverwaltung.daten.AusserunterrichtlicheTaetigkeit;
import schulverwaltung.daten.Leitungszeitraum;
import schulverwaltung.daten.Person;
import schulverwaltung.datenbank.Personenverwaltung;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class PersonenHandler implements HttpHandler {

    private final Personenverwaltung personenverwaltung = new Personenverwaltung();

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
            throw new IOException("Datenbankfehler in PersonenHandler", fehler);
        }
    }

    private void listenseite(HttpExchange austausch) throws SQLException, IOException {
        List<Person> personen = personenverwaltung.alleLaden();
        StringBuilder inhalt = new StringBuilder("<h1>Personen</h1><div class=\"card\"><table><tr><th>Name</th><th>Kürzel</th><th></th></tr>");
        for (Person person : personen) {
            inhalt.append("<tr><td>").append(person.getVollerName()).append("</td><td>")
                    .append(Seitenlayout.leerFalls(person.getKuerzel())).append("</td><td>")
                    .append("<a class=\"detail\" href=\"/personen?id=").append(person.getIdPerson())
                    .append("\">Details →</a></td></tr>");
        }
        inhalt.append("</table></div>");
        inhalt.append(neuFormular());
        Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Personen", inhalt.toString()));
    }

    private void detailseite(HttpExchange austausch, int idPerson) throws SQLException, IOException {
        Person person = personenverwaltung.ladeNachId(idPerson);
        if (person == null) {
            Antwortschreiber.sende(austausch, Seitenlayout.rahmen("Nicht gefunden", "<p>Person nicht gefunden.</p>"));
            return;
        }

        StringBuilder inhalt = new StringBuilder();
        inhalt.append("<h1>").append(person.getVollerName()).append("</h1>");
        inhalt.append("<p>Kürzel: ").append(Seitenlayout.leerFalls(person.getKuerzel())).append("</p>");

        inhalt.append(leitungstabelle("Leitet folgende Bereiche", personenverwaltung.leitungBereiche(idPerson)));
        inhalt.append(leitungstabelle("Leitet folgende Bildungsgänge", personenverwaltung.leitungBildungsgaenge(idPerson)));
        inhalt.append(taetigkeitenListe("Koordiniert", personenverwaltung.taetigkeitenAlsKoordinator(idPerson)));
        inhalt.append(taetigkeitenListe("Begleitet (als BL)", personenverwaltung.taetigkeitenAlsBegleitung(idPerson)));
        inhalt.append(taetigkeitenListe("Wirkt mit bei", personenverwaltung.taetigkeitenAlsMitwirkende(idPerson)));
        inhalt.append(taetigkeitenListe("Hat initiiert", personenverwaltung.taetigkeitenAlsInitiator(idPerson)));

        Antwortschreiber.sende(austausch, Seitenlayout.rahmen(person.getVollerName(), inhalt.toString()));
    }

    private String leitungstabelle(String ueberschrift, List<Leitungszeitraum> zeitraeume) {
        if (zeitraeume.isEmpty()) {
            return "<h2>" + ueberschrift + "</h2><p>Keine Einträge.</p>";
        }
        StringBuilder html = new StringBuilder("<h2>").append(ueberschrift).append("</h2>");
        html.append("<table><tr><th>Bezeichnung</th><th>Von</th><th>Bis</th><th>Jahresstunden</th></tr>");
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

    private String taetigkeitenListe(String ueberschrift, List<AusserunterrichtlicheTaetigkeit> taetigkeiten) {
        if (taetigkeiten.isEmpty()) {
            return "<h2>" + ueberschrift + "</h2><p>Keine Einträge.</p>";
        }
        StringBuilder html = new StringBuilder("<h2>").append(ueberschrift).append("</h2><ul>");
        for (AusserunterrichtlicheTaetigkeit taetigkeit : taetigkeiten) {
            html.append("<li><a href=\"/taetigkeiten?id=").append(taetigkeit.getIdAt()).append("\">")
                    .append(taetigkeit.getBezeichnung()).append("</a></li>");
        }
        html.append("</ul>");
        return html.toString();
    }

    private String neuFormular() {
        return "<h2>Neue Person anlegen</h2>"
                + "<div class=\"formular\">"
                + "<form method=\"post\" action=\"/personen\">"
                + "<label>Nachname<input name=\"nachname\" required></label>"
                + "<label>Vorname<input name=\"vorname\" required></label>"
                + "<label>Kürzel<input name=\"kuerzel\"></label>"
                + "<button type=\"submit\">Anlegen</button>"
                + "</form></div>";
    }

    private void neueAnlegen(HttpExchange austausch) throws IOException, SQLException {
        Map<String, String> formular = Anfrageparameter.ausFormular(austausch);
        personenverwaltung.neuAnlegen(formular.get("nachname"), formular.get("vorname"), formular.get("kuerzel"));
        Antwortschreiber.weiterleiten(austausch, "/personen");
    }
}
