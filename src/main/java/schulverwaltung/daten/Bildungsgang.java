package schulverwaltung.daten;

public class Bildungsgang {

    private final int idBiGa;
    private final String bezeichnung;
    private final String beschreibung;
    private final int idBereich;

    public Bildungsgang(int idBiGa, String bezeichnung, String beschreibung, int idBereich) {
        this.idBiGa = idBiGa;
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
        this.idBereich = idBereich;
    }

    public int getIdBiGa() {
        return idBiGa;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public int getIdBereich() {
        return idBereich;
    }
}
