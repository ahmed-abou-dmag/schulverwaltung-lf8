# LF8 Schulprojekt – Schulverwaltung

**Berufsschule · Lernfeld 8 · Java & Datenbanken**

---

## Team

| Name | Aufgabe |
|---|---|
| **Ahmed Abou Dmag** | Java-Implementierung, Projektstruktur, Maven-Setup |
| **Irsen Mehmeti** | SQL-Datenbankschema, Datenbankzugriff (JDBC) |
| **Benjamin Tutic** | Objektreferenzierung, Namensvergabe, Design-Beiträge |
| **Marc** | Kanban-Board, Design, Entwicklung, GitHub-Einrichtung |

Alle haben gemeinsam gearbeitet und den Fortschritt über GitHub geteilt.

---

## Was ist dieses Projekt?

Eine Java-Webanwendung zur Verwaltung einer Schule. Die Anwendung läuft lokal im Browser und ermöglicht das Anzeigen und Anlegen von Personen, Bereichen, Bildungsgängen und außerunterrichtlichen Tätigkeiten.

Technisch gesehen: kein Framework, kein Tomcat – nur pures Java mit dem eingebauten `HttpServer` und SQLite als Datenbank.

---

## Was haben wir gemacht

### 1. Anforderungsanalyse

Ausgangspunkt war eine **Anforderungsliste** vom Lehrer. Darin stehen alle Abfragen und Berichte, die die Anwendung können muss:

- Liste aller Personen mit Leitungsfunktionen (Bereiche, BiGa, aT-Rollen)
- Liste aller Bildungsgänge mit Leitungshistorie und Bereichszuordnung
- Liste aller Bereiche mit Leitungshistorie und zugehörigen Bildungsgängen
- Liste aller außerunterrichtlichen Tätigkeiten mit allen beteiligten Personen (Koordination, Begleitung, Mitwirkung, Initiierung)

### 2. ERM-Diagramm

Auf Basis der Anforderungsliste haben wir ein **Entity-Relationship-Modell** erarbeitet. Das bevorzugte ERM enthält folgende Entitäten:

- **Person** (Nachname, Vorname, Kürzel)
- **Bereich** (Bezeichnung)
- **Bildungsgang** (Bezeichnung, Beschreibung, zugeordneter Bereich)
- **Taetigkeitstyp** (Bezeichnung, Beschreibung)
- **AusserunterrichtlicheTaetigkeit** (Bezeichnung, Beschreibung, Ziel, Zeitaufwand, Art, Start-/Enddatum)

Beziehungen:
- Person **leitet** Bereich (1:N mit Von/Bis/Jahresstunden → Historie)
- Person **leitet** Bildungsgang (1:N mit Von/Bis/Jahresstunden → Historie)
- Person **leitet stellvertretend** Bildungsgang (eigene Historie)
- Bildungsgang **ist zugeordnet zu** Bereich (N:1)
- Person **koordiniert** aT (M:N mit Zeitaufwand)
- Person **begleitet** aT als BL (M:N)
- Person **wirkt mit** bei aT (M:N mit Seit/Bis/Zeitaufwand)
- Person **initiiert** aT (M:N)

### 3. Datenbankschema (SQLite)

Das ERM wurde in ein **SQLite-Schema mit 12 Tabellen** überführt (`schema.sql`):

```
Bereich · Bildungsgang · Person · Taetigkeitstyp
AusserunterrichtlicheTaetigkeit
BereichLeitung · BildungsgangLeitung · BildungsgangLeitungStellvertretung
Koordination · Begleitung · Mitwirkung · Initiierung
```

Alle Tabellen mit `PRIMARY KEY AUTOINCREMENT`, `FOREIGN KEY`-Constraints und `PRAGMA foreign_keys = ON`.
Testdaten für alle Tabellen direkt im Schema enthalten (Bereiche, Personen, BiGa, aT, Leitungen, Rollen).

### 4. Java-Projektstruktur

Das Projekt ist in drei Pakete aufgeteilt:

```
src/main/java/schulverwaltung/
├── Datenbankverbindung.java        – SQLite-Verbindung per JDBC
├── daten/                          – Modellklassen (POJOs)
│   ├── Person.java
│   ├── Bereich.java
│   ├── Bildungsgang.java
│   ├── Taetigkeitstyp.java
│   ├── AusserunterrichtlicheTaetigkeit.java
│   └── Leitungszeitraum.java
├── datenbank/                      – Datenbankzugriff pro Entität
│   ├── Personenverwaltung.java
│   ├── Bereichsuebersicht.java
│   ├── Bildungsgangregister.java
│   ├── TaetigkeitenKatalog.java
│   └── TaetigkeitstypVerwaltung.java
└── web/                            – HTTP-Handler pro Seite
    ├── SchulverwaltungServer.java
    ├── PersonenHandler.java
    ├── BereicheHandler.java
    ├── BildungsgaengeHandler.java
    ├── TaetigkeitenHandler.java
    ├── StartseiteHandler.java
    ├── Seitenlayout.java
    ├── Anfrageparameter.java
    └── Antwortschreiber.java
```

