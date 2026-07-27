package DBase;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionDB {
    public static Connection getConexion() {
        Connection cn = null;
        try {
            // Driver actualizado para MySQL 8+
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Permitir override por propiedades del sistema (útil para tests con H2)
            String url = System.getProperty("jdbc.url",
                    "jdbc:mysql://localhost:3306/colegio2?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima&useUnicode=true&characterEncoding=UTF-8");
            String user = System.getProperty("jdbc.user", "root");
            String pass = System.getProperty("jdbc.pass", "root");
            cn = DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cn;
    }
}