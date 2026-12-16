package sn.sunusante.repository;

import sn.sunusante.db.Sql;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ParametreRepository {

    private final Sql sql;

    public ParametreRepository(Sql sql) {
        this.sql = sql;
    }

    public Map<String, String> tous() {
        Map<String, String> m = new LinkedHashMap<>();
        sql.liste("SELECT cle, valeur FROM parametre ORDER BY cle", rs -> Map.entry(rs.getString(1), rs.getString(2)))
                .forEach(e -> m.put(e.getKey(), e.getValue()));
        return m;
    }
}
