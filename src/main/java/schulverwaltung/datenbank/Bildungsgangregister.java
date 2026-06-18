package schulverwaltung.datenbank;

import schulverwaltung.Datenbankverbindung;
import schulverwaltung.daten.Bildungsgang;
import schulverwaltung.daten.Leitungszeitraum;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Datenzugriff für Bildungsgänge, siehe Punkt 2 der Anforderungsliste.
 */
public class Bildungsgangregister {

    public List<Bildungsgang> alleLaden() throws SQLException {
        String sql = "SELECT * FROM Bildungsgang ORDER BY Bezeichnung";
        List<Bildungsgang> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql);
                ResultSet zeilen = anweisung.executeQuery()) {
            while (zeilen.next()) {
                ergebnis.add(bildungsgangAusZeile(zeilen));
            }
        }
        return ergebnis;
    }

    public Bildungsgang ladeNachId(int idBiGa) throws SQLException {
        String sql = "SELECT * FROM Bildungsgang WHERE ID_BiGa = ?";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idBiGa);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                return zeilen.next() ? bildungsgangAusZeile(zeilen) : null;
            }
        }
    }

    public int neuAnlegen(String bezeichnung, String beschreibung, int idBereich) throws SQLException {
        String sql = "INSERT INTO Bildungsgang (Bezeichnung, Beschreibung, ID_Bereich) VALUES (?, ?, ?)";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setString(1, bezeichnung);
            anweisung.setString(2, beschreibung);
            anweisung.setInt(3, idBereich);
            anweisung.executeUpdate();
            try (ResultSet generierteId = anweisung.getGeneratedKeys()) {
                return generierteId.next() ? generierteId.getInt(1) : -1;
            }
        }
    }

    // Anforderung 2c: welche Person leitet den BiGa, inkl. Historie
    public List<Leitungszeitraum> leitungshistorie(int idBiGa) throws SQLException {
        String sql = "SELECT Person.Vorname || ' ' || Person.Nachname AS Bezeichnung, "
                + "BildungsgangLeitung.Von, BildungsgangLeitung.Bis, BildungsgangLeitung.Jahresstunden "
                + "FROM BildungsgangLeitung JOIN Person ON BildungsgangLeitung.ID_Person = Person.ID_Person "
                + "WHERE BildungsgangLeitung.ID_BiGa = ? ORDER BY BildungsgangLeitung.Von DESC";
        List<Leitungszeitraum> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idBiGa);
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

    // wie leitungshistorie, nur für die Stellvertretung
    public List<Leitungszeitraum> stellvertretungshistorie(int idBiGa) throws SQLException {
        String sql = "SELECT Person.Vorname || ' ' || Person.Nachname AS Bezeichnung, "
                + "BildungsgangLeitungStellvertretung.Von, BildungsgangLeitungStellvertretung.Bis, "
                + "BildungsgangLeitungStellvertretung.Jahresstunden "
                + "FROM BildungsgangLeitungStellvertretung "
                + "JOIN Person ON BildungsgangLeitungStellvertretung.ID_Person = Person.ID_Person "
                + "WHERE BildungsgangLeitungStellvertretung.ID_BiGa = ? "
                + "ORDER BY BildungsgangLeitungStellvertretung.Von DESC";
        List<Leitungszeitraum> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idBiGa);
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

    private Bildungsgang bildungsgangAusZeile(ResultSet zeile) throws SQLException {
        return new Bildungsgang(zeile.getInt("ID_BiGa"), zeile.getString("Bezeichnung"),
                zeile.getString("Beschreibung"), zeile.getInt("ID_Bereich"));
    }
}
