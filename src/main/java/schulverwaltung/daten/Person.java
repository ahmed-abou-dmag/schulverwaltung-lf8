package schulverwaltung.daten;

public class Person {

    private final int idPerson;
    private final String nachname;
    private final String vorname;
    private final String kuerzel;

    public Person(int idPerson, String nachname, String vorname, String kuerzel) {
        this.idPerson = idPerson;
        this.nachname = nachname;
        this.vorname = vorname;
        this.kuerzel = kuerzel;
    }

    public int getIdPerson() {
        return idPerson;
    }

    public String getNachname() {
        return nachname;
    }

    public String getVorname() {
        return vorname;
    }

    public String getKuerzel() {
        return kuerzel;
    }

    public String getVollerName() {
        return vorname + " " + nachname;
    }
}
