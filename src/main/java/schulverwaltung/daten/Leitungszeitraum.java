package schulverwaltung.daten;

/**
 * Ein Zeitraum, in dem eine Person einen Bereich oder Bildungsgang
 * geleitet hat (oder noch leitet, dann ist bis == null). Wird für die
 * Historie-Anzeige gebraucht, siehe Anforderung 2c/3a.
 */
public class Leitungszeitraum {

    private final String bezeichnungDesGeleiteten;
    private final String von;
    private final String bis;
    private final Double jahresstunden;

    public Leitungszeitraum(String bezeichnungDesGeleiteten, String von, String bis, Double jahresstunden) {
        this.bezeichnungDesGeleiteten = bezeichnungDesGeleiteten;
        this.von = von;
        this.bis = bis;
        this.jahresstunden = jahresstunden;
    }

    public String getBezeichnungDesGeleiteten() {
        return bezeichnungDesGeleiteten;
    }

    public String getVon() {
        return von;
    }

    public String getBis() {
        return bis;
    }

    public Double getJahresstunden() {
        return jahresstunden;
    }

    public boolean istAktuell() {
        return bis == null || bis.isBlank();
    }
}
