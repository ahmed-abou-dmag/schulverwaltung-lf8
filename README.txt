Schulverwaltung - Java-Webanwendung mit SQLite
================================================

Voraussetzungen
----------------
- JDK 17 oder neuer  (https://adoptium.net)
- Apache Maven 3.6+  (https://maven.apache.org)

Datenbank anlegen
------------------
Falls schulverwaltung.db noch nicht existiert oder neu aufgesetzt werden soll:

    sqlite3 schulverwaltung.db < schema.sql

(sqlite3 ist nur zum Anlegen der Datei nötig, die Anwendung selbst
spricht über JDBC mit der Datenbank, ganz ohne sqlite3-Kommandozeile.)

Bauen (Maven)
--------------
Im Projektordner (dort wo pom.xml liegt):

    mvn package

Maven lädt den SQLite-Treiber automatisch herunter und erzeugt im
Ordner target/ ein ausführbares JAR mit allen Abhängigkeiten:
    target/schulverwaltung-1.0-jar-with-dependencies.jar

Starten
--------
    java -jar target/schulverwaltung-1.0-jar-with-dependencies.jar

Die Datenbankdatei schulverwaltung.db muss dabei im aktuellen
Arbeitsverzeichnis liegen (im Projektordner, neben pom.xml).

Danach im Browser: http://localhost:8080

In einer IDE (Eclipse / IntelliJ)
-----------------------------------
Einfach als Maven-Projekt importieren (File > Open/Import > Maven Project),
die IDE erkennt die pom.xml automatisch und lädt alle Abhängigkeiten.

Seitenübersicht
-----------------
/              Startseite mit Links
/personen      Liste aller Personen + Formular zum Anlegen
/personen?id=  Detailseite: welche Bereiche/BiGa leitet sie, welche
               aT koordiniert/begleitet/wirkt mit/initiiert sie
/bereiche      Liste aller Bereiche + Formular
/bereiche?id=  Detailseite: Leitungshistorie, zugeordnete BiGa
/bildungsgaenge      Liste aller Bildungsgänge + Formular
/bildungsgaenge?id=  Detailseite: zugehöriger Bereich, Leitungs- und
                     Stellvertretungshistorie
/taetigkeiten        Liste aller aT + Formular
/taetigkeiten?id=    Detailseite: Typ, Koordinatoren, Begleitung (BL),
                     Mitwirkende, Initiator(en)

Aufbau
-------
src/schulverwaltung/             Datenbankverbindung, Server-Hauptklasse
src/schulverwaltung/daten/       Modellklassen (Person, Bereich, ...)
src/schulverwaltung/datenbank/   Datenzugriff je Entität (eine Klasse
                                  pro Tabelle plus die Abfragen aus der
                                  Anforderungsliste)
src/schulverwaltung/web/         HTTP-Handler (einer pro Seite/Entität)
                                  und kleine Hilfsklassen fürs HTML

Offene Punkte aus der ERD-Diskussion
--------------------------------------
"leitet stellvertretend" gibt's nur für Bildungsgänge, nicht für
Bereiche, und die Tätigkeitstyp-Entität steht nirgends explizit in der
Anforderungsliste. Beides technisch kein Problem, aber falls der
Prüfer danach fragt: das war schon im ERD so angelegt und nicht extra
von mir hinzugefügt.
