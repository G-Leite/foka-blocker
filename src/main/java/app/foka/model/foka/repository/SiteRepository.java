package app.foka.model.foka.repository;

import app.foka.model.foka.model.Site;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SiteRepository {
    private final String url;

    public SiteRepository(Path banco) throws SQLException {
        url = "jdbc:sqlite:" + banco;
        try (Connection c = conectar(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS site ("
                    + "dominio TEXT PRIMARY KEY, adicionado_em TEXT NOT NULL)");
        }
    }

    public List<Site> listar() throws SQLException {
        List<Site> sites = new ArrayList<>();
        try (Connection c = conectar(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT dominio, adicionado_em FROM site ORDER BY dominio")) {
            while (r.next()) {
                sites.add(new Site(r.getString(1), LocalDate.parse(r.getString(2))));
            }
        }
        return sites;
    }

    public void adicionar(Site site) throws SQLException {
        try (Connection c = conectar(); PreparedStatement p =
                c.prepareStatement("INSERT INTO site VALUES (?, ?)")) {
            p.setString(1, site.dominio());
            p.setString(2, site.adicionadoEm().toString());
            p.executeUpdate();
        }
    }

    public void remover(String dominio) throws SQLException {
        try (Connection c = conectar(); PreparedStatement p =
                c.prepareStatement("DELETE FROM site WHERE dominio = ?")) {
            p.setString(1, dominio);
            p.executeUpdate();
        }
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url);
    }
}