PRAGMA foreign_keys = ON;

-- Stammdaten -----------------------------------------------------------

CREATE TABLE Bereich (
    ID_Bereich INTEGER PRIMARY KEY AUTOINCREMENT,
    Bezeichnung TEXT NOT NULL
);

CREATE TABLE Bildungsgang (
    ID_BiGa INTEGER PRIMARY KEY AUTOINCREMENT,
    Bezeichnung TEXT NOT NULL,
    Beschreibung TEXT,
    ID_Bereich INTEGER NOT NULL,
    FOREIGN KEY (ID_Bereich) REFERENCES Bereich(ID_Bereich)
);

CREATE TABLE Person (
    ID_Person INTEGER PRIMARY KEY AUTOINCREMENT,
    Nachname TEXT NOT NULL,
    Vorname TEXT NOT NULL,
    Kuerzel TEXT
);

CREATE TABLE Taetigkeitstyp (
    ID_JobTyp INTEGER PRIMARY KEY AUTOINCREMENT,
    Bezeichnung TEXT NOT NULL,
    Beschreibung TEXT
);

CREATE TABLE AusserunterrichtlicheTaetigkeit (
    ID_aT INTEGER PRIMARY KEY AUTOINCREMENT,
    Bezeichnung TEXT NOT NULL,
    Beschreibung TEXT,
    Ziel TEXT,
    Zeitaufwand TEXT,
    ProjektOderWiederkehrend TEXT CHECK (ProjektOderWiederkehrend IN ('einmalig', 'wiederkehrend')),
    Startdatum TEXT,
    Enddatum TEXT,
    ID_JobTyp INTEGER,
    FOREIGN KEY (ID_JobTyp) REFERENCES Taetigkeitstyp(ID_JobTyp)
);

-- Leitungsbeziehungen mit Historie (von/bis/Jahresstunden) --------------

CREATE TABLE BildungsgangLeitung (
    ID_Leitung INTEGER PRIMARY KEY AUTOINCREMENT,
    ID_BiGa INTEGER NOT NULL,
    ID_Person INTEGER NOT NULL,
    Von TEXT NOT NULL,
    Bis TEXT,
    Jahresstunden REAL,
    FOREIGN KEY (ID_BiGa) REFERENCES Bildungsgang(ID_BiGa),
    FOREIGN KEY (ID_Person) REFERENCES Person(ID_Person)
);

CREATE TABLE BildungsgangLeitungStellvertretung (
    ID_Leitung INTEGER PRIMARY KEY AUTOINCREMENT,
    ID_BiGa INTEGER NOT NULL,
    ID_Person INTEGER NOT NULL,
    Von TEXT NOT NULL,
    Bis TEXT,
    Jahresstunden REAL,
    FOREIGN KEY (ID_BiGa) REFERENCES Bildungsgang(ID_BiGa),
    FOREIGN KEY (ID_Person) REFERENCES Person(ID_Person)
);

CREATE TABLE BereichLeitung (
    ID_Leitung INTEGER PRIMARY KEY AUTOINCREMENT,
    ID_Bereich INTEGER NOT NULL,
    ID_Person INTEGER NOT NULL,
    Von TEXT NOT NULL,
    Bis TEXT,
    Jahresstunden REAL,
    FOREIGN KEY (ID_Bereich) REFERENCES Bereich(ID_Bereich),
    FOREIGN KEY (ID_Person) REFERENCES Person(ID_Person)
);

-- Rollen rund um die außerunterrichtliche Tätigkeit (N:N) ---------------

CREATE TABLE Koordination (
    ID_Koordination INTEGER PRIMARY KEY AUTOINCREMENT,
    ID_Person INTEGER NOT NULL,
    ID_aT INTEGER NOT NULL,
    Zeitaufwand TEXT,
    FOREIGN KEY (ID_Person) REFERENCES Person(ID_Person),
    FOREIGN KEY (ID_aT) REFERENCES AusserunterrichtlicheTaetigkeit(ID_aT)
);

