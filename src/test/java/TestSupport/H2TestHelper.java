package TestSupport;

import java.sql.Connection;
import java.sql.Statement;

public class H2TestHelper {

    private static boolean initialized = false;

    public static synchronized void ensureDatabase() throws Exception {
        if (initialized) return;
        System.setProperty("jdbc.url", "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL");
        System.setProperty("jdbc.user", "sa");
        System.setProperty("jdbc.pass", "");

        try (Connection cn = DBase.ConnectionDB.getConexion(); Statement st = cn.createStatement()) {
            java.nio.file.Path path = java.nio.file.Paths.get("src/test/resources/schema-h2.sql");
            String sql = new String(java.nio.file.Files.readAllBytes(path));
            for (String stmt : sql.split(";")) {
                String s = stmt.trim();
                if (!s.isEmpty()) st.execute(s);
            }
        }
        initialized = true;
    }
}
