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

        // Reset & Basis
        html.append("*{box-sizing:border-box;margin:0;padding:0}");
        html.append("body{font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',system-ui,sans-serif;");
        html.append("background:#f5f5f7;color:#1d1d1f;-webkit-font-smoothing:antialiased;font-size:15px}");

        // Navigation
        html.append("header{position:sticky;top:0;z-index:100;background:rgba(255,255,255,0.85);");
        html.append("backdrop-filter:blur(20px);-webkit-backdrop-filter:blur(20px);");
        html.append("border-bottom:1px solid rgba(0,0,0,0.08);padding:0 40px;display:flex;align-items:center;gap:4px}");
        html.append(".logo{font-size:1rem;font-weight:600;color:#1d1d1f;padding:16px 0;margin-right:20px;letter-spacing:-0.3px}");
        html.append(".logo span{color:#30d158}");
        html.append("nav a{color:#424245;text-decoration:none;padding:16px 12px;font-size:0.875rem;font-weight:500;transition:color 0.15s}");
        html.append("nav a:hover{color:#30d158}");

        // Hauptbereich
        html.append("main{max-width:960px;margin:0 auto;padding:40px 24px 60px}");

        // Überschriften
        html.append("h1{font-size:1.75rem;font-weight:700;letter-spacing:-0.5px;color:#1d1d1f;margin-bottom:24px}");
        html.append("h2{font-size:1rem;font-weight:600;color:#424245;margin:32px 0 12px;text-transform:uppercase;letter-spacing:0.5px;font-size:0.75rem}");

        // Karte (universelle weiße Box)
        html.append(".card{background:white;border-radius:16px;box-shadow:0 2px 12px rgba(0,0,0,0.06);overflow:hidden;margin-bottom:24px}");

        // Tabellen (innerhalb .card)
        html.append("table{border-collapse:collapse;width:100%}");
        html.append("th,td{padding:13px 20px;text-align:left}");
        html.append("th{font-size:0.75rem;font-weight:600;color:#86868b;text-transform:uppercase;letter-spacing:0.5px;border-bottom:1px solid #f2f2f7}");
        html.append("td{border-bottom:1px solid #f2f2f7;color:#1d1d1f}");
        html.append("tr:last-child td{border-bottom:none}");
        html.append("tbody tr:hover td{background:#fafafa}");

        // Detail-Link Button
        html.append("a.detail{background:#f2f2f7;color:#1d1d1f;padding:5px 12px;border-radius:20px;");
        html.append("text-decoration:none;font-size:0.8rem;font-weight:500;transition:background 0.15s}");
        html.append("a.detail:hover{background:#e5e5ea}");

        // Info-Karte (Detailansicht)
        html.append(".karte{background:white;border-radius:16px;box-shadow:0 2px 12px rgba(0,0,0,0.06);padding:24px;margin-bottom:24px}");
        html.append(".karte p{color:#424245;line-height:1.7;margin:4px 0}");
        html.append(".karte p strong{color:#1d1d1f}");

        // Startseiten-Kacheln
        html.append(".grid{display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-top:8px}");
        html.append(".tile{background:white;border-radius:16px;box-shadow:0 2px 12px rgba(0,0,0,0.06);");
        html.append("padding:24px;text-decoration:none;display:block;transition:transform 0.15s,box-shadow 0.15s}");
        html.append(".tile:hover{transform:translateY(-2px);box-shadow:0 6px 24px rgba(0,0,0,0.1)}");
        html.append(".tile-icon{font-size:1.8rem;margin-bottom:10px}");
        html.append(".tile-title{font-size:1rem;font-weight:600;color:#1d1d1f;margin-bottom:4px}");
        html.append(".tile-sub{font-size:0.85rem;color:#86868b}");

        // Formular
        html.append(".formular{background:white;border-radius:16px;box-shadow:0 2px 12px rgba(0,0,0,0.06);padding:28px;margin-top:8px}");
        html.append("form label{display:block;margin-top:16px;font-size:0.8rem;font-weight:600;color:#86868b;text-transform:uppercase;letter-spacing:0.4px}");
        html.append("form input,form textarea,form select{width:100%;margin-top:6px;padding:10px 14px;");
        html.append("border:1.5px solid #e5e5ea;border-radius:10px;font-size:0.95rem;");
        html.append("font-family:inherit;color:#1d1d1f;background:#fafafa;transition:border-color 0.15s,background 0.15s}");
        html.append("form input:focus,form textarea:focus,form select:focus{outline:none;border-color:#30d158;background:white}");
        html.append("form textarea{resize:vertical;min-height:80px}");
        html.append("button{margin-top:20px;padding:11px 24px;background:#30d158;color:white;border:none;");
        html.append("border-radius:10px;cursor:pointer;font-size:0.9rem;font-weight:600;font-family:inherit;transition:background 0.15s}");
        html.append("button:hover{background:#28b84a}");

        // Listen
        html.append("ul{list-style:none;padding:0}");
        html.append("ul li{padding:8px 0;border-bottom:1px solid #f2f2f7;color:#424245}");
        html.append("ul li:last-child{border-bottom:none}");
        html.append("ul li a{color:#30d158;text-decoration:none;font-weight:500}");
        html.append("ul li a:hover{text-decoration:underline}");

        html.append("</style></head><body>");

        html.append("<header>");
        html.append("<div class=\"logo\">🏫 <span>Schul</span>verwaltung</div>");
        html.append("<nav>");
        html.append("<a href=\"/\">Start</a>");
        html.append("<a href=\"/personen\">Personen</a>");
        html.append("<a href=\"/bereiche\">Bereiche</a>");
        html.append("<a href=\"/bildungsgaenge\">Bildungsgänge</a>");
        html.append("<a href=\"/taetigkeiten\">Tätigkeiten</a>");
        html.append("</nav></header>");

        html.append("<main>").append(inhalt).append("</main>");
        html.append("</body></html>");
        return html.toString();
    }

    public static String leerFalls(String wert) {
        return wert == null || wert.isBlank() ? "-" : wert;
    }
}