CREATE TABLE Begleitung (
    ID_Begleitung INTEGER PRIMARY KEY AUTOINCREMENT,
    ID_Person INTEGER NOT NULL,
    ID_aT INTEGER NOT NULL,
    FOREIGN KEY (ID_Person) REFERENCES Person(ID_Person),
    FOREIGN KEY (ID_aT) REFERENCES AusserunterrichtlicheTaetigkeit(ID_aT)
);

CREATE TABLE Mitwirkung (
    ID_Mitwirkung INTEGER PRIMARY KEY AUTOINCREMENT,
    ID_Person INTEGER NOT NULL,
    ID_aT INTEGER NOT NULL,
    Seit TEXT,
    Bis TEXT,
    Zeitaufwand TEXT,
    FOREIGN KEY (ID_Person) REFERENCES Person(ID_Person),
    FOREIGN KEY (ID_aT) REFERENCES AusserunterrichtlicheTaetigkeit(ID_aT)
);

CREATE TABLE Initiierung (
    ID_Initiierung INTEGER PRIMARY KEY AUTOINCREMENT,
    ID_Person INTEGER NOT NULL,
    ID_aT INTEGER NOT NULL,
    FOREIGN KEY (ID_Person) REFERENCES Person(ID_Person),
    FOREIGN KEY (ID_aT) REFERENCES AusserunterrichtlicheTaetigkeit(ID_aT)
);

-- ein paar Testdaten, damit die Weboberfläche nicht leer ist ------------

INSERT INTO Bereich (Bezeichnung) VALUES ('IT'), ('Wirtschaft'), ('Gesundheit');

INSERT INTO Bildungsgang (Bezeichnung, Beschreibung, ID_Bereich) VALUES
('Fachinformatik Anwendungsentwicklung', 'Ausbildung zum Fachinformatiker, Schwerpunkt Anwendungsentwicklung', 1),
('Fachinformatik Systemintegration', 'Ausbildung zum Fachinformatiker, Schwerpunkt Systemintegration', 1),
('Industriekaufleute', 'Kaufmännische Ausbildung in Industriebetrieben', 2);

INSERT INTO Person (Nachname, Vorname, Kuerzel) VALUES
('Klein', 'Markus', 'KLE'),
('Schatz', 'Andrea', 'SCH'),
('Bergmann', 'Thomas', 'BER'),
('Hakim', 'Lina', 'HAK');

INSERT INTO BildungsgangLeitung (ID_BiGa, ID_Person, Von, Bis, Jahresstunden) VALUES
(1, 1, '2023-08-01', NULL, 40.0),
(2, 2, '2021-08-01', '2023-07-31', 35.0),
(2, 3, '2023-08-01', NULL, 38.0);

INSERT INTO BereichLeitung (ID_Bereich, ID_Person, Von, Bis, Jahresstunden) VALUES
(1, 2, '2022-08-01', NULL, 60.0);

INSERT INTO Taetigkeitstyp (Bezeichnung, Beschreibung) VALUES
('Schulprojekt', 'Projektarbeit mit fester Laufzeit'),
('AG', 'Regelmäßige Arbeitsgemeinschaft');

INSERT INTO AusserunterrichtlicheTaetigkeit
    (Bezeichnung, Beschreibung, Ziel, Zeitaufwand, ProjektOderWiederkehrend, Startdatum, Enddatum, ID_JobTyp)
VALUES
('Roboter-AG', 'Wöchentliches Treffen rund um Robotik', 'Schüler an Robotik heranführen', '2 Std/Woche', 'wiederkehrend', '2024-09-01', NULL, 2),
('Tag der offenen Tür 2026', 'Organisation und Durchführung', 'Schule nach außen präsentieren', '30 Std insgesamt', 'einmalig', '2026-05-01', '2026-06-20', 1);

INSERT INTO Koordination (ID_Person, ID_aT, Zeitaufwand) VALUES (1, 1, '2 Std/Woche');
INSERT INTO Begleitung (ID_Person, ID_aT) VALUES (2, 2);
INSERT INTO Mitwirkung (ID_Person, ID_aT, Seit, Bis, Zeitaufwand) VALUES (4, 1, '2024-09-01', NULL, '1 Std/Woche');
INSERT INTO Initiierung (ID_Person, ID_aT) VALUES (3, 2);
