package schulverwaltung;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Stellt die Verbindung zur SQLite-Datenbank her. Die Datei liegt im
 * Projektordner und wird beim ersten Zugriff automatisch angelegt, falls
 * sie noch nicht existiert (das CREATE-Skript muss vorher einmal gelaufen
 * sein).
 */
public class Datenbankverbindung {

    private static final String DATENBANKPFAD = "jdbc:sqlite:schulverwaltung.db";

    public static Connection verbinden() throws SQLException {
        Connection verbindung = DriverManager.getConnection(DATENBANKPFAD);
        // Fremdschlüssel sind in SQLite standardmäßig aus, ohne das hier
        // würden kaputte Verweise nicht auffallen
        verbindung.createStatement().execute("PRAGMA foreign_keys = ON");
        return verbindung;
    }
}
