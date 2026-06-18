package schulverwaltung.web;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * Startpunkt der Anwendung. Baut den eingebauten HttpServer auf und
 * verteilt die Pfade an die jeweiligen Handler.
 */
public class SchulverwaltungServer {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", new StartseiteHandler());
        server.createContext("/personen", new PersonenHandler());
        server.createContext("/bereiche", new BereicheHandler());
        server.createContext("/bildungsgaenge", new BildungsgaengeHandler());
        server.createContext("/taetigkeiten", new TaetigkeitenHandler());

        server.start();
        System.out.println("Server läuft, abrufbar unter http://localhost:" + PORT);
    }
}
