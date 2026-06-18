package schulverwaltung.daten;

public class AusserunterrichtlicheTaetigkeit {

    private final int idAt;
    private final String bezeichnung;
    private final String beschreibung;
    private final String ziel;
    private final String zeitaufwand;
    private final String projektOderWiederkehrend;
    private final String startdatum;
    private final String enddatum;
    private final Integer idJobTyp;

    public AusserunterrichtlicheTaetigkeit(int idAt, String bezeichnung, String beschreibung, String ziel,
            String zeitaufwand, String projektOderWiederkehrend, String startdatum, String enddatum,
            Integer idJobTyp) {
        this.idAt = idAt;
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
        this.ziel = ziel;
        this.zeitaufwand = zeitaufwand;
        this.projektOderWiederkehrend = projektOderWiederkehrend;
        this.startdatum = startdatum;
        this.enddatum = enddatum;
        this.idJobTyp = idJobTyp;
    }

    public int getIdAt() {
        return idAt;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public String getZiel() {
        return ziel;
    }

    public String getZeitaufwand() {
        return zeitaufwand;
    }

    public String getProjektOderWiederkehrend() {
        return projektOderWiederkehrend;
    }

    public String getStartdatum() {
        return startdatum;
    }

    public String getEnddatum() {
        return enddatum;
    }

    public Integer getIdJobTyp() {
        return idJobTyp;
    }

    public boolean istAbgeschlossen() {
        return enddatum != null && !enddatum.isBlank();
    }
}