**Technische Entscheidungen:**
- `com.sun.net.httpserver.HttpServer` – eingebaut in Java, kein Tomcat/Spring nötig
- `java.sql.PreparedStatement` – alle Datenbankzugriffe parametrisiert (kein SQL-Injection-Risiko)
- `try-with-resources` – Verbindungen werden sauber geschlossen
- `sqlite-jdbc 3.42.0.0` – bewusst diese Version, da neuere Versionen eine slf4j-Abhängigkeit mitbringen

### 5. Webseiten

Jede Seite hat eine **Listen-** und eine **Detailansicht**, plus ein Formular zum Anlegen:

| URL | Inhalt |
|---|---|
| `/` | Startseite mit Kacheln |
| `/personen` | Personenliste + Formular |
| `/personen?id=X` | Leitungen, Koordinationen, Begleitung, Mitwirkung, Initiierung |
| `/bereiche` | Bereichsliste + Formular |
| `/bereiche?id=X` | Leitungshistorie + zugehörige Bildungsgänge |
| `/bildungsgaenge` | BiGa-Liste + Formular |
| `/bildungsgaenge?id=X` | Leitungshistorie + Stellvertretung + Bereich |
| `/taetigkeiten` | aT-Liste + Formular |
| `/taetigkeiten?id=X` | Koordinatoren, Begleitung, Mitwirkende, Initiatoren |

GET-Anfragen liefern HTML, POST-Anfragen speichern und leiten weiter (PRG-Pattern).

### 6. HTML-Template-System

Das HTML-Layout wurde aus den Java-Klassen ausgelagert:

```
src/main/resources/templates/layout.html
```

`Seitenlayout.java` lädt diese Datei beim Start einmalig per `InputStream` und ersetzt `{{TITEL}}` und `{{INHALT}}` pro Anfrage. So ist das gesamte CSS und HTML-Grundgerüst in einer echten HTML-Datei – kein `StringBuilder.append()` mehr für das Layout.

### 7. Design

Minimalistisches, Apple-inspiriertes Design:

- System-Font (`-apple-system`, `BlinkMacSystemFont`)
- Hintergrund `#f5f5f7` (Apples Grau)
- Sticky Header mit Frosted-Glass-Effekt (`backdrop-filter: blur`)
- Weiße Cards mit `border-radius: 16px` und subtilen Schatten
- iOS-Grün `#30d158` als Akzentfarbe
- Tabellen ohne harte Borders, nur feine Trennlinien
- Startseiten-Kacheln mit Hover-Lift-Effekt

### 8. Maven

Das Projekt nutzt **Apache Maven** als Build-Tool:

- `pom.xml` definiert die SQLite-Abhängigkeit – kein manueller `lib/`-Ordner
- `maven-assembly-plugin` erstellt ein ausführbares **Fat-JAR** (`jar-with-dependencies`)
- Java 17, UTF-8 Encoding

```bash
mvn package
java -jar target/schulverwaltung-1.0-jar-with-dependencies.jar
```

### 9. GitHub

Repository: [github.com/ahmed-abou-dmag/schulverwaltung-lf8](https://github.com/ahmed-abou-dmag/schulverwaltung-lf8)

- Branch `main` – stabiler Stand
- Branch `develop` – Weiterentwicklung
- `.gitignore` – `target/`, `*.db`, IDE-Dateien ausgeschlossen
- `start.bat` / `start.sh` – Schnellstart-Skripte für Windows und Linux/Mac

### 10. Entwicklungsumgebung

| Tool | Version |
|---|---|
| JDK (Eclipse Temurin) | 17.0.11 |
| Apache Maven | 3.9.6 |
| IntelliJ IDEA Community | 2024.3.5 |
| SQLite JDBC | 3.42.0.0 |
| DB Browser for SQLite | installiert |
| Git + GitHub CLI | installiert |

---

## Projekt starten

```bash
# Repo klonen
git clone https://github.com/ahmed-abou-dmag/schulverwaltung-lf8.git
cd schulverwaltung-lf8

# Datenbank anlegen (einmalig)
sqlite3 schulverwaltung.db < schema.sql

# Bauen und starten
mvn package
java -jar target/schulverwaltung-1.0-jar-with-dependencies.jar

# Browser öffnen
# http://localhost:8080
```

---

## Offene Punkte

- CSV-Import: laut Aufgabenstellung sollen Mitarbeiter/Bereiche/BiGa aus CSV-Dateien importierbar sein
- Mitwirkung-Details (Seit/Bis/Zeitaufwand) in der Personen-Detailansicht noch nicht angezeigt
- Fehlerbehandlung bei ungültigen Formulareingaben ausbaubar
