package schulverwaltung.datenbank;

import schulverwaltung.Datenbankverbindung;
import schulverwaltung.daten.Taetigkeitstyp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TaetigkeitstypVerwaltung {

    public List<Taetigkeitstyp> alleLaden() throws SQLException {
        String sql = "SELECT * FROM Taetigkeitstyp ORDER BY Bezeichnung";
        List<Taetigkeitstyp> ergebnis = new ArrayList<>();
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql);
                ResultSet zeilen = anweisung.executeQuery()) {
            while (zeilen.next()) {
                ergebnis.add(typAusZeile(zeilen));
            }
        }
        return ergebnis;
    }

    public Taetigkeitstyp ladeNachId(int idJobTyp) throws SQLException {
        String sql = "SELECT * FROM Taetigkeitstyp WHERE ID_JobTyp = ?";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setInt(1, idJobTyp);
            try (ResultSet zeilen = anweisung.executeQuery()) {
                return zeilen.next() ? typAusZeile(zeilen) : null;
            }
        }
    }

    public int neuAnlegen(String bezeichnung, String beschreibung) throws SQLException {
        String sql = "INSERT INTO Taetigkeitstyp (Bezeichnung, Beschreibung) VALUES (?, ?)";
        try (Connection verbindung = Datenbankverbindung.verbinden();
                PreparedStatement anweisung = verbindung.prepareStatement(sql)) {
            anweisung.setString(1, bezeichnung);
            anweisung.setString(2, beschreibung);
            anweisung.executeUpdate();
            try (ResultSet generierteId = anweisung.getGeneratedKeys()) {
                return generierteId.next() ? generierteId.getInt(1) : -1;
            }
        }
    }

    private Taetigkeitstyp typAusZeile(ResultSet zeile) throws SQLException {
        return new Taetigkeitstyp(zeile.getInt("ID_JobTyp"), zeile.getString("Bezeichnung"),
                zeile.getString("Beschreibung"));
    }
}
