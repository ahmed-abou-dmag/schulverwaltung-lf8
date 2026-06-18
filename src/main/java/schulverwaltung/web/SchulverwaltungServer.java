package schulverwaltung.web;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

/*
 * LF8 Schulprojekt – Schulverwaltung
 *
 * Ahmed Abou Dmag   – Java-Implementierung & Projektstruktur
 * Irsen Mehmeti     – SQL-Datenbankschema & Datenbankzugriff
 * Benjamin Tutic     – Objektreferenzierung & Design
 * Marc              – Kanban, Design & GitHub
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
        System.out.println("Server läuft auf http://localhost:" + PORT);
    }
}
