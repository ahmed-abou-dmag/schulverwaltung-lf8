package schulverwaltung.daten;

public class Bereich {

    private final int idBereich;
    private final String bezeichnung;

    public Bereich(int idBereich, String bezeichnung) {
        this.idBereich = idBereich;
        this.bezeichnung = bezeichnung;
    }

    public int getIdBereich() {
        return idBereich;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }
}
