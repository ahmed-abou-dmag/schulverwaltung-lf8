package schulverwaltung.web;

/**
 * Baut die HTML-Hülle (Kopf, Navigation, Fuß), die auf jeder Seite
 * gleich aussieht. Spart Copy-Paste in den einzelnen Handlern.
 */
public class Seitenlayout {

    public static String rahmen(String titel, String inhalt) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang=\"de\"><head><meta charset=\"UTF-8\">");
        html.append("<title>").append(titel).append(" - Schulverwaltung</title>");
        html.append("<style>");
        html.append("body{font-family:Arial,sans-serif;margin:0;background:#f4f4f4;color:#222}");
        html.append("header{background:#1f3a5f;color:white;padding:14px 24px}");
        html.append("header a{color:white;margin-right:18px;text-decoration:none}");
        html.append("header a:hover{text-decoration:underline}");
        html.append("main{padding:20px 30px;max-width:1000px;margin:0 auto}");
        html.append("table{border-collapse:collapse;width:100%;background:white;margin-bottom:20px}");
        html.append("th,td{border:1px solid #ccc;padding:6px 10px;text-align:left}");
        html.append("th{background:#e9eef5}");
        html.append("h1{margin-top:0}");
        html.append("a.detail{color:#1f3a5f;font-weight:bold}");
        html.append(".karte{background:white;border:1px solid #ccc;padding:14px;margin-bottom:16px}");
        html.append("form label{display:block;margin-top:8px}");
        html.append("form input,form textarea,form select{width:100%;padding:5px;box-sizing:border-box}");
        html.append("button{margin-top:12px;padding:8px 16px;background:#1f3a5f;color:white;border:none;cursor:pointer}");
        html.append("</style></head><body>");
        html.append("<header>");
        html.append("<a href=\"/\">Start</a>");
        html.append("<a href=\"/personen\">Personen</a>");
        html.append("<a href=\"/bereiche\">Bereiche</a>");
        html.append("<a href=\"/bildungsgaenge\">Bildungsgänge</a>");
        html.append("<a href=\"/taetigkeiten\">Tätigkeiten</a>");
        html.append("</header>");
        html.append("<main>").append(inhalt).append("</main>");
        html.append("</body></html>");
        return html.toString();
    }

    public static String leerFalls(String wert) {
        return wert == null || wert.isBlank() ? "-" : wert;
    }
}
