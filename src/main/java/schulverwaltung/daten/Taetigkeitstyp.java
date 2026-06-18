package schulverwaltung.daten;

public class Taetigkeitstyp {

    private final int idJobTyp;
    private final String bezeichnung;
    private final String beschreibung;

    public Taetigkeitstyp(int idJobTyp, String bezeichnung, String beschreibung) {
        this.idJobTyp = idJobTyp;
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
    }

    public int getIdJobTyp() {
        return idJobTyp;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public String getBeschreibung() {
        return beschreibung;
    }
}
