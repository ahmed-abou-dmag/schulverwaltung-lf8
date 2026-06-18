package schulverwaltung.datenbank;

import schulverwaltung.Datenbankverbindung;
import schulverwaltung.daten.AusserunterrichtlicheTaetigkeit;
import schulverwaltung.daten.Leitungszeitraum;
import schulverwaltung.daten.Person;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Kapselt alle Datenbankzugriffe rund um die Person, inklusive der
 * Abfragen aus Punkt 1 der Anforderungsliste (welche Bereiche/BiGa
 * leitet sie, an welchen aT ist sie in welcher Rolle beteiligt).
 */
public class Personenverwaltung {

    public List<Person> alleLaden() throws SQLException {
        String sql = "SELECT ID_Person, Nachname, Vorname, Kuerzel FROM Person ORDER BY Nachname, Vorname";
        List<Person> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql);
                ResultSet zeilen = anweisung.executeQuery()) {
            while (zeilen.next()) {
                ergebnis.add(personAusZeile(zeilen));
            }
        }
        return ergebnis;
    }

    public Person ladeNachId(int idPerson) throws SQLException {
        String sql = "SELECT ID_Person, Nachname, Vorname, Kuerzel FROM Person WHERE ID_Person = ?";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idPerson);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                if (zeilen.next()) {
                    return personAusZeile(zeilen);
                }
            }
        }
        return null;
    }

    public int neuAnlegen(String nachname, String vorname, String kuerzel) throws SQLException {
        String sql = "INSERT INTO Person (Nachname, Vorname, Kuerzel) VALUES (?, ?, ?)";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setString(1, nachname);
            anweisung.setString(2, vorname);
            anweisung.setString(3, kuerzel);
            anweisung.executeUpdate();
            try (ResultSet generierteId = anweisung.getGeneratedKeys()) {
                return generierteId.next() ? generierteId.getInt(1) : -1;
            }
        }
    }

    // Anforderung 1a: welche Bereiche leitet die Person, inkl. Historie
    public List<Leitungszeitraum> leitungBereiche(int idPerson) throws SQLException {
        String sql = "SELECT Bereich.Bezeichnung, BereichLeitung.Von, BereichLeitung.Bis, BereichLeitung.Jahresstunden "
                + "FROM BereichLeitung JOIN Bereich ON BereichLeitung.ID_Bereich = Bereich.ID_Bereich "
                + "WHERE BereichLeitung.ID_Person = ? ORDER BY BereichLeitung.Von DESC";
        return leitungszeitraeumeAusfuehren(sql, idPerson);
    }

    // Anforderung 1b: welche BiGa (auch mehrere) leitet die Person
    public List<Leitungszeitraum> leitungBildungsgaenge(int idPerson) throws SQLException {
        String sql = "SELECT Bildungsgang.Bezeichnung, BildungsgangLeitung.Von, BildungsgangLeitung.Bis, BildungsgangLeitung.Jahresstunden "
                + "FROM BildungsgangLeitung JOIN Bildungsgang ON BildungsgangLeitung.ID_BiGa = Bildungsgang.ID_BiGa "
                + "WHERE BildungsgangLeitung.ID_Person = ? ORDER BY BildungsgangLeitung.Von DESC";
        return leitungszeitraeumeAusfuehren(sql, idPerson);
    }

    private List<Leitungszeitraum> leitungszeitraeumeAusfuehren(String sql, int idPerson) throws SQLException {
        List<Leitungszeitraum> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idPerson);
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

    // Anforderung 1d: welche aT koordiniert die Person
    public List<AusserunterrichtlicheTaetigkeit> taetigkeitenAlsKoordinator(int idPerson) throws SQLException {
        String sql = "SELECT aT.* FROM Koordination k JOIN AusserunterrichtlicheTaetigkeit aT ON k.ID_aT = aT.ID_aT "
                + "WHERE k.ID_Person = ?";
        return taetigkeitenAusfuehren(sql, idPerson);
    }

    // Anforderung 1c: welche aT begleitet die Person (als BL)
    public List<AusserunterrichtlicheTaetigkeit> taetigkeitenAlsBegleitung(int idPerson) throws SQLException {
        String sql = "SELECT aT.* FROM Begleitung b JOIN AusserunterrichtlicheTaetigkeit aT ON b.ID_aT = aT.ID_aT "
                + "WHERE b.ID_Person = ?";
        return taetigkeitenAusfuehren(sql, idPerson);
    }

    // Anforderung 1e: an welchen aT wirkt die Person mit
    public List<AusserunterrichtlicheTaetigkeit> taetigkeitenAlsMitwirkende(int idPerson) throws SQLException {
        String sql = "SELECT aT.* FROM Mitwirkung m JOIN AusserunterrichtlicheTaetigkeit aT ON m.ID_aT = aT.ID_aT "
                + "WHERE m.ID_Person = ?";
        return taetigkeitenAusfuehren(sql, idPerson);
    }

    // Anforderung 4l (aus Personensicht): welche aT hat die Person initiiert
    public List<AusserunterrichtlicheTaetigkeit> taetigkeitenAlsInitiator(int idPerson) throws SQLException {
        String sql = "SELECT aT.* FROM Initiierung i JOIN AusserunterrichtlicheTaetigkeit aT ON i.ID_aT = aT.ID_aT "
                + "WHERE i.ID_Person = ?";
        return taetigkeitenAusfuehren(sql, idPerson);
    }

    private List<AusserunterrichtlicheTaetigkeit> taetigkeitenAusfuehren(String sql, int idPerson)
            throws SQLException {
        List<AusserunterrichtlicheTaetigkeit> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idPerson);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                while (zeilen.next()) {
                    ergebnis.add(TaetigkeitenKatalog.taetigkeitAusZeile(zeilen));
                }
            }
        }
        return ergebnis;
    }

    private Person personAusZeile(ResultSet zeile) throws SQLException {
        return new Person(zeile.getInt("ID_Person"), zeile.getString("Nachname"), zeile.getString("Vorname"),
                zeile.getString("Kuerzel"));
    }
}
