package schulverwaltung.web;

import java.io.InputStream;
import java.util.Scanner;

public class Seitenlayout {

    private static final String VORLAGE = ladeVorlage();

    private static String ladeVorlage() {
        try (InputStream eingabe = Seitenlayout.class.getResourceAsStream("/templates/layout.html");
             Scanner leser = new Scanner(eingabe, "UTF-8")) {
            return leser.useDelimiter("\\A").next();
        } catch (Exception e) {
            throw new RuntimeException("layout.html nicht gefunden", e);
        }
    }

    public static String rahmen(String titel, String inhalt) {
        return VORLAGE
                .replace("{{TITEL}}", titel)
                .replace("{{INHALT}}", inhalt);
    }

    public static String leerFalls(String wert) {
        return wert == null || wert.isBlank() ? "–" : wert;
    }
}
