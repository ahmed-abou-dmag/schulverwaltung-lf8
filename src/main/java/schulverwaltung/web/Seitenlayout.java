package schulverwaltung.web;

/**
 * Baut die HTML-Hülle (Kopf, Navigation, Fuß), die auf jeder Seite
 * gleich aussieht. Spart Copy-Paste in den einzelnen Handlern.
 */
public class Seitenlayout {

    public static String rahmen(String titel, String inhalt) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang=\"de\"><head><meta charset=\"UTF-8\">");
        html.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        html.append("<title>").append(titel).append(" – Schulverwaltung</title>");
        html.append("<style>");

        // Grundlayout
        html.append("*{box-sizing:border-box;margin:0;padding:0}");
        html.append("body{font-family:Arial,sans-serif;background:#f1f8e9;color:#1b2a1b;min-height:100vh}");

        // Header & Navigation
        html.append("header{background:#2e7d32;color:white;padding:0 28px;display:flex;align-items:center;gap:8px;box-shadow:0 2px 6px rgba(0,0,0,0.2)}");
        html.append("header .logo{font-size:1.2rem;font-weight:bold;padding:16px 0;margin-right:16px;letter-spacing:1px}");
        html.append("nav a{display:inline-block;color:white;text-decoration:none;padding:18px 14px;font-size:0.95rem;opacity:0.9}");
        html.append("nav a:hover{background:#1b5e20;opacity:1}");

        // Hauptbereich
        html.append("main{max-width:1000px;margin:30px auto;padding:0 24px}");

        // Überschriften
        html.append("h1{color:#1b5e20;margin-bottom:20px;font-size:1.6rem}");
        html.append("h2{color:#2e7d32;margin:24px 0 10px;font-size:1.15rem}");

        // Tabellen
        html.append("table{border-collapse:collapse;width:100%;background:white;margin-bottom:24px;border-radius:6px;overflow:hidden;box-shadow:0 1px 4px rgba(0,0,0,0.08)}");
        html.append("th,td{padding:10px 14px;text-align:left;border-bottom:1px solid #c8e6c9}");
        html.append("th{background:#e8f5e9;color:#2e7d32;font-weight:bold}");
        html.append("tr:last-child td{border-bottom:none}");
        html.append("tr:hover td{background:#f9fbe7}");

        // Links
        html.append("a{color:#2e7d32}");
        html.append("a.detail{background:#e8f5e9;color:#1b5e20;padding:3px 10px;border-radius:4px;text-decoration:none;font-size:0.88rem;font-weight:bold}");
        html.append("a.detail:hover{background:#c8e6c9}");

        // Karte (Detailansicht)
        html.append(".karte{background:white;border-left:4px solid #4caf50;padding:16px 20px;margin-bottom:20px;border-radius:4px;box-shadow:0 1px 4px rgba(0,0,0,0.07)}");
        html.append(".karte p{margin:4px 0;line-height:1.6}");

        // Formular
        html.append(".formular{background:white;padding:20px;border-radius:6px;box-shadow:0 1px 4px rgba(0,0,0,0.08);margin-top:10px}");
        html.append("form label{display:block;margin-top:12px;font-size:0.9rem;color:#444}");
        html.append("form input,form textarea,form select{width:100%;padding:8px 10px;margin-top:4px;border:1px solid #a5d6a7;border-radius:4px;font-size:0.95rem;background:#fafafa}");
        html.append("form input:focus,form textarea:focus,form select:focus{outline:none;border-color:#2e7d32;background:white}");
        html.append("button{margin-top:16px;padding:9px 22px;background:#2e7d32;color:white;border:none;border-radius:4px;cursor:pointer;font-size:0.95rem}");
        html.append("button:hover{background:#1b5e20}");

        // Listen in Detailseiten
        html.append("ul{padding-left:20px}");
        html.append("ul li{margin:5px 0}");

        html.append("</style></head><body>");

        html.append("<header>");
        html.append("<span class=\"logo\">🏫 Schulverwaltung</span>");
        html.append("<nav>");
        html.append("<a href=\"/\">Start</a>");
        html.append("<a href=\"/personen\">Personen</a>");
        html.append("<a href=\"/bereiche\">Bereiche</a>");
        html.append("<a href=\"/bildungsgaenge\">Bildungsgänge</a>");
        html.append("<a href=\"/taetigkeiten\">Tätigkeiten</a>");
        html.append("</nav>");
        html.append("</header>");

        html.append("<main>").append(inhalt).append("</main>");
        html.append("</body></html>");
        return html.toString();
    }

    public static String leerFalls(String wert) {
        return wert == null || wert.isBlank() ? "-" : wert;
    }
}
