package schulverwaltung.datenbank;

import schulverwaltung.Datenbankverbindung;
import schulverwaltung.daten.Bereich;
import schulverwaltung.daten.Bildungsgang;
import schulverwaltung.daten.Leitungszeitraum;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Datenzugriff für Bereiche, siehe Punkt 3 der Anforderungsliste.
 */
public class Bereichsuebersicht {

    public List<Bereich> alleLaden() throws SQLException {
        String sql = "SELECT * FROM Bereich ORDER BY Bezeichnung";
        List<Bereich> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql);
                ResultSet zeilen = anweisung.executeQuery()) {
            while (zeilen.next()) {
                ergebnis.add(new Bereich(zeilen.getInt("ID_Bereich"), zeilen.getString("Bezeichnung")));
            }
        }
        return ergebnis;
    }

    public Bereich ladeNachId(int idBereich) throws SQLException {
        String sql = "SELECT * FROM Bereich WHERE ID_Bereich = ?";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idBereich);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                return zeilen.next() ? new Bereich(zeilen.getInt("ID_Bereich"), zeilen.getString("Bezeichnung"))
                        : null;
            }
        }
    }

    public int neuAnlegen(String bezeichnung) throws SQLException {
        String sql = "INSERT INTO Bereich (Bezeichnung) VALUES (?)";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setString(1, bezeichnung);
            anweisung.executeUpdate();
            try (ResultSet generierteId = anweisung.getGeneratedKeys()) {
                return generierteId.next() ? generierteId.getInt(1) : -1;
            }
        }
    }

    // Anforderung 3a: welche Person leitet den Bereich, inkl. Historie
    public List<Leitungszeitraum> leitungshistorie(int idBereich) throws SQLException {
        String sql = "SELECT Person.Vorname || ' ' || Person.Nachname AS Bezeichnung, "
                + "BereichLeitung.Von, BereichLeitung.Bis, BereichLeitung.Jahresstunden "
                + "FROM BereichLeitung JOIN Person ON BereichLeitung.ID_Person = Person.ID_Person "
                + "WHERE BereichLeitung.ID_Bereich = ? ORDER BY BereichLeitung.Von DESC";
        List<Leitungszeitraum> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idBereich);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                while (zeilen.next()) {
                    Double jahresstunden = zeilen.getObject("Jahresstunden") == null ? null
                            : zeilen.getDouble("Jahresstunden");
                    ergebnis.add(new Leitungszeitraum(zeilen.getString("Bezeichnung"), zeilen.getString("Von"),
                            zeilen.getString("Bis"), jahresstunden));
                }
            }
        }
        return ergebnis;
    }

    // Anforderung 3b: welche Bildungsgänge sind diesem Bereich zugeordnet
    public List<Bildungsgang> zugehoerigeBildungsgaenge(int idBereich) throws SQLException {
        String sql = "SELECT * FROM Bildungsgang WHERE ID_Bereich = ? ORDER BY Bezeichnung";
        List<Bildungsgang> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idBereich);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                while (zeilen.next()) {
                    ergebnis.add(new Bildungsgang(zeilen.getInt("ID_BiGa"), zeilen.getString("Bezeichnung"),
                            zeilen.getString("Beschreibung"), zeilen.getInt("ID_Bereich")));
                }
            }
        }
        return ergebnis;
    }
}
