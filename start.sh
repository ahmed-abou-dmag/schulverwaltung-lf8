#!/bin/bash
echo "=== Schulverwaltung starten ==="

# Datenbank anlegen falls noch nicht vorhanden
if [ ! -f schulverwaltung.db ]; then
    echo "Lege Datenbank an..."
    sqlite3 schulverwaltung.db < schema.sql
fi

# JAR bauen falls noch nicht vorhanden
if [ ! -f target/schulverwaltung-1.0-jar-with-dependencies.jar ]; then
    echo "Baue Projekt mit Maven..."
    mvn package -q
fi

echo "Starte Server auf http://localhost:8080 ..."
java -jar target/schulverwaltung-1.0-jar-with-dependencies.jar
