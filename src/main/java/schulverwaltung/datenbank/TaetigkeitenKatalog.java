package schulverwaltung.datenbank;

import schulverwaltung.Datenbankverbindung;
import schulverwaltung.daten.AusserunterrichtlicheTaetigkeit;
import schulverwaltung.daten.Person;
import schulverwaltung.daten.Taetigkeitstyp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Datenzugriff für die außerunterrichtlichen Tätigkeiten (aT), siehe
 * Punkt 4 der Anforderungsliste.
 */
public class TaetigkeitenKatalog {

    public List<AusserunterrichtlicheTaetigkeit> alleLaden() throws SQLException {
        String sql = "SELECT * FROM AusserunterrichtlicheTaetigkeit ORDER BY Startdatum DESC";
        List<AusserunterrichtlicheTaetigkeit> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql);
                ResultSet zeilen = anweisung.executeQuery()) {
            while (zeilen.next()) {
                ergebnis.add(taetigkeitAusZeile(zeilen));
            }
        }
        return ergebnis;
    }

    public AusserunterrichtlicheTaetigkeit ladeNachId(int idAt) throws SQLException {
        String sql = "SELECT * FROM AusserunterrichtlicheTaetigkeit WHERE ID_aT = ?";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idAt);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                return zeilen.next() ? taetigkeitAusZeile(zeilen) : null;
            }
        }
    }

    public int neuAnlegen(AusserunterrichtlicheTaetigkeit taetigkeit) throws SQLException {
        String sql = "INSERT INTO AusserunterrichtlicheTaetigkeit "
                + "(Bezeichnung, Beschreibung, Ziel, Zeitaufwand, ProjektOderWiederkehrend, Startdatum, Enddatum, ID_JobTyp) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setString(1, taetigkeit.getBezeichnung());
            anweisung.setString(2, taetigkeit.getBeschreibung());
            anweisung.setString(3, taetigkeit.getZiel());
            anweisung.setString(4, taetigkeit.getZeitaufwand());
            anweisung.setString(5, taetigkeit.getProjektOderWiederkehrend());
            anweisung.setString(6, taetigkeit.getStartdatum());
            anweisung.setString(7, taetigkeit.getEnddatum());
            if (taetigkeit.getIdJobTyp() == null) {
                anweisung.setNull(8, java.sql.Types.INTEGER);
            } else {
                anweisung.setInt(8, taetigkeit.getIdJobTyp());
            }
            anweisung.executeUpdate();
            try (ResultSet generierteId = anweisung.getGeneratedKeys()) {
                return generierteId.next() ? generierteId.getInt(1) : -1;
            }
        }
    }

    // Anforderung 4i: welche Person(en) begleiten die aT (als BL)
    public List<Person> begleiter(int idAt) throws SQLException {
        String sql = "SELECT Person.* FROM Begleitung b JOIN Person ON b.ID_Person = Person.ID_Person "
                + "WHERE b.ID_aT = ?";
        return personenAusfuehren(sql, idAt);
    }

    // Anforderung 4j: welche Person(en) koordinieren die aT
    public List<Person> koordinatoren(int idAt) throws SQLException {
        String sql = "SELECT Person.* FROM Koordination k JOIN Person ON k.ID_Person = Person.ID_Person "
                + "WHERE k.ID_aT = ?";
        return personenAusfuehren(sql, idAt);
    }

    // Anforderung 4k: welche Person(en) wirken mit
    public List<Person> mitwirkende(int idAt) throws SQLException {
        String sql = "SELECT Person.* FROM Mitwirkung m JOIN Person ON m.ID_Person = Person.ID_Person "
                + "WHERE m.ID_aT = ?";
        return personenAusfuehren(sql, idAt);
    }

    // Anforderung 4l: wer hat die Tätigkeit initiiert
    public List<Person> initiatoren(int idAt) throws SQLException {
        String sql = "SELECT Person.* FROM Initiierung i JOIN Person ON i.ID_Person = Person.ID_Person "
                + "WHERE i.ID_aT = ?";
        return personenAusfuehren(sql, idAt);
    }

    private List<Person> personenAusfuehren(String sql, int idAt) throws SQLException {
        List<Person> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idAt);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                while (zeilen.next()) {
                    ergebnis.add(new Person(zeilen.getInt("ID_Person"), zeilen.getString("Nachname"),
                            zeilen.getString("Vorname"), zeilen.getString("Kuerzel")));
                }
            }
        }
        return ergebnis;
    }

    public Taetigkeitstyp ladeTyp(int idJobTyp) throws SQLException {
        return new TaetigkeitstypVerwaltung().ladeNachId(idJobTyp);
    }

    static AusserunterrichtlicheTaetigkeit taetigkeitAusZeile(ResultSet zeile) throws SQLException {
        Object jobTypWert = zeile.getObject("ID_JobTyp");
        Integer idJobTyp = jobTypWert == null ? null : zeile.getInt("ID_JobTyp");
        return new AusserunterrichtlicheTaetigkeit(
                zeile.getInt("ID_aT"),
                zeile.getString("Bezeichnung"),
                zeile.getString("Beschreibung"),
                zeile.getString("Ziel"),
                zeile.getString("Zeitaufwand"),
                zeile.getString("ProjektOderWiederkehrend"),
                zeile.getString("Startdatum"),
                zeile.getString("Enddatum"),
                idJobTyp);
    }
}
