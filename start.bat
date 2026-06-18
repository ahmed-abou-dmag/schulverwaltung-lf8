@echo off
echo === Schulverwaltung starten ===

REM Datenbank anlegen falls noch nicht vorhanden
if not exist schulverwaltung.db (
    echo Lege Datenbank an...
    sqlite3 schulverwaltung.db < schema.sql
)

REM JAR bauen falls noch nicht vorhanden
if not exist target\schulverwaltung-1.0-jar-with-dependencies.jar (
    echo Baue Projekt mit Maven...
    mvn package -q
)

echo Starte Server auf http://localhost:8080 ...
java -jar target\schulverwaltung-1.0-jar-with-dependencies.jar
